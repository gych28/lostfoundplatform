package com.whut.lostfound.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Message {
    private Long id;
    private Long userId;
    private String type;
    private String content;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
