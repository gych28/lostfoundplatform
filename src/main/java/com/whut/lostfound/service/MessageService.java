package com.whut.lostfound.service;

import com.whut.lostfound.entity.Message;

import java.util.List;

public interface MessageService {
    List<Message> findByUserId(Long userId);
    List<Message> findUnreadByUserId(Long userId);
    Message create(Message message);
    void markAsRead(Long id);
    void markAllAsRead(Long userId);
    int getUnreadCount(Long userId);
}
