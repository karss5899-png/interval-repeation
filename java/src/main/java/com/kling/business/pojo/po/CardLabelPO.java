package com.kling.business.pojo.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(("card_label"))
public class CardLabelPO extends BasePO {
    /**
     * 标签名称
     */
    private String labelName;

    /**
     * labelType为1时，uniqueId为bookId
     */
    private Long uniqueId;
    /**
     * 关联的标签
     */
    private String relatedLabels;
    /**
     * 默认值为1
     * 标签类，1: 表示书(book)
     */
    private Integer labelType;
    /**
     * 备注
     */
    private String labelRemark;

}
