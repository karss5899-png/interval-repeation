package com.kling.business.converter;

import com.kling.business.pojo.dto.CardDTO;
import com.kling.business.pojo.po.CardPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CardConverter {
    
    CardConverter INSTANCE = Mappers.getMapper(CardConverter.class);
    
    /**
     * 将CardDTO转换为CardPO
     * 注意：CardDTO中的bookId字段在CardPO中不存在，MapStruct会自动忽略
     */
    CardPO toEntity(CardDTO dto);
    
    /**
     * 将CardPO转换为CardDTO
     * 注意：CardDTO中的bookId字段在CardPO中不存在，需要忽略（设置为null）
     */
    @Mapping(target = "bookId", ignore = true)
    CardDTO toDto(CardPO po);
    
    /**
     * 将CardPO列表转换为CardDTO列表
     */
    List<CardDTO> toDtoList(List<CardPO> poList);
}

