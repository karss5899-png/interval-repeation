package com.kling.business.converter;

import com.kling.business.pojo.dto.UserDTO;
import com.kling.business.pojo.dto.UserExtraDTO;
import com.kling.business.pojo.po.UserPO;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-28T17:00:31+0800",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 1.8.0_471 (Oracle Corporation)"
)
@Component
public class UserConverterImpl implements UserConverter {

    @Override
    public UserPO toPo(UserDTO dto) {
        if ( dto == null ) {
            return null;
        }

        UserPO userPO = new UserPO();

        userPO.setPassword( password( dto.getPassword() ) );
        userPO.setId( dto.getId() );
        userPO.setUsername( dto.getUsername() );
        userPO.setNickname( dto.getNickname() );
        userPO.setAvatar( dto.getAvatar() );

        return userPO;
    }

    @Override
    public UserExtraDTO toDto(UserPO po) {
        if ( po == null ) {
            return null;
        }

        UserExtraDTO userExtraDTO = new UserExtraDTO();

        userExtraDTO.setId( po.getId() );
        userExtraDTO.setUsername( po.getUsername() );
        userExtraDTO.setPassword( po.getPassword() );
        userExtraDTO.setNickname( po.getNickname() );
        userExtraDTO.setAvatar( po.getAvatar() );
        userExtraDTO.setIsAdmin( po.getIsAdmin() );

        return userExtraDTO;
    }

    @Override
    public List<UserDTO> toDtoList(List<UserPO> poList) {
        if ( poList == null ) {
            return null;
        }

        List<UserDTO> list = new ArrayList<UserDTO>( poList.size() );
        for ( UserPO userPO : poList ) {
            list.add( toDto( userPO ) );
        }

        return list;
    }
}
