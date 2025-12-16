package com.employment.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.employment.platform.dto.LoginRequest;
import com.employment.platform.entity.SysUser;
import com.employment.platform.enums.ResponseCode;
import com.employment.platform.enums.UserType;
import com.employment.platform.mapper.SysUserMapper;
import com.employment.platform.security.UserDetailsImpl;
import com.employment.platform.service.AuthService;
import com.employment.platform.utils.JwtUtils;
import com.employment.platform.vo.LoginResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 认证服务实现类
 * 
 * @author Employment Platform Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final SysUserMapper sysUserMapper;
    
    @Value("${jwt.expiration}")
    private Long jwtExpiration;
    
    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        try {
            // 执行认证
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(), 
                    loginRequest.getPassword()
                )
            );
            
            // 获取用户详情
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            SysUser sysUser = userDetails.getSysUser();
            
            // 检查用户状态
            if (sysUser.getStatus() == 0) {
                throw new RuntimeException(ResponseCode.USER_DISABLED.getMessage());
            }
            
            // 检查账户是否被锁定
            if (!userDetails.isAccountNonLocked()) {
                throw new RuntimeException(ResponseCode.USER_LOCKED.getMessage());
            }
            
            // 生成JWT Token
            String token = jwtUtils.generateToken(
                sysUser.getId(), 
                sysUser.getUsername(), 
                sysUser.getUserType()
            );
            
            // 更新最后登录信息
            updateLastLoginInfo(sysUser.getId());
            
            // 构建用户信息
            LoginResponse.UserInfo userInfo = buildUserInfo(sysUser);
            
            return LoginResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtExpiration)
                .userInfo(userInfo)
                .build();
                
        } catch (Exception e) {
            log.error("用户登录失败: {}", e.getMessage());
            throw new RuntimeException("登录失败: " + e.getMessage());
        }
    }
    
    @Override
    public void logout() {
        // 清除安全上下文
        SecurityContextHolder.clearContext();
        log.info("用户登出成功");
    }
    
    @Override
    public LoginResponse refreshToken(String refreshToken) {
        try {
            String username = jwtUtils.getUsernameFromToken(refreshToken);
            if (username != null && !jwtUtils.isTokenExpired(refreshToken)) {
                // 查询用户信息
                LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(SysUser::getUsername, username);
                SysUser sysUser = sysUserMapper.selectOne(queryWrapper);
                
                if (sysUser != null && sysUser.getStatus() == 1) {
                    // 生成新的Token
                    String newToken = jwtUtils.generateToken(
                        sysUser.getId(), 
                        sysUser.getUsername(), 
                        sysUser.getUserType()
                    );
                    
                    LoginResponse.UserInfo userInfo = buildUserInfo(sysUser);
                    
                    return LoginResponse.builder()
                        .accessToken(newToken)
                        .tokenType("Bearer")
                        .expiresIn(jwtExpiration)
                        .userInfo(userInfo)
                        .build();
                }
            }
            throw new RuntimeException("Token刷新失败");
        } catch (Exception e) {
            log.error("Token刷新失败: {}", e.getMessage());
            throw new RuntimeException("Token刷新失败: " + e.getMessage());
        }
    }
    
    @Override
    public LoginResponse.UserInfo getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetailsImpl) {
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            return buildUserInfo(userDetails.getSysUser());
        }
        return null;
    }
    
    /**
     * 更新最后登录信息
     */
    private void updateLastLoginInfo(Long userId) {
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setLastLoginTime(LocalDateTime.now());
        updateUser.setPasswordErrorCount(0); // 重置密码错误次数
        updateUser.setAccountLockedTime(null); // 清除锁定时间
        sysUserMapper.updateById(updateUser);
    }
    
    /**
     * 构建用户信息
     */
    private LoginResponse.UserInfo buildUserInfo(SysUser sysUser) {
        UserType userType = UserType.getByCode(sysUser.getUserType());
        
        return LoginResponse.UserInfo.builder()
            .userId(sysUser.getId())
            .username(sysUser.getUsername())
            .realName(sysUser.getRealName())
            .phone(sysUser.getPhone())
            .email(sysUser.getEmail())
            .avatar(sysUser.getAvatar())
            .userType(sysUser.getUserType())
            .userTypeDesc(userType != null ? userType.getDescription() : "未知")
            .build();
    }
}
