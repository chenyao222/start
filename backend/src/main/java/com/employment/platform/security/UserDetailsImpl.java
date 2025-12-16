package com.employment.platform.security;

import com.employment.platform.entity.SysUser;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Spring Security用户详情实现类
 * 
 * @author Employment Platform Team
 */
@Data
@AllArgsConstructor
public class UserDetailsImpl implements UserDetails {
    
    private SysUser sysUser;
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // 根据用户类型设置权限
        String authority = "ROLE_USER";
        switch (sysUser.getUserType()) {
            case 1:
                authority = "ROLE_STUDENT";
                break;
            case 2:
                authority = "ROLE_COMPANY";
                break;
            case 3:
                authority = "ROLE_SCHOOL_ADMIN";
                break;
            case 4:
                authority = "ROLE_SYSTEM_ADMIN";
                break;
        }
        return Collections.singletonList(new SimpleGrantedAuthority(authority));
    }
    
    @Override
    public String getPassword() {
        return sysUser.getPassword();
    }
    
    @Override
    public String getUsername() {
        return sysUser.getUsername();
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        // 检查账户是否被锁定
        if (sysUser.getAccountLockedTime() != null) {
            // 如果锁定时间已过，则解锁账户
            return System.currentTimeMillis() > sysUser.getAccountLockedTime().toEpochSecond(java.time.ZoneOffset.of("+8")) * 1000 + 30 * 60 * 1000;
        }
        return true;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return sysUser.getStatus() == 1;
    }
}
