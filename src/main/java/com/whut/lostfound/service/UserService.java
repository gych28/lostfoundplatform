package com.whut.lostfound.service;

import com.whut.lostfound.dto.LoginRequest;
import com.whut.lostfound.dto.RegisterRequest;
import com.whut.lostfound.entity.User;

public interface UserService {
    User findById(Long id);
    User findByUsername(String username);
    User register(RegisterRequest request);
    String login(LoginRequest request);
}
