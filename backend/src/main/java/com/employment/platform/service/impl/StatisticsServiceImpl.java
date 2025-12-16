package com.employment.platform.service.impl;

import com.employment.platform.mapper.*;
import com.employment.platform.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据统计服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {
    
    private final SysUserMapper sysUserMapper;
    private final StudentMapper studentMapper;
    private final CompanyMapper companyMapper;
    private final JobPositionMapper jobPositionMapper;
    private final JobApplicationMapper jobApplicationMapper;
    private final ResumeMapper resumeMapper;
    private final FileInfoMapper fileInfoMapper;
    private final OperationLogMapper operationLogMapper;
    
    @Override
    public Map<String, Object> getSystemOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        try {
            // 用户总数
            Long totalUsers = sysUserMapper.selectCount(null);
            overview.put("totalUsers", totalUsers);
            
            // 学生总数
            Long totalStudents = studentMapper.countStudents();
            overview.put("totalStudents", totalStudents);
            
            // 企业总数
            Long totalCompanies = companyMapper.countCompanies();
            overview.put("totalCompanies", totalCompanies);
            
            // 岗位总数
            Long totalJobs = jobPositionMapper.countJobPositions();
            overview.put("totalJobs", totalJobs);
            
            // 申请总数
            Long totalApplications = jobApplicationMapper.countJobApplications();
            overview.put("totalApplications", totalApplications);
            
            // 简历总数
            Long totalResumes = resumeMapper.countResumes();
            overview.put("totalResumes", totalResumes);
            
            // 今日新增用户
            Long todayNewUsers = getTodayCount("users");
            overview.put("todayNewUsers", todayNewUsers);
            
            // 今日新增岗位
            Long todayNewJobs = getTodayCount("jobs");
            overview.put("todayNewJobs", todayNewJobs);
            
            // 今日新增申请
            Long todayNewApplications = getTodayCount("applications");
            overview.put("todayNewApplications", todayNewApplications);
            
            // 计算增长率
            overview.put("userGrowthRate", calculateGrowthRate(totalUsers, todayNewUsers));
            overview.put("jobGrowthRate", calculateGrowthRate(totalJobs, todayNewJobs));
            overview.put("applicationGrowthRate", calculateGrowthRate(totalApplications, todayNewApplications));
            
        } catch (Exception e) {
            log.error("获取系统概览统计失败", e);
        }
        
        return overview;
    }
    
    @Override
    public Map<String, Object> getUserStatistics() {
        Map<String, Object> userStats = new HashMap<>();
        
        try {
            // 用户类型分布
            List<Map<String, Object>> userTypeDistribution = getUserTypeDistribution();
            userStats.put("userTypeDistribution", userTypeDistribution);
            
            // 用户状态统计
            Map<String, Object> userStatusStats = new HashMap<>();
            userStatusStats.put("activeUsers", getActiveUserCount());
            userStatusStats.put("inactiveUsers", getInactiveUserCount());
            userStats.put("userStatusStats", userStatusStats);
            
            // 注册趋势
            List<Map<String, Object>> registrationTrend = getUserGrowthTrend(30);
            userStats.put("registrationTrend", registrationTrend);
            
        } catch (Exception e) {
            log.error("获取用户统计失败", e);
        }
        
        return userStats;
    }
    
    @Override
    public Map<String, Object> getJobStatistics() {
        Map<String, Object> jobStats = new HashMap<>();
        
        try {
            // 岗位状态分布
            List<Map<String, Object>> jobStatusDistribution = jobPositionMapper.countJobPositionsByStatus();
            jobStats.put("jobStatusDistribution", jobStatusDistribution);
            
            // 岗位类型分布
            List<Map<String, Object>> jobTypeDistribution = getJobTypeDistribution();
            jobStats.put("jobTypeDistribution", jobTypeDistribution);
            
            // 地区分布
            List<Map<String, Object>> locationDistribution = getLocationDistribution();
            jobStats.put("locationDistribution", locationDistribution);
            
            // 薪资分布
            List<Map<String, Object>> salaryDistribution = getSalaryDistribution();
            jobStats.put("salaryDistribution", salaryDistribution);
            
            // 学历要求分布
            List<Map<String, Object>> educationDistribution = getEducationDistribution();
            jobStats.put("educationDistribution", educationDistribution);
            
            // 发布趋势
            List<Map<String, Object>> publishTrend = getJobPublishTrend(30);
            jobStats.put("publishTrend", publishTrend);
            
        } catch (Exception e) {
            log.error("获取岗位统计失败", e);
        }
        
        return jobStats;
    }
    
    @Override
    public Map<String, Object> getApplicationStatistics() {
        Map<String, Object> appStats = new HashMap<>();
        
        try {
            // 申请状态分布
            List<Map<String, Object>> statusDistribution = getApplicationStatusDistribution();
            appStats.put("statusDistribution", statusDistribution);
            
            // 申请趋势
            List<Map<String, Object>> applicationTrend = getApplicationTrend(30);
            appStats.put("applicationTrend", applicationTrend);
            
            // 成功率统计
            Map<String, Object> successRateStats = calculateApplicationSuccessRate();
            appStats.put("successRateStats", successRateStats);
            
        } catch (Exception e) {
            log.error("获取申请统计失败", e);
        }
        
        return appStats;
    }
    
    @Override
    public Map<String, Object> getEmploymentStatistics() {
        Map<String, Object> empStats = new HashMap<>();
        
        try {
            // 就业率统计
            Map<String, Object> employmentRateStats = getEmploymentRateStatistics();
            empStats.put("employmentRateStats", employmentRateStats);
            
            // 专业就业统计
            List<Map<String, Object>> majorEmploymentStats = getMajorEmploymentStatistics();
            empStats.put("majorEmploymentStats", majorEmploymentStats);
            
            // 行业分布
            List<Map<String, Object>> industryDistribution = getIndustryDistribution();
            empStats.put("industryDistribution", industryDistribution);
            
        } catch (Exception e) {
            log.error("获取就业统计失败", e);
        }
        
        return empStats;
    }
    
    @Override
    public List<Map<String, Object>> getUserGrowthTrend(Integer days) {
        List<Map<String, Object>> trend = new ArrayList<>();
        
        try {
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(days - 1);
            
            for (int i = 0; i < days; i++) {
                LocalDate date = startDate.plusDays(i);
                Map<String, Object> dayData = new HashMap<>();
                dayData.put("date", date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                dayData.put("students", getRegistrationCountByDate(date, 1));
                dayData.put("companies", getRegistrationCountByDate(date, 2));
                dayData.put("total", getRegistrationCountByDate(date, null));
                trend.add(dayData);
            }
        } catch (Exception e) {
            log.error("获取用户增长趋势失败", e);
        }
        
        return trend;
    }
    
    @Override
    public List<Map<String, Object>> getJobPublishTrend(Integer days) {
        List<Map<String, Object>> trend = new ArrayList<>();
        
        try {
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(days - 1);
            
            for (int i = 0; i < days; i++) {
                LocalDate date = startDate.plusDays(i);
                Map<String, Object> dayData = new HashMap<>();
                dayData.put("date", date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                dayData.put("count", getJobPublishCountByDate(date));
                trend.add(dayData);
            }
        } catch (Exception e) {
            log.error("获取岗位发布趋势失败", e);
        }
        
        return trend;
    }
    
    @Override
    public List<Map<String, Object>> getApplicationTrend(Integer days) {
        List<Map<String, Object>> trend = new ArrayList<>();
        
        try {
            String startDate = LocalDate.now().minusDays(days - 1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String endDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            
            trend = jobApplicationMapper.countApplicationsByDateRange(startDate, endDate);
        } catch (Exception e) {
            log.error("获取申请趋势失败", e);
        }
        
        return trend;
    }
    
    @Override
    public List<Map<String, Object>> getUserTypeDistribution() {
        List<Map<String, Object>> distribution = new ArrayList<>();
        
        try {
            // 模拟数据，实际应该从数据库查询
            Map<String, Object> students = new HashMap<>();
            students.put("name", "学生");
            students.put("value", studentMapper.countStudents());
            students.put("type", 1);
            distribution.add(students);
            
            Map<String, Object> companies = new HashMap<>();
            companies.put("name", "企业");
            companies.put("value", companyMapper.countCompanies());
            companies.put("type", 2);
            distribution.add(companies);
            
            // 可以添加更多用户类型
            
        } catch (Exception e) {
            log.error("获取用户类型分布失败", e);
        }
        
        return distribution;
    }
    
    @Override
    public List<Map<String, Object>> getJobTypeDistribution() {
        try {
            return jobPositionMapper.countJobPositionsByType();
        } catch (Exception e) {
            log.error("获取岗位类型分布失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Map<String, Object>> getIndustryDistribution() {
        try {
            return companyMapper.countCompaniesByIndustry();
        } catch (Exception e) {
            log.error("获取行业分布失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Map<String, Object>> getLocationDistribution() {
        try {
            return jobPositionMapper.countJobPositionsByLocation();
        } catch (Exception e) {
            log.error("获取地区分布失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Map<String, Object>> getSalaryDistribution() {
        // 模拟薪资分布数据
        List<Map<String, Object>> distribution = new ArrayList<>();
        
        try {
            String[] salaryRanges = {"3K以下", "3K-5K", "5K-8K", "8K-12K", "12K-20K", "20K以上"};
            Random random = new Random();
            
            for (String range : salaryRanges) {
                Map<String, Object> item = new HashMap<>();
                item.put("range", range);
                item.put("count", random.nextInt(100) + 10);
                distribution.add(item);
            }
        } catch (Exception e) {
            log.error("获取薪资分布失败", e);
        }
        
        return distribution;
    }
    
    @Override
    public List<Map<String, Object>> getEducationDistribution() {
        // 模拟学历要求分布数据
        List<Map<String, Object>> distribution = new ArrayList<>();
        
        try {
            Map<String, String> educationMap = new HashMap<>();
            educationMap.put("1", "不限");
            educationMap.put("2", "大专");
            educationMap.put("3", "本科");
            educationMap.put("4", "硕士");
            educationMap.put("5", "博士");
            
            Random random = new Random();
            for (Map.Entry<String, String> entry : educationMap.entrySet()) {
                Map<String, Object> item = new HashMap<>();
                item.put("education", entry.getValue());
                item.put("count", random.nextInt(50) + 5);
                distribution.add(item);
            }
        } catch (Exception e) {
            log.error("获取学历分布失败", e);
        }
        
        return distribution;
    }
    
    @Override
    public List<Map<String, Object>> getApplicationStatusDistribution() {
        try {
            return jobApplicationMapper.countJobApplicationsByStatus();
        } catch (Exception e) {
            log.error("获取申请状态分布失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public Map<String, Object> getEmploymentRateStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // 计算就业率
            Long totalGraduates = studentMapper.countStudents(); // 总毕业生数
            Long employedCount = getEmployedStudentCount(); // 已就业学生数
            
            double employmentRate = totalGraduates > 0 ? 
                (double) employedCount / totalGraduates * 100 : 0;
            
            stats.put("totalGraduates", totalGraduates);
            stats.put("employedCount", employedCount);
            stats.put("employmentRate", Math.round(employmentRate * 100.0) / 100.0);
            stats.put("unemployedCount", totalGraduates - employedCount);
            
        } catch (Exception e) {
            log.error("获取就业率统计失败", e);
        }
        
        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getMajorEmploymentStatistics() {
        try {
            // 这里应该根据专业统计就业情况
            // 暂时返回模拟数据
            List<Map<String, Object>> stats = new ArrayList<>();
            
            String[] majors = {"计算机科学与技术", "软件工程", "电子信息工程", "机械工程", "市场营销"};
            Random random = new Random();
            
            for (String major : majors) {
                Map<String, Object> stat = new HashMap<>();
                stat.put("major", major);
                stat.put("totalStudents", random.nextInt(100) + 50);
                stat.put("employedStudents", random.nextInt(80) + 30);
                stat.put("employmentRate", random.nextDouble() * 30 + 70); // 70-100%
                stats.add(stat);
            }
            
            return stats;
        } catch (Exception e) {
            log.error("获取专业就业统计失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Map<String, Object>> getCompanyRecruitmentStatistics() {
        // 模拟企业招聘统计数据
        List<Map<String, Object>> stats = new ArrayList<>();
        
        try {
            // 这里应该从数据库查询真实数据
            String[] companies = {"阿里巴巴", "腾讯", "百度", "字节跳动", "美团"};
            Random random = new Random();
            
            for (String company : companies) {
                Map<String, Object> stat = new HashMap<>();
                stat.put("companyName", company);
                stat.put("totalJobs", random.nextInt(50) + 10);
                stat.put("totalApplications", random.nextInt(500) + 100);
                stat.put("hiredCount", random.nextInt(30) + 5);
                stats.add(stat);
            }
        } catch (Exception e) {
            log.error("获取企业招聘统计失败", e);
        }
        
        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getHotJobStatistics(Integer limit) {
        try {
            return jobPositionMapper.selectHotJobPositions(limit)
                .stream()
                .map(job -> {
                    Map<String, Object> stat = new HashMap<>();
                    stat.put("positionName", job.getPositionName());
                    stat.put("companyName", ""); // 需要关联查询
                    stat.put("viewCount", job.getViewCount());
                    stat.put("applicationCount", job.getApplicationCount());
                    return stat;
                })
                .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取热门岗位统计失败", e);
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Map<String, Object>> getActiveCompanyStatistics(Integer limit) {
        // 模拟活跃企业统计
        List<Map<String, Object>> stats = new ArrayList<>();
        
        try {
            String[] companies = {"阿里巴巴", "腾讯", "百度", "字节跳动", "美团", "京东", "华为", "小米"};
            Random random = new Random();
            
            for (int i = 0; i < Math.min(limit, companies.length); i++) {
                Map<String, Object> stat = new HashMap<>();
                stat.put("companyName", companies[i]);
                stat.put("activeJobs", random.nextInt(20) + 5);
                stat.put("totalApplications", random.nextInt(200) + 50);
                stat.put("responseRate", random.nextDouble() * 30 + 70);
                stats.add(stat);
            }
        } catch (Exception e) {
            log.error("获取活跃企业统计失败", e);
        }
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getSystemActivityStatistics() {
        Map<String, Object> activity = new HashMap<>();
        
        try {
            // 今日活跃用户
            activity.put("todayActiveUsers", getTodayActiveUserCount());
            
            // 今日操作次数
            activity.put("todayOperations", operationLogMapper.countTodayOperations());
            
            // 在线用户数（模拟）
            activity.put("onlineUsers", new Random().nextInt(100) + 50);
            
            // 系统负载（模拟）
            activity.put("systemLoad", Math.round(new Random().nextDouble() * 100 * 100.0) / 100.0);
            
        } catch (Exception e) {
            log.error("获取系统活跃度统计失败", e);
        }
        
        return activity;
    }
    
    @Override
    public Map<String, Object> getFileStatistics() {
        Map<String, Object> fileStats = new HashMap<>();
        
        try {
            fileStats.put("totalFiles", fileInfoMapper.countFiles());
            fileStats.put("totalSize", fileInfoMapper.sumFileSize());
            fileStats.put("fileTypeDistribution", fileInfoMapper.countFilesByType());
            fileStats.put("businessTypeDistribution", fileInfoMapper.countFilesByBusinessType());
        } catch (Exception e) {
            log.error("获取文件统计失败", e);
        }
        
        return fileStats;
    }
    
    @Override
    public Map<String, Object> getOperationLogStatistics() {
        Map<String, Object> logStats = new HashMap<>();
        
        try {
            logStats.put("totalLogs", operationLogMapper.countOperationLogs());
            logStats.put("todayLogs", operationLogMapper.countTodayOperations());
            logStats.put("successLogs", operationLogMapper.countSuccessOperations());
            logStats.put("failedLogs", operationLogMapper.countFailedOperations());
            logStats.put("typeDistribution", operationLogMapper.countOperationLogsByType());
            logStats.put("moduleDistribution", operationLogMapper.countOperationLogsByModule());
        } catch (Exception e) {
            log.error("获取操作日志统计失败", e);
        }
        
        return logStats;
    }
    
    @Override
    public Map<String, Object> getRealTimeStatistics() {
        Map<String, Object> realTime = new HashMap<>();
        
        try {
            realTime.put("timestamp", System.currentTimeMillis());
            realTime.put("onlineUsers", new Random().nextInt(100) + 50);
            realTime.put("todayVisits", new Random().nextInt(1000) + 500);
            realTime.put("todayRegistrations", getTodayCount("users"));
            realTime.put("todayApplications", getTodayCount("applications"));
            realTime.put("systemStatus", "normal"); // normal, warning, error
        } catch (Exception e) {
            log.error("获取实时统计失败", e);
        }
        
        return realTime;
    }
    
    @Override
    public Map<String, Object> getMonthlyReport(String month) {
        Map<String, Object> report = new HashMap<>();
        
        try {
            // 解析月份参数，生成月度报告
            // 这里应该根据具体月份查询数据
            report.put("month", month);
            report.put("newUsers", new Random().nextInt(500) + 100);
            report.put("newJobs", new Random().nextInt(200) + 50);
            report.put("newApplications", new Random().nextInt(1000) + 200);
            report.put("employmentRate", new Random().nextDouble() * 20 + 75);
        } catch (Exception e) {
            log.error("获取月度报告失败", e);
        }
        
        return report;
    }
    
    @Override
    public Map<String, Object> getAnnualReport(String year) {
        Map<String, Object> report = new HashMap<>();
        
        try {
            // 解析年份参数，生成年度报告
            report.put("year", year);
            report.put("totalUsers", new Random().nextInt(5000) + 1000);
            report.put("totalJobs", new Random().nextInt(2000) + 500);
            report.put("totalApplications", new Random().nextInt(10000) + 2000);
            report.put("averageEmploymentRate", new Random().nextDouble() * 15 + 80);
        } catch (Exception e) {
            log.error("获取年度报告失败", e);
        }
        
        return report;
    }
    
    @Override
    public byte[] exportStatisticsReport(Map<String, Object> params) {
        try {
            // 这里应该生成Excel或PDF报告
            // 暂时返回空数组
            return new byte[0];
        } catch (Exception e) {
            log.error("导出统计报告失败", e);
            return new byte[0];
        }
    }
    
    // 私有辅助方法
    
    private Long getTodayCount(String type) {
        // 模拟今日新增数据
        Random random = new Random();
        switch (type) {
            case "users":
                return (long) random.nextInt(50) + 10;
            case "jobs":
                return (long) random.nextInt(20) + 5;
            case "applications":
                return (long) random.nextInt(100) + 20;
            default:
                return 0L;
        }
    }
    
    private Double calculateGrowthRate(Long total, Long today) {
        if (total == null || total == 0) return 0.0;
        return Math.round((double) today / total * 100 * 100.0) / 100.0;
    }
    
    private Long getActiveUserCount() {
        // 模拟活跃用户数
        return (long) new Random().nextInt(1000) + 500;
    }
    
    private Long getInactiveUserCount() {
        // 模拟非活跃用户数
        return (long) new Random().nextInt(200) + 50;
    }
    
    private Long getRegistrationCountByDate(LocalDate date, Integer userType) {
        // 模拟按日期统计注册数
        return (long) new Random().nextInt(20) + 5;
    }
    
    private Long getJobPublishCountByDate(LocalDate date) {
        // 模拟按日期统计岗位发布数
        return (long) new Random().nextInt(10) + 2;
    }
    
    private Map<String, Object> calculateApplicationSuccessRate() {
        Map<String, Object> successRate = new HashMap<>();
        
        Random random = new Random();
        Long totalApplications = (long) random.nextInt(1000) + 500;
        Long successfulApplications = (long) random.nextInt(200) + 50;
        
        successRate.put("totalApplications", totalApplications);
        successRate.put("successfulApplications", successfulApplications);
        successRate.put("successRate", Math.round((double) successfulApplications / totalApplications * 100 * 100.0) / 100.0);
        
        return successRate;
    }
    
    private Long getEmployedStudentCount() {
        // 模拟已就业学生数
        return (long) new Random().nextInt(800) + 200;
    }
    
    private Long getTodayActiveUserCount() {
        // 模拟今日活跃用户数
        return (long) new Random().nextInt(200) + 100;
    }
}

