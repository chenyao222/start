package com.employment.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.employment.platform.entity.Student;

import java.util.List;
import java.util.Map;

/**
 * 学生信息服务接口
 */
public interface StudentService extends IService<Student> {
    
    /**
     * 根据用户ID查询学生信息
     */
    Student getByUserId(Long userId);
    
    /**
     * 根据学号查询学生信息
     */
    Student getByStudentNo(String studentNo);
    
    /**
     * 分页查询学生列表
     */
    IPage<Student> getStudentPage(Integer current, Integer size, Map<String, Object> params);
    
    /**
     * 创建学生信息
     */
    boolean createStudent(Student student);
    
    /**
     * 更新学生信息
     */
    boolean updateStudent(Student student);
    
    /**
     * 删除学生信息
     */
    boolean deleteStudent(Long studentId);
    
    /**
     * 批量删除学生信息
     */
    boolean batchDeleteStudents(List<Long> studentIds);
    
    /**
     * 认证学生
     */
    boolean verifyStudent(Long studentId, Integer verified);
    
    /**
     * 批量认证学生
     */
    boolean batchVerifyStudents(List<Long> studentIds, Integer verified);
    
    /**
     * 重置学生密码
     */
    boolean resetPassword(Long studentId, String newPassword);
    
    /**
     * 启用/禁用学生账户
     */
    boolean toggleStatus(Long studentId, Integer status);
    
    /**
     * 获取学生统计信息
     */
    Map<String, Object> getStudentStatistics();
    
    /**
     * 根据学院统计学生数量
     */
    List<Map<String, Object>> countStudentsByCollege();
    
    /**
     * 根据专业统计学生数量
     */
    List<Map<String, Object>> countStudentsByMajor();
    
    /**
     * 根据年级统计学生数量
     */
    List<Map<String, Object>> countStudentsByGrade();
    
    /**
     * 查询待认证学生列表
     */
    List<Student> getUnverifiedStudents();
    
    /**
     * 导入学生信息
     */
    boolean importStudents(List<Student> students);
    
    /**
     * 导出学生信息
     */
    List<Student> exportStudents(Map<String, Object> params);
    
    /**
     * 根据条件搜索学生
     */
    List<Student> searchStudents(Map<String, Object> params);
}

