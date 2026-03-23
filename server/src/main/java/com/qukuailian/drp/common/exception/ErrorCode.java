package com.qukuailian.drp.common.exception;

/**
 * 系统错误码枚举。
 * 把常见业务错误和系统错误统一收敛，便于前后端按约定处理异常结果。
 */
public enum ErrorCode {
    SUCCESS(0, "ok"),
    PARAMS_ERROR(40001, "参数错误"),
    UNAUTHORIZED(40101, "账号未登录"),
    NO_AUTH_ERROR(40301, "无权限"),
    NOT_FOUND_ERROR(40401, "请求数据不存在"),
    FORBIDDEN_ERROR(40302, "禁止访问"),
    SYSTEM_ERROR(50000, "系统内部异常"),
    OPERATION_ERROR(50001, "操作失败"),
    
    // 业务特定错误
    SIGNATURE_ERROR(42201, "签名验证失败"),
    CERT_INVALID(42202, "证书无效或已过期"),
    ONCHAIN_ERROR(50011, "区块链上链失败"),
    PDF_GEN_ERROR(50021, "PDF生成失败");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
