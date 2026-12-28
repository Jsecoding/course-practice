package com.example.demo.dto;

/**
 * 登录成功响应：token + 用户信息。
 */
public class LoginResponse {

    private String token;
    private LoginUser user;

    public LoginResponse() {
    }

    public LoginResponse(String token, LoginUser user) {
        this.token = token;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LoginUser getUser() {
        return user;
    }

    public void setUser(LoginUser user) {
        this.user = user;
    }
}
