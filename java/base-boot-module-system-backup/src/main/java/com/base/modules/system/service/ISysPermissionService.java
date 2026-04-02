package com.base.modules.system.service;

import java.util.List;

import com.base.common.exception.BaseBootException;
import com.base.modules.system.model.TreeModel;
import com.base.modules.system.entity.SysPermission;

import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 菜单权限表 服务类
 * </p>
 *
 * @Author base-boot
 * @since 2018-12-21
 */
public interface ISysPermissionService extends IService<SysPermission> {
	
	List<TreeModel> queryListByParentId(String parentId);
	
	/**真实删除*/
    void deletePermission(String id) throws BaseBootException;
	/**逻辑删除*/
    void deletePermissionLogical(String id) throws BaseBootException;
	
	void addPermission(SysPermission sysPermission) throws BaseBootException;
	
	void editPermission(SysPermission sysPermission) throws BaseBootException;
	
	List<SysPermission> queryByUser(String username);
	
	/**
	 * 根据permissionId删除其关联的SysPermissionDataRule表中的数据
	 * 
	 * @param id
	 * @return
	 */
    void deletePermRuleByPermId(String id);
	
	/**
	  * 查询出带有特殊符号的菜单地址的集合
	 * @return
	 */
    List<String> queryPermissionUrlWithStar();

	/**
	 * 判断用户否拥有权限
	 * @param username
	 * @param sysPermission
	 * @return
	 */
    boolean hasPermission(String username, SysPermission sysPermission);

	/**
	 * 根据用户和请求地址判断是否有此权限
	 * @param username
	 * @param url
	 * @return
	 */
    boolean hasPermission(String username, String url);
}
