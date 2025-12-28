package com.kling.business.service;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kling.business.converter.UserConverter;
import com.kling.business.dao.IUserRepository;
import com.kling.business.pojo.dto.UserDTO;
import com.kling.business.pojo.dto.UserExtraDTO;
import com.kling.business.pojo.po.UserPO;
import com.kling.common.BizException;
import com.kling.common.pojo.PageResult;
import com.kling.common.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class UserService {
    @Autowired
    private IUserRepository userRepository;

    public UserExtraDTO getById(Long id) {
        UserPO po = userRepository.getById(id);
        return UserConverter.c.toDto(po);
    }

    @Transactional(readOnly = true)
    public UserExtraDTO login(UserDTO loginDTO) {
        LambdaQueryWrapper<UserPO> qw = new LambdaQueryWrapper<>();
        qw.eq(UserPO::getUsername, loginDTO.getUsername());
        UserPO user = userRepository.getOne(qw);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (!BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
            throw new BizException("密码错误");
        }
        return getUserDTO(user);
    }

    @Transactional
    public UserExtraDTO add(UserDTO registerDTO) {
        // 1. 检查用户名是否存在
        long count = userRepository.count(new LambdaQueryWrapper<UserPO>()
                .eq(UserPO::getUsername, registerDTO.getUsername()));
        if (count > 0) {
            throw new BizException("用户名已存在");
        }
        UserPO user = UserConverter.c.toPo(registerDTO);
        userRepository.save(user);
        return getUserDTO(user);
    }

    private UserExtraDTO getUserDTO(UserPO user) {
        UserExtraDTO userDTO = UserConverter.c.toDto(user);
        // 从用户表中直接获取管理员标识（Integer 类型）
        userDTO.setIsAdmin(user.getIsAdmin());

        // 使用 JWT 生成 token
        String token = JwtUtil.generateToken(user.getId(), user.getUsername());
        userDTO.setToken(token);
        return userDTO;
    }


    /**
     * 分页获取用户列表（管理员）
     *
     * @param username 用户名搜索关键词（可选）
     * @param isAdmin  是否管理员筛选（可选，true/false/null表示全部）
     * @param current  当前页码
     * @param size     每页大小
     * @return 分页结果
     */
    @Transactional(readOnly = true)
    public PageResult<UserExtraDTO> getAllUsersPage(String username, Boolean isAdmin, Long current, Long size) {
        // 构建查询条件
        LambdaQueryWrapper<UserPO> queryWrapper = new LambdaQueryWrapper<>();

        // 用户名搜索（模糊匹配）
        if (username != null && !username.trim().isEmpty()) {
            queryWrapper.and(wrapper ->
                    wrapper.like(UserPO::getUsername, username.trim())
                            .or()
                            .like(UserPO::getNickname, username.trim())
            );
        }

        // 如果指定了isAdmin筛选，添加到查询条件中
        if (isAdmin != null) {
            queryWrapper.eq(UserPO::getIsAdmin, isAdmin ? 1 : 0);
        }

        // 使用 MyBatis-Plus 分页插件进行分页查询
        Page<UserPO> page = new Page<>(current, size);
        Page<UserPO> pageResult = userRepository.page(page, queryWrapper);

        // 转换为DTO
        List<UserExtraDTO> records = pageResult.getRecords().stream().map(user -> {
            UserExtraDTO dto = UserConverter.c.toDto(user);
            // 从用户表中直接获取管理员标识（Integer 类型）
            dto.setIsAdmin(user.getIsAdmin());
            // 不返回密码和token
            dto.setPassword(null);
            dto.setToken(null);
            return dto;
        }).collect(Collectors.toList());

        long total = pageResult.getTotal();

        return new PageResult<>(records, total, current, size);
    }


    @Transactional
    public boolean updateUser(UserDTO userDTO) {
        if (userDTO.getId() == null) {
            throw new BizException("用户ID不能为空");
        }

        UserPO user = userRepository.getById(userDTO.getId());
        if (user == null) {
            throw new BizException("用户不存在");
        }

        // 更新用户信息
        if (userDTO.getNickname() != null) {
            user.setNickname(userDTO.getNickname());
        }
        if (userDTO.getAvatar() != null) {
            user.setAvatar(userDTO.getAvatar());
        }
        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            // 更新密码
            user.setPassword(BCrypt.hashpw(userDTO.getPassword()));
        }
        user.setUpdateTime(new Date());

        return userRepository.updateById(user);
    }


    @Transactional
    public boolean deleteUser(Long userId) {
        if (userId == null) {
            throw new BizException("用户ID不能为空");
        }
        // 检查是否是管理员，管理员不能被删除
        UserPO user = userRepository.getById(userId);
        if (user != null && user.getIsAdmin() != null && user.getIsAdmin() == 1) {
            throw new BizException("不能删除管理员用户");
        }
        return userRepository.removeById(userId);
    }

    /**
     * 检查用户是否是管理员
     */
    @Transactional(readOnly = true)
    public boolean isAdmin(Long userId) {
        if (userId == null) {
            return false;
        }
        UserPO user = userRepository.getById(userId);
        return user != null && user.getIsAdmin() != null && user.getIsAdmin() == 1;
    }

    /**
     * 设置用户为管理员
     */
    @Transactional
    public boolean setAdmin(Long userId, boolean isAdmin) {
        if (userId == null) {
            throw new BizException("用户ID不能为空");
        }
        UserPO user = userRepository.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setIsAdmin(isAdmin ? 1 : 0);
        user.setUpdateTime(new Date());
        return userRepository.updateById(user);
    }

}
