package com.whut.lostfound.controller;

import com.whut.lostfound.dto.LoginRequest;
import com.whut.lostfound.dto.RegisterRequest;
import com.whut.lostfound.entity.User;
import com.whut.lostfound.service.UserService;
import com.whut.lostfound.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
    public Result<User> register(@RequestBody RegisterRequest request) {
        User user = userService.register(request);
        return Result.success("注册成功", user);
    }
    
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        String token = userService.login(request);
        User user = userService.findByUsername(request.getUsername());
        // 返回前清除密码哈希，避免敏感信息泄露
        if (user != null) {
            user.setPassword(null);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        
        return Result.success("登录成功", data);
    }
}
