package com.kling.business.pojo.po;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class UserPO extends BasePO {

    private String username;

    private String password;

    private String nickname;

    private String avatar;

    /**
     * 是否是超级管理员 0-否 1-是
     */
    private Integer isAdmin;
}
