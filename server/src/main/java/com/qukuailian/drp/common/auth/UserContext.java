package com.qukuailian.drp.common.auth;

/**
 * 当前请求用户上下文工具类。
 * 基于 ThreadLocal 保存当前登录用户，便于在 Service 层直接获取 userId 和 role。
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    /**
     * 禁止外部实例化。
     * 这是一个纯静态工具类，只通过静态方法读写当前线程中的用户上下文。
     */
    private UserContext() {
    }

    /**
     * 设置当前线程的登录用户。
     * 通常由认证拦截器在 JWT 校验通过后写入。
     */
    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    /**
     * 获取当前线程绑定的登录用户对象。
     * 如果请求未通过认证，这里可能返回 null。
     */
    public static LoginUser get() {
        return HOLDER.get();
    }

    /**
     * 快捷获取当前登录用户 ID。
     * 适合在业务层进行资源归属校验或数据隔离。
     */
    public static Long getUserId() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getUserId();
    }

    /**
     * 快捷获取当前登录用户角色。
     * 常用于管理员接口或角色差异化逻辑判断。
     */
    public static String getRole() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getRole();
    }

    /**
     * 清理当前线程中的登录用户信息。
     * 请求完成后调用它可以避免线程复用导致的身份串用问题。
     */
    public static void clear() {
        HOLDER.remove();
    }
}
