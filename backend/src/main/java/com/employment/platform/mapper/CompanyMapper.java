package com.employment.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.platform.entity.Company;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 企业信息Mapper接口
 */
@Mapper
public interface CompanyMapper extends BaseMapper<Company> {
    
    /**
     * 根据用户ID查询企业信息
     */
    @Select("SELECT * FROM company_info WHERE user_id = #{userId} AND deleted = 0")
    Company selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据企业名称查询企业信息
     */
    @Select("SELECT * FROM company_info WHERE company_name = #{companyName} AND deleted = 0")
    Company selectByCompanyName(@Param("companyName") String companyName);
    
    /**
     * 分页查询企业列表
     */
    IPage<Company> selectCompanyPage(Page<Company> page, @Param("params") Map<String, Object> params);
    
    /**
     * 统计企业数量
     */
    @Select("SELECT COUNT(*) FROM company_info WHERE deleted = 0")
    Long countCompanies();
    
    /**
     * 根据审核状态统计企业数量
     */
    @Select("SELECT audit_status, COUNT(*) as count FROM company_info WHERE deleted = 0 GROUP BY audit_status")
    List<Map<String, Object>> countCompaniesByAuditStatus();
    
    /**
     * 根据行业统计企业数量
     */
    List<Map<String, Object>> countCompaniesByIndustry();
    
    /**
     * 根据企业规模统计企业数量
     */
    List<Map<String, Object>> countCompaniesBySize();
    
    /**
     * 查询待审核企业列表
     */
    @Select("SELECT * FROM company_info WHERE audit_status = 0 AND deleted = 0 ORDER BY create_time DESC")
    List<Company> selectPendingAuditCompanies();
    
    /**
     * 批量审核企业
     */
    int batchAuditCompanies(@Param("companyIds") List<Long> companyIds, 
                           @Param("auditStatus") Integer auditStatus,
                           @Param("auditRemark") String auditRemark,
                           @Param("auditorId") Long auditorId);
    
    /**
     * 更新企业审核状态
     */
    @Update("UPDATE company_info SET audit_status = #{auditStatus}, audit_remark = #{auditRemark}, " +
            "auditor_id = #{auditorId}, audit_time = NOW() WHERE id = #{companyId}")
    int updateAuditStatus(@Param("companyId") Long companyId,
                         @Param("auditStatus") Integer auditStatus,
                         @Param("auditRemark") String auditRemark,
                         @Param("auditorId") Long auditorId);
    
    /**
     * 根据条件查询企业信息
     */
    List<Company> selectCompaniesByCondition(@Param("params") Map<String, Object> params);
    
    /**
     * 根据行业统计企业数量
     */
    @Select("SELECT industry, COUNT(*) as count FROM company_info WHERE deleted = 0 GROUP BY industry")
    List<Map<String, Object>> countCompaniesByIndustry();
}
