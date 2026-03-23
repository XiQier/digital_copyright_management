package com.qukuailian.drp.common.auth;

/**
 * 当前登录用户的轻量身份对象。
 * 它只保存请求处理所需的最小身份信息，用于在拦截器与业务层之间传递登录态。
 */
public class LoginUser {
    private Long userId;
    private String username;
    private String role;

    public LoginUser() {}

    public LoginUser(Long userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public static LoginUserBuilder builder() {
        return new LoginUserBuilder();
    }

    public static class LoginUserBuilder {
        private Long userId;
        private String username;
        private String role;

        public LoginUserBuilder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public LoginUserBuilder username(String username) {
            this.username = username;
            return this;
        }

        public LoginUserBuilder role(String role) {
            this.role = role;
            return this;
        }

        public LoginUser build() {
            return new LoginUser(userId, username, role);
        }
    }
}
