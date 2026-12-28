package com.example.demo.service;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.LoginUser;
import com.example.demo.entity.SysUser;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 登录认证业务：
 * 1. 按用户名查询 sys_user；
 * 2. 使用 BCrypt 比对密码；
 * 3. 检查账号是否启用；
 * 4. 签发 token 并返回用户信息。
 */
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public LoginResponse login(LoginRequest request) {
        SysUser user = userMapper.selectByUsername(request.getUsername());
        if (user == null || user.getPassword() == null
                || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            // 账号不存在或密码错误时使用同一提示，不暴露账号是否存在。
            throw new BusinessException("用户名或密码错误");
        }
        if (!Integer.valueOf(1).equals(user.getStatus())) {
            throw new BusinessException("账号已被禁用");
        }

        LoginUser loginUser = new LoginUser(
                user.getUserId(), user.getUsername(), user.getRealName(), user.getRole());
        String token = tokenService.issue(loginUser);
        return new LoginResponse(token, loginUser);
    }

    public void logout(String token) {
        tokenService.revoke(token);
    }
}
