package com.kling.business.pojo.dto;

import lombok.Data;

@Data
public class CardDTO extends BaseDTO {

    private Long bookId;
    
    private String bookName;

    private String cardTitle;

    private String cardContent;

    /**
     * 默认值为1
     * 1:md文档
     */
    private Integer cardType;

    /**
     * 以,分隔的card_label表的id
     * 如 1,2,3
     */
    private String cardLabels;

}
