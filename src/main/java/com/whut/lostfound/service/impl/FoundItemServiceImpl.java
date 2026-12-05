package com.whut.lostfound.service.impl;

import com.whut.lostfound.entity.FoundItem;
import com.whut.lostfound.mapper.FoundItemMapper;
import com.whut.lostfound.service.FoundItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FoundItemServiceImpl implements FoundItemService {
    
    @Autowired
    private FoundItemMapper foundItemMapper;
    
    @Override
    public FoundItem findById(Long id) {
        return foundItemMapper.findById(id);
    }
    
    @Override
    public List<FoundItem> findAll() {
        return foundItemMapper.findAll();
    }
    
    @Override
    public FoundItem create(FoundItem foundItem) {
        foundItemMapper.insert(foundItem);
        return foundItem;
    }
    
    @Override
    public FoundItem update(FoundItem foundItem) {
        foundItemMapper.update(foundItem);
        return foundItem;
    }
    
    @Override
    public void delete(Long id) {
        foundItemMapper.delete(id);
    }
    
    @Override
    public List<FoundItem> search(String keyword) {
        return foundItemMapper.search(keyword);
    }
    
    @Override
    public List<FoundItem> findByStatus(Integer status) {
        return foundItemMapper.findByStatus(status);
    }
}
