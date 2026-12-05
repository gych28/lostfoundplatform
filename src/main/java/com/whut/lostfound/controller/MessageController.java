package com.whut.lostfound.controller;

import com.whut.lostfound.entity.Message;
import com.whut.lostfound.service.MessageService;
import com.whut.lostfound.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {
    
    @Autowired
    private MessageService messageService;
    
    @GetMapping
    public Result<List<Message>> findByUserId(@RequestAttribute("userId") Long userId) {
        return Result.success("获取消息列表成功", messageService.findByUserId(userId));
    }
    
    @GetMapping("/unread")
    public Result<List<Message>> findUnreadByUserId(@RequestAttribute("userId") Long userId) {
        return Result.success("获取未读消息成功", messageService.findUnreadByUserId(userId));
    }
    
    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount(@RequestAttribute("userId") Long userId) {
        return Result.success("获取未读消息数量成功", messageService.getUnreadCount(userId));
    }
    
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        messageService.markAsRead(id);
        return Result.success("标记为已读成功");
    }
    
    @PutMapping("/read-all")
    public Result<Void> markAllAsRead(@RequestAttribute("userId") Long userId) {
        messageService.markAllAsRead(userId);
        return Result.success("全部标记为已读成功");
    }
}
