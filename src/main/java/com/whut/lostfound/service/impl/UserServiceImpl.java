package com.whut.lostfound.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.whut.lostfound.dto.LoginRequest;
import com.whut.lostfound.dto.RegisterRequest;
import com.whut.lostfound.entity.User;
import com.whut.lostfound.exception.BusinessException;
import com.whut.lostfound.mapper.UserMapper;
import com.whut.lostfound.service.UserService;
import com.whut.lostfound.util.JwtUtil;
import com.whut.lostfound.util.PasswordUtil;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public User findById(Long id) {
        return userMapper.findById(id);
    }

    @Override
    public User findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public User register(RegisterRequest request) {
        User existUser = findByUsername(request.getUsername());
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        // 使用 BCrypt 加密存储密码，禁止明文落库
        user.setPassword(PasswordUtil.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());

        userMapper.insert(user);
        // 返回前清除敏感字段
        user.setPassword(null);
        return user;
    }

    @Override
    public String login(LoginRequest request) {
        User user = findByUsername(request.getUsername());
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (!PasswordUtil.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        return jwtUtil.generateToken(user.getId(), user.getUsername());
    }
}
