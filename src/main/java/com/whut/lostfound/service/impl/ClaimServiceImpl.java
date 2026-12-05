package com.whut.lostfound.service.impl;

import com.whut.lostfound.dto.ClaimRequest;
import com.whut.lostfound.entity.Claim;
import com.whut.lostfound.entity.FoundItem;
import com.whut.lostfound.entity.LostItem;
import com.whut.lostfound.exception.BusinessException;
import com.whut.lostfound.mapper.ClaimMapper;
import com.whut.lostfound.mapper.FoundItemMapper;
import com.whut.lostfound.mapper.LostItemMapper;
import com.whut.lostfound.service.ClaimService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClaimServiceImpl implements ClaimService {

    /** 认领状态常量 */
    private static final int STATUS_PENDING = 0;
    private static final int STATUS_APPROVED = 1;
    private static final int STATUS_REJECTED = 2;
    private static final int STATUS_RETURNED = 3;

    @Autowired
    private ClaimMapper claimMapper;

    @Autowired
    private LostItemMapper lostItemMapper;

    @Autowired
    private FoundItemMapper foundItemMapper;

    @Override
    public Claim create(Long applicantId, ClaimRequest request) {
        if (applicantId == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        if (request.getLostItemId() == null && request.getFoundItemId() == null) {
            throw new BusinessException("请指定要认领的失物或招领");
        }

        Claim claim = new Claim();
        claim.setApplicantId(applicantId);
        claim.setMessage(request.getMessage());
        claim.setLostItemId(request.getLostItemId());
        claim.setFoundItemId(request.getFoundItemId());

        // 确定审核人 ownerId：取对方物品的发布者
        if (request.getFoundItemId() != null) {
            FoundItem found = foundItemMapper.findById(request.getFoundItemId());
            if (found == null) {
                throw new BusinessException(404, "招领信息不存在");
            }
            if (found.getUserId().equals(applicantId)) {
                throw new BusinessException("不能认领自己发布的招领");
            }
            if (found.getStatus() != null && found.getStatus() == 1) {
                throw new BusinessException("该招领已归还，无法认领");
            }
            claim.setOwnerId(found.getUserId());
            // 反向补全 lostItemId（若有对应失物）
            if (claim.getLostItemId() == null) {
                claim.setLostItemId(request.getLostItemId());
            }
        } else {
            LostItem lost = lostItemMapper.findById(request.getLostItemId());
            if (lost == null) {
                throw new BusinessException(404, "失物信息不存在");
            }
            if (lost.getUserId().equals(applicantId)) {
                throw new BusinessException("不能认领自己发布的失物");
            }
            if (lost.getStatus() != null && lost.getStatus() == 1) {
                throw new BusinessException("该失物已找回，无法认领");
            }
            claim.setOwnerId(lost.getUserId());
        }

        claimMapper.insert(claim);
        return claim;
    }

    @Override
    public void review(Long operatorId, Long claimId, boolean approve) {
        Claim claim = requireClaim(claimId);
        checkOwner(operatorId, claim);
        if (claim.getStatus() != STATUS_PENDING) {
            throw new BusinessException("该认领申请已处理，不能重复审核");
        }
        claimMapper.updateStatus(claimId, approve ? STATUS_APPROVED : STATUS_REJECTED);
    }

    @Override
    public void confirmReturn(Long operatorId, Long claimId) {
        Claim claim = requireClaim(claimId);
        checkOwner(operatorId, claim);
        if (claim.getStatus() != STATUS_APPROVED) {
            throw new BusinessException("认领申请尚未通过审核，无法确认归还");
        }
        claimMapper.updateStatus(claimId, STATUS_RETURNED);

        // 归还完成后，把对应物品置为已完成状态（1 = 已找回/已归还）
        if (claim.getLostItemId() != null) {
            LostItem lost = lostItemMapper.findById(claim.getLostItemId());
            if (lost != null) {
                lost.setStatus(1);
                lostItemMapper.update(lost);
            }
        }
        if (claim.getFoundItemId() != null) {
            FoundItem found = foundItemMapper.findById(claim.getFoundItemId());
            if (found != null) {
                found.setStatus(1);
                foundItemMapper.update(found);
            }
        }
    }

    @Override
    public List<Claim> listByApplicant(Long userId) {
        if (userId == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        return claimMapper.findByApplicantId(userId);
    }

    @Override
    public List<Claim> listByOwner(Long userId) {
        if (userId == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        return claimMapper.findByOwnerId(userId);
    }

    @Override
    public Claim findById(Long id) {
        return claimMapper.findById(id);
    }

    private Claim requireClaim(Long claimId) {
        Claim claim = claimMapper.findById(claimId);
        if (claim == null) {
            throw new BusinessException(404, "认领记录不存在");
        }
        return claim;
    }

    /** 资源级鉴权：仅 owner 可操作 */
    private void checkOwner(Long operatorId, Claim claim) {
        if (operatorId == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        if (!operatorId.equals(claim.getOwnerId())) {
            throw new BusinessException(403, "无权操作该认领申请");
        }
    }
}
