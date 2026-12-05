package com.whut.lostfound.service.impl;

import com.whut.lostfound.entity.FoundItem;
import com.whut.lostfound.entity.LostItem;
import com.whut.lostfound.mapper.FoundItemMapper;
import com.whut.lostfound.mapper.LostItemMapper;
import com.whut.lostfound.vo.MatchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 智能匹配算法单元测试：验证打分各维度与整体排序逻辑。
 */
class MatchServiceImplTest {

    private MatchServiceImpl matchService;
    private LostItemMapper lostItemMapper;
    private FoundItemMapper foundItemMapper;

    @BeforeEach
    void setUp() {
        matchService = new MatchServiceImpl();
        lostItemMapper = mock(LostItemMapper.class);
        foundItemMapper = mock(FoundItemMapper.class);
        ReflectionTestUtils.setField(matchService, "lostItemMapper", lostItemMapper);
        ReflectionTestUtils.setField(matchService, "foundItemMapper", foundItemMapper);
    }

    @Test
    void placeSimilarity_samePlace_fullScore() {
        assertEquals(40, matchService.placeSimilarity("图书馆三楼", "图书馆三楼"));
    }

    @Test
    void placeSimilarity_contains_halfHigh() {
        assertEquals(30, matchService.placeSimilarity("图书馆三楼", "图书馆"));
    }

    @Test
    void placeSimilarity_blank_zero() {
        assertEquals(0, matchService.placeSimilarity(null, "图书馆"));
        assertEquals(0, matchService.placeSimilarity("", "图书馆"));
    }

    @Test
    void keywordOverlap_identicalTexts_maxScore() {
        assertEquals(40, matchService.keywordOverlap("黑色钱包", "黑色钱包"));
    }

    @Test
    void keywordOverlap_unrelated_lowScore() {
        int s = matchService.keywordOverlap("黑色钱包", "红色雨伞");
        assertTrue(s < 40);
    }

    @Test
    void timeProximity_sameDay_fullScore() {
        Date now = new Date();
        assertEquals(20, matchService.timeProximity(now, now));
    }

    @Test
    void timeProximity_beyondGap_zero() {
        Date d1 = new Date(0);
        Date d2 = new Date(10L * 24 * 3600 * 1000);
        assertEquals(0, matchService.timeProximity(d1, d2));
    }

    @Test
    void timeProximity_null_mediumScore() {
        assertEquals(10, matchService.timeProximity(null, new Date()));
    }

    @Test
    void matchForLost_returnsSortedCandidatesAndFiltersLowScore() {
        LostItem lost = new LostItem();
        lost.setId(1L);
        lost.setTitle("黑色钱包");
        lost.setContent("食堂丢失的黑色钱包");
        lost.setLostPlace("第一食堂");
        lost.setLostTime("2026-01-01 12:00:00");
        when(lostItemMapper.findById(1L)).thenReturn(lost);

        FoundItem good = new FoundItem();
        good.setId(10L);
        good.setTitle("黑色钱包");
        good.setContent("食堂捡到黑色钱包");
        good.setFoundPlace("第一食堂");
        good.setFoundTime(new Date());

        FoundItem bad = new FoundItem();
        bad.setId(11L);
        bad.setTitle("红色雨伞");
        bad.setContent("操场捡到雨伞");
        bad.setFoundPlace("操场");
        bad.setFoundTime(new Date(System.currentTimeMillis() - 20L * 24 * 3600 * 1000));

        when(foundItemMapper.findAll()).thenReturn(Arrays.asList(bad, good));

        List<MatchResult> results = matchService.matchForLost(1L);

        assertFalse(results.isEmpty());
        assertEquals("found", results.get(0).getType());
        assertEquals(10L, results.get(0).getId());
        assertTrue(results.get(0).getScore() > results.get(results.size() - 1).getScore()
                || results.size() == 1);
    }

    @Test
    void matchForLost_notFound_throws() {
        when(lostItemMapper.findById(99L)).thenReturn(null);
        assertThrows(com.whut.lostfound.exception.BusinessException.class,
                () -> matchService.matchForLost(99L));
    }

    @Test
    void matchForFound_returnsLostCandidates() {
        FoundItem found = new FoundItem();
        found.setId(5L);
        found.setTitle("黑色钱包");
        found.setContent("教室捡到黑色钱包");
        found.setFoundPlace("教学楼");
        found.setFoundTime(new Date());
        when(foundItemMapper.findById(5L)).thenReturn(found);

        LostItem lost = new LostItem();
        lost.setId(2L);
        lost.setTitle("黑色钱包");
        lost.setContent("教学楼丢失黑色钱包");
        lost.setLostPlace("教学楼");
        lost.setLostTime("2026-01-01 12:00:00");
        when(lostItemMapper.findAll()).thenReturn(Collections.singletonList(lost));

        List<MatchResult> results = matchService.matchForFound(5L);
        assertEquals(1, results.size());
        assertEquals("lost", results.get(0).getType());
    }
}
