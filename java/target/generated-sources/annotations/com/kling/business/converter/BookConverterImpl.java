package com.kling.business.converter;

import com.kling.business.pojo.dto.BookDTO;
import com.kling.business.pojo.po.BookPO;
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
public class BookConverterImpl implements BookConverter {

    @Override
    public BookPO toEntity(BookDTO dto) {
        if ( dto == null ) {
            return null;
        }

        BookPO bookPO = new BookPO();

        bookPO.setId( dto.getId() );
        bookPO.setCreateTime( dto.getCreateTime() );
        bookPO.setUpdateTime( dto.getUpdateTime() );
        bookPO.setBookName( dto.getBookName() );
        bookPO.setBookDescription( dto.getBookDescription() );
        bookPO.setBookAuthor( dto.getBookAuthor() );

        return bookPO;
    }

    @Override
    public BookDTO toDto(BookPO po) {
        if ( po == null ) {
            return null;
        }

        BookDTO bookDTO = new BookDTO();

        bookDTO.setId( po.getId() );
        bookDTO.setBookName( po.getBookName() );
        bookDTO.setBookDescription( po.getBookDescription() );
        bookDTO.setBookAuthor( po.getBookAuthor() );
        bookDTO.setCreateTime( po.getCreateTime() );
        bookDTO.setUpdateTime( po.getUpdateTime() );

        return bookDTO;
    }

    @Override
    public List<BookDTO> toDtoList(List<BookPO> poList) {
        if ( poList == null ) {
            return null;
        }

        List<BookDTO> list = new ArrayList<BookDTO>( poList.size() );
        for ( BookPO bookPO : poList ) {
            list.add( toDto( bookPO ) );
        }

        return list;
    }
}
