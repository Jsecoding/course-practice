package com.example.demo.service;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.LoginUser;
import com.example.demo.entity.SysUser;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AuthService authService;

    private SysUser user(int status) {
        SysUser user = new SysUser();
        user.setUserId(1);
        user.setUsername("admin");
        user.setPassword("$2a$10$hash");
        user.setRealName("系统管理员");
        user.setRole("ADMIN");
        user.setStatus(status);
        return user;
    }

    @Test
    void loginSuccess() {
        SysUser user = user(1);
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("123456");
        when(userMapper.selectByUsername("admin")).thenReturn(user);
        when(passwordEncoder.matches("123456", "$2a$10$hash")).thenReturn(true);
        when(tokenService.issue(any(LoginUser.class))).thenReturn("token-1");

        LoginResponse response = authService.login(request);

        assertEquals("token-1", response.getToken());
        assertEquals("admin", response.getUser().getUsername());
        assertEquals("系统管理员", response.getUser().getRealName());
    }

    @Test
    void wrongPassword() {
        SysUser user = user(1);
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("wrong");
        when(userMapper.selectByUsername("admin")).thenReturn(user);
        when(passwordEncoder.matches("wrong", "$2a$10$hash")).thenReturn(false);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login(request));
        assertEquals("用户名或密码错误", ex.getMessage());
    }

    @Test
    void disabledAccount() {
        SysUser user = user(0);
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("123456");
        when(userMapper.selectByUsername("admin")).thenReturn(user);
        when(passwordEncoder.matches("123456", "$2a$10$hash")).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login(request));
        assertEquals("账号已被禁用", ex.getMessage());
    }

    @Test
    void unknownUserUsesSameMessage() {
        LoginRequest request = new LoginRequest();
        request.setUsername("nobody");
        request.setPassword("123456");
        when(userMapper.selectByUsername("nobody")).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login(request));
        assertEquals("用户名或密码错误", ex.getMessage());
    }
}
