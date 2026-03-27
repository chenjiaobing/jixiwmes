package com.base.common.api;

import org.jeecg.common.system.vo.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 【系统公共 API 接口】
 * 微服务远程调用核心接口
 * 作用：提供用户信息、权限、字典翻译、数据权限、数据源等通用功能
 * 子类：CommonAPIImpl（模块内实现）、BaseCommonApiClient（Feign远程实现）
 *
 * @author base-boot
 */
public interface CommonAPI {

    // ====================== 用户权限相关 ======================

    /**
     * 1. 查询用户角色信息
     * @param username 用户名
     * @return 角色编码集合
     */
    Set<String> queryUserRoles(String username);

    /**
     * 2. 查询用户权限信息
     * @param username 用户名
     * @return 权限标识集合
     */
    Set<String> queryUserAuths(String username);

    /**
     * 3. 根据ID查询动态数据源
     * @param dbSourceId 数据源ID
     * @return 数据源模型
     */
    DynamicDataSourceModel getDynamicDbSourceById(String dbSourceId);

    /**
     * 4. 根据编码查询动态数据源
     * @param dbSourceCode 数据源编码
     * @return 数据源模型
     */
    DynamicDataSourceModel getDynamicDbSourceByCode(String dbSourceCode);

    /**
     * 5. 根据用户名查询用户信息
     * @param username 用户名
     * @return 登录用户信息
     */
    LoginUser getUserByName(String username);

    // ====================== 字典翻译相关 ======================

    /**
     * 6. 【表字典】翻译（单个）
     * @param table 表名
     * @param text  显示字段
     * @param code  存储字段
     * @param key   要翻译的值
     * @return 字典文本
     */
    String translateDictFromTable(String table, String text, String code, String key);

    /**
     * 7. 【普通字典】翻译（单个）
     * @param code 字典编码
     * @param key  字典值
     * @return 字典文本
     */
    String translateDict(String code, String key);

    // ====================== 数据权限相关 ======================

    /**
     * 8. 查询数据权限规则
     * @param component 前端组件
     * @param requestPath 请求路径
     * @param username 用户名
     * @return 数据权限规则
     */
    List<SysPermissionDataRuleModel> queryPermissionDataRule(String component, String requestPath, String username);

    /**
     * 9. 查询用户缓存信息
     * @param username 用户名
     * @return 用户缓存信息（部门、角色、职位）
     */
    SysUserCacheInfo getCacheUser(String username);

    // ====================== 字典查询 ======================

    /**
     * 10. 根据字典编码获取字典项
     * @param code 字典编码
     * @return 字典列表
     */
    List<DictModel> queryDictItemsByCode(String code);

    /**
     * 11. 获取【有效状态】的数据字典项
     * @param code 字典编码
     * @return 有效字典列表
     */
    List<DictModel> queryEnableDictItemsByCode(String code);

    /**
     * 12. 根据表名获取表字典
     * @param table 表名
     * @param text  显示字段
     * @param code  存储字段
     * @return 表字典数据
     */
    List<DictModel> queryTableDictItemsByCode(String table, String text, String code);

    /**
     * 14. 批量翻译多个普通字典
     * @param dictCodes 字典编码，多个以逗号分隔：user_status,sex
     * @param keys      字典值，多个以逗号分隔：1,2
     * @return 翻译结果
     */
    Map<String, List<DictModel>> translateManyDict(String dictCodes, String keys);

    /**
     * 15. 批量翻译【表字典】
     * @param table 表名
     * @param text  显示字段
     * @param code  存储字段
     * @param keys  待翻译的值，逗号分隔
     * @return 翻译结果
     */
    List<DictModel> translateDictFromTableByKeys(String table, String text, String code, String keys);

}