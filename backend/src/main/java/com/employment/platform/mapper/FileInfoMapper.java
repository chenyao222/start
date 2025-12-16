package com.employment.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.platform.entity.FileInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 文件信息Mapper接口
 */
@Mapper
public interface FileInfoMapper extends BaseMapper<FileInfo> {
    
    /**
     * 根据MD5查询文件
     */
    @Select("SELECT * FROM file_info WHERE md5_hash = #{md5Hash} AND deleted = 0 LIMIT 1")
    FileInfo selectByMd5Hash(@Param("md5Hash") String md5Hash);
    
    /**
     * 根据业务类型和业务ID查询文件
     */
    @Select("SELECT * FROM file_info WHERE business_type = #{businessType} AND business_id = #{businessId} AND deleted = 0")
    List<FileInfo> selectByBusiness(@Param("businessType") String businessType, @Param("businessId") Long businessId);
    
    /**
     * 根据上传者查询文件列表
     */
    @Select("SELECT * FROM file_info WHERE uploader_id = #{uploaderId} AND deleted = 0 ORDER BY create_time DESC")
    List<FileInfo> selectByUploaderId(@Param("uploaderId") Long uploaderId);
    
    /**
     * 分页查询文件列表
     */
    IPage<FileInfo> selectFileInfoPage(Page<FileInfo> page, @Param("params") Map<String, Object> params);
    
    /**
     * 统计文件数量
     */
    @Select("SELECT COUNT(*) FROM file_info WHERE deleted = 0")
    Long countFiles();
    
    /**
     * 根据文件类型统计文件数量
     */
    @Select("SELECT file_type, COUNT(*) as count FROM file_info WHERE deleted = 0 GROUP BY file_type")
    List<Map<String, Object>> countFilesByType();
    
    /**
     * 根据业务类型统计文件数量
     */
    @Select("SELECT business_type, COUNT(*) as count FROM file_info WHERE deleted = 0 GROUP BY business_type")
    List<Map<String, Object>> countFilesByBusinessType();
    
    /**
     * 统计文件总大小
     */
    @Select("SELECT COALESCE(SUM(file_size), 0) FROM file_info WHERE deleted = 0")
    Long sumFileSize();
    
    /**
     * 增加下载次数
     */
    @Update("UPDATE file_info SET download_count = download_count + 1 WHERE id = #{fileId}")
    int incrementDownloadCount(@Param("fileId") Long fileId);
    
    /**
     * 查询临时文件
     */
    @Select("SELECT * FROM file_info WHERE is_temp = 1 AND create_time < DATE_SUB(NOW(), INTERVAL #{hours} HOUR) AND deleted = 0")
    List<FileInfo> selectTempFiles(@Param("hours") Integer hours);
    
    /**
     * 查询孤儿文件（没有关联业务的文件）
     */
    @Select("SELECT * FROM file_info WHERE business_id IS NULL AND is_temp = 0 AND create_time < DATE_SUB(NOW(), INTERVAL #{days} DAY) AND deleted = 0")
    List<FileInfo> selectOrphanFiles(@Param("days") Integer days);
    
    /**
     * 批量删除文件
     */
    int batchDeleteFiles(@Param("fileIds") List<Long> fileIds);
    
    /**
     * 根据条件搜索文件
     */
    List<FileInfo> searchFiles(@Param("params") Map<String, Object> params);
}

