package com.qukuailian.drp.modules.auth.dto;

import jakarta.validation.constraints.Email;

/**
 * UpdateUserRequest 请求对象。
 * 用于接收前端提交的业务参数，并与数据库实体解耦。
 */
public class UpdateUserRequest {
    
    @Email(message = "邮箱格式不正确")
    private String email;

    public UpdateUserRequest() {}

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
