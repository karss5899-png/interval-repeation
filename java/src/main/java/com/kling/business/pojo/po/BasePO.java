package com.kling.business.pojo.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.util.Date;

@Data
public class BasePO {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Date createTime;

    private Date updateTime;

    private String createUser;

    private String updateUser;

    @TableLogic
    private Integer isDeleted;
}
