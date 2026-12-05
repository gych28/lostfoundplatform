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
    public Result<LostItem> create(@RequestBody LostItem lostItem) {
        return Result.success("发布失物成功", lostItemService.create(lostItem));
    }
    
    @PutMapping("/{id}")
    public Result<LostItem> update(@PathVariable Long id, @RequestBody LostItem lostItem) {
        lostItem.setId(id);
        return Result.success("更新失物信息成功", lostItemService.update(lostItem));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        lostItemService.delete(id);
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
