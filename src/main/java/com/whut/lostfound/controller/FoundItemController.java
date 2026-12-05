package com.whut.lostfound.controller;

import com.whut.lostfound.entity.FoundItem;
import com.whut.lostfound.service.FoundItemService;
import com.whut.lostfound.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/found-items")
public class FoundItemController {

    @Autowired
    private FoundItemService foundItemService;

    @GetMapping("/{id}")
    public Result<FoundItem> findById(@PathVariable Long id) {
        return Result.success("获取招领信息成功", foundItemService.findById(id));
    }

    @GetMapping
    public Result<List<FoundItem>> findAll() {
        return Result.success("获取招领列表成功", foundItemService.findAll());
    }

    @PostMapping
    public Result<FoundItem> create(@RequestAttribute(value = "userId", required = false) Long userId,
                                    @RequestBody FoundItem foundItem) {
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        return Result.success("发布招领成功", foundItemService.create(userId, foundItem));
    }

    @PutMapping("/{id}")
    public Result<FoundItem> update(@RequestAttribute(value = "userId", required = false) Long userId,
                                    @PathVariable Long id, @RequestBody FoundItem foundItem) {
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        foundItem.setId(id);
        return Result.success("更新招领信息成功", foundItemService.update(userId, foundItem));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestAttribute(value = "userId", required = false) Long userId,
                               @PathVariable Long id) {
        if (userId == null) {
            return Result.error(401, "未登录或登录已过期");
        }
        foundItemService.delete(userId, id);
        return Result.success("删除招领信息成功");
    }

    @GetMapping("/search")
    public Result<List<FoundItem>> search(@RequestParam String keyword) {
        return Result.success("搜索招领成功", foundItemService.search(keyword));
    }

    @GetMapping("/status/{status}")
    public Result<List<FoundItem>> findByStatus(@PathVariable Integer status) {
        return Result.success("按状态筛选招领成功", foundItemService.findByStatus(status));
    }
}
