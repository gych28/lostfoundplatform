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

import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 正在处理中的登录请求（按用户名去重）。
     * 同一账号同一时刻只允许一个登录请求在途，防止快速连点并发签发多个 Token。
     */
    private final Set<String> loginsInFlight = ConcurrentHashMap.newKeySet();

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
        String username = request.getUsername();
        if (username == null || username.trim().isEmpty()) {
            throw new BusinessException("用户名或密码错误");
        }

        // 锁键归一化：user 表使用 utf8mb4_unicode_ci 排序规则（大小写不敏感、忽略尾随空格），
        // 这里做同样的归一化，避免 "Alice" / "alice " 被当成两个账号各签发一个 Token
        String lockKey = username.trim().toLowerCase(Locale.ROOT);

        // 并发保护：同一账号已有登录请求在途时，直接拒绝本次请求
        if (!loginsInFlight.add(lockKey)) {
            throw new BusinessException(409, "登录请求正在处理中，请勿重复提交");
        }
        try {
            User user = findByUsername(username);
            if (user == null) {
                throw new BusinessException("用户名或密码错误");
            }

            if (!PasswordUtil.matches(request.getPassword(), user.getPassword())) {
                throw new BusinessException("用户名或密码错误");
            }

            return jwtUtil.generateToken(user.getId(), user.getUsername());
        } finally {
            // 请求结束（无论成功或异常）都释放占用，允许后续正常登录
            loginsInFlight.remove(lockKey);
        }
    }
}
