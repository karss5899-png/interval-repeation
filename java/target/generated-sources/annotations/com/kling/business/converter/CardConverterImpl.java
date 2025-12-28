package com.kling.business.converter;

import com.kling.business.pojo.dto.CardDTO;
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
public class CardConverterImpl implements CardConverter {

    @Override
    public CardPO toEntity(CardDTO dto) {
        if ( dto == null ) {
            return null;
        }

        CardPO cardPO = new CardPO();

        cardPO.setId( dto.getId() );
        cardPO.setCardTitle( dto.getCardTitle() );
        cardPO.setCardContent( dto.getCardContent() );
        cardPO.setCardType( dto.getCardType() );
        cardPO.setCardLabels( dto.getCardLabels() );

        return cardPO;
    }

    @Override
    public CardDTO toDto(CardPO po) {
        if ( po == null ) {
            return null;
        }

        CardDTO cardDTO = new CardDTO();

        cardDTO.setId( po.getId() );
        cardDTO.setCardTitle( po.getCardTitle() );
        cardDTO.setCardContent( po.getCardContent() );
        cardDTO.setCardType( po.getCardType() );
        cardDTO.setCardLabels( po.getCardLabels() );

        return cardDTO;
    }

    @Override
    public List<CardDTO> toDtoList(List<CardPO> poList) {
        if ( poList == null ) {
            return null;
        }

        List<CardDTO> list = new ArrayList<CardDTO>( poList.size() );
        for ( CardPO cardPO : poList ) {
            list.add( toDto( cardPO ) );
        }

        return list;
    }
}
