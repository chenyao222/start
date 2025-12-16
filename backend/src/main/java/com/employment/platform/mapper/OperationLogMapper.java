package com.employment.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.platform.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 操作日志Mapper接口
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
    
    /**
     * 分页查询操作日志
     */
    IPage<OperationLog> selectOperationLogPage(Page<OperationLog> page, @Param("params") Map<String, Object> params);
    
    /**
     * 根据操作人查询日志
     */
    @Select("SELECT * FROM operation_logs WHERE operator_id = #{operatorId} AND deleted = 0 ORDER BY operation_time DESC")
    List<OperationLog> selectByOperatorId(@Param("operatorId") Long operatorId);
    
    /**
     * 统计操作日志数量
     */
    @Select("SELECT COUNT(*) FROM operation_logs WHERE deleted = 0")
    Long countOperationLogs();
    
    /**
     * 根据状态统计操作日志数量
     */
    @Select("SELECT status, COUNT(*) as count FROM operation_logs WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> countOperationLogsByStatus();
    
    /**
     * 根据操作类型统计日志数量
     */
    @Select("SELECT operation_type, COUNT(*) as count FROM operation_logs WHERE deleted = 0 GROUP BY operation_type")
    List<Map<String, Object>> countOperationLogsByType();
    
    /**
     * 根据模块统计日志数量
     */
    @Select("SELECT module, COUNT(*) as count FROM operation_logs WHERE deleted = 0 GROUP BY module")
    List<Map<String, Object>> countOperationLogsByModule();
    
    /**
     * 统计今日操作数量
     */
    @Select("SELECT COUNT(*) FROM operation_logs WHERE DATE(operation_time) = CURDATE() AND deleted = 0")
    Long countTodayOperations();
    
    /**
     * 统计成功操作数量
     */
    @Select("SELECT COUNT(*) FROM operation_logs WHERE status = 1 AND deleted = 0")
    Long countSuccessOperations();
    
    /**
     * 统计失败操作数量
     */
    @Select("SELECT COUNT(*) FROM operation_logs WHERE status = 0 AND deleted = 0")
    Long countFailedOperations();
    
    /**
     * 根据时间段统计操作趋势
     */
    List<Map<String, Object>> countOperationTrend(@Param("days") Integer days);
    
    /**
     * 查询最近操作记录
     */
    @Select("SELECT * FROM operation_logs WHERE deleted = 0 ORDER BY operation_time DESC LIMIT #{limit}")
    List<OperationLog> selectRecentOperations(@Param("limit") Integer limit);
    
    /**
     * 根据IP地址查询操作记录
     */
    @Select("SELECT * FROM operation_logs WHERE ip_address = #{ipAddress} AND deleted = 0 ORDER BY operation_time DESC")
    List<OperationLog> selectByIpAddress(@Param("ipAddress") String ipAddress);
    
    /**
     * 清理历史日志
     */
    int deleteOldLogs(@Param("keepDays") Integer keepDays);
    
    /**
     * 查询相关操作日志
     */
    List<OperationLog> selectRelatedLogs(@Param("params") Map<String, Object> params);
    
    /**
     * 统计用户操作频率
     */
    List<Map<String, Object>> countUserOperationFrequency(@Param("startDate") String startDate, @Param("endDate") String endDate);
}

