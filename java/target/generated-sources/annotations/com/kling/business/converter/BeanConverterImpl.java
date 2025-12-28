package com.kling.business.converter;

import com.kling.business.pojo.dto.BookDTO;
import com.kling.business.pojo.dto.CardDTO;
import com.kling.business.pojo.po.BookPO;
import com.kling.business.pojo.po.CardPO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-27T23:07:00+0800",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 1.8.0_471 (Oracle Corporation)"
)
@Component
public class BeanConverterImpl implements BeanConverter {

    @Override
    public BookDTO toBookDTO(BookPO bookPO) {
        if ( bookPO == null ) {
            return null;
        }

        BookDTO bookDTO = new BookDTO();

        bookDTO.setId( bookPO.getId() );
        bookDTO.setBookName( bookPO.getBookName() );
        bookDTO.setBookDescription( bookPO.getBookDescription() );
        bookDTO.setBookAuthor( bookPO.getBookAuthor() );
        bookDTO.setCreateTime( bookPO.getCreateTime() );
        bookDTO.setUpdateTime( bookPO.getUpdateTime() );

        return bookDTO;
    }

    @Override
    public BookPO toBookPO(BookDTO bookDTO) {
        if ( bookDTO == null ) {
            return null;
        }

        BookPO bookPO = new BookPO();

        bookPO.setId( bookDTO.getId() );
        bookPO.setCreateTime( bookDTO.getCreateTime() );
        bookPO.setUpdateTime( bookDTO.getUpdateTime() );
        bookPO.setBookName( bookDTO.getBookName() );
        bookPO.setBookDescription( bookDTO.getBookDescription() );
        bookPO.setBookAuthor( bookDTO.getBookAuthor() );

        return bookPO;
    }

    @Override
    public List<BookDTO> toBookDTOList(List<BookPO> bookPOList) {
        if ( bookPOList == null ) {
            return null;
        }

        List<BookDTO> list = new ArrayList<BookDTO>( bookPOList.size() );
        for ( BookPO bookPO : bookPOList ) {
            list.add( toBookDTO( bookPO ) );
        }

        return list;
    }

    @Override
    public CardDTO toCardDTO(CardPO cardPO) {
        if ( cardPO == null ) {
            return null;
        }

        CardDTO cardDTO = new CardDTO();

        cardDTO.setId( cardPO.getId() );
        cardDTO.setCardTitle( cardPO.getCardTitle() );
        cardDTO.setCardContent( cardPO.getCardContent() );
        cardDTO.setCardType( cardPO.getCardType() );
        cardDTO.setCardLabels( cardPO.getCardLabels() );

        return cardDTO;
    }

    @Override
    public CardPO toCardPO(CardDTO cardDTO) {
        if ( cardDTO == null ) {
            return null;
        }

        CardPO cardPO = new CardPO();

        cardPO.setId( cardDTO.getId() );
        cardPO.setCardTitle( cardDTO.getCardTitle() );
        cardPO.setCardContent( cardDTO.getCardContent() );
        cardPO.setCardType( cardDTO.getCardType() );

        return cardPO;
    }

    @Override
    public List<CardDTO> toCardDTOList(List<CardPO> cardPOList) {
        if ( cardPOList == null ) {
            return null;
        }

        List<CardDTO> list = new ArrayList<CardDTO>( cardPOList.size() );
        for ( CardPO cardPO : cardPOList ) {
            list.add( toCardDTO( cardPO ) );
        }

        return list;
    }
}
