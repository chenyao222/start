package com.employment.platform.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 登录请求DTO
 * 
 * @author Employment Platform Team
 */
@Data
public class LoginRequest {
    
    /**
     * 用户名（支持用户名、手机号、邮箱）
     */
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    private String password;
    
    /**
     * 验证码
     */
    private String verifyCode;
    
    /**
     * 验证码Key
     */
    private String verifyKey;
    
    /**
     * 记住我
     */
    private Boolean rememberMe = false;
}
