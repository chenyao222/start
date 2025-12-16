package com.employment.platform.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 * 
 * @author Employment Platform Team
 */
@Getter
@AllArgsConstructor
public enum ResponseCode {
    
    SUCCESS(200, "操作成功"),
    CREATED(201, "创建成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    CONFLICT(409, "资源冲突"),
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    
    // 业务相关错误码
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_DISABLED(1002, "用户已被禁用"),
    USER_LOCKED(1003, "用户账户已被锁定"),
    PASSWORD_ERROR(1004, "密码错误"),
    PASSWORD_ERROR_LIMIT(1005, "密码错误次数过多，账户已被锁定"),
    TOKEN_INVALID(1006, "Token无效"),
    TOKEN_EXPIRED(1007, "Token已过期"),
    VERIFY_CODE_ERROR(1008, "验证码错误"),
    VERIFY_CODE_EXPIRED(1009, "验证码已过期"),
    
    STUDENT_NOT_FOUND(2001, "学生信息不存在"),
    STUDENT_NO_EXISTS(2002, "学号已存在"),
    STUDENT_NOT_VERIFIED(2003, "学籍信息未验证"),
    
    COMPANY_NOT_FOUND(3001, "企业信息不存在"),
    COMPANY_NOT_APPROVED(3002, "企业资质未审核通过"),
    
    POSITION_NOT_FOUND(4001, "岗位信息不存在"),
    POSITION_OFFLINE(4002, "岗位已下线"),
    ALREADY_APPLIED(4003, "已申请过该岗位"),
    
    FILE_UPLOAD_ERROR(5001, "文件上传失败"),
    FILE_TYPE_ERROR(5002, "文件类型不支持"),
    FILE_SIZE_ERROR(5003, "文件大小超出限制");
    
    private final Integer code;
    private final String message;
}
