package com.whut.lostfound.entity;

import lombok.Data;
import java.util.Date;

@Data
public class FoundItem {
    private Long id;
    private String title;
    private String content;
    private Date foundTime;
    private String foundPlace;
    private Long userId;
    private Integer status;
    private String imageUrl;
    private Date createTime;
    private Date updateTime;
}
