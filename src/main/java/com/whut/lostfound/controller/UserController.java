package com.whut.lostfound.controller;

import com.whut.lostfound.entity.User;
import com.whut.lostfound.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/{id}")
    public User findById(@PathVariable Long id) {
        return maskPassword(userService.findById(id));
    }

    @GetMapping("/username/{username}")
    public User findByUsername(@PathVariable String username) {
        return maskPassword(userService.findByUsername(username));
    }

    /** 对外返回用户信息时清除密码字段，避免敏感信息泄露 */
    private User maskPassword(User user) {
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }
}
