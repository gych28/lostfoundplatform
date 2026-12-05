package com.whut.lostfound.vo;

import lombok.Data;

/**
 * 智能匹配结果：一条候选物品及其匹配得分。
 */
@Data
public class MatchResult {
    /** 物品类型：lost / found */
    private String type;
    /** 物品ID */
    private Long id;
    /** 标题 */
    private String title;
    /** 描述 */
    private String content;
    /** 地点 */
    private String place;
    /** 时间 */
    private String time;
    /** 图片 */
    private String imageUrl;
    /** 匹配得分（越高越相似，0~100） */
    private Integer score;
    /** 得分说明（命中原因） */
    private String reason;
}
