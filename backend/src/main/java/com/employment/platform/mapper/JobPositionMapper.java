package com.employment.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.platform.entity.JobPosition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 岗位信息Mapper接口
 */
@Mapper
public interface JobPositionMapper extends BaseMapper<JobPosition> {
    
    /**
     * 分页查询岗位列表
     */
    IPage<JobPosition> selectJobPositionPage(Page<JobPosition> page, @Param("params") Map<String, Object> params);
    
    /**
     * 根据企业ID查询岗位列表
     */
    @Select("SELECT * FROM job_positions WHERE company_id = #{companyId} AND deleted = 0 ORDER BY create_time DESC")
    List<JobPosition> selectByCompanyId(@Param("companyId") Long companyId);
    
    /**
     * 统计岗位数量
     */
    @Select("SELECT COUNT(*) FROM job_positions WHERE deleted = 0")
    Long countJobPositions();
    
    /**
     * 根据状态统计岗位数量
     */
    @Select("SELECT status, COUNT(*) as count FROM job_positions WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> countJobPositionsByStatus();
    
    /**
     * 根据审核状态统计岗位数量
     */
    @Select("SELECT audit_status, COUNT(*) as count FROM job_positions WHERE deleted = 0 GROUP BY audit_status")
    List<Map<String, Object>> countJobPositionsByAuditStatus();
    
    /**
     * 根据岗位类型统计岗位数量
     */
    List<Map<String, Object>> countJobPositionsByType();
    
    /**
     * 根据工作地点统计岗位数量
     */
    List<Map<String, Object>> countJobPositionsByLocation();
    
    /**
     * 查询热门岗位
     */
    List<JobPosition> selectHotJobPositions(@Param("limit") Integer limit);
    
    /**
     * 查询推荐岗位
     */
    List<JobPosition> selectRecommendedJobPositions(@Param("studentId") Long studentId, @Param("limit") Integer limit);
    
    /**
     * 查询待审核岗位列表
     */
    @Select("SELECT jp.*, ci.company_name FROM job_positions jp " +
            "LEFT JOIN company_info ci ON jp.company_id = ci.id " +
            "WHERE jp.audit_status = 0 AND jp.deleted = 0 ORDER BY jp.create_time DESC")
    List<JobPosition> selectPendingAuditJobPositions();
    
    /**
     * 批量审核岗位
     */
    int batchAuditJobPositions(@Param("positionIds") List<Long> positionIds,
                              @Param("auditStatus") Integer auditStatus,
                              @Param("auditRemark") String auditRemark,
                              @Param("auditorId") Long auditorId);
    
    /**
     * 更新岗位审核状态
     */
    @Update("UPDATE job_positions SET audit_status = #{auditStatus}, audit_remark = #{auditRemark}, " +
            "auditor_id = #{auditorId}, audit_time = NOW() WHERE id = #{positionId}")
    int updateAuditStatus(@Param("positionId") Long positionId,
                         @Param("auditStatus") Integer auditStatus,
                         @Param("auditRemark") String auditRemark,
                         @Param("auditorId") Long auditorId);
    
    /**
     * 增加浏览次数
     */
    @Update("UPDATE job_positions SET view_count = view_count + 1 WHERE id = #{positionId}")
    int incrementViewCount(@Param("positionId") Long positionId);
    
    /**
     * 增加申请次数
     */
    @Update("UPDATE job_positions SET application_count = application_count + 1 WHERE id = #{positionId}")
    int incrementApplicationCount(@Param("positionId") Long positionId);
    
    /**
     * 根据条件搜索岗位
     */
    List<JobPosition> searchJobPositions(@Param("params") Map<String, Object> params);
    
    /**
     * 根据状态统计岗位数量
     */
    @Select("SELECT status, COUNT(*) as count FROM job_position WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> countJobPositionsByStatus();
    
    /**
     * 根据类型统计岗位数量
     */
    @Select("SELECT job_type, COUNT(*) as count FROM job_position WHERE deleted = 0 GROUP BY job_type")
    List<Map<String, Object>> countJobPositionsByType();
    
    /**
     * 根据地区统计岗位数量
     */
    @Select("SELECT work_location, COUNT(*) as count FROM job_position WHERE deleted = 0 GROUP BY work_location")
    List<Map<String, Object>> countJobPositionsByLocation();
    
    /**
     * 查询热门岗位
     */
    @Select("SELECT * FROM job_position WHERE deleted = 0 ORDER BY view_count DESC, application_count DESC LIMIT #{limit}")
    List<JobPosition> selectHotJobPositions(@Param("limit") Integer limit);
}
