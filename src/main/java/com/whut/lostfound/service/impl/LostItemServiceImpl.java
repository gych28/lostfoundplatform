package com.whut.lostfound.service.impl;

import com.whut.lostfound.entity.LostItem;
import com.whut.lostfound.exception.BusinessException;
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
    public LostItem create(Long operatorId, LostItem lostItem) {
        if (operatorId == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        lostItem.setUserId(operatorId);
        lostItem.setStatus(0);
        lostItemMapper.insert(lostItem);
        return lostItem;
    }

    @Override
    public LostItem update(Long operatorId, LostItem lostItem) {
        LostItem exist = lostItemMapper.findById(lostItem.getId());
        if (exist == null) {
            throw new BusinessException(404, "失物信息不存在");
        }
        checkOwner(operatorId, exist.getUserId());
        // 仅允许更新可编辑字段，防止篡改归属
        exist.setTitle(lostItem.getTitle());
        exist.setContent(lostItem.getContent());
        exist.setLostTime(lostItem.getLostTime());
        exist.setLostPlace(lostItem.getLostPlace());
        exist.setStatus(lostItem.getStatus());
        exist.setImageUrl(lostItem.getImageUrl());
        lostItemMapper.update(exist);
        return exist;
    }

    @Override
    public void delete(Long operatorId, Long id) {
        LostItem exist = lostItemMapper.findById(id);
        if (exist == null) {
            throw new BusinessException(404, "失物信息不存在");
        }
        checkOwner(operatorId, exist.getUserId());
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

    private void checkOwner(Long operatorId, Long ownerId) {
        if (operatorId == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        if (!operatorId.equals(ownerId)) {
            throw new BusinessException(403, "无权操作他人的信息");
        }
    }
}
