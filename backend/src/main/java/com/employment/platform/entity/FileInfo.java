package com.employment.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件信息实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("file_info")
public class FileInfo extends BaseEntity {
    
    /**
     * 文件名称
     */
    private String fileName;
    
    /**
     * 原始文件名
     */
    private String originalName;
    
    /**
     * 文件路径
     */
    private String filePath;
    
    /**
     * 文件URL
     */
    private String fileUrl;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 文件类型
     */
    private String fileType;
    
    /**
     * MIME类型
     */
    private String mimeType;
    
    /**
     * MD5哈希值
     */
    private String md5Hash;
    
    /**
     * 上传者ID
     */
    private Long uploaderId;
    
    /**
     * 业务类型 avatar-头像 resume-简历 license-营业执照 announcement-公告附件
     */
    private String businessType;
    
    /**
     * 业务ID
     */
    private Long businessId;
    
    /**
     * 下载次数
     */
    private Integer downloadCount;
    
    /**
     * 是否临时文件 0-否 1-是
     */
    private Integer isTemp;
    
    /**
     * 存储类型 local-本地存储 oss-对象存储
     */
    private String storageType;
}

