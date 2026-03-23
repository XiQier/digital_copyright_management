package com.qukuailian.drp.modules.auth.dto;

/**
 * RegisterRequest 请求对象。
 * 用于接收前端提交的业务参数，并与数据库实体解耦。
 */
public class RegisterRequest {
    private String username;
    private String password;
    private String realName;
    private String idNumber;
    private String email;
    private String role;

    public RegisterRequest() {}

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
