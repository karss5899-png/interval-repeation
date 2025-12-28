package com.kling.business.dao.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kling.business.dao.IUserRepository;
import com.kling.business.dao.mapper.UserMapper;
import com.kling.business.pojo.dto.UserDTO;
import com.kling.business.pojo.po.UserPO;
import com.kling.common.BizException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class UserRepositoryImpl extends ServiceImpl<UserMapper, UserPO> implements IUserRepository {
}
