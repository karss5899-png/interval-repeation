package com.kling.business.pojo.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("book")
public class BookPO extends BasePO {
    /*
     * 书名
     */
    private String bookName;

    private String bookDescription;

    private String bookAuthor;
}
