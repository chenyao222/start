package com.employment.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.employment.platform.entity.Company;
import com.employment.platform.mapper.CompanyMapper;
import com.employment.platform.service.CompanyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 企业信息服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyServiceImpl extends ServiceImpl<CompanyMapper, Company> implements CompanyService {
    
    private final CompanyMapper companyMapper;
    
    @Override
    public Company getByUserId(Long userId) {
        return companyMapper.selectByUserId(userId);
    }
    
    @Override
    public Company getByCompanyName(String companyName) {
        return companyMapper.selectByCompanyName(companyName);
    }
    
    @Override
    public IPage<Company> getCompanyPage(Integer current, Integer size, Map<String, Object> params) {
        Page<Company> page = new Page<>(current, size);
        return companyMapper.selectCompanyPage(page, params);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createCompany(Company company) {
        try {
            company.setCreateTime(LocalDateTime.now());
            company.setUpdateTime(LocalDateTime.now());
            company.setDeleted(0);
            if (company.getStatus() == null) {
                company.setStatus(1); // 默认启用
            }
            if (company.getAuditStatus() == null) {
                company.setAuditStatus(0); // 默认待审核
            }
            return save(company);
        } catch (Exception e) {
            log.error("创建企业信息失败", e);
            throw new RuntimeException("创建企业信息失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCompany(Company company) {
        try {
            company.setUpdateTime(LocalDateTime.now());
            return updateById(company);
        } catch (Exception e) {
            log.error("更新企业信息失败", e);
            throw new RuntimeException("更新企业信息失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCompany(Long companyId) {
        try {
            Company company = new Company();
            company.setId(companyId);
            company.setDeleted(1);
            company.setUpdateTime(LocalDateTime.now());
            return updateById(company);
        } catch (Exception e) {
            log.error("删除企业信息失败", e);
            throw new RuntimeException("删除企业信息失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteCompanies(List<Long> companyIds) {
        try {
            for (Long companyId : companyIds) {
                deleteCompany(companyId);
            }
            return true;
        } catch (Exception e) {
            log.error("批量删除企业信息失败", e);
            throw new RuntimeException("批量删除企业信息失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean auditCompany(Long companyId, Integer auditStatus, String auditRemark, Long auditorId) {
        try {
            return companyMapper.updateAuditStatus(companyId, auditStatus, auditRemark, auditorId) > 0;
        } catch (Exception e) {
            log.error("审核企业失败", e);
            throw new RuntimeException("审核企业失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchAuditCompanies(List<Long> companyIds, Integer auditStatus, String auditRemark, Long auditorId) {
        try {
            return companyMapper.batchAuditCompanies(companyIds, auditStatus, auditRemark, auditorId) > 0;
        } catch (Exception e) {
            log.error("批量审核企业失败", e);
            throw new RuntimeException("批量审核企业失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleStatus(Long companyId, Integer status) {
        try {
            Company company = new Company();
            company.setId(companyId);
            company.setStatus(status);
            company.setUpdateTime(LocalDateTime.now());
            return updateById(company);
        } catch (Exception e) {
            log.error("切换企业状态失败", e);
            throw new RuntimeException("切换企业状态失败: " + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getCompanyStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总企业数
        Long totalCompanies = companyMapper.countCompanies();
        statistics.put("totalCompanies", totalCompanies);
        
        // 已审核通过企业数
        LambdaQueryWrapper<Company> approvedWrapper = new LambdaQueryWrapper<>();
        approvedWrapper.eq(Company::getAuditStatus, 1).eq(Company::getDeleted, 0);
        Long approvedCompanies = count(approvedWrapper);
        statistics.put("approvedCompanies", approvedCompanies);
        
        // 待审核企业数
        LambdaQueryWrapper<Company> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Company::getAuditStatus, 0).eq(Company::getDeleted, 0);
        Long pendingCompanies = count(pendingWrapper);
        statistics.put("pendingCompanies", pendingCompanies);
        
        // 审核拒绝企业数
        LambdaQueryWrapper<Company> rejectedWrapper = new LambdaQueryWrapper<>();
        rejectedWrapper.eq(Company::getAuditStatus, 2).eq(Company::getDeleted, 0);
        Long rejectedCompanies = count(rejectedWrapper);
        statistics.put("rejectedCompanies", rejectedCompanies);
        
        // 启用企业数
        LambdaQueryWrapper<Company> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.eq(Company::getStatus, 1).eq(Company::getDeleted, 0);
        Long activeCompanies = count(activeWrapper);
        statistics.put("activeCompanies", activeCompanies);
        
        return statistics;
    }
    
    @Override
    public List<Map<String, Object>> countCompaniesByAuditStatus() {
        return companyMapper.countCompaniesByAuditStatus();
    }
    
    @Override
    public List<Map<String, Object>> countCompaniesByIndustry() {
        return companyMapper.countCompaniesByIndustry();
    }
    
    @Override
    public List<Map<String, Object>> countCompaniesBySize() {
        return companyMapper.countCompaniesBySize();
    }
    
    @Override
    public List<Company> getPendingAuditCompanies() {
        return companyMapper.selectPendingAuditCompanies();
    }
    
    @Override
    public List<Company> exportCompanies(Map<String, Object> params) {
        return companyMapper.selectCompaniesByCondition(params);
    }
    
    @Override
    public List<Company> searchCompanies(Map<String, Object> params) {
        return companyMapper.selectCompaniesByCondition(params);
    }
}

