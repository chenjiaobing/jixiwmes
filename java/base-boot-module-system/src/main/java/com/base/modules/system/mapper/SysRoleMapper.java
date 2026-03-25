package com.base.modules.system.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.base.entity.SysRole;

import java.util.List;

/**
 * <p>
 * 角色表 Mapper 接口
 * </p>
 *
 * @Author base-boot
 * @since 2018-12-19
 */
public interface SysRoleMapper extends BaseMapper<SysRole> {

    /**
     * @Author base-boot
     * @Date 2019/12/13 16:12
     * @Description: 删除角色与用户关系
     */
    @Delete("delete from sys_user_role where role_id = #{roleId}")
    void deleteRoleUserRelation(@Param("roleId") String roleId);


    /**
     * @Author base-boot
     * @Date 2019/12/13 16:12
     * @Description: 删除角色与权限关系
     */
    @Delete("delete from sys_role_permission where role_id = #{roleId}")
    void deleteRolePermissionRelation(@Param("roleId") String roleId);


    /**
     * 根据userid查询对应的角色code数据
     * @param userId
     * @return
     */
    @Select("select e.* from sys_user u LEFT JOIN sys_user_role r on u.id=r.user_id LEFT JOIN sys_role e on r.role_id=e.id where u.id=#{userId}")
    List<SysRole> selectUserRoleList(@Param("userId") String userId);


    /**
     * @Author base-boot
     * @Date 2019/12/13 16:12
     * @Description: 查询角色
     */
    @Select("select * from sys_role where role_code = #{rolecode}")
    SysRole getSysRole(@Param("rolecode") String rolecode);
}
