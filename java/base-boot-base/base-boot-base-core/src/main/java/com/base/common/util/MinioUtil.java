package com.base.common.util;

import com.base.common.util.filter.FileTypeFilter;
import com.base.common.util.filter.StrAttackFilter;
import io.minio.*;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * Minio 文件上传工具类
 *
 * @author base-boot
 */
@Slf4j
public class MinioUtil {
    @Getter
    private static String minioUrl;
    private static String minioName;
    private static String minioPass;
    @Getter
    private static String bucketName;

    public static void setMinioUrl(String minioUrl) {
        MinioUtil.minioUrl = minioUrl;
    }

    public static void setMinioName(String minioName) {
        MinioUtil.minioName = minioName;
    }

    public static void setMinioPass(String minioPass) {
        MinioUtil.minioPass = minioPass;
    }

    public static void setBucketName(String bucketName) {
        MinioUtil.bucketName = bucketName;
    }

    private static MinioClient minioClient;

    /**
     * 上传文件
     */
    public static String upload(MultipartFile file, String bizPath, String customBucket) {
        if (file == null || file.isEmpty()) {
            return "";
        }

        String fileUrl = "";
        bizPath = StrAttackFilter.filter(bizPath);
        String newBucket = oConvertUtils.isNotEmpty(customBucket) ? customBucket : bucketName;

        try {
            initMinio();
            createBucketIfNotExists(newBucket);

            // 文件类型过滤
            FileTypeFilter.fileTypeFilter(file);

            String orgName = getOriginalFilename(file);
            orgName = CommonUtils.getFileName(orgName);

            // 生成文件名
            String objectName = generateObjectName(bizPath, orgName);

            // 上传
            try (InputStream stream = file.getInputStream()) {
                PutObjectArgs objectArgs = PutObjectArgs.builder()
                        .bucket(newBucket)
                        .object(objectName)
                        .contentType("application/octet-stream")
                        .stream(stream, stream.available(), -1)
                        .build();
                minioClient.putObject(objectArgs);
            }

            fileUrl = newBucket + "/" + objectName;

        } catch (Exception e) {
            log.error("Minio上传文件失败", e);
        }
        return fileUrl;
    }

    public static String upload(MultipartFile file, String bizPath) {
        return upload(file, bizPath, null);
    }

    /**
     * 获取文件流
     */
    public static InputStream getMinioFile(String bucketName, String objectName) {
        try {
            initMinio();
            GetObjectArgs args = GetObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .build();
            return minioClient.getObject(args);
        } catch (Exception e) {
            log.error("Minio获取文件失败", e);
            return null;
        }
    }

    /**
     * 删除文件
     */
    public static void removeObject(String bucketName, String objectName) {
        try {
            initMinio();
            RemoveObjectArgs args = RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .build();
            minioClient.removeObject(args);
        } catch (Exception e) {
            log.error("Minio删除文件失败", e);
        }
    }

    /**
     * 获取文件外链
     */
    public static String getObjectURL(String bucketName, String objectName, Integer expires) {
        try {
            initMinio();
            GetPresignedObjectUrlArgs args = GetPresignedObjectUrlArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .expiry(expires)
                    .build();
            String url = minioClient.getPresignedObjectUrl(args);
            return URLDecoder.decode(url, String.valueOf(StandardCharsets.UTF_8));
        } catch (Exception e) {
            log.error("Minio获取文件链接失败", e);
            return null;
        }
    }

    /**
     * 流上传
     */
    public static String upload(InputStream stream, String relativePath) {
        if (stream == null) {
            return null;
        }

        try {
            initMinio();
            createBucketIfNotExists(bucketName);

            PutObjectArgs args = PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(relativePath)
                    .contentType("application/octet-stream")
                    .stream(stream, stream.available(), -1)
                    .build();
            minioClient.putObject(args);

            return "/" + bucketName + "/" + relativePath;
        } catch (Exception e) {
            log.error("Minio流上传失败", e);
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // 私有工具方法
    // -------------------------------------------------------------------------

    private static void initMinio() throws Exception {
        if (minioClient == null) {
            minioClient = MinioClient.builder()
                    .endpoint(minioUrl)
                    .credentials(minioName, minioPass)
                    .build();
        }
    }

    private static void createBucketIfNotExists(String bucket) throws Exception {
        if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            log.info("Minio创建Bucket: {}", bucket);
        }
    }

    private static String getOriginalFilename(MultipartFile file) {
        String name = file.getOriginalFilename();
        if (oConvertUtils.isEmpty(name)) {
            name = file.getName();
        }
        return name;
    }

    private static String generateObjectName(String bizPath, String orgName) {
        String fileName;
        if (orgName.contains(".")) {
            String base = orgName.substring(0, orgName.lastIndexOf("."));
            String ext = orgName.substring(orgName.lastIndexOf("."));
            fileName = base + "_" + System.currentTimeMillis() + ext;
        } else {
            fileName = orgName + "_" + System.currentTimeMillis();
        }

        String objectName = bizPath + "/" + fileName;
        if (objectName.startsWith("/")) {
            objectName = objectName.substring(1);
        }
        return objectName;
    }
}