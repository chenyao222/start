package com.employment.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.employment.platform.entity.Student;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 学生信息Mapper接口
 */
@Mapper
public interface StudentMapper extends BaseMapper<Student> {
    
    /**
     * 根据用户ID查询学生信息
     */
    @Select("SELECT * FROM student_info WHERE user_id = #{userId} AND deleted = 0")
    Student selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据学号查询学生信息
     */
    @Select("SELECT * FROM student_info WHERE student_no = #{studentNo} AND deleted = 0")
    Student selectByStudentNo(@Param("studentNo") String studentNo);
    
    /**
     * 分页查询学生列表
     */
    IPage<Student> selectStudentPage(Page<Student> page, @Param("params") Map<String, Object> params);
    
    /**
     * 统计学生数量
     */
    @Select("SELECT COUNT(*) FROM student_info WHERE deleted = 0")
    Long countStudents();
    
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
    List<Student> selectUnverifiedStudents();
    
    /**
     * 批量更新学生认证状态
     */
    int batchUpdateVerified(@Param("studentIds") List<Long> studentIds, @Param("verified") Integer verified);
    
    /**
     * 根据条件查询学生信息
     */
    List<Student> selectStudentsByCondition(@Param("params") Map<String, Object> params);
}

