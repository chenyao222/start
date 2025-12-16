package com.employment.platform.controller;

import com.employment.platform.common.Result;
import com.employment.platform.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 数据统计控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@Tag(name = "数据统计", description = "数据统计分析相关接口")
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    @GetMapping("/overview")
    @Operation(summary = "获取系统概览统计")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<Map<String, Object>> getSystemOverview() {
        try {
            Map<String, Object> overview = statisticsService.getSystemOverview();
            return Result.success(overview);
        } catch (Exception e) {
            log.error("获取系统概览统计失败", e);
            return Result.error("获取系统概览统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/users")
    @Operation(summary = "获取用户统计数据")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<Map<String, Object>> getUserStatistics() {
        try {
            Map<String, Object> userStats = statisticsService.getUserStatistics();
            return Result.success(userStats);
        } catch (Exception e) {
            log.error("获取用户统计失败", e);
            return Result.error("获取用户统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/jobs")
    @Operation(summary = "获取岗位统计数据")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<Map<String, Object>> getJobStatistics() {
        try {
            Map<String, Object> jobStats = statisticsService.getJobStatistics();
            return Result.success(jobStats);
        } catch (Exception e) {
            log.error("获取岗位统计失败", e);
            return Result.error("获取岗位统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/applications")
    @Operation(summary = "获取申请统计数据")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<Map<String, Object>> getApplicationStatistics() {
        try {
            Map<String, Object> appStats = statisticsService.getApplicationStatistics();
            return Result.success(appStats);
        } catch (Exception e) {
            log.error("获取申请统计失败", e);
            return Result.error("获取申请统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/employment")
    @Operation(summary = "获取就业统计数据")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<Map<String, Object>> getEmploymentStatistics() {
        try {
            Map<String, Object> empStats = statisticsService.getEmploymentStatistics();
            return Result.success(empStats);
        } catch (Exception e) {
            log.error("获取就业统计失败", e);
            return Result.error("获取就业统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/trends/users")
    @Operation(summary = "获取用户增长趋势")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<List<Map<String, Object>>> getUserGrowthTrend(
            @Parameter(description = "天数") @RequestParam(defaultValue = "30") Integer days) {
        try {
            List<Map<String, Object>> trend = statisticsService.getUserGrowthTrend(days);
            return Result.success(trend);
        } catch (Exception e) {
            log.error("获取用户增长趋势失败", e);
            return Result.error("获取用户增长趋势失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/trends/jobs")
    @Operation(summary = "获取岗位发布趋势")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<List<Map<String, Object>>> getJobPublishTrend(
            @Parameter(description = "天数") @RequestParam(defaultValue = "30") Integer days) {
        try {
            List<Map<String, Object>> trend = statisticsService.getJobPublishTrend(days);
            return Result.success(trend);
        } catch (Exception e) {
            log.error("获取岗位发布趋势失败", e);
            return Result.error("获取岗位发布趋势失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/trends/applications")
    @Operation(summary = "获取申请提交趋势")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<List<Map<String, Object>>> getApplicationTrend(
            @Parameter(description = "天数") @RequestParam(defaultValue = "30") Integer days) {
        try {
            List<Map<String, Object>> trend = statisticsService.getApplicationTrend(days);
            return Result.success(trend);
        } catch (Exception e) {
            log.error("获取申请趋势失败", e);
            return Result.error("获取申请趋势失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/distribution/user-types")
    @Operation(summary = "获取用户类型分布")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<List<Map<String, Object>>> getUserTypeDistribution() {
        try {
            List<Map<String, Object>> distribution = statisticsService.getUserTypeDistribution();
            return Result.success(distribution);
        } catch (Exception e) {
            log.error("获取用户类型分布失败", e);
            return Result.error("获取用户类型分布失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/distribution/job-types")
    @Operation(summary = "获取岗位类型分布")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<List<Map<String, Object>>> getJobTypeDistribution() {
        try {
            List<Map<String, Object>> distribution = statisticsService.getJobTypeDistribution();
            return Result.success(distribution);
        } catch (Exception e) {
            log.error("获取岗位类型分布失败", e);
            return Result.error("获取岗位类型分布失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/distribution/industries")
    @Operation(summary = "获取行业分布统计")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<List<Map<String, Object>>> getIndustryDistribution() {
        try {
            List<Map<String, Object>> distribution = statisticsService.getIndustryDistribution();
            return Result.success(distribution);
        } catch (Exception e) {
            log.error("获取行业分布失败", e);
            return Result.error("获取行业分布失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/distribution/locations")
    @Operation(summary = "获取地区分布统计")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<List<Map<String, Object>>> getLocationDistribution() {
        try {
            List<Map<String, Object>> distribution = statisticsService.getLocationDistribution();
            return Result.success(distribution);
        } catch (Exception e) {
            log.error("获取地区分布失败", e);
            return Result.error("获取地区分布失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/distribution/salaries")
    @Operation(summary = "获取薪资分布统计")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<List<Map<String, Object>>> getSalaryDistribution() {
        try {
            List<Map<String, Object>> distribution = statisticsService.getSalaryDistribution();
            return Result.success(distribution);
        } catch (Exception e) {
            log.error("获取薪资分布失败", e);
            return Result.error("获取薪资分布失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/distribution/education")
    @Operation(summary = "获取学历要求分布")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<List<Map<String, Object>>> getEducationDistribution() {
        try {
            List<Map<String, Object>> distribution = statisticsService.getEducationDistribution();
            return Result.success(distribution);
        } catch (Exception e) {
            log.error("获取学历分布失败", e);
            return Result.error("获取学历分布失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/distribution/application-status")
    @Operation(summary = "获取申请状态分布")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<List<Map<String, Object>>> getApplicationStatusDistribution() {
        try {
            List<Map<String, Object>> distribution = statisticsService.getApplicationStatusDistribution();
            return Result.success(distribution);
        } catch (Exception e) {
            log.error("获取申请状态分布失败", e);
            return Result.error("获取申请状态分布失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/employment/rate")
    @Operation(summary = "获取就业率统计")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<Map<String, Object>> getEmploymentRateStatistics() {
        try {
            Map<String, Object> stats = statisticsService.getEmploymentRateStatistics();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取就业率统计失败", e);
            return Result.error("获取就业率统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/employment/majors")
    @Operation(summary = "获取专业就业统计")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<List<Map<String, Object>>> getMajorEmploymentStatistics() {
        try {
            List<Map<String, Object>> stats = statisticsService.getMajorEmploymentStatistics();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取专业就业统计失败", e);
            return Result.error("获取专业就业统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/companies/recruitment")
    @Operation(summary = "获取企业招聘统计")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<List<Map<String, Object>>> getCompanyRecruitmentStatistics() {
        try {
            List<Map<String, Object>> stats = statisticsService.getCompanyRecruitmentStatistics();
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取企业招聘统计失败", e);
            return Result.error("获取企业招聘统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/jobs/hot")
    @Operation(summary = "获取热门岗位统计")
    public Result<List<Map<String, Object>>> getHotJobStatistics(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Map<String, Object>> stats = statisticsService.getHotJobStatistics(limit);
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取热门岗位统计失败", e);
            return Result.error("获取热门岗位统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/companies/active")
    @Operation(summary = "获取活跃企业统计")
    public Result<List<Map<String, Object>>> getActiveCompanyStatistics(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<Map<String, Object>> stats = statisticsService.getActiveCompanyStatistics(limit);
            return Result.success(stats);
        } catch (Exception e) {
            log.error("获取活跃企业统计失败", e);
            return Result.error("获取活跃企业统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/system/activity")
    @Operation(summary = "获取系统活跃度统计")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN')")
    public Result<Map<String, Object>> getSystemActivityStatistics() {
        try {
            Map<String, Object> activity = statisticsService.getSystemActivityStatistics();
            return Result.success(activity);
        } catch (Exception e) {
            log.error("获取系统活跃度统计失败", e);
            return Result.error("获取系统活跃度统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/files")
    @Operation(summary = "获取文件统计数据")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN')")
    public Result<Map<String, Object>> getFileStatistics() {
        try {
            Map<String, Object> fileStats = statisticsService.getFileStatistics();
            return Result.success(fileStats);
        } catch (Exception e) {
            log.error("获取文件统计失败", e);
            return Result.error("获取文件统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/logs")
    @Operation(summary = "获取操作日志统计")
    @PreAuthorize("hasAnyRole('SYSTEM_ADMIN')")
    public Result<Map<String, Object>> getOperationLogStatistics() {
        try {
            Map<String, Object> logStats = statisticsService.getOperationLogStatistics();
            return Result.success(logStats);
        } catch (Exception e) {
            log.error("获取操作日志统计失败", e);
            return Result.error("获取操作日志统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/realtime")
    @Operation(summary = "获取实时数据统计")
    public Result<Map<String, Object>> getRealTimeStatistics() {
        try {
            Map<String, Object> realTime = statisticsService.getRealTimeStatistics();
            return Result.success(realTime);
        } catch (Exception e) {
            log.error("获取实时统计失败", e);
            return Result.error("获取实时统计失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/reports/monthly")
    @Operation(summary = "获取月度统计报告")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<Map<String, Object>> getMonthlyReport(
            @Parameter(description = "月份，格式：yyyy-MM") @RequestParam String month) {
        try {
            Map<String, Object> report = statisticsService.getMonthlyReport(month);
            return Result.success(report);
        } catch (Exception e) {
            log.error("获取月度报告失败", e);
            return Result.error("获取月度报告失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/reports/annual")
    @Operation(summary = "获取年度统计报告")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public Result<Map<String, Object>> getAnnualReport(
            @Parameter(description = "年份，格式：yyyy") @RequestParam String year) {
        try {
            Map<String, Object> report = statisticsService.getAnnualReport(year);
            return Result.success(report);
        } catch (Exception e) {
            log.error("获取年度报告失败", e);
            return Result.error("获取年度报告失败: " + e.getMessage());
        }
    }
    
    @PostMapping("/export")
    @Operation(summary = "导出统计报告")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN', 'SYSTEM_ADMIN')")
    public ResponseEntity<ByteArrayResource> exportStatisticsReport(
            @Parameter(description = "导出参数") @RequestBody Map<String, Object> params) {
        try {
            byte[] reportData = statisticsService.exportStatisticsReport(params);
            
            ByteArrayResource resource = new ByteArrayResource(reportData);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=statistics_report.xlsx")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(reportData.length)
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("导出统计报告失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}

