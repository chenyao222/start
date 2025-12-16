package com.employment.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.platform.entity.JobApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 岗位申请记录Mapper接口
 */
@Mapper
public interface JobApplicationMapper extends BaseMapper<JobApplication> {
    
    /**
     * 根据学生ID查询申请记录
     */
    @Select("SELECT ja.*, jp.position_name, ci.company_name FROM job_applications ja " +
            "LEFT JOIN job_positions jp ON ja.position_id = jp.id " +
            "LEFT JOIN company_info ci ON jp.company_id = ci.id " +
            "WHERE ja.student_id = #{studentId} AND ja.deleted = 0 ORDER BY ja.create_time DESC")
    List<JobApplication> selectByStudentId(@Param("studentId") Long studentId);
    
    /**
     * 根据岗位ID查询申请记录
     */
    @Select("SELECT ja.*, si.real_name, si.student_no FROM job_applications ja " +
            "LEFT JOIN student_info si ON ja.student_id = si.id " +
            "WHERE ja.position_id = #{positionId} AND ja.deleted = 0 ORDER BY ja.create_time DESC")
    List<JobApplication> selectByPositionId(@Param("positionId") Long positionId);
    
    /**
     * 根据企业ID查询申请记录
     */
    List<JobApplication> selectByCompanyId(@Param("companyId") Long companyId, @Param("params") Map<String, Object> params);
    
    /**
     * 分页查询申请记录
     */
    IPage<JobApplication> selectJobApplicationPage(Page<JobApplication> page, @Param("params") Map<String, Object> params);
    
    /**
     * 检查是否已申请
     */
    @Select("SELECT COUNT(*) FROM job_applications WHERE student_id = #{studentId} AND position_id = #{positionId} AND deleted = 0")
    int checkApplicationExists(@Param("studentId") Long studentId, @Param("positionId") Long positionId);
    
    /**
     * 统计申请记录数量
     */
    @Select("SELECT COUNT(*) FROM job_applications WHERE deleted = 0")
    Long countJobApplications();
    
    /**
     * 根据状态统计申请记录数量
     */
    @Select("SELECT application_status, COUNT(*) as count FROM job_applications WHERE deleted = 0 GROUP BY application_status")
    List<Map<String, Object>> countJobApplicationsByStatus();
    
    /**
     * 根据学生统计申请记录数量
     */
    @Select("SELECT COUNT(*) FROM job_applications WHERE student_id = #{studentId} AND deleted = 0")
    Long countByStudentId(@Param("studentId") Long studentId);
    
    /**
     * 根据企业统计申请记录数量
     */
    Long countByCompanyId(@Param("companyId") Long companyId);
    
    /**
     * 统计就业情况
     */
    List<Map<String, Object>> countEmploymentStatistics();
    
    /**
     * 根据时间段统计申请数量
     */
    List<Map<String, Object>> countApplicationsByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    /**
     * 查询申请详情（包含学生、岗位、企业信息）
     */
    Map<String, Object> selectApplicationDetail(@Param("applicationId") Long applicationId);
    
    /**
     * 批量更新申请状态
     */
    int batchUpdateStatus(@Param("applicationIds") List<Long> applicationIds,
                         @Param("status") Integer status,
                         @Param("handlerId") Long handlerId);
}

