package com.example.demo.interceptor;

import com.example.demo.dto.LoginUser;
import com.example.demo.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * 登录拦截器：
 * 1. 从 Authorization: Bearer <token> 中取出 token；
 * 2. 解析 token，失败返回 HTTP 401；
 * 3. 成功则把当前用户和 token 放入 request，供 Controller 使用。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String CURRENT_USER = "currentUser";
    public static final String AUTH_TOKEN = "authToken";

    private static final String UNAUTHORIZED_BODY =
            "{\"code\":401,\"flag\":false,\"message\":\"未登录或登录已过期\",\"data\":null,\"count\":null}";

    private final TokenService tokenService;

    public AuthInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        // 浏览器预检请求直接放行，由 Spring 的 CORS 处理。
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return unauthorized(response);
        }

        String token = header.substring(7).trim();
        if (token.isEmpty()) {
            return unauthorized(response);
        }

        LoginUser currentUser = tokenService.parse(token);
        if (currentUser == null) {
            return unauthorized(response);
        }

        request.setAttribute(CURRENT_USER, currentUser);
        request.setAttribute(AUTH_TOKEN, token);
        return true;
    }

    private boolean unauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(UNAUTHORIZED_BODY);
        return false;
    }
}
