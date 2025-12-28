package com.kling.business.converter;

import com.kling.business.pojo.dto.CardLabelDTO;
import com.kling.business.pojo.po.CardLabelPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CardLabelConverter {
    
    CardLabelConverter INSTANCE = Mappers.getMapper(CardLabelConverter.class);
    
    /**
     * 将CardLabelDTO转换为CardLabelPO
     */
    CardLabelPO toEntity(CardLabelDTO dto);
    
    /**
     * 将CardLabelPO转换为CardLabelDTO
     */
    CardLabelDTO toDto(CardLabelPO po);
    
    /**
     * 将CardLabelPO列表转换为CardLabelDTO列表
     */
    List<CardLabelDTO> toDtoList(List<CardLabelPO> poList);
}

