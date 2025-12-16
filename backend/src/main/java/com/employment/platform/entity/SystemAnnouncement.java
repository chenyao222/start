package com.employment.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 系统公告实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("system_announcements")
public class SystemAnnouncement extends BaseEntity {
    
    /**
     * 公告标题
     */
    private String title;
    
    /**
     * 公告内容
     */
    private String content;
    
    /**
     * 公告类型 1-系统通知 2-重要公告 3-活动通知 4-维护通知
     */
    private Integer announcementType;
    
    /**
     * 目标用户类型 0-全部用户 1-学生 2-企业 3-学校管理员
     */
    private Integer targetType;
    
    /**
     * 优先级 1-低 2-中 3-高 4-紧急
     */
    private Integer priorityLevel;
    
    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
    
    /**
     * 过期时间
     */
    private LocalDateTime expireTime;
    
    /**
     * 附件URL
     */
    private String attachmentUrl;
    
    /**
     * 阅读次数
     */
    private Integer readCount;
    
    /**
     * 状态 0-草稿 1-已发布 2-已下线
     */
    private Integer status;
    
    /**
     * 创建人ID
     */
    private Long creatorId;
}

