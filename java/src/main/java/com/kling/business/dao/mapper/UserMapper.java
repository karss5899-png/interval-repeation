package com.kling.business.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kling.business.pojo.po.UserPO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<UserPO> {
}
