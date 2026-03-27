package com.base.common.api.dto;

import lombok.Data;

import javax.servlet.http.HttpServletResponse;
import java.io.Serializable;

/**
 * 文件下载 DTO
 * 微服务（Cloud）远程调用专用传输对象
 * 用于文件下载、文件预览、文件流传输业务
 *
 * @author base
 */
@Data
public class FileDownDTO implements Serializable {

    /**
     * 序列化版本ID
     */
    private static final long serialVersionUID = 6749126258686446019L;

    /**
     * 文件实际存储路径（服务器/MinIO/OBS路径）
     */
    private String filePath;

    /**
     * 文件上传目录（业务模块目录）
     */
    private String uploadpath;

    /**
     * 文件上传类型（local/minio/alioss等）
     */
    private String uploadType;

    /**
     * 【重要】
     * 微服务之间传输 DTO 时，HttpServletResponse 不能序列化！
     * 所以这里必须加 transient 关键字，禁止被序列化
     */
    private transient HttpServletResponse response;

    /**
     * 无参构造（序列化必须）
     */
    public FileDownDTO() {
    }

    /**
     * 全参构造
     *
     * @param filePath    文件存储路径
     * @param uploadpath  上传目录
     * @param uploadType  上传类型
     * @param response    响应对象（仅本地使用，不远程传输）
     */
    public FileDownDTO(String filePath, String uploadpath, String uploadType, HttpServletResponse response) {
        this.filePath = filePath;
        this.uploadpath = uploadpath;
        this.uploadType = uploadType;
        this.response = response;
    }
}