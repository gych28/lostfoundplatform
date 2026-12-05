package com.whut.lostfound.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.whut.lostfound.config.JwtAuthFilter;
import com.whut.lostfound.dto.LoginRequest;
import com.whut.lostfound.entity.User;
import com.whut.lostfound.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 登录接口 Web 层测试：重点校验登录响应不泄露密码哈希。
 */
@WebMvcTest(controllers = AuthController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthFilter.class))
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @Test
    void login_doesNotLeakPasswordHash() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        // 模拟 service 层从 DB 带出的密码哈希
        user.setPassword("$2a$10$abcdefghijklmnopqrstuv");
        user.setNickname("Alice");

        when(userService.login(any())).thenReturn("fake-jwt-token");
        when(userService.findByUsername("alice")).thenReturn(user);

        LoginRequest req = new LoginRequest();
        req.setUsername("alice");
        req.setPassword("pass1234");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").value("fake-jwt-token"))
                .andExpect(jsonPath("$.data.user.username").value("alice"))
                // 关键断言：密码字段必须为 null（被清除），绝不泄露哈希
                .andExpect(jsonPath("$.data.user.password").value(org.hamcrest.Matchers.nullValue()));
    }
}
