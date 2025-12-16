package com.employment.platform.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.employment.platform.config.FileUploadConfig;
import com.employment.platform.entity.FileInfo;
import com.employment.platform.mapper.FileInfoMapper;
import com.employment.platform.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 文件服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl extends ServiceImpl<FileInfoMapper, FileInfo> implements FileService {
    
    private final FileInfoMapper fileInfoMapper;
    private final FileUploadConfig fileUploadConfig;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileInfo uploadFile(MultipartFile file, String businessType, Long businessId, Long uploaderId) {
        try {
            // 校验文件
            validateFile(file, businessType);
            
            // 计算MD5
            String md5Hash = calculateMd5(file);
            
            // 检查文件去重
            if (fileUploadConfig.getEnableDeduplication()) {
                FileInfo existingFile = getByMd5Hash(md5Hash);
                if (existingFile != null) {
                    log.info("文件已存在，返回已有文件: {}", existingFile.getFileName());
                    return existingFile;
                }
            }
            
            // 生成文件名和路径
            String originalName = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalName);
            String fileName = generateFileName(fileExtension);
            String filePath = generateFilePath(fileName, businessType);
            
            // 确保目录存在
            Path uploadPath = Paths.get(fileUploadConfig.getPath(), getDatePath(), businessType);
            Files.createDirectories(uploadPath);
            
            // 保存文件
            Path targetPath = uploadPath.resolve(fileName);
            file.transferTo(targetPath.toFile());
            
            // 创建文件记录
            FileInfo fileInfo = new FileInfo();
            fileInfo.setFileName(fileName);
            fileInfo.setOriginalName(originalName);
            fileInfo.setFilePath(filePath);
            fileInfo.setFileUrl(getFileUrl(filePath));
            fileInfo.setFileSize(file.getSize());
            fileInfo.setFileType(fileExtension);
            fileInfo.setMimeType(file.getContentType());
            fileInfo.setMd5Hash(md5Hash);
            fileInfo.setUploaderId(uploaderId);
            fileInfo.setBusinessType(businessType);
            fileInfo.setBusinessId(businessId);
            fileInfo.setDownloadCount(0);
            fileInfo.setIsTemp(businessId == null ? 1 : 0);
            fileInfo.setStorageType("local");
            fileInfo.setCreateTime(LocalDateTime.now());
            fileInfo.setUpdateTime(LocalDateTime.now());
            fileInfo.setDeleted(0);
            
            save(fileInfo);
            
            // 生成缩略图（如果是图片）
            if (fileUploadConfig.getEnableThumbnail() && isImageFile(fileExtension)) {
                generateThumbnail(fileInfo.getId());
            }
            
            log.info("文件上传成功: {}", fileName);
            return fileInfo;
            
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public FileInfo uploadFile(InputStream inputStream, String originalName, String businessType, Long businessId, Long uploaderId) {
        try {
            // 校验文件名
            if (!StringUtils.hasText(originalName)) {
                throw new IllegalArgumentException("文件名不能为空");
            }
            
            // 读取文件内容
            byte[] fileBytes = inputStream.readAllBytes();
            
            // 校验文件大小
            if (!validateFileSize((long) fileBytes.length, businessType)) {
                throw new IllegalArgumentException("文件大小超过限制");
            }
            
            // 计算MD5
            String md5Hash = DigestUtils.md5DigestAsHex(fileBytes);
            
            // 检查文件去重
            if (fileUploadConfig.getEnableDeduplication()) {
                FileInfo existingFile = getByMd5Hash(md5Hash);
                if (existingFile != null) {
                    log.info("文件已存在，返回已有文件: {}", existingFile.getFileName());
                    return existingFile;
                }
            }
            
            // 生成文件名和路径
            String fileExtension = getFileExtension(originalName);
            String fileName = generateFileName(fileExtension);
            String filePath = generateFilePath(fileName, businessType);
            
            // 确保目录存在
            Path uploadPath = Paths.get(fileUploadConfig.getPath(), getDatePath(), businessType);
            Files.createDirectories(uploadPath);
            
            // 保存文件
            Path targetPath = uploadPath.resolve(fileName);
            Files.write(targetPath, fileBytes);
            
            // 创建文件记录
            FileInfo fileInfo = new FileInfo();
            fileInfo.setFileName(fileName);
            fileInfo.setOriginalName(originalName);
            fileInfo.setFilePath(filePath);
            fileInfo.setFileUrl(getFileUrl(filePath));
            fileInfo.setFileSize((long) fileBytes.length);
            fileInfo.setFileType(fileExtension);
            fileInfo.setMimeType(getMimeType(fileExtension));
            fileInfo.setMd5Hash(md5Hash);
            fileInfo.setUploaderId(uploaderId);
            fileInfo.setBusinessType(businessType);
            fileInfo.setBusinessId(businessId);
            fileInfo.setDownloadCount(0);
            fileInfo.setIsTemp(businessId == null ? 1 : 0);
            fileInfo.setStorageType("local");
            fileInfo.setCreateTime(LocalDateTime.now());
            fileInfo.setUpdateTime(LocalDateTime.now());
            fileInfo.setDeleted(0);
            
            save(fileInfo);
            
            log.info("文件上传成功: {}", fileName);
            return fileInfo;
            
        } catch (Exception e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public FileInfo uploadAvatar(MultipartFile file, Long userId) {
        return uploadFile(file, "avatar", userId, userId);
    }
    
    @Override
    public FileInfo uploadResume(MultipartFile file, Long studentId) {
        return uploadFile(file, "resume", studentId, studentId);
    }
    
    @Override
    public FileInfo uploadBusinessLicense(MultipartFile file, Long companyId) {
        return uploadFile(file, "license", companyId, companyId);
    }
    
    @Override
    public FileInfo uploadAnnouncementAttachment(MultipartFile file, Long announcementId, Long uploaderId) {
        return uploadFile(file, "announcement", announcementId, uploaderId);
    }
    
    @Override
    public byte[] downloadFile(Long fileId) {
        try {
            FileInfo fileInfo = getById(fileId);
            if (fileInfo == null) {
                throw new IllegalArgumentException("文件不存在");
            }
            
            Path filePath = Paths.get(fileUploadConfig.getPath()).resolve(fileInfo.getFilePath());
            if (!Files.exists(filePath)) {
                throw new IllegalArgumentException("文件不存在");
            }
            
            // 增加下载次数
            fileInfoMapper.incrementDownloadCount(fileId);
            
            return Files.readAllBytes(filePath);
            
        } catch (Exception e) {
            log.error("文件下载失败", e);
            throw new RuntimeException("文件下载失败: " + e.getMessage());
        }
    }
    
    @Override
    public InputStream getFileStream(Long fileId) {
        try {
            FileInfo fileInfo = getById(fileId);
            if (fileInfo == null) {
                throw new IllegalArgumentException("文件不存在");
            }
            
            Path filePath = Paths.get(fileUploadConfig.getPath()).resolve(fileInfo.getFilePath());
            if (!Files.exists(filePath)) {
                throw new IllegalArgumentException("文件不存在");
            }
            
            return Files.newInputStream(filePath);
            
        } catch (Exception e) {
            log.error("获取文件流失败", e);
            throw new RuntimeException("获取文件流失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteFile(Long fileId) {
        try {
            FileInfo fileInfo = getById(fileId);
            if (fileInfo == null) {
                return false;
            }
            
            // 删除物理文件
            Path filePath = Paths.get(fileUploadConfig.getPath()).resolve(fileInfo.getFilePath());
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
            
            // 删除缩略图
            String thumbnailPath = fileInfo.getFilePath().replace(".", "_thumb.");
            Path thumbPath = Paths.get(fileUploadConfig.getPath()).resolve(thumbnailPath);
            if (Files.exists(thumbPath)) {
                Files.delete(thumbPath);
            }
            
            // 软删除记录
            FileInfo updateFile = new FileInfo();
            updateFile.setId(fileId);
            updateFile.setDeleted(1);
            updateFile.setUpdateTime(LocalDateTime.now());
            updateById(updateFile);
            
            return true;
            
        } catch (Exception e) {
            log.error("删除文件失败", e);
            throw new RuntimeException("删除文件失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteFiles(List<Long> fileIds) {
        try {
            for (Long fileId : fileIds) {
                deleteFile(fileId);
            }
            return true;
        } catch (Exception e) {
            log.error("批量删除文件失败", e);
            throw new RuntimeException("批量删除文件失败: " + e.getMessage());
        }
    }
    
    @Override
    public FileInfo getByMd5Hash(String md5Hash) {
        return fileInfoMapper.selectByMd5Hash(md5Hash);
    }
    
    @Override
    public List<FileInfo> getFilesByBusiness(String businessType, Long businessId) {
        return fileInfoMapper.selectByBusiness(businessType, businessId);
    }
    
    @Override
    public List<FileInfo> getFilesByUploader(Long uploaderId) {
        return fileInfoMapper.selectByUploaderId(uploaderId);
    }
    
    @Override
    public IPage<FileInfo> getFilePage(Integer current, Integer size, Map<String, Object> params) {
        Page<FileInfo> page = new Page<>(current, size);
        return fileInfoMapper.selectFileInfoPage(page, params);
    }
    
    @Override
    public Map<String, Object> getFileStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 文件总数
        Long totalFiles = fileInfoMapper.countFiles();
        statistics.put("totalFiles", totalFiles);
        
        // 文件总大小
        Long totalSize = fileInfoMapper.sumFileSize();
        statistics.put("totalSize", totalSize);
        statistics.put("totalSizeFormatted", formatFileSize(totalSize));
        
        return statistics;
    }
    
    @Override
    public List<Map<String, Object>> countFilesByType() {
        return fileInfoMapper.countFilesByType();
    }
    
    @Override
    public List<Map<String, Object>> countFilesByBusinessType() {
        return fileInfoMapper.countFilesByBusinessType();
    }
    
    @Override
    public FileInfo generateThumbnail(Long fileId) {
        try {
            FileInfo fileInfo = getById(fileId);
            if (fileInfo == null || !isImageFile(fileInfo.getFileType())) {
                return null;
            }
            
            Path originalPath = Paths.get(fileUploadConfig.getPath()).resolve(fileInfo.getFilePath());
            if (!Files.exists(originalPath)) {
                return null;
            }
            
            // 读取原图
            BufferedImage originalImage = ImageIO.read(originalPath.toFile());
            if (originalImage == null) {
                return null;
            }
            
            // 计算缩略图尺寸
            int width = fileUploadConfig.getThumbnailWidth();
            int height = fileUploadConfig.getThumbnailHeight();
            
            // 创建缩略图
            BufferedImage thumbnailImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = thumbnailImage.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.drawImage(originalImage, 0, 0, width, height, null);
            g2d.dispose();
            
            // 保存缩略图
            String thumbnailPath = fileInfo.getFilePath().replace(".", "_thumb.");
            Path thumbPath = Paths.get(fileUploadConfig.getPath()).resolve(thumbnailPath);
            ImageIO.write(thumbnailImage, "jpg", thumbPath.toFile());
            
            log.info("缩略图生成成功: {}", thumbnailPath);
            return fileInfo;
            
        } catch (Exception e) {
            log.error("生成缩略图失败", e);
            return null;
        }
    }
    
    @Override
    public FileInfo addWatermark(Long fileId, String watermarkText) {
        // 水印功能实现
        // 这里可以根据需要实现水印添加逻辑
        return getById(fileId);
    }
    
    @Override
    public boolean validateFileType(String fileName, String businessType) {
        String fileExtension = getFileExtension(fileName).toLowerCase();
        return fileUploadConfig.getAllowedTypes().contains(fileExtension);
    }
    
    @Override
    public boolean validateFileSize(Long fileSize, String businessType) {
        long maxSizeBytes = fileUploadConfig.getMaxSize() * 1024 * 1024; // 转换为字节
        return fileSize <= maxSizeBytes;
    }
    
    @Override
    public String getFileUrl(Long fileId) {
        FileInfo fileInfo = getById(fileId);
        return fileInfo != null ? fileInfo.getFileUrl() : null;
    }
    
    @Override
    public String getFileUrl(String filePath) {
        return fileUploadConfig.getUrlPrefix() + "/" + filePath;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cleanupTempFiles() {
        try {
            List<FileInfo> tempFiles = fileInfoMapper.selectTempFiles(fileUploadConfig.getTempFileCleanupHours());
            for (FileInfo tempFile : tempFiles) {
                deleteFile(tempFile.getId());
            }
            log.info("清理临时文件完成，共清理 {} 个文件", tempFiles.size());
            return tempFiles.size();
        } catch (Exception e) {
            log.error("清理临时文件失败", e);
            return 0;
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cleanupOrphanFiles() {
        try {
            List<FileInfo> orphanFiles = fileInfoMapper.selectOrphanFiles(fileUploadConfig.getOrphanFileCleanupDays());
            for (FileInfo orphanFile : orphanFiles) {
                deleteFile(orphanFile.getId());
            }
            log.info("清理孤儿文件完成，共清理 {} 个文件", orphanFiles.size());
            return orphanFiles.size();
        } catch (Exception e) {
            log.error("清理孤儿文件失败", e);
            return 0;
        }
    }
    
    @Override
    public String calculateMd5(MultipartFile file) {
        try {
            return DigestUtils.md5DigestAsHex(file.getInputStream());
        } catch (Exception e) {
            log.error("计算文件MD5失败", e);
            throw new RuntimeException("计算文件MD5失败: " + e.getMessage());
        }
    }
    
    @Override
    public String calculateMd5(InputStream inputStream) {
        try {
            return DigestUtils.md5DigestAsHex(inputStream);
        } catch (Exception e) {
            log.error("计算文件MD5失败", e);
            throw new RuntimeException("计算文件MD5失败: " + e.getMessage());
        }
    }
    
    // 私有辅助方法
    
    private void validateFile(MultipartFile file, String businessType) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        String originalName = file.getOriginalFilename();
        if (!StringUtils.hasText(originalName)) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        
        if (!validateFileType(originalName, businessType)) {
            throw new IllegalArgumentException("不支持的文件类型");
        }
        
        if (!validateFileSize(file.getSize(), businessType)) {
            throw new IllegalArgumentException("文件大小超过限制");
        }
    }
    
    private String getFileExtension(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf(".");
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex + 1).toLowerCase() : "";
    }
    
    private String generateFileName(String fileExtension) {
        return UUID.randomUUID().toString().replace("-", "") + "." + fileExtension;
    }
    
    private String generateFilePath(String fileName, String businessType) {
        return getDatePath() + "/" + businessType + "/" + fileName;
    }
    
    private String getDatePath() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
    }
    
    private boolean isImageFile(String fileExtension) {
        return fileUploadConfig.getImageTypes().contains(fileExtension.toLowerCase());
    }
    
    private String getMimeType(String fileExtension) {
        // 根据文件扩展名返回MIME类型
        Map<String, String> mimeTypes = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "gif", "image/gif",
            "pdf", "application/pdf",
            "doc", "application/msword",
            "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "xls", "application/vnd.ms-excel",
            "xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        );
        return mimeTypes.getOrDefault(fileExtension.toLowerCase(), "application/octet-stream");
    }
    
    private String formatFileSize(Long size) {
        if (size == null || size == 0) {
            return "0 B";
        }
        
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int unitIndex = 0;
        double fileSize = size.doubleValue();
        
        while (fileSize >= 1024 && unitIndex < units.length - 1) {
            fileSize /= 1024;
            unitIndex++;
        }
        
        return String.format("%.2f %s", fileSize, units[unitIndex]);
    }
}

