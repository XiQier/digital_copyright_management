package com.qukuailian.drp.modules.auth.dto;

/**
 * LoginResponse 响应对象。
 * 用于向前端返回结构化结果，避免直接暴露内部实体。
 */
public class LoginResponse {
    private String token;
    private Long userId;
    private String role;
    private String username;

    public LoginResponse() {}

    private LoginResponse(Builder builder) {
        this.token = builder.token;
        this.userId = builder.userId;
        this.role = builder.role;
        this.username = builder.username;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public static class Builder {
        private String token;
        private Long userId;
        private String role;
        private String username;

        public Builder token(String token) {
            this.token = token;
            return this;
        }

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder role(String role) {
            this.role = role;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public LoginResponse build() {
            return new LoginResponse(this);
        }
    }
}
