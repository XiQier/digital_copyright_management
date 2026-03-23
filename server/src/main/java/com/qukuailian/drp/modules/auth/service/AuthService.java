package com.qukuailian.drp.modules.auth.service;

import com.qukuailian.drp.modules.auth.dto.LoginRequest;
import com.qukuailian.drp.modules.auth.dto.LoginResponse;
import com.qukuailian.drp.modules.auth.dto.RegisterRequest;
import com.qukuailian.drp.modules.auth.dto.UpdateUserRequest;
import com.qukuailian.drp.modules.auth.entity.SysUser;

/**
 * AuthService 服务接口。
 * 定义该模块对外暴露的核心业务能力，便于控制器依赖抽象、实现类专注具体逻辑。
 */
public interface AuthService {

    LoginResponse login(LoginRequest req);

    SysUser register(RegisterRequest req);

    SysUser getCurrentUser();

    SysUser updateProfile(UpdateUserRequest req);
}
