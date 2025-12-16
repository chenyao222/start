package com.employment.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.platform.entity.SystemAnnouncement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 系统公告Mapper接口
 */
@Mapper
public interface SystemAnnouncementMapper extends BaseMapper<SystemAnnouncement> {
    
    /**
     * 分页查询公告列表
     */
    IPage<SystemAnnouncement> selectAnnouncementPage(Page<SystemAnnouncement> page, @Param("params") Map<String, Object> params);
    
    /**
     * 根据目标用户类型查询公告
     */
    @Select("SELECT * FROM system_announcements WHERE (target_type = 0 OR target_type = #{userType}) " +
            "AND status = 1 AND (expire_time IS NULL OR expire_time > NOW()) " +
            "AND deleted = 0 ORDER BY priority_level DESC, publish_time DESC")
    List<SystemAnnouncement> selectByTargetType(@Param("userType") Integer userType);
    
    /**
     * 查询最新公告
     */
    @Select("SELECT * FROM system_announcements WHERE status = 1 " +
            "AND (expire_time IS NULL OR expire_time > NOW()) " +
            "AND deleted = 0 ORDER BY priority_level DESC, publish_time DESC LIMIT #{limit}")
    List<SystemAnnouncement> selectLatestAnnouncements(@Param("limit") Integer limit);
    
    /**
     * 统计公告数量
     */
    @Select("SELECT COUNT(*) FROM system_announcements WHERE deleted = 0")
    Long countAnnouncements();
    
    /**
     * 根据状态统计公告数量
     */
    @Select("SELECT status, COUNT(*) as count FROM system_announcements WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> countAnnouncementsByStatus();
    
    /**
     * 根据类型统计公告数量
     */
    @Select("SELECT announcement_type, COUNT(*) as count FROM system_announcements WHERE deleted = 0 GROUP BY announcement_type")
    List<Map<String, Object>> countAnnouncementsByType();
    
    /**
     * 增加阅读次数
     */
    @Update("UPDATE system_announcements SET read_count = read_count + 1 WHERE id = #{announcementId}")
    int incrementReadCount(@Param("announcementId") Long announcementId);
    
    /**
     * 批量发布公告
     */
    @Update("UPDATE system_announcements SET status = 1, publish_time = NOW() WHERE id IN " +
            "<foreach collection='announcementIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>")
    int batchPublish(@Param("announcementIds") List<Long> announcementIds);
    
    /**
     * 批量下线公告
     */
    @Update("UPDATE system_announcements SET status = 2 WHERE id IN " +
            "<foreach collection='announcementIds' item='id' open='(' separator=',' close=')'>#{id}</foreach>")
    int batchOffline(@Param("announcementIds") List<Long> announcementIds);
    
    /**
     * 查询过期公告
     */
    @Select("SELECT * FROM system_announcements WHERE expire_time < NOW() AND status = 1 AND deleted = 0")
    List<SystemAnnouncement> selectExpiredAnnouncements();
}

