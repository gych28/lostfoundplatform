package com.whut.lostfound.service.impl;

import com.whut.lostfound.entity.FoundItem;
import com.whut.lostfound.entity.LostItem;
import com.whut.lostfound.mapper.FoundItemMapper;
import com.whut.lostfound.mapper.LostItemMapper;
import com.whut.lostfound.service.MatchService;
import com.whut.lostfound.exception.BusinessException;
import com.whut.lostfound.vo.MatchResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 智能匹配实现：基于「地点相似 + 关键词重叠 + 时间接近」的加权打分模型。
 *
 * 评分权重（合计 100）：
 *  - 地点匹配：40 分（相同/包含得高分）
 *  - 关键词重叠：40 分（标题+描述分词交集占比）
 *  - 时间接近：20 分（越接近越高，超过 7 天归零）
 * 得分 >= MIN_SCORE 才视为有效推荐。
 */
@Service
public class MatchServiceImpl implements MatchService {

    private static final int MIN_SCORE = 30;
    private static final long MAX_DAY_GAP = 7L;
    private static final SimpleDateFormat FMT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private LostItemMapper lostItemMapper;

    @Autowired
    private FoundItemMapper foundItemMapper;

    @Override
    public List<MatchResult> matchForLost(Long lostItemId) {
        LostItem lost = lostItemMapper.findById(lostItemId);
        if (lost == null) {
            throw new BusinessException(404, "失物信息不存在");
        }
        List<MatchResult> results = new ArrayList<>();
        for (FoundItem f : foundItemMapper.findAll()) {
            int score = score(
                    lost.getTitle(), lost.getContent(), lost.getLostPlace(), parseTime(lost.getLostTime()),
                    f.getTitle(), f.getContent(), f.getFoundPlace(), f.getFoundTime());
            if (score >= MIN_SCORE) {
                results.add(toResult("found", f.getId(), f.getTitle(), f.getContent(),
                        f.getFoundPlace(), f.getFoundTime(), f.getImageUrl(), score,
                        buildReason(lost.getTitle() + " " + lost.getContent(), lost.getLostPlace(), lost.getLostTime(),
                                f.getTitle() + " " + f.getContent(), f.getFoundPlace())));
            }
        }
        return sortDesc(results);
    }

    @Override
    public List<MatchResult> matchForFound(Long foundItemId) {
        FoundItem found = foundItemMapper.findById(foundItemId);
        if (found == null) {
            throw new BusinessException(404, "招领信息不存在");
        }
        List<MatchResult> results = new ArrayList<>();
        for (LostItem l : lostItemMapper.findAll()) {
            int score = score(
                    l.getTitle(), l.getContent(), l.getLostPlace(), parseTime(l.getLostTime()),
                    found.getTitle(), found.getContent(), found.getFoundPlace(), found.getFoundTime());
            if (score >= MIN_SCORE) {
                results.add(toResult("lost", l.getId(), l.getTitle(), l.getContent(),
                        l.getLostPlace(), l.getLostTime(), l.getImageUrl(), score,
                        buildReason(found.getTitle() + " " + found.getContent(), found.getFoundPlace(), fmt(found.getFoundTime()),
                                l.getTitle() + " " + l.getContent(), l.getLostPlace())));
            }
        }
        return sortDesc(results);
    }

    /** 综合打分 0~100 */
    int score(String t1, String c1, String place1, Date time1,
              String t2, String c2, String place2, Date time2) {
        int placeScore = placeSimilarity(place1, place2);       // 0~40
        int keywordScore = keywordOverlap(t1 + " " + c1, t2 + " " + c2); // 0~40
        int timeScore = timeProximity(time1, time2);            // 0~20
        return placeScore + keywordScore + timeScore;
    }

    /** 地点相似度，满分 40 */
    int placeSimilarity(String a, String b) {
        if (isBlank(a) || isBlank(b)) {
            return 0;
        }
        a = a.trim();
        b = b.trim();
        if (a.equals(b)) {
            return 40;
        }
        if (a.contains(b) || b.contains(a)) {
            return 30;
        }
        // 字符级 Jaccard 相似度
        Set<Character> sa = toCharSet(a);
        Set<Character> sb = toCharSet(b);
        double j = jaccard(sa, sb);
        return (int) Math.round(j * 20);
    }

