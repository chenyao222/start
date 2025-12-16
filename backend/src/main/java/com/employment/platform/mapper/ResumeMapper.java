package com.employment.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.platform.entity.Resume;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 简历信息Mapper接口
 */
@Mapper
public interface ResumeMapper extends BaseMapper<Resume> {
    
    /**
     * 根据学生ID查询简历列表
     */
    @Select("SELECT * FROM resumes WHERE student_id = #{studentId} AND deleted = 0 ORDER BY is_default DESC, create_time DESC")
    List<Resume> selectByStudentId(@Param("studentId") Long studentId);
    
    /**
     * 根据学生ID查询默认简历
     */
    @Select("SELECT * FROM resumes WHERE student_id = #{studentId} AND is_default = 1 AND deleted = 0")
    Resume selectDefaultByStudentId(@Param("studentId") Long studentId);
    
    /**
     * 分页查询简历列表
     */
    IPage<Resume> selectResumePage(Page<Resume> page, @Param("params") Map<String, Object> params);
    
    /**
     * 统计简历数量
     */
    @Select("SELECT COUNT(*) FROM resumes WHERE deleted = 0")
    Long countResumes();
    
    /**
     * 根据状态统计简历数量
     */
    @Select("SELECT status, COUNT(*) as count FROM resumes WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> countResumesByStatus();
    
    /**
     * 设置默认简历
     */
    @Update("UPDATE resumes SET is_default = CASE WHEN id = #{resumeId} THEN 1 ELSE 0 END " +
            "WHERE student_id = #{studentId}")
    int setDefaultResume(@Param("studentId") Long studentId, @Param("resumeId") Long resumeId);
    
    /**
     * 增加浏览次数
     */
    @Update("UPDATE resumes SET view_count = view_count + 1 WHERE id = #{resumeId}")
    int incrementViewCount(@Param("resumeId") Long resumeId);
    
    /**
     * 增加下载次数
     */
    @Update("UPDATE resumes SET download_count = download_count + 1 WHERE id = #{resumeId}")
    int incrementDownloadCount(@Param("resumeId") Long resumeId);
    
    /**
     * 根据技能标签搜索简历
     */
    List<Resume> searchResumesBySkills(@Param("skills") List<String> skills);
    
    /**
     * 根据条件搜索简历
     */
    List<Resume> searchResumes(@Param("params") Map<String, Object> params);
    
    /**
     * 查询简历详情（包含学生信息）
     */
    Map<String, Object> selectResumeWithStudentInfo(@Param("resumeId") Long resumeId);
}

