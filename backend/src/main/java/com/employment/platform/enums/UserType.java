package com.employment.platform.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户类型枚举
 * 
 * @author Employment Platform Team
 */
@Getter
@AllArgsConstructor
public enum UserType {
    
    STUDENT(1, "学生"),
    COMPANY(2, "企业"),
    SCHOOL_ADMIN(3, "学校管理员"),
    SYSTEM_ADMIN(4, "系统管理员");
    
    private final Integer code;
    private final String description;
    
    /**
     * 根据代码获取用户类型
     */
    public static UserType getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (UserType userType : values()) {
            if (userType.getCode().equals(code)) {
                return userType;
            }
        }
        return null;
    }
}
