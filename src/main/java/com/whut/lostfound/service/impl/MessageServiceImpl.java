package com.whut.lostfound.service.impl;

import com.whut.lostfound.entity.Message;
import com.whut.lostfound.mapper.MessageMapper;
import com.whut.lostfound.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {
    
    @Autowired
    private MessageMapper messageMapper;
    
    @Override
    public List<Message> findByUserId(Long userId) {
        return messageMapper.findByUserId(userId);
    }
    
    @Override
    public List<Message> findUnreadByUserId(Long userId) {
        return messageMapper.findUnreadByUserId(userId);
    }
    
    @Override
    public Message create(Message message) {
        messageMapper.insert(message);
        return message;
    }
    
    @Override
    public void markAsRead(Long id) {
        messageMapper.markAsRead(id);
    }
    
    @Override
    public void markAllAsRead(Long userId) {
        messageMapper.markAllAsRead(userId);
    }
    
    @Override
    public int getUnreadCount(Long userId) {
        return messageMapper.findUnreadByUserId(userId).size();
    }
}
