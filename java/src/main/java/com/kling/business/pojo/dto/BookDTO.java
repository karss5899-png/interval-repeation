package com.kling.business.pojo.dto;

import lombok.Data;

import java.util.Date;

@Data
public class BookDTO extends BaseDTO {
    /*
     * 书名
     */
    private String bookName;

    private String bookDescription;

    private String bookAuthor;

    /**
     * 关联卡片数量
     */
    private Long cardCount;

    private Date createTime;

    private Date updateTime;
}
