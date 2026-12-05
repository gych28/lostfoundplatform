package com.whut.lostfound.service;

import com.whut.lostfound.vo.MatchResult;

import java.util.List;

/**
 * 智能匹配服务：为一条失物（或招领）推荐最相似的对方物品。
 */
public interface MatchService {

    /**
     * 为指定失物推荐候选招领。
     * @param lostItemId 失物ID
     * @return 按得分倒序的候选列表
     */
    List<MatchResult> matchForLost(Long lostItemId);

    /**
     * 为指定招领推荐候选失物。
     * @param foundItemId 招领ID
     * @return 按得分倒序的候选列表
     */
    List<MatchResult> matchForFound(Long foundItemId);
}
