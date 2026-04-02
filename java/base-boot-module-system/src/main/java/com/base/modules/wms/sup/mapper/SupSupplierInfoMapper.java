package com.base.modules.wms.sup.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.wms.sup.entity.SupSupplierInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 供应商基本信息表 Mapper 接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-02
 */
@Mapper
public interface SupSupplierInfoMapper extends BaseMapper<SupSupplierInfo> {

    /**
     * 根据供应商编码查询供应商信息
     * @param supplierCode 供应商编码
     * @return 供应商信息
     */
    SupSupplierInfo selectBySupplierCode(@Param("supplierCode") String supplierCode);

    /**
     * 根据登录账号查询供应商
     * @param account 登录账号
     * @return 供应商信息
     */
    SupSupplierInfo selectByLoginAccount(@Param("account") String account);

    /**
     * 查询供应商列表 (分页)
     * @param params 查询参数
     * @return 供应商列表
     */
    List<SupSupplierInfo> selectSupplierList(@Param("params") Map<String, Object> params);

    /**
     * 更新供应商联系信息
     * @param info 供应商信息
     * @return 影响行数
     */
    int updateContactInfo(@Param("info") SupSupplierInfo info);

    /**
     * 更新最后登录时间
     * @param supplierCode 供应商编码
     * @return 影响行数
     */
    int updateLastLoginTime(@Param("supplierCode") String supplierCode);

    /**
     * 启用/停用供应商
     * @param supplierCode 供应商编码
     * @param status 状态
     * @return 影响行数
     */
    int updateStatus(@Param("supplierCode") String supplierCode, @Param("status") String status);
}
