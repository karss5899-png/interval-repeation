package com.kling.business.converter;

import com.kling.business.pojo.dto.BookDTO;
import com.kling.business.pojo.po.BookPO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BookConverter {
    
    BookConverter INSTANCE = Mappers.getMapper(BookConverter.class);
    
    /**
     * 将BookDTO转换为BookPO
     */
    BookPO toEntity(BookDTO dto);
    
    /**
     * 将BookPO转换为BookDTO
     */
    BookDTO toDto(BookPO po);
    
    /**
     * 将BookPO列表转换为BookDTO列表
     */
    List<BookDTO> toDtoList(List<BookPO> poList);
}

