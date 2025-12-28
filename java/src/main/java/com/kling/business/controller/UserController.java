package com.kling.business.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.kling.business.dao.IUserRepository;
import com.kling.business.pojo.dto.UserDTO;
import com.kling.business.pojo.dto.UserExtraDTO;
import com.kling.business.pojo.po.UserPO;
import com.kling.business.service.UserService;
import com.kling.common.BizException;
import com.kling.common.context.UserContext;
import com.kling.common.pojo.PageResult;
import com.kling.common.pojo.Result;
import com.kling.config.aop.annotation.Permission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private IUserRepository userRepository;


    @PostMapping("/login")
    public Result<UserExtraDTO> login(@RequestBody UserDTO userDTO) {
        return Result.success(userService.login(userDTO));
    }

    @PostMapping("/register")
    public Result<UserExtraDTO> register(@RequestBody UserDTO userDTO) {
        return Result.success(userService.add(userDTO));
    }


    /**
     * 分页获取用户列表（管理员）
     *
     * @param username 用户名搜索关键词（可选）
     * @param isAdmin  是否管理员筛选（可选，true/false/null表示全部）
     * @param current  当前页码，默认1
     * @param size     每页大小，默认10
     */
    @GetMapping("/page")
    @Permission
    public Result<PageResult<UserExtraDTO>> getUserListPage(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Boolean isAdmin,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {

        return Result.success(userService.getAllUsersPage(username, isAdmin, current, size));
    }

    /**
     * 更新用户信息（管理员）
     */
    @PutMapping("/update")
    @Permission
    public Result<Boolean> updateUser(@RequestBody UserDTO userDTO) {
        return Result.success(userService.updateUser(userDTO));
    }

    /**
     * 删除用户（管理员）
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteUser(@PathVariable Long id) {
        return Result.success(userService.deleteUser(id));
    }

    // ========== 管理员相关接口 ==========

    /**
     * 检查当前用户是否是超级管理员
     */
    @GetMapping("/admin/check")
    public Result<Boolean> checkAdmin() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return Result.success(false);
        }
        boolean isAdmin = userService.isAdmin(userId);
        return Result.success(isAdmin);
    }

    /**
     * 获取所有超级管理员列表
     */
    @GetMapping("/admin/list")
    @Permission
    public Result<List<Map<String, Object>>> getAdminList() {
        // 查询所有管理员用户
        LambdaQueryWrapper<UserPO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserPO::getIsAdmin, 1);
        List<UserPO> adminUsers = userRepository.list(queryWrapper);
        
        List<Map<String, Object>> result = adminUsers.stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("userId", user.getId());
            map.put("username", user.getUsername());
            map.put("nickname", user.getNickname());
            map.put("createTime", user.getCreateTime());
            return map;
        }).collect(Collectors.toList());
        return Result.success(result);
    }

    /**
     * 添加超级管理员
     */
    @PostMapping("/admin/add")
    @Permission
    public Result<Boolean> addAdmin(@RequestBody Map<String, Object> params) {
        Long targetUserId = Long.valueOf(params.get("userId").toString());

        // 检查用户是否存在
        UserExtraDTO user = userService.getById(targetUserId);
        if (user == null) {
            throw new BizException("用户不存在");
        }

        // 检查是否已经是管理员
        if (user.getIsAdmin() != null && user.getIsAdmin() == 1) {
            throw new BizException("该用户已经是超级管理员");
        }

        boolean success = userService.setAdmin(targetUserId, true);
        if (!success) {
            throw new BizException("设置管理员失败");
        }
        return Result.success(true);
    }

    /**
     * 移除超级管理员
     */
    @DeleteMapping("/admin/remove/{userId}")
    @Permission
    public Result<Boolean> removeAdmin(@PathVariable Long userId) {
        // 检查用户是否存在且是管理员
        UserExtraDTO user = userService.getById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if (user.getIsAdmin() == null || user.getIsAdmin() != 1) {
            throw new BizException("该用户不是超级管理员");
        }

        boolean success = userService.setAdmin(userId, false);
        if (!success) {
            throw new BizException("移除管理员失败");
        }
        return Result.success(true);
    }
}
