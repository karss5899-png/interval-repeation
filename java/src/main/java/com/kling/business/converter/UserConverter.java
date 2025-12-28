package com.kling.business.converter;

import cn.hutool.crypto.digest.BCrypt;
import com.kling.business.pojo.dto.UserDTO;
import com.kling.business.pojo.dto.UserExtraDTO;
import com.kling.business.pojo.po.UserPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserConverter {
    
    UserConverter c = Mappers.getMapper(UserConverter.class);
    
    /**
     * 将UserDTO转换为UserPO
     * 注意：UserDTO中的token字段在UserPO中不存在，MapStruct会自动忽略
     */
    @Mapping(target = "password", qualifiedByName = "password")
    UserPO toPo(UserDTO dto);

    /**
     * 将UserPO转换为UserDTO
     * 注意：UserDTO中的token字段在UserPO中不存在，需要忽略
     * isAdmin字段现在在UserPO中存在，会自动映射
     */
    @Mapping(target = "token", ignore = true)
    UserExtraDTO toDto(UserPO po);
    
    /**
     * 将UserPO列表转换为UserDTO列表
     */
    List<UserDTO> toDtoList(List<UserPO> poList);

    @Named("password")
    default String password(String password) {
        return BCrypt.hashpw(password);
    }

}

