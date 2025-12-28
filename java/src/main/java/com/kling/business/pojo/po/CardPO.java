package com.kling.business.pojo.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("card")
public class CardPO extends BasePO {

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
