package com.whut.lostfound.config;

import com.whut.lostfound.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT 鉴权过滤器：解析请求头中的 Bearer Token，
 * 校验通过后把 userId 写入请求属性，供 Controller 使用。
 * Token 缺失或非法时不阻断请求（公开接口放行），仅在有 Token 时解析身份。
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(AUTH_HEADER);
        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            String token = header.substring(BEARER_PREFIX.length()).trim();
            try {
                Claims claims = jwtUtil.getClaimsFromToken(token);
                Long userId = claims.get("userId", Long.class);
                if (userId != null) {
                    request.setAttribute("userId", userId);
                    request.setAttribute("username", claims.getSubject());
                }
            } catch (Exception ignored) {
                // Token 非法 / 过期：不写入身份，后续受保护接口会按未认证处理
            }
        }
        filterChain.doFilter(request, response);
    }
}
