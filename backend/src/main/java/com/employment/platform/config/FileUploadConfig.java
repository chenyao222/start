package com.employment.platform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 文件上传配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "file.upload")
public class FileUploadConfig {
    
    /**
     * 上传路径
     */
    private String path = "/uploads";
    
    /**
     * 访问路径前缀
     */
    private String urlPrefix = "/files";
    
    /**
     * 最大文件大小（MB）
     */
    private Long maxSize = 50L;
    
    /**
     * 允许的文件类型
     */
    private List<String> allowedTypes = List.of(
        "jpg", "jpeg", "png", "gif", "bmp", "webp",  // 图片
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",  // 文档
        "txt", "md", "csv",  // 文本
        "zip", "rar", "7z"   // 压缩包
    );
    
    /**
     * 图片类型
     */
    private List<String> imageTypes = List.of(
        "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );
    
    /**
     * 文档类型
     */
    private List<String> documentTypes = List.of(
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "md", "csv"
    );
    
    /**
     * 是否启用缩略图
     */
    private Boolean enableThumbnail = true;
    
    /**
     * 缩略图尺寸
     */
    private Integer thumbnailWidth = 200;
    private Integer thumbnailHeight = 200;
    
    /**
     * 是否启用水印
     */
    private Boolean enableWatermark = false;
    
    /**
     * 水印文本
     */
    private String watermarkText = "就业服务平台";
    
    /**
     * 是否启用文件去重
     */
    private Boolean enableDeduplication = true;
    
    /**
     * 临时文件清理时间（小时）
     */
    private Integer tempFileCleanupHours = 24;
    
    /**
     * 孤儿文件清理时间（天）
     */
    private Integer orphanFileCleanupDays = 7;
}

