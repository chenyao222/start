package com.employment.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.employment.platform.entity.Student;
import com.employment.platform.mapper.StudentMapper;
import com.employment.platform.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生信息服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {
    
    private final StudentMapper studentMapper;
    
    @Override
    public Student getByUserId(Long userId) {
        return studentMapper.selectByUserId(userId);
    }
    
    @Override
    public Student getByStudentNo(String studentNo) {
        return studentMapper.selectByStudentNo(studentNo);
    }
    
    @Override
    public IPage<Student> getStudentPage(Integer current, Integer size, Map<String, Object> params) {
        Page<Student> page = new Page<>(current, size);
        return studentMapper.selectStudentPage(page, params);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createStudent(Student student) {
        try {
            student.setCreateTime(LocalDateTime.now());
            student.setUpdateTime(LocalDateTime.now());
            student.setDeleted(0);
            if (student.getStatus() == null) {
                student.setStatus(1); // 默认启用
            }
            if (student.getVerified() == null) {
                student.setVerified(0); // 默认未认证
            }
            return save(student);
        } catch (Exception e) {
            log.error("创建学生信息失败", e);
            throw new RuntimeException("创建学生信息失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStudent(Student student) {
        try {
            student.setUpdateTime(LocalDateTime.now());
            return updateById(student);
        } catch (Exception e) {
            log.error("更新学生信息失败", e);
            throw new RuntimeException("更新学生信息失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteStudent(Long studentId) {
        try {
            Student student = new Student();
            student.setId(studentId);
            student.setDeleted(1);
            student.setUpdateTime(LocalDateTime.now());
            return updateById(student);
        } catch (Exception e) {
            log.error("删除学生信息失败", e);
            throw new RuntimeException("删除学生信息失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteStudents(List<Long> studentIds) {
        try {
            for (Long studentId : studentIds) {
                deleteStudent(studentId);
            }
            return true;
        } catch (Exception e) {
            log.error("批量删除学生信息失败", e);
            throw new RuntimeException("批量删除学生信息失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean verifyStudent(Long studentId, Integer verified) {
        try {
            Student student = new Student();
            student.setId(studentId);
            student.setVerified(verified);
            student.setUpdateTime(LocalDateTime.now());
            return updateById(student);
        } catch (Exception e) {
            log.error("认证学生失败", e);
            throw new RuntimeException("认证学生失败: " + e.getMessage());
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchVerifyStudents(List<Long> studentIds, Integer verified) {
        try {
            return studentMapper.batchUpdateVerified(studentIds, verified) > 0;
        } catch (Exception e) {
            log.error("批量认证学生失败", e);
            throw new RuntimeException("批量认证学生失败: " + e.getMessage());
        }
    }
    
    @Override
    public boolean resetPassword(Long studentId, String newPassword) {
        // 这里需要调用用户服务来重置密码
        // 暂时返回true，实际实现需要与用户服务集成
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleStatus(Long studentId, Integer status) {
        try {
            Student student = new Student();
            student.setId(studentId);
            student.setStatus(status);
            student.setUpdateTime(LocalDateTime.now());
            return updateById(student);
        } catch (Exception e) {
            log.error("切换学生状态失败", e);
            throw new RuntimeException("切换学生状态失败: " + e.getMessage());
        }
    }
    
    @Override
    public Map<String, Object> getStudentStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总学生数
        Long totalStudents = studentMapper.countStudents();
        statistics.put("totalStudents", totalStudents);
        
        // 已认证学生数
        LambdaQueryWrapper<Student> verifiedWrapper = new LambdaQueryWrapper<>();
        verifiedWrapper.eq(Student::getVerified, 1).eq(Student::getDeleted, 0);
        Long verifiedStudents = count(verifiedWrapper);
        statistics.put("verifiedStudents", verifiedStudents);
        
        // 未认证学生数
        Long unverifiedStudents = totalStudents - verifiedStudents;
        statistics.put("unverifiedStudents", unverifiedStudents);
        
        // 启用学生数
        LambdaQueryWrapper<Student> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.eq(Student::getStatus, 1).eq(Student::getDeleted, 0);
        Long activeStudents = count(activeWrapper);
        statistics.put("activeStudents", activeStudents);
        
        return statistics;
    }
    
    @Override
    public List<Map<String, Object>> countStudentsByCollege() {
        return studentMapper.countStudentsByCollege();
    }
    
    @Override
    public List<Map<String, Object>> countStudentsByMajor() {
        return studentMapper.countStudentsByMajor();
    }
    
    @Override
    public List<Map<String, Object>> countStudentsByGrade() {
        return studentMapper.countStudentsByGrade();
    }
    
    @Override
    public List<Student> getUnverifiedStudents() {
        return studentMapper.selectUnverifiedStudents();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean importStudents(List<Student> students) {
        try {
            for (Student student : students) {
                student.setCreateTime(LocalDateTime.now());
                student.setUpdateTime(LocalDateTime.now());
                student.setDeleted(0);
                if (student.getStatus() == null) {
                    student.setStatus(1);
                }
                if (student.getVerified() == null) {
                    student.setVerified(0);
                }
            }
            return saveBatch(students);
        } catch (Exception e) {
            log.error("导入学生信息失败", e);
            throw new RuntimeException("导入学生信息失败: " + e.getMessage());
        }
    }
    
    @Override
    public List<Student> exportStudents(Map<String, Object> params) {
        return studentMapper.selectStudentsByCondition(params);
    }
    
    @Override
    public List<Student> searchStudents(Map<String, Object> params) {
        return studentMapper.selectStudentsByCondition(params);
    }
}

