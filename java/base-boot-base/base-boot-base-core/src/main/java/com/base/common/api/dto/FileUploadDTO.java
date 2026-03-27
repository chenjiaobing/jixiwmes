package com.base.common.api.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;

/**
 * 文件上传 DTO
 * 微服务（Cloud）API 远程调用专用传输对象
 * 注意：MultipartFile 仅支持【本地调用】，不可远程传输
 *
 * @author base
 */
@Data
public class FileUploadDTO implements Serializable {

    private static final long serialVersionUID = -4111953058578954386L;

    /**
     * 上传文件对象
     * 【重要】transient 禁止序列化，防止微服务远程调用崩溃
     */
    private transient MultipartFile file;

    /**
     * 业务上传路径（模块目录，如：user/avatar）
     */
    private String bizPath;

    /**
     * 上传类型（local / minio / oss / obs 等）
     */
    private String uploadType;

    /**
     * 自定义桶名称（MinIO/OBS 专用）
     */
    private String customBucket;

    /**
     * 无参构造
     * 序列化、反射实例化必需
     */
    public FileUploadDTO() {
    }

    /**
     * 基础上传构造（不指定桶）
     *
     * @param file       上传文件
     * @param bizPath    业务路径
     * @param uploadType 上传类型
     */
    public FileUploadDTO(MultipartFile file, String bizPath, String uploadType) {
        this.file = file;
        this.bizPath = bizPath;
        this.uploadType = uploadType;
    }

    /**
     * 完整构造（指定自定义桶）
     *
     * @param file          上传文件
     * @param bizPath       业务路径
     * @param uploadType    上传类型
     * @param customBucket  自定义存储桶
     */
    public FileUploadDTO(MultipartFile file, String bizPath, String uploadType, String customBucket) {
        this.file = file;
        this.bizPath = bizPath;
        this.uploadType = uploadType;
        this.customBucket = customBucket;
    }
}