package com.employment.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.employment.platform.entity.Company;

import java.util.List;
import java.util.Map;

/**
 * 企业信息服务接口
 */
public interface CompanyService extends IService<Company> {
    
    /**
     * 根据用户ID查询企业信息
     */
    Company getByUserId(Long userId);
    
    /**
     * 根据企业名称查询企业信息
     */
    Company getByCompanyName(String companyName);
    
    /**
     * 分页查询企业列表
     */
    IPage<Company> getCompanyPage(Integer current, Integer size, Map<String, Object> params);
    
    /**
     * 创建企业信息
     */
    boolean createCompany(Company company);
    
    /**
     * 更新企业信息
     */
    boolean updateCompany(Company company);
    
    /**
     * 删除企业信息
     */
    boolean deleteCompany(Long companyId);
    
    /**
     * 批量删除企业信息
     */
    boolean batchDeleteCompanies(List<Long> companyIds);
    
    /**
     * 审核企业
     */
    boolean auditCompany(Long companyId, Integer auditStatus, String auditRemark, Long auditorId);
    
    /**
     * 批量审核企业
     */
    boolean batchAuditCompanies(List<Long> companyIds, Integer auditStatus, String auditRemark, Long auditorId);
    
    /**
     * 启用/禁用企业账户
     */
    boolean toggleStatus(Long companyId, Integer status);
    
    /**
     * 获取企业统计信息
     */
    Map<String, Object> getCompanyStatistics();
    
    /**
     * 根据审核状态统计企业数量
     */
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
    List<Company> getPendingAuditCompanies();
    
    /**
     * 导出企业信息
     */
    List<Company> exportCompanies(Map<String, Object> params);
    
    /**
     * 根据条件搜索企业
     */
    List<Company> searchCompanies(Map<String, Object> params);
}

