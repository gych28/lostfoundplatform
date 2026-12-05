package com.whut.lostfound.service;

import com.whut.lostfound.entity.LostItem;

import java.util.List;

public interface LostItemService {
    LostItem findById(Long id);
    List<LostItem> findAll();
    LostItem create(Long operatorId, LostItem lostItem);
    LostItem update(Long operatorId, LostItem lostItem);
    void delete(Long operatorId, Long id);
    List<LostItem> search(String keyword);
    List<LostItem> findByStatus(Integer status);
}
