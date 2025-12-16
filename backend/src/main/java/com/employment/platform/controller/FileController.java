package com.employment.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.employment.platform.common.Result;
import com.employment.platform.entity.FileInfo;
import com.employment.platform.service.FileService;
import com.employment.platform.utils.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文件上传控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "文件管理", description = "文件上传下载相关接口")
public class FileController {
    
    private final FileService fileService;
    private final JwtUtils jwtUtils;
    
    @PostMapping("/upload")
    @Operation(summary = "通用文件上传")
    public Result<FileInfo> uploadFile(
            @Parameter(description = "文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "业务类型") @RequestParam(value = "businessType", required = false) String businessType,
            @Parameter(description = "业务ID") @RequestParam(value = "businessId", required = false) Long businessId,
            HttpServletRequest request) {
        
        try {
            Long uploaderId = getCurrentUserId(request);
            FileInfo fileInfo = fileService.uploadFile(file, businessType, businessId, uploaderId);
            return Result.success(fileInfo);
        } catch (Exception e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/upload/avatar")
    @Operation(summary = "上传头像")
    public Result<FileInfo> uploadAvatar(
            @Parameter(description = "头像文件") @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        
        try {
            Long userId = getCurrentUserId(request);
            FileInfo fileInfo = fileService.uploadAvatar(file, userId);
            return Result.success(fileInfo);
        } catch (Exception e) {
            log.error("头像上传失败", e);
            return Result.error("头像上传失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/upload/resume")
    @Operation(summary = "上传简历")
    public Result<FileInfo> uploadResume(
            @Parameter(description = "简历文件") @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        
        try {
            Long studentId = getCurrentUserId(request);
            FileInfo fileInfo = fileService.uploadResume(file, studentId);
            return Result.success(fileInfo);
        } catch (Exception e) {
            log.error("简历上传失败", e);
            return Result.error("简历上传失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/upload/license")
    @Operation(summary = "上传营业执照")
    public Result<FileInfo> uploadBusinessLicense(
            @Parameter(description = "营业执照文件") @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        
        try {
            Long companyId = getCurrentUserId(request);
            FileInfo fileInfo = fileService.uploadBusinessLicense(file, companyId);
            return Result.success(fileInfo);
        } catch (Exception e) {
            log.error("营业执照上传失败", e);
            return Result.error("营业执照上传失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/upload/announcement")
    @Operation(summary = "上传公告附件")
    public Result<FileInfo> uploadAnnouncementAttachment(
            @Parameter(description = "附件文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "公告ID") @RequestParam("announcementId") Long announcementId,
            HttpServletRequest request) {
        
        try {
            Long uploaderId = getCurrentUserId(request);
            FileInfo fileInfo = fileService.uploadAnnouncementAttachment(file, announcementId, uploaderId);
            return Result.success(fileInfo);
        } catch (Exception e) {
            log.error("公告附件上传失败", e);
            return Result.error("公告附件上传失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/download/{fileId}")
    @Operation(summary = "下载文件")
    public ResponseEntity<InputStreamResource> downloadFile(
            @Parameter(description = "文件ID") @PathVariable Long fileId) {
        
        try {
            FileInfo fileInfo = fileService.getById(fileId);
            if (fileInfo == null) {
                return ResponseEntity.notFound().build();
            }
            
            InputStream inputStream = fileService.getFileStream(fileId);
            InputStreamResource resource = new InputStreamResource(inputStream);
            
            String encodedFileName = URLEncoder.encode(fileInfo.getOriginalName(), StandardCharsets.UTF_8);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName)
                    .header(HttpHeaders.CONTENT_TYPE, fileInfo.getMimeType())
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(fileInfo.getFileSize()))
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("文件下载失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/view/{fileId}")
    @Operation(summary = "在线预览文件")
    public ResponseEntity<InputStreamResource> viewFile(
            @Parameter(description = "文件ID") @PathVariable Long fileId) {
        
        try {
            FileInfo fileInfo = fileService.getById(fileId);
            if (fileInfo == null) {
                return ResponseEntity.notFound().build();
            }
            
            InputStream inputStream = fileService.getFileStream(fileId);
            InputStreamResource resource = new InputStreamResource(inputStream);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, fileInfo.getMimeType())
                    .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(fileInfo.getFileSize()))
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("文件预览失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @DeleteMapping("/{fileId}")
    @Operation(summary = "删除文件")
    public Result<Boolean> deleteFile(
            @Parameter(description = "文件ID") @PathVariable Long fileId) {
        
        try {
            boolean success = fileService.deleteFile(fileId);
            return Result.success(success);
        } catch (Exception e) {
            log.error("文件删除失败", e);
            return Result.error("文件删除失败: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除文件")
    public Result<Boolean> batchDeleteFiles(
            @Parameter(description = "文件ID列表") @RequestBody List<Long> fileIds) {
        
        try {
            boolean success = fileService.batchDeleteFiles(fileIds);
            return Result.success(success);
        } catch (Exception e) {
            log.error("批量删除文件失败", e);
            return Result.error("批量删除文件失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/info/{fileId}")
    @Operation(summary = "获取文件信息")
    public Result<FileInfo> getFileInfo(
            @Parameter(description = "文件ID") @PathVariable Long fileId) {
        
        try {
            FileInfo fileInfo = fileService.getById(fileId);
            return Result.success(fileInfo);
        } catch (Exception e) {
            log.error("获取文件信息失败", e);
            return Result.error("获取文件信息失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/list")
    @Operation(summary = "分页查询文件列表")
    public Result<IPage<FileInfo>> getFileList(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "业务类型") @RequestParam(required = false) String businessType,
            @Parameter(description = "业务ID") @RequestParam(required = false) Long businessId,
            @Parameter(description = "文件类型") @RequestParam(required = false) String fileType,
            @Parameter(description = "上传者ID") @RequestParam(required = false) Long uploaderId) {
        
        try {
            Map<String, Object> params = new HashMap<>();
            if (businessType != null) params.put("businessType", businessType);
            if (businessId != null) params.put("businessId", businessId);
            if (fileType != null) params.put("fileType", fileType);
            if (uploaderId != null) params.put("uploaderId", uploaderId);
            
            IPage<FileInfo> filePage = fileService.getFilePage(current, size, params);
            return Result.success(filePage);
        } catch (Exception e) {
            log.error("查询文件列表失败", e);
            return Result.error("查询文件列表失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/business/{businessType}/{businessId}")
    @Operation(summary = "根据业务查询文件列表")
    public Result<List<FileInfo>> getFilesByBusiness(
            @Parameter(description = "业务类型") @PathVariable String businessType,
            @Parameter(description = "业务ID") @PathVariable Long businessId) {
        
        try {
            List<FileInfo> files = fileService.getFilesByBusiness(businessType, businessId);
            return Result.success(files);
        } catch (Exception e) {
            log.error("查询业务文件失败", e);
            return Result.error("查询业务文件失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/my")
    @Operation(summary = "查询我的文件")
    public Result<List<FileInfo>> getMyFiles(HttpServletRequest request) {
        try {
            Long uploaderId = getCurrentUserId(request);
            List<FileInfo> files = fileService.getFilesByUploader(uploaderId);
            return Result.success(files);
        } catch (Exception e) {
            log.error("查询我的文件失败", e);
            return Result.error("查询我的文件失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "获取文件统计信息")
    public Result<Map<String, Object>> getFileStatistics() {
        try {
            Map<String, Object> statistics = fileService.getFileStatistics();
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("获取文件统计失败", e);
            return Result.error("获取文件统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/statistics/type")
    @Operation(summary = "按文件类型统计")
    public Result<List<Map<String, Object>>> countFilesByType() {
        try {
            List<Map<String, Object>> statistics = fileService.countFilesByType();
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("按文件类型统计失败", e);
            return Result.error("按文件类型统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/statistics/business")
    @Operation(summary = "按业务类型统计")
    public Result<List<Map<String, Object>>> countFilesByBusinessType() {
        try {
            List<Map<String, Object>> statistics = fileService.countFilesByBusinessType();
            return Result.success(statistics);
        } catch (Exception e) {
            log.error("按业务类型统计失败", e);
            return Result.error("按业务类型统计失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/cleanup/temp")
    @Operation(summary = "清理临时文件")
    public Result<Integer> cleanupTempFiles() {
        try {
            int count = fileService.cleanupTempFiles();
            return Result.success(count);
        } catch (Exception e) {
            log.error("清理临时文件失败", e);
            return Result.error("清理临时文件失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/cleanup/orphan")
    @Operation(summary = "清理孤儿文件")
    public Result<Integer> cleanupOrphanFiles() {
        try {
            int count = fileService.cleanupOrphanFiles();
            return Result.success(count);
        } catch (Exception e) {
            log.error("清理孤儿文件失败", e);
            return Result.error("清理孤儿文件失败: " + e.getMessage());
        }
    }
    
    /**
     * 从请求中获取当前用户ID
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            return jwtUtils.getUserIdFromToken(token);
        }
        throw new RuntimeException("未找到有效的用户令牌");
    }
}

