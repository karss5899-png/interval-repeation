package com.kling.business.pojo.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户-书籍关联表
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_book")
public class UserBookPO extends BasePO {
    private Long userId;
    private Long bookId;
}

