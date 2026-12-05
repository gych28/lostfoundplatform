package com.whut.lostfound.controller;

import com.whut.lostfound.dto.ClaimRequest;
import com.whut.lostfound.entity.Claim;
import com.whut.lostfound.service.ClaimService;
import com.whut.lostfound.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    @Autowired
    private ClaimService claimService;

    /** 发起认领申请 */
    @PostMapping
    public Result<Claim> create(@RequestAttribute(value = "userId", required = false) Long userId,
                                @RequestBody ClaimRequest request) {
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        return Result.success("认领申请已提交", claimService.create(userId, request));
    }

    /** 我发起的认领 */
    @GetMapping("/mine")
    public Result<List<Claim>> listByApplicant(@RequestAttribute(value = "userId", required = false) Long userId) {
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        return Result.success("获取我的认领记录成功", claimService.listByApplicant(userId));
    }

    /** 待我审核的认领 */
    @GetMapping("/todo")
    public Result<List<Claim>> listByOwner(@RequestAttribute(value = "userId", required = false) Long userId) {
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        return Result.success("获取待审核认领成功", claimService.listByOwner(userId));
    }

    /** 审核通过 */
    @PutMapping("/{id}/approve")
    public Result<Void> approve(@RequestAttribute(value = "userId", required = false) Long userId,
                                @PathVariable Long id) {
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        claimService.review(userId, id, true);
        return Result.success("已通过认领申请");
    }

    /** 审核拒绝 */
    @PutMapping("/{id}/reject")
    public Result<Void> reject(@RequestAttribute(value = "userId", required = false) Long userId,
                               @PathVariable Long id) {
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        claimService.review(userId, id, false);
        return Result.success("已拒绝认领申请");
    }

    /** 确认归还 */
    @PutMapping("/{id}/return")
    public Result<Void> confirmReturn(@RequestAttribute(value = "userId", required = false) Long userId,
                                      @PathVariable Long id) {
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        claimService.confirmReturn(userId, id);
        return Result.success("已确认归还，流程完成");
    }
}
