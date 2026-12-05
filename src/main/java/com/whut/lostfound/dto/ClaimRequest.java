package com.whut.lostfound.dto;

import lombok.Data;

@Data
public class ClaimRequest {
    /** 失物ID（可选：从失物侧发起认领时提供） */
    private Long lostItemId;
    /** 招领ID（可选：从招领侧发起认领时提供） */
    private Long foundItemId;
    /** 认领说明 / 佐证 */
    private String message;
}
