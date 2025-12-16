package com.employment.platform.service;

import com.employment.platform.dto.LoginRequest;
import com.employment.platform.vo.LoginResponse;

/**
 * 认证服务接口
 * 
 * @author Employment Platform Team
 */
public interface AuthService {
    
    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest loginRequest);
    
    /**
     * 用户登出
     */
    void logout();
    
    /**
     * 刷新Token
     */
    LoginResponse refreshToken(String refreshToken);
    
    /**
     * 获取当前用户信息
     */
    LoginResponse.UserInfo getCurrentUser();
}
