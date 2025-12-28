package com.kling.business.pojo.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

/**
 * 基础 DTO，统一将 id 序列化为字符串，避免前端 Long 精度丢失
 */
@Data
public class BaseDTO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
}
