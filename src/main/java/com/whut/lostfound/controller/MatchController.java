package com.whut.lostfound.controller;

import com.whut.lostfound.service.MatchService;
import com.whut.lostfound.vo.MatchResult;
import com.whut.lostfound.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/match")
public class MatchController {

    @Autowired
    private MatchService matchService;

    /** 为失物推荐相似招领 */
    @GetMapping("/lost/{id}")
    public Result<List<MatchResult>> matchForLost(@PathVariable Long id) {
        return Result.success("匹配招领成功", matchService.matchForLost(id));
    }

    /** 为招领推荐相似失物 */
    @GetMapping("/found/{id}")
    public Result<List<MatchResult>> matchForFound(@PathVariable Long id) {
        return Result.success("匹配失物成功", matchService.matchForFound(id));
    }
}
