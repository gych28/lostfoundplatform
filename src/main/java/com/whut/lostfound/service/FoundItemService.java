package com.whut.lostfound.service;

import com.whut.lostfound.entity.FoundItem;

import java.util.List;

public interface FoundItemService {
    FoundItem findById(Long id);
    List<FoundItem> findAll();
    FoundItem create(Long operatorId, FoundItem foundItem);
    FoundItem update(Long operatorId, FoundItem foundItem);
    void delete(Long operatorId, Long id);
    List<FoundItem> search(String keyword);
    List<FoundItem> findByStatus(Integer status);
}
