package com.whut.lostfound.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.whut.lostfound.dto.LoginRequest;
import com.whut.lostfound.entity.User;
import com.whut.lostfound.exception.GlobalExceptionHandler;
import com.whut.lostfound.mapper.UserMapper;
import com.whut.lostfound.service.impl.UserServiceImpl;
import com.whut.lostfound.util.JwtUtil;
import com.whut.lostfound.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * 登录并发保护端到端测试：把真实 UserServiceImpl 装配进 AuthController，
 * 验证「连续快速点击」时同一时刻只允许一个登录请求在途，
 * 其余请求被快速拒绝，不会重复签发 Token。
 *
 * 说明：这里用 standaloneSetup 构建独立 MockMvc，
 * 避免污染 @WebMvcTest 共享 Spring 上下文中的 Controller 单例。
 */
class AuthConcurrencyTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private UserMapper userMapper;
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        userMapper = mock(UserMapper.class);
        jwtUtil = mock(JwtUtil.class);
        objectMapper = new ObjectMapper();

        // 真实 UserServiceImpl：并发保护逻辑真正生效
        UserServiceImpl realUserService = new UserServiceImpl();
        ReflectionTestUtils.setField(realUserService, "userMapper", userMapper);
        ReflectionTestUtils.setField(realUserService, "jwtUtil", jwtUtil);

        AuthController controller = new AuthController();
        ReflectionTestUtils.setField(controller, "userService", realUserService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void login_concurrentRapidClicks_onlyOneSucceeds() throws Exception {
        final int concurrent = 8;

        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        // 其余 concurrent-1 个请求应全部被快速拒绝
        CountDownLatch rejectedLatch = new CountDownLatch(concurrent - 1);
        AtomicInteger inMapper = new AtomicInteger(0);
        AtomicInteger maxInMapper = new AtomicInteger(0);

        when(userMapper.findByUsername(anyString())).thenAnswer(invocation -> {
            int current = inMapper.incrementAndGet();
            maxInMapper.updateAndGet(prev -> Math.max(prev, current));
            entered.countDown();
            release.await(10, TimeUnit.SECONDS);
            inMapper.decrementAndGet();

            User user = new User();
            user.setId(1L);
            user.setUsername("alice");
            user.setNickname("Alice");
            user.setPassword(PasswordUtil.encode("pass1234"));
            return user;
        });
        when(jwtUtil.generateToken(any(), anyString())).thenReturn("fake-jwt-token");

        LoginRequest req = new LoginRequest();
        req.setUsername("alice");
        req.setPassword("pass1234");
        String body = objectMapper.writeValueAsString(req);

        ExecutorService pool = Executors.newFixedThreadPool(concurrent);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<Integer>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < concurrent; i++) {
                futures.add(pool.submit(() -> {
                    startGate.await();
                    MvcResult result = mockMvc.perform(post("/api/auth/login")
                                    .contentType("application/json")
                                    .content(body))
                            .andReturn();
                    int code = ((Number) JsonPath.read(result.getResponse().getContentAsString(), "$.code")).intValue();
                    if (code == 409) {
                        rejectedLatch.countDown();
                    }
                    return code;
                }));
            }
            // 同时放行全部线程，模拟快速连续点击
            startGate.countDown();

            // 首个请求进入业务逻辑
            assertTrue(entered.await(5, TimeUnit.SECONDS), "首个登录请求应进入业务逻辑");
            // 其余请求必须在首个请求仍在途时被快速拒绝（不能排队等待）
            assertTrue(rejectedLatch.await(5, TimeUnit.SECONDS), "重复登录请求应被快速拒绝");
            assertEquals(1, maxInMapper.get(), "同一时刻只允许一个登录请求进入业务逻辑");

            // 放行首个请求
            release.countDown();

            int succeeded = 0;
            int rejected = 0;
            for (Future<Integer> future : futures) {
                Integer code = future.get(10, TimeUnit.SECONDS);
                if (code != null && code == 200) {
                    succeeded++;
                } else {
                    rejected++;
                }
            }

            assertEquals(1, succeeded, "并发登录只应有一个请求成功签发 Token");
            assertEquals(concurrent - 1, rejected, "其余并发请求应被拒绝");
            assertEquals(1, maxInMapper.get(), "同一时刻只允许一个登录请求进入业务逻辑");
        } finally {
            release.countDown();
            pool.shutdownNow();
        }
    }

    /**
     * 控制器层：首个登录请求完成后，第二次登录必须能正常成功
     * （验证在途锁已正确释放，用户不会被永久锁死）。
     */
    @Test
    void login_afterFirstCompleted_secondLoginSucceeds() throws Exception {
        when(userMapper.findByUsername(anyString())).thenAnswer(invocation -> {
            User user = new User();
            user.setId(1L);
            user.setUsername("alice");
            user.setNickname("Alice");
            user.setPassword(PasswordUtil.encode("pass1234"));
            return user;
        });
        when(jwtUtil.generateToken(any(), anyString())).thenReturn("fake-jwt-token");

        LoginRequest req = new LoginRequest();
        req.setUsername("alice");
        req.setPassword("pass1234");
        String body = objectMapper.writeValueAsString(req);

        for (int i = 0; i < 2; i++) {
            MvcResult result = mockMvc.perform(post("/api/auth/login")
                            .contentType("application/json")
                            .content(body))
                    .andReturn();
            String content = result.getResponse().getContentAsString();
            int code = ((Number) JsonPath.read(content, "$.code")).intValue();
            assertEquals(200, code, "第 " + (i + 1) + " 次登录应成功，实际返回：" + content);
        }
    }
}
