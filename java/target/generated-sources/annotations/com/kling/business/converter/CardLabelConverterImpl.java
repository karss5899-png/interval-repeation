package com.kling.business.converter;

import com.kling.business.pojo.dto.CardLabelDTO;
import com.kling.business.pojo.po.CardLabelPO;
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
public class CardLabelConverterImpl implements CardLabelConverter {

    @Override
    public CardLabelPO toEntity(CardLabelDTO dto) {
        if ( dto == null ) {
            return null;
        }

        CardLabelPO cardLabelPO = new CardLabelPO();

        cardLabelPO.setId( dto.getId() );
        cardLabelPO.setLabelName( dto.getLabelName() );
        cardLabelPO.setUniqueId( dto.getUniqueId() );
        cardLabelPO.setRelatedLabels( dto.getRelatedLabels() );
        cardLabelPO.setLabelType( dto.getLabelType() );
        cardLabelPO.setLabelRemark( dto.getLabelRemark() );

        return cardLabelPO;
    }

    @Override
    public CardLabelDTO toDto(CardLabelPO po) {
        if ( po == null ) {
            return null;
        }

        CardLabelDTO cardLabelDTO = new CardLabelDTO();

        cardLabelDTO.setId( po.getId() );
        cardLabelDTO.setLabelName( po.getLabelName() );
        cardLabelDTO.setUniqueId( po.getUniqueId() );
        cardLabelDTO.setRelatedLabels( po.getRelatedLabels() );
        cardLabelDTO.setLabelType( po.getLabelType() );
        cardLabelDTO.setLabelRemark( po.getLabelRemark() );

        return cardLabelDTO;
    }

    @Override
    public List<CardLabelDTO> toDtoList(List<CardLabelPO> poList) {
        if ( poList == null ) {
            return null;
        }

        List<CardLabelDTO> list = new ArrayList<CardLabelDTO>( poList.size() );
        for ( CardLabelPO cardLabelPO : poList ) {
            list.add( toDto( cardLabelPO ) );
        }

        return list;
    }
}
