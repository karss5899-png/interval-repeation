package com.kling.business.pojo.dto;

import lombok.Data;

@Data
public class UserExtraDTO extends UserDTO {

    private String token;
    /**
     * 是否是超级管理员
     */
    private Integer isAdmin;
}
