package com.employment.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 简历信息实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resumes")
public class Resume extends BaseEntity {
    
    /**
     * 学生ID
     */
    private Long studentId;
    
    /**
     * 简历名称
     */
    private String resumeName;
    
    /**
     * 是否默认简历 0-否 1-是
     */
    private Integer isDefault;
    
    /**
     * 个人总结
     */
    private String personalSummary;
    
    /**
     * 求职意向
     */
    private String jobIntention;
    
    /**
     * 期望薪资
     */
    private String expectedSalary;
    
    /**
     * 期望工作城市
     */
    private String expectedCity;
    
    /**
     * 工作经历（JSON格式）
     */
    private String workExperience;
    
    /**
     * 项目经历（JSON格式）
     */
    private String projectExperience;
    
    /**
     * 教育经历（JSON格式）
     */
    private String educationExperience;
    
    /**
     * 技能标签
     */
    private String skillTags;
    
    /**
     * 证书信息（JSON格式）
     */
    private String certificateInfo;
    
    /**
     * 语言能力（JSON格式）
     */
    private String languageAbility;
    
    /**
     * 兴趣爱好
     */
    private String hobbySpecialty;
    
    /**
     * 自我评价
     */
    private String selfEvaluation;
    
    /**
     * 简历附件URL
     */
    private String attachmentUrl;
    
    /**
     * 浏览次数
     */
    private Integer viewCount;
    
    /**
     * 下载次数
     */
    private Integer downloadCount;
    
    /**
     * 状态 0-草稿 1-已发布 2-已隐藏
     */
    private Integer status;
}

