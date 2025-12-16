package com.employment.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("operation_logs")
public class OperationLog extends BaseEntity {
    
    /**
     * 操作人ID
     */
    private Long operatorId;
    
    /**
     * 操作人用户名
     */
    private String operatorName;
    
    /**
     * 用户类型 1-学生 2-企业 3-学校管理员 4-系统管理员
     */
    private Integer userType;
    
    /**
     * 操作模块
     */
    private String module;
    
    /**
     * 操作类型 VIEW, CREATE, UPDATE, DELETE, LOGIN, LOGOUT, EXPORT, IMPORT
     */
    private String operationType;
    
    /**
     * 操作描述
     */
    private String operationDescription;
    
    /**
     * 操作详情（JSON格式）
     */
    private String operationDetails;
    
    /**
     * 请求方法
     */
    private String requestMethod;
    
    /**
     * 请求URL
     */
    private String requestUrl;
    
    /**
     * 请求参数
     */
    private String requestParams;
    
    /**
     * 响应结果
     */
    private String responseResult;
    
    /**
     * IP地址
     */
    private String ipAddress;
    
    /**
     * 地理位置
     */
    private String location;
    
    /**
     * 用户代理
     */
    private String userAgent;
    
    /**
     * 执行时间（毫秒）
     */
    private Long executionTime;
    
    /**
     * 操作状态 1-成功 0-失败
     */
    private Integer status;
    
    /**
     * 错误信息
     */
    private String errorMessage;
    
    /**
     * 操作时间
     */
    private LocalDateTime operationTime;
}

