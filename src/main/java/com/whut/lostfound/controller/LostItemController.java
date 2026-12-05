package com.whut.lostfound.controller;

import com.whut.lostfound.entity.LostItem;
import com.whut.lostfound.service.LostItemService;
import com.whut.lostfound.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lost-items")
public class LostItemController {

    @Autowired
    private LostItemService lostItemService;

    @GetMapping("/{id}")
    public Result<LostItem> findById(@PathVariable Long id) {
        return Result.success("获取失物信息成功", lostItemService.findById(id));
    }

    @GetMapping
    public Result<List<LostItem>> findAll() {
        return Result.success("获取失物列表成功", lostItemService.findAll());
    }

    @PostMapping
    public Result<LostItem> create(@RequestAttribute(value = "userId", required = false) Long userId,
                                   @RequestBody LostItem lostItem) {
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        return Result.success("发布失物成功", lostItemService.create(userId, lostItem));
    }

    @PutMapping("/{id}")
    public Result<LostItem> update(@RequestAttribute(value = "userId", required = false) Long userId,
                                   @PathVariable Long id, @RequestBody LostItem lostItem) {
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        lostItem.setId(id);
        return Result.success("更新失物信息成功", lostItemService.update(userId, lostItem));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute(value = "userId", required = false) Long userId,
                               @PathVariable Long id) {
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        lostItemService.delete(userId, id);
        return Result.success("删除失物信息成功");
    }

    @GetMapping("/search")
    public Result<List<LostItem>> search(@RequestParam String keyword) {
        return Result.success("搜索失物成功", lostItemService.search(keyword));
    }

    @GetMapping("/status/{status}")
    public Result<List<LostItem>> findByStatus(@PathVariable Integer status) {
        return Result.success("按状态筛选失物成功", lostItemService.findByStatus(status));
    }
}
