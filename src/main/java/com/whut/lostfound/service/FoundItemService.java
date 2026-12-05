package com.whut.lostfound.service;

import com.whut.lostfound.entity.FoundItem;

import java.util.List;

public interface FoundItemService {
    FoundItem findById(Long id);
    List<FoundItem> findAll();
    FoundItem create(FoundItem foundItem);
    FoundItem update(FoundItem foundItem);
    void delete(Long id);
    List<FoundItem> search(String keyword);
    List<FoundItem> findByStatus(Integer status);
}
