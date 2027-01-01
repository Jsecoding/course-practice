package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.LoginUser;
import com.example.demo.interceptor.AuthInterceptor;
import com.example.demo.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录、当前用户、退出接口。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success("登录成功", authService.login(request));
    }

    @GetMapping("/me")
    public Result<LoginUser> me(
            @RequestAttribute(AuthInterceptor.CURRENT_USER) LoginUser currentUser) {
        return Result.success(currentUser);
    }

    @PostMapping("/logout")
    public Result<Void> logout(
            @RequestAttribute(AuthInterceptor.AUTH_TOKEN) String token) {
        authService.logout(token);
        return Result.<Void>success("退出成功", null);
    }
}
