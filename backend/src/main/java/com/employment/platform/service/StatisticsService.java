package com.employment.platform.service;

import java.util.List;
import java.util.Map;

/**
 * 数据统计服务接口
 */
public interface StatisticsService {
    
    /**
     * 获取系统概览统计
     */
    Map<String, Object> getSystemOverview();
    
    /**
     * 获取用户统计数据
     */
    Map<String, Object> getUserStatistics();
    
    /**
     * 获取岗位统计数据
     */
    Map<String, Object> getJobStatistics();
    
    /**
     * 获取申请统计数据
     */
    Map<String, Object> getApplicationStatistics();
    
    /**
     * 获取就业统计数据
     */
    Map<String, Object> getEmploymentStatistics();
    
    /**
     * 获取用户增长趋势
     */
    List<Map<String, Object>> getUserGrowthTrend(Integer days);
    
    /**
     * 获取岗位发布趋势
     */
    List<Map<String, Object>> getJobPublishTrend(Integer days);
    
    /**
     * 获取申请提交趋势
     */
    List<Map<String, Object>> getApplicationTrend(Integer days);
    
    /**
     * 获取用户类型分布
     */
    List<Map<String, Object>> getUserTypeDistribution();
    
    /**
     * 获取岗位类型分布
     */
    List<Map<String, Object>> getJobTypeDistribution();
    
    /**
     * 获取行业分布统计
     */
    List<Map<String, Object>> getIndustryDistribution();
    
    /**
     * 获取地区分布统计
     */
    List<Map<String, Object>> getLocationDistribution();
    
    /**
     * 获取薪资分布统计
     */
    List<Map<String, Object>> getSalaryDistribution();
    
    /**
     * 获取学历要求分布
     */
    List<Map<String, Object>> getEducationDistribution();
    
    /**
     * 获取申请状态分布
     */
    List<Map<String, Object>> getApplicationStatusDistribution();
    
    /**
     * 获取就业率统计
     */
    Map<String, Object> getEmploymentRateStatistics();
    
    /**
     * 获取专业就业统计
     */
    List<Map<String, Object>> getMajorEmploymentStatistics();
    
    /**
     * 获取企业招聘统计
     */
    List<Map<String, Object>> getCompanyRecruitmentStatistics();
    
    /**
     * 获取热门岗位统计
     */
    List<Map<String, Object>> getHotJobStatistics(Integer limit);
    
    /**
     * 获取活跃企业统计
     */
    List<Map<String, Object>> getActiveCompanyStatistics(Integer limit);
    
    /**
     * 获取系统活跃度统计
     */
    Map<String, Object> getSystemActivityStatistics();
    
    /**
     * 获取文件统计数据
     */
    Map<String, Object> getFileStatistics();
    
    /**
     * 获取操作日志统计
     */
    Map<String, Object> getOperationLogStatistics();
    
    /**
     * 获取实时数据统计
     */
    Map<String, Object> getRealTimeStatistics();
    
    /**
     * 获取月度统计报告
     */
    Map<String, Object> getMonthlyReport(String month);
    
    /**
     * 获取年度统计报告
     */
    Map<String, Object> getAnnualReport(String year);
    
    /**
     * 导出统计报告
     */
    byte[] exportStatisticsReport(Map<String, Object> params);
}

