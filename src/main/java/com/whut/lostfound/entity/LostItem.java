package com.whut.lostfound.entity;

import lombok.Data;

@Data
public class LostItem {
    private Long id;
    private String title;
    private String content;
    private String lostTime;
    private String lostPlace;
    private Long userId;
    private Integer status;
    private String imageUrl;
    private java.util.Date createTime;
    private java.util.Date updateTime;
}
