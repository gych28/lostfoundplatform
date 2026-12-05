package com.whut.lostfound.service.impl;

import com.whut.lostfound.entity.FoundItem;
import com.whut.lostfound.exception.BusinessException;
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
    public FoundItem create(Long operatorId, FoundItem foundItem) {
        if (operatorId == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        foundItem.setUserId(operatorId);
        foundItem.setStatus(0);
        foundItemMapper.insert(foundItem);
        return foundItem;
    }

    @Override
    public FoundItem update(Long operatorId, FoundItem foundItem) {
        FoundItem exist = foundItemMapper.findById(foundItem.getId());
        if (exist == null) {
            throw new BusinessException(404, "招领信息不存在");
        }
        checkOwner(operatorId, exist.getUserId());
        exist.setTitle(foundItem.getTitle());
        exist.setContent(foundItem.getContent());
        exist.setFoundTime(foundItem.getFoundTime());
        exist.setFoundPlace(foundItem.getFoundPlace());
        exist.setStatus(foundItem.getStatus());
        exist.setImageUrl(foundItem.getImageUrl());
        foundItemMapper.update(exist);
        return exist;
    }

    @Override
    public void delete(Long operatorId, Long id) {
        FoundItem exist = foundItemMapper.findById(id);
        if (exist == null) {
            throw new BusinessException(404, "招领信息不存在");
        }
        checkOwner(operatorId, exist.getUserId());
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

    private void checkOwner(Long operatorId, Long ownerId) {
        if (operatorId == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        if (!operatorId.equals(ownerId)) {
            throw new BusinessException(403, "无权操作他人的信息");
        }
    }
}
