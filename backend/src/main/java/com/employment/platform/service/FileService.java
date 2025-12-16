package com.employment.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.employment.platform.entity.FileInfo;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * 文件服务接口
 */
public interface FileService extends IService<FileInfo> {
    
    /**
     * 上传文件
     */
    FileInfo uploadFile(MultipartFile file, String businessType, Long businessId, Long uploaderId);
    
    /**
     * 上传文件（流方式）
     */
    FileInfo uploadFile(InputStream inputStream, String originalName, String businessType, Long businessId, Long uploaderId);
    
    /**
     * 上传头像
     */
    FileInfo uploadAvatar(MultipartFile file, Long userId);
    
    /**
     * 上传简历
     */
    FileInfo uploadResume(MultipartFile file, Long studentId);
    
    /**
     * 上传营业执照
     */
    FileInfo uploadBusinessLicense(MultipartFile file, Long companyId);
    
    /**
     * 上传公告附件
     */
    FileInfo uploadAnnouncementAttachment(MultipartFile file, Long announcementId, Long uploaderId);
    
    /**
     * 下载文件
     */
    byte[] downloadFile(Long fileId);
    
    /**
     * 获取文件流
     */
    InputStream getFileStream(Long fileId);
    
    /**
     * 删除文件
     */
    boolean deleteFile(Long fileId);
    
    /**
     * 批量删除文件
     */
    boolean batchDeleteFiles(List<Long> fileIds);
    
    /**
     * 根据MD5查询文件
     */
    FileInfo getByMd5Hash(String md5Hash);
    
    /**
     * 根据业务查询文件列表
     */
    List<FileInfo> getFilesByBusiness(String businessType, Long businessId);
    
    /**
     * 根据上传者查询文件列表
     */
    List<FileInfo> getFilesByUploader(Long uploaderId);
    
    /**
     * 分页查询文件列表
     */
    IPage<FileInfo> getFilePage(Integer current, Integer size, Map<String, Object> params);
    
    /**
     * 获取文件统计信息
     */
    Map<String, Object> getFileStatistics();
    
    /**
     * 根据文件类型统计文件数量
     */
    List<Map<String, Object>> countFilesByType();
    
    /**
     * 根据业务类型统计文件数量
     */
    List<Map<String, Object>> countFilesByBusinessType();
    
    /**
     * 生成缩略图
     */
    FileInfo generateThumbnail(Long fileId);
    
    /**
     * 添加水印
     */
    FileInfo addWatermark(Long fileId, String watermarkText);
    
    /**
     * 校验文件类型
     */
    boolean validateFileType(String fileName, String businessType);
    
    /**
     * 校验文件大小
     */
    boolean validateFileSize(Long fileSize, String businessType);
    
    /**
     * 获取文件访问URL
     */
    String getFileUrl(Long fileId);
    
    /**
     * 获取文件访问URL
     */
    String getFileUrl(String filePath);
    
    /**
     * 清理临时文件
     */
    int cleanupTempFiles();
    
    /**
     * 清理孤儿文件
     */
    int cleanupOrphanFiles();
    
    /**
     * 计算文件MD5
     */
    String calculateMd5(MultipartFile file);
    
    /**
     * 计算文件MD5
     */
    String calculateMd5(InputStream inputStream);
}

