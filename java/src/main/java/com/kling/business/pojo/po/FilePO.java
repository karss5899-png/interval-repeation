package com.kling.business.pojo.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("file_info")
public class FilePO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String originalName;

    private String filePath;

    private String fileType;

    private Long fileSize;
    
    // 访问URL
    private String url;

    private Date createTime;

    private Date updateTime;
}
