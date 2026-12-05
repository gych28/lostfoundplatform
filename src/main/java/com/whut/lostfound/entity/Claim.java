package com.whut.lostfound.entity;

import lombok.Data;
import java.util.Date;

/**
 * 认领/归还申请记录。
 * 一条 claim 关联一条失物(lost_item) 与一条招领(found_item)，
 * 表示某一方就这对物品发起认领，由物品对方审核确认，最终完成归还。
 */
@Data
public class Claim {
    /** 主键 */
    private Long id;
    /** 失物ID */
    private Long lostItemId;
    /** 招领ID */
    private Long foundItemId;
    /** 申请人用户ID */
    private Long applicantId;
    /** 审核人用户ID（对方物品的发布者） */
    private Long ownerId;
    /** 认领说明 / 佐证描述 */
    private String message;
    /** 状态：0-待审核 1-已通过 2-已拒绝 3-已归还 */
    private Integer status;
    private Date createTime;
    private Date updateTime;

    // ---- 以下为展示用冗余字段，非表字段 ----
    private String lostTitle;
    private String foundTitle;
    private String applicantName;
}
