package com.employment.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 学生信息实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("student_info")
public class Student extends BaseEntity {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 学号
     */
    private String studentNo;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 身份证号
     */
    private String idCard;
    
    /**
     * 性别 1-男 2-女
     */
    private Integer gender;
    
    /**
     * 出生日期
     */
    private LocalDate birthDate;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 学校名称
     */
    private String schoolName;
    
    /**
     * 学院
     */
    private String college;
    
    /**
     * 专业
     */
    private String major;
    
    /**
     * 班级
     */
    private String className;
    
    /**
     * 年级
     */
    private String grade;
    
    /**
     * 学历层次 1-专科 2-本科 3-硕士 4-博士
     */
    private Integer educationLevel;
    
    /**
     * 入学日期
     */
    private LocalDate enrollmentDate;
    
    /**
     * 毕业日期
     */
    private LocalDate graduationDate;
    
    /**
     * 政治面貌
     */
    private String politicalStatus;
    
    /**
     * 籍贯
     */
    private String nativePlace;
    
    /**
     * 家庭住址
     */
    private String address;
    
    /**
     * 紧急联系人
     */
    private String emergencyContact;
    
    /**
     * 紧急联系电话
     */
    private String emergencyPhone;
    
    /**
     * 头像URL
     */
    private String avatar;
    
    /**
     * 认证状态 0-未认证 1-已认证
     */
    private Integer verified;
    
    /**
     * 状态 0-禁用 1-启用
     */
    private Integer status;
}

