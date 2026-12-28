package com.example.demo.dto;

import java.io.Serializable;

/**
 * 返回给前端的当前登录用户信息，不包含 password。
 */
public class LoginUser implements Serializable {

    private Integer userId;
    private String username;
    private String realName;
    private String role;

    public LoginUser() {
    }

    public LoginUser(Integer userId, String username, String realName, String role) {
        this.userId = userId;
        this.username = username;
        this.realName = realName;
        this.role = role;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
