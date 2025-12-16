package com.employment.platform.controller;

import com.employment.platform.common.Result;
import com.employment.platform.dto.LoginRequest;
import com.employment.platform.service.AuthService;
import com.employment.platform.vo.LoginResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证控制器
 * 
 * @author Employment Platform Team
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Api(tags = "认证管理")
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/login")
    @ApiOperation("用户登录")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = authService.login(loginRequest);
            return Result.success("登录成功", response);
        } catch (Exception e) {
            log.error("登录失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/logout")
    @ApiOperation("用户登出")
    public Result<Void> logout() {
        try {
            authService.logout();
            return Result.success("登出成功");
        } catch (Exception e) {
            log.error("登出失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/refresh")
    @ApiOperation("刷新Token")
    public Result<LoginResponse> refreshToken(@RequestParam String refreshToken) {
        try {
            LoginResponse response = authService.refreshToken(refreshToken);
            return Result.success("Token刷新成功", response);
        } catch (Exception e) {
            log.error("Token刷新失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/user/info")
    @ApiOperation("获取当前用户信息")
    public Result<LoginResponse.UserInfo> getCurrentUser() {
        try {
            LoginResponse.UserInfo userInfo = authService.getCurrentUser();
            return Result.success(userInfo);
        } catch (Exception e) {
            log.error("获取用户信息失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
