package com.employment.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 企业信息实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("company_info")
public class Company extends BaseEntity {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 企业名称
     */
    private String companyName;
    
    /**
     * 统一社会信用代码
     */
    private String companyCode;
    
    /**
     * 法定代表人
     */
    private String legalPerson;
    
    /**
     * 营业执照URL
     */
    private String businessLicense;
    
    /**
     * 企业类型 1-国有企业 2-民营企业 3-外资企业 4-合资企业 5-其他
     */
    private Integer companyType;
    
    /**
     * 所属行业
     */
    private String industry;
    
    /**
     * 企业规模 1-1-50人 2-51-200人 3-201-500人 4-501-1000人 5-1000人以上
     */
    private Integer companySize;
    
    /**
     * 注册资本（万元）
     */
    private BigDecimal registeredCapital;
    
    /**
     * 成立日期
     */
    private LocalDate establishmentDate;
    
    /**
     * 企业地址
     */
    private String companyAddress;
    
    /**
     * 企业网站
     */
    private String companyWebsite;
    
    /**
     * 企业简介
     */
    private String companyDescription;
    
    /**
     * 企业LOGO
     */
    private String companyLogo;
    
    /**
     * 联系人
     */
    private String contactPerson;
    
    /**
     * 联系电话
     */
    private String contactPhone;
    
    /**
     * 联系邮箱
     */
    private String contactEmail;
    
    /**
     * 审核状态 0-待审核 1-审核通过 2-审核拒绝
     */
    private Integer auditStatus;
    
    /**
     * 审核备注
     */
    private String auditRemark;
    
    /**
     * 审核时间
     */
    private LocalDateTime auditTime;
    
    /**
     * 审核人ID
     */
    private Long auditorId;
    
    /**
     * 状态 0-禁用 1-启用
     */
    private Integer status;
}

