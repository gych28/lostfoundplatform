package com.whut.lostfound.service.impl;

import com.whut.lostfound.entity.LostItem;
import com.whut.lostfound.mapper.LostItemMapper;
import com.whut.lostfound.service.LostItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LostItemServiceImpl implements LostItemService {
    
    @Autowired
    private LostItemMapper lostItemMapper;
    
    @Override
    public LostItem findById(Long id) {
        return lostItemMapper.findById(id);
    }
    
    @Override
    public List<LostItem> findAll() {
        return lostItemMapper.findAll();
    }
    
    @Override
    public LostItem create(LostItem lostItem) {
        lostItemMapper.insert(lostItem);
        return lostItem;
    }
    
    @Override
    public LostItem update(LostItem lostItem) {
        lostItemMapper.update(lostItem);
        return lostItem;
    }
    
    @Override
    public void delete(Long id) {
        lostItemMapper.delete(id);
    }
    
    @Override
    public List<LostItem> search(String keyword) {
        return lostItemMapper.search(keyword);
    }
    
    @Override
    public List<LostItem> findByStatus(Integer status) {
        return lostItemMapper.findByStatus(status);
    }
}
