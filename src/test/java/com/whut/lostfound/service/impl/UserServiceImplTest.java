package com.whut.lostfound.service.impl;

import com.whut.lostfound.dto.LoginRequest;
import com.whut.lostfound.entity.User;
import com.whut.lostfound.exception.BusinessException;
import com.whut.lostfound.mapper.UserMapper;
import com.whut.lostfound.util.JwtUtil;
import com.whut.lostfound.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 登录并发保护单元测试：覆盖「连续快速点击」场景。
 * 验证同一账号同一时刻只允许一个登录请求在途，其余请求被快速拒绝，
 * 且请求结束后占用会被释放，不影响后续正常登录。
 */
class UserServiceImplTest {

    private UserServiceImpl userService;
    private UserMapper userMapper;
    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl();
        userMapper = mock(UserMapper.class);
        jwtUtil = mock(JwtUtil.class);
        ReflectionTestUtils.setField(userService, "userMapper", userMapper);
        ReflectionTestUtils.setField(userService, "jwtUtil", jwtUtil);
    }

    private LoginRequest request(String username, String password) {
        LoginRequest req = new LoginRequest();
        req.setUsername(username);
        req.setPassword(password);
        return req;
    }

    private User existingUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("alice");
        user.setPassword(PasswordUtil.encode("pass1234"));
        return user;
    }

    @Test
    void login_concurrentRapidClicks_onlyOneRequestInFlight() throws Exception {
        final int concurrent = 8;

        // 首个请求在 mapper 处阻塞，制造「请求在途」窗口
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        // 其余 concurrent-1 个请求应全部被快速拒绝
        CountDownLatch rejectedLatch = new CountDownLatch(concurrent - 1);
        // 统计真正进入业务逻辑（mapper）的最大并发数
        AtomicInteger inMapper = new AtomicInteger(0);
        AtomicInteger maxInMapper = new AtomicInteger(0);

        when(userMapper.findByUsername(anyString())).thenAnswer(invocation -> {
            int current = inMapper.incrementAndGet();
            maxInMapper.updateAndGet(prev -> Math.max(prev, current));
            entered.countDown();
            release.await(10, TimeUnit.SECONDS);
            inMapper.decrementAndGet();
            return existingUser();
        });
        when(jwtUtil.generateToken(any(), anyString())).thenReturn("jwt-token");

        ExecutorService pool = Executors.newFixedThreadPool(concurrent);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < concurrent; i++) {
                futures.add(pool.submit(() -> {
                    startGate.await();
                    try {
                        userService.login(request("alice", "pass1234"));
                        return "ok";
                    } catch (BusinessException e) {
                        rejectedLatch.countDown();
                        return "rejected";
                    }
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
            for (Future<String> future : futures) {
                String result = future.get(10, TimeUnit.SECONDS);
                if ("ok".equals(result)) {
                    succeeded++;
                } else {
                    rejected++;
                }
            }

            assertEquals(1, succeeded, "并发登录只应有一个请求成功签发 Token");
            assertEquals(concurrent - 1, rejected, "其余并发请求都应被拒绝");
            verify(jwtUtil, times(1)).generateToken(any(), anyString());
        } finally {
            release.countDown();
            pool.shutdownNow();
        }
    }

    @Test
    void login_afterSuccessfulLogin_releasedLock_allowsRetry() {
        when(userMapper.findByUsername(anyString())).thenReturn(existingUser());
        when(jwtUtil.generateToken(any(), anyString())).thenReturn("jwt-token");

        String first = userService.login(request("alice", "pass1234"));
        String second = userService.login(request("alice", "pass1234"));

        assertEquals("jwt-token", first);
        assertEquals("jwt-token", second, "前一次登录结束后应释放占用，允许再次登录");
    }

    @Test
    void login_afterFailedLogin_releasedLock_allowsRetry() {
        when(userMapper.findByUsername(anyString())).thenReturn(existingUser());

        // 密码错误，登录失败
        assertThrows(BusinessException.class, () -> userService.login(request("alice", "wrong")));
        // 失败后占用必须释放，否则用户无法重新登录
        when(jwtUtil.generateToken(any(), anyString())).thenReturn("jwt-token");
        assertEquals("jwt-token", userService.login(request("alice", "pass1234")));
    }

    @Test
    void login_differentUsernames_notBlockedByEachOther() {
        when(userMapper.findByUsername(anyString())).thenAnswer(invocation -> {
            String name = invocation.getArgument(0);
            User user = new User();
            user.setId(1L);
            user.setUsername(name);
            user.setPassword(PasswordUtil.encode("pass1234"));
            return user;
        });
        when(jwtUtil.generateToken(any(), anyString())).thenReturn("jwt-token");

        assertEquals("jwt-token", userService.login(request("alice", "pass1234")));
        assertEquals("jwt-token", userService.login(request("bob", "pass1234")),
                "不同账号的登录不应互相阻塞");
    }

    /**
     * 不同账号的并发登录应真正并行通过，而不是被名字夸大后的串行调用掩盖。
     */
    @Test
    void login_concurrentDifferentUsernames_allSucceed() throws Exception {
        final int users = 4;

        CountDownLatch entered = new CountDownLatch(users);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger maxInMapper = new AtomicInteger(0);
        AtomicInteger inMapper = new AtomicInteger(0);

        when(userMapper.findByUsername(anyString())).thenAnswer(invocation -> {
            int current = inMapper.incrementAndGet();
            maxInMapper.updateAndGet(prev -> Math.max(prev, current));
            entered.countDown();
            release.await(10, TimeUnit.SECONDS);
            inMapper.decrementAndGet();

            String name = invocation.getArgument(0);
            User user = new User();
            user.setId(1L);
            user.setUsername(name);
            user.setPassword(PasswordUtil.encode("pass1234"));
            return user;
        });
        when(jwtUtil.generateToken(any(), anyString())).thenReturn("jwt-token");

        ExecutorService pool = Executors.newFixedThreadPool(users);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < users; i++) {
                final String name = "user" + i;
                futures.add(pool.submit(() -> {
                    startGate.await();
                    return userService.login(request(name, "pass1234"));
                }));
            }
            startGate.countDown();

            // 全部请求都应能进入业务逻辑（不被其他账号的登录阻塞）
            assertTrue(entered.await(5, TimeUnit.SECONDS), "不同账号的并发登录不应互相阻塞");
            assertTrue(maxInMapper.get() > 1, "不同账号的登录应真正并行");

            release.countDown();
            for (Future<String> future : futures) {
                assertEquals("jwt-token", future.get(10, TimeUnit.SECONDS));
            }
        } finally {
            release.countDown();
            pool.shutdownNow();
        }
    }

    /**
     * user 表使用 utf8mb4_unicode_ci（大小写不敏感、忽略尾随空格），
     * 因此锁键必须做同样的归一化，否则同一账号可并发签发多个 Token。
     */
    @Test
    void login_caseAndSpaceVariantBlockedBySameLockKey() throws Exception {
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);

        when(userMapper.findByUsername(anyString())).thenAnswer(invocation -> {
            entered.countDown();
            release.await(10, TimeUnit.SECONDS);
            User user = new User();
            user.setId(1L);
            user.setUsername("alice");
            user.setPassword(PasswordUtil.encode("pass1234"));
            return user;
        });
        when(jwtUtil.generateToken(any(), anyString())).thenReturn("jwt-token");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<String> first = pool.submit(() -> userService.login(request("alice", "pass1234")));
            assertTrue(entered.await(5, TimeUnit.SECONDS), "首个登录请求应进入业务逻辑");

            // 同一账号的大小写/尾随空格变体应被同一个锁键挡住
            BusinessException e = assertThrows(BusinessException.class,
                    () -> userService.login(request("Alice", "pass1234")));
            assertEquals(409, e.getCode());
            BusinessException e2 = assertThrows(BusinessException.class,
                    () -> userService.login(request("alice ", "pass1234")));
            assertEquals(409, e2.getCode());

            release.countDown();
            assertEquals("jwt-token", first.get(10, TimeUnit.SECONDS));
        } finally {
            release.countDown();
            pool.shutdownNow();
        }
    }

    @Test
    void login_blankUsername_throwsBusinessException() {
        BusinessException e = assertThrows(BusinessException.class,
                () -> userService.login(request(null, "pass1234")));
        assertEquals(500, e.getCode());

        BusinessException e2 = assertThrows(BusinessException.class,
                () -> userService.login(request("   ", "pass1234")));
        assertEquals(500, e2.getCode());

        verify(userMapper, never()).findByUsername(anyString());
    }

    @Test
    void login_wrongPassword_throwsBusinessException() {
        when(userMapper.findByUsername(anyString())).thenReturn(existingUser());

        BusinessException e = assertThrows(BusinessException.class,
                () -> userService.login(request("alice", "wrong-password")));
        assertEquals(500, e.getCode());
        verify(jwtUtil, never()).generateToken(any(), anyString());
    }
}