    /** 关键词重叠，满分 40。采用 2-gram 切分的中文近似分词，计算交集占比。 */
    int keywordOverlap(String text1, String text2) {
        Set<String> g1 = bigrams(text1);
        Set<String> g2 = bigrams(text2);
        if (g1.isEmpty() || g2.isEmpty()) {
            return 0;
        }
        Set<String> inter = new HashSet<>(g1);
        inter.retainAll(g2);
        Set<String> union = new HashSet<>(g1);
        union.addAll(g2);
        double ratio = union.isEmpty() ? 0 : (double) inter.size() / union.size();
        // 关键词权重占比更敏感，故按 2 倍放大并封顶 40
        return (int) Math.min(40, Math.round(ratio * 80));
    }

    /** 时间接近度，满分 20。差值超过 MAX_DAY_GAP 天记 0。 */
    int timeProximity(Date t1, Date t2) {
        if (t1 == null || t2 == null) {
            return 10; // 时间缺失给中等分
        }
        long gapMs = Math.abs(t1.getTime() - t2.getTime());
        long gapDay = gapMs / (24L * 3600L * 1000L);
        if (gapDay > MAX_DAY_GAP) {
            return 0;
        }
        double ratio = 1.0 - (double) gapDay / MAX_DAY_GAP;
        return (int) Math.round(ratio * 20);
    }

    private String buildReason(String text1, String place1, String time1,
                               String text2, String place2) {
        StringBuilder sb = new StringBuilder();
        if (!isBlank(place1) && !isBlank(place2)
                && (place1.contains(place2) || place2.contains(place1) || place1.equals(place2))) {
            sb.append("地点相近 ");
        }
        Set<String> g1 = bigrams(text1);
        Set<String> g2 = bigrams(text2);
        Set<String> inter = new HashSet<>(g1);
        inter.retainAll(g2);
        if (!inter.isEmpty()) {
            sb.append("关键词重叠(").append(inter.size()).append("项) ");
        }
        if (sb.length() == 0) {
            sb.append("综合相似");
        }
        return sb.toString().trim();
    }

    private MatchResult toResult(String type, Long id, String title, String content,
                                 String place, Object time, String imageUrl, int score, String reason) {
        MatchResult r = new MatchResult();
        r.setType(type);
        r.setId(id);
        r.setTitle(title);
        r.setContent(content);
        r.setPlace(place);
        r.setTime(time instanceof Date ? fmt((Date) time) : String.valueOf(time));
        r.setImageUrl(imageUrl);
        r.setScore(score);
        r.setReason(reason);
        return r;
    }

    private List<MatchResult> sortDesc(List<MatchResult> list) {
        return list.stream()
                .sorted(Comparator.comparing(MatchResult::getScore).reversed())
                .collect(Collectors.toList());
    }

    private Set<String> bigrams(String text) {
        Set<String> set = new HashSet<>();
        if (isBlank(text)) {
            return set;
        }
        String s = text.replaceAll("[\\s，。,.、；;:：!！?？]", "");
        for (int i = 0; i + 1 < s.length(); i++) {
            set.add(s.substring(i, i + 2));
        }
        return set;
    }

    private Set<Character> toCharSet(String s) {
        Set<Character> set = new HashSet<>();
        for (char c : s.toCharArray()) {
            set.add(c);
        }
        return set;
    }

    private double jaccard(Set<?> a, Set<?> b) {
        if (a.isEmpty() && b.isEmpty()) {
            return 0;
        }
        Set<Object> inter = new HashSet<>(a);
        inter.retainAll(b);
        Set<Object> union = new HashSet<>(a);
        union.addAll(b);
        return union.isEmpty() ? 0 : (double) inter.size() / union.size();
    }

    private Date parseTime(String s) {
        if (isBlank(s)) {
            return null;
        }
        // 兼容 MySQL 返回的 "yyyy-MM-dd HH:mm:ss.S" 形式
        String v = s.trim();
        int dot = v.indexOf('.');
        if (dot > 0) {
            v = v.substring(0, dot);
        }
        try {
            return FMT.parse(v);
        } catch (ParseException e) {
            return null;
        }
    }

    private String fmt(Date d) {
        return d == null ? null : FMT.format(d);
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
