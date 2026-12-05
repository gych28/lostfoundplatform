package com.whut.lostfound.service;

import com.whut.lostfound.dto.ClaimRequest;
import com.whut.lostfound.entity.Claim;

import java.util.List;

public interface ClaimService {

    /** 发起认领申请 */
    Claim create(Long applicantId, ClaimRequest request);

    /** 审核认领：approve=true 通过，false 拒绝；仅 owner 可操作 */
    void review(Long operatorId, Long claimId, boolean approve);

    /** 确认归还：仅 owner 可操作，需先审核通过 */
    void confirmReturn(Long operatorId, Long claimId);

    /** 我发起的认领 */
    List<Claim> listByApplicant(Long userId);

    /** 待我审核 / 相关的认领 */
    List<Claim> listByOwner(Long userId);

    Claim findById(Long id);
}
