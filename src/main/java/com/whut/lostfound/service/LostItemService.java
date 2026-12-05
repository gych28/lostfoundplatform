package com.whut.lostfound.service;

import com.whut.lostfound.entity.LostItem;

import java.util.List;

public interface LostItemService {
    LostItem findById(Long id);
    List<LostItem> findAll();
    LostItem create(LostItem lostItem);
    LostItem update(LostItem lostItem);
    void delete(Long id);
    List<LostItem> search(String keyword);
    List<LostItem> findByStatus(Integer status);
}
