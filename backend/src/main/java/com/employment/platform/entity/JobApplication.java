package com.employment.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 岗位申请记录实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("job_applications")
public class JobApplication extends BaseEntity {
    
    /**
     * 学生ID
     */
    private Long studentId;
    
    /**
     * 岗位ID
     */
    private Long positionId;
    
    /**
     * 简历ID
     */
    private Long resumeId;
    
    /**
     * 求职信
     */
    private String coverLetter;
    
    /**
     * 申请状态 1-已提交 2-筛选中 3-笔试 4-面试 5-已录用 6-已拒绝 7-已撤回
     */
    private Integer applicationStatus;
    
    /**
     * HR备注
     */
    private String hrRemark;
    
    /**
     * 面试时间
     */
    private LocalDateTime interviewTime;
    
    /**
     * 面试地点
     */
    private String interviewLocation;
    
    /**
     * 面试类型 1-现场面试 2-视频面试 3-电话面试
     */
    private Integer interviewType;
    
    /**
     * 面试反馈
     */
    private String interviewFeedback;
    
    /**
     * 拒绝原因
     */
    private String rejectionReason;
    
    /**
     * 处理人ID（HR）
     */
    private Long handlerId;
    
    /**
     * 处理时间
     */
    private LocalDateTime handleTime;
}

