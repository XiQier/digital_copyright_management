package com.qukuailian.drp.modules.auth.dto;

/**
 * LoginRequest 请求对象。
 * 用于接收前端提交的业务参数，并与数据库实体解耦。
 */
public class LoginRequest {
    private String username;
    private String password;

    public LoginRequest() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
