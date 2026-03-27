package com.base.common.api;

import com.base.common.api.vo.OaWpsModel;

/**
 * WPS 在线文档通用基础 API 接口
 * 功能：WPS 文档查询、下载、存储、删除
 * 适用：OA 模块 + 在线文档编辑
 *
 * @author wangshuai
 * @date 2020-07-09
 * @version V1.0
 */
public interface IWpsBaseAPI {

    /**
     * 根据ID获取WPS文档信息
     *
     * @param id 文档主键ID
     * @return OaWpsModel 文档对象
     */
    OaWpsModel getById(String id);

    /**
     * 根据OSS文件路径下载文件
     *
     * @param objectName OSS文件路径
     * @param basePath 本地存储基础路径
     * @param fileName 下载保存的文件名
     */
    void downloadOosFiles(String objectName, String basePath, String fileName);

    /**
     * 设置WPS上下文数据（用于业务逻辑判断）
     *
     * @param type  类型标识
     * @param text  内容文本
     */
    void context(String type, String text);

    /**
     * 根据ID删除WPS文档相关信息
     *
     * @param id 文档主键ID
     */
    void deleteById(String id);
}