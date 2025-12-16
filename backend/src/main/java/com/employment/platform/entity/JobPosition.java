package com.employment.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 岗位信息实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("job_positions")
public class JobPosition extends BaseEntity {
    
    /**
     * 企业ID
     */
    private Long companyId;
    
    /**
     * 岗位名称
     */
    private String positionName;
    
    /**
     * 岗位类型
     */
    private String positionType;
    
    /**
     * 所属部门
     */
    private String department;
    
    /**
     * 工作地点
     */
    private String workLocation;
    
    /**
     * 薪资范围
     */
    private String salaryRange;
    
    /**
     * 学历要求 1-不限 2-大专 3-本科 4-硕士 5-博士
     */
    private Integer educationRequirement;
    
    /**
     * 工作经验要求
     */
    private String experienceRequirement;
    
    /**
     * 岗位描述
     */
    private String jobDescription;
    
    /**
     * 任职要求
     */
    private String jobRequirements;
    
    /**
     * 福利待遇
     */
    private String welfareBenefits;
    
    /**
     * 招聘人数
     */
    private Integer recruitCount;
    
    /**
     * 工作性质 1-全职 2-兼职 3-实习
     */
    private Integer workType;
    
    /**
     * 紧急程度 1-普通 2-紧急 3-非常紧急
     */
    private Integer urgencyLevel;
    
    /**
     * 技能标签（JSON格式）
     */
    private String skillTags;
    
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
     * 申请截止时间
     */
    private LocalDateTime applicationDeadline;
    
    /**
     * 岗位状态 0-草稿 1-发布中 2-已暂停 3-已结束
     */
    private Integer status;
    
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
     * 浏览次数
     */
    private Integer viewCount;
    
    /**
     * 申请次数
     */
    private Integer applicationCount;
}

