package com.kling.business.converter;

import com.kling.business.pojo.dto.BookDTO;
import com.kling.business.pojo.dto.CardDTO;
import com.kling.business.pojo.po.BookPO;
import com.kling.business.pojo.po.CardPO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BeanConverter {

    BeanConverter INSTANCE = Mappers.getMapper(BeanConverter.class);

    // Book
    BookDTO toBookDTO(BookPO bookPO);
    BookPO toBookPO(BookDTO bookDTO);
    List<BookDTO> toBookDTOList(List<BookPO> bookPOList);

    // Card
    @Mapping(target = "bookId", ignore = true) // cardPO doesn't have bookId directly, handled in logic or ignored if unnecessary for output
    CardDTO toCardDTO(CardPO cardPO);

    @Mapping(target = "cardLabels", ignore = true) // handled manually
    CardPO toCardPO(CardDTO cardDTO);
    
    List<CardDTO> toCardDTOList(List<CardPO> cardPOList);

}
