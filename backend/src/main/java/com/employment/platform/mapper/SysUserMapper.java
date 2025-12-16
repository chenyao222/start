package com.employment.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.employment.platform.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统用户Mapper接口
 * 
 * @author Employment Platform Team
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    
}
