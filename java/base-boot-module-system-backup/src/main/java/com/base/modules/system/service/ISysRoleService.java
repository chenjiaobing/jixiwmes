package com.base.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.common.api.vo.Result;

import org.jeecg.modules.base.entity.SysRole;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * <p>
 * 角色表 服务类
 * </p>
 *
 * @Author base-boot
 * @since 2018-12-19
 */
public interface ISysRoleService extends IService<SysRole> {

    /**
     * 导入 excel ，检查 roleCode 的唯一性
     *
     * @param file
     * @param params
     * @return
     * @throws Exception
     */
    Result importExcelCheckRoleCode(MultipartFile file, ImportParams params) throws Exception;

    /**
     * 删除角色
     * @param roleid
     * @return
     */
    boolean deleteRole(String roleid);

    /**
     * 批量删除角色
     * @param roleids
     * @return
     */
    boolean deleteBatchRole(String[] roleids);

    /**
     * 根据userid查询对应的角色code数据
     * @param userId
     * @return
     */
    List<SysRole> selectUserRoleList(String userId);

}
