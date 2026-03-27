package com.base.common.util.oss;

import com.aliyun.oss.ClientConfiguration;
import com.aliyun.oss.OSSClient;
import com.aliyun.oss.common.auth.DefaultCredentialProvider;
import com.aliyun.oss.model.CannedAccessControlList;
import com.aliyun.oss.model.OSSObject;
import com.aliyun.oss.model.PutObjectResult;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.fileupload.FileItemStream;
import com.base.common.util.CommonUtils;
import com.base.common.util.filter.FileTypeFilter;
import com.base.common.util.filter.StrAttackFilter;
import com.base.common.util.oConvertUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLDecoder;
import java.util.Date;
import java.util.UUID;

/**
 * 阿里云 OSS 文件上传工具类
 * 功能：文件上传、删除、获取文件流、生成临时链接、文件安全过滤
 * 依赖：阿里云OSS SDK
 *
 * @author
 * @date 2019/5/10
 */
@Slf4j
public class OssBootUtil {

    /**
     * 阿里云 OSS 节点地址
     */
    @Getter
    private static String endPoint;

    /**
     * 阿里云 AccessKey ID
     */
    @Getter
    private static String accessKeyId;

    /**
     * 阿里云 AccessKey 密钥
     */
    @Getter
    private static String accessKeySecret;

    /**
     * 存储空间名称（Bucket）
     */
    @Getter
    private static String bucketName;

    /**
     * 静态资源访问域名（CDN/自定义域名）
     */
    @Getter
    private static String staticDomain;

    /**
     * OSS 客户端实例（单例）
     */
    @Getter
    private static OSSClient ossClient = null;

    // ---------------------- 配置注入 ----------------------
    public static void setEndPoint(String endPoint) {
        OssBootUtil.endPoint = endPoint;
    }

    public static void setAccessKeyId(String accessKeyId) {
        OssBootUtil.accessKeyId = accessKeyId;
    }

    public static void setAccessKeySecret(String accessKeySecret) {
        OssBootUtil.accessKeySecret = accessKeySecret;
    }

    public static void setBucketName(String bucketName) {
        OssBootUtil.bucketName = bucketName;
    }

    public static void setStaticDomain(String staticDomain) {
        OssBootUtil.staticDomain = staticDomain;
    }

    // ---------------------- 核心上传方法 ----------------------

    /**
     * 上传 MultipartFile 文件到 OSS（支持自定义Bucket）
     *
     * @param file        上传文件
     * @param fileDir     上传目录
     * @param customBucket 自定义存储空间
     * @return 文件访问URL
     */
    public static String upload(MultipartFile file, String fileDir, String customBucket) {
        String FILE_URL = null;
        initOSS(endPoint, accessKeyId, accessKeySecret);
        StringBuilder fileUrl = new StringBuilder();
        String newBucket = bucketName;

        if (oConvertUtils.isNotEmpty(customBucket)) {
            newBucket = customBucket;
        }

        try {
            // 桶不存在则自动创建
            if (!ossClient.doesBucketExist(newBucket)) {
                ossClient.createBucket(newBucket);
            }

            // 获取原始文件名
            String orgName = file.getOriginalFilename();
            if ("".equals(orgName)) {
                orgName = file.getName();
            }

            // 文件类型安全过滤（禁止jsp、php等）
            FileTypeFilter.fileTypeFilter(file);

            // 处理文件名：增加时间戳防止重名
            orgName = CommonUtils.getFileName(orgName);
            String fileName = !orgName.contains(".")
                    ? orgName + "_" + System.currentTimeMillis()
                    : orgName.substring(0, orgName.lastIndexOf(".")) + "_" + System.currentTimeMillis() + orgName.substring(orgName.lastIndexOf("."));

            // 处理目录斜杠
            if (!fileDir.endsWith("/")) {
                fileDir = fileDir.concat("/");
            }

            // 过滤目录名特殊字符，防止攻击
            fileDir = StrAttackFilter.filter(fileDir);
            fileUrl.append(fileDir).append(fileName);

            // 拼接最终访问URL
            if (oConvertUtils.isNotEmpty(staticDomain) && staticDomain.toLowerCase().startsWith("http")) {
                FILE_URL = staticDomain + "/" + fileUrl;
            } else {
                FILE_URL = "https://" + newBucket + "." + endPoint + "/" + fileUrl;
            }

            // 执行上传
            PutObjectResult result = ossClient.putObject(newBucket, fileUrl.toString(), file.getInputStream());
            if (result != null) {
                log.info("------OSS文件上传成功------{}", fileUrl);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return FILE_URL;
    }

    /**
     * 转换为原始OSS域名URL（替换自定义域名）
     */
    public static String getOriginalUrl(String url) {
        String originalDomain = "https://" + bucketName + "." + endPoint;
        if (url.contains(staticDomain)) {
            url = url.replace(staticDomain, originalDomain);
        }
        return url;
    }

    /**
     * 上传 MultipartFile（默认Bucket）
     */
    public static String upload(MultipartFile file, String fileDir) {
        return upload(file, fileDir, null);
    }

    /**
     * 上传 FileItemStream 文件（旧版上传）
     */
    public static String upload(FileItemStream file, String fileDir) {
        String FILE_URL = null;
        initOSS(endPoint, accessKeyId, accessKeySecret);
        StringBuilder fileUrl = new StringBuilder();
        try {
            String suffix = file.getName().substring(file.getName().lastIndexOf('.'));
            String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;

            if (!fileDir.endsWith("/")) {
                fileDir = fileDir.concat("/");
            }
            fileDir = StrAttackFilter.filter(fileDir);
            fileUrl.append(fileDir).append(fileName);

            if (oConvertUtils.isNotEmpty(staticDomain) && staticDomain.toLowerCase().startsWith("http")) {
                FILE_URL = staticDomain + "/" + fileUrl;
            } else {
                FILE_URL = "https://" + bucketName + "." + endPoint + "/" + fileUrl;
            }

            PutObjectResult result = ossClient.putObject(bucketName, fileUrl.toString(), file.openStream());
            ossClient.setBucketAcl(bucketName, CannedAccessControlList.PublicRead);
            if (result != null) {
                log.info("------OSS文件上传成功------{}", fileUrl);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        return FILE_URL;
    }

    // ---------------------- 文件删除 ----------------------

    /**
     * 根据URL删除文件
     */
    public static void deleteUrl(String url) {
        deleteUrl(url, null);
    }

    /**
     * 根据URL删除文件（支持自定义Bucket）
     */
    public static void deleteUrl(String url, String bucket) {
        String newBucket = bucketName;
        if (oConvertUtils.isNotEmpty(bucket)) {
            newBucket = bucket;
        }

        String bucketUrl;
        if (oConvertUtils.isNotEmpty(staticDomain) && staticDomain.toLowerCase().startsWith("http")) {
            bucketUrl = staticDomain + "/";
        } else {
            bucketUrl = "https://" + newBucket + "." + endPoint + "/";
        }

        url = url.replace(bucketUrl, "");
        ossClient.deleteObject(newBucket, url);
    }

    /**
     * 根据文件名删除文件
     */
    public static void delete(String fileName) {
        ossClient.deleteObject(bucketName, fileName);
    }

    // ---------------------- 获取文件流 ----------------------

    /**
     * 获取OSS文件输入流
     */
    public static InputStream getOssFile(String objectName, String bucket) {
        InputStream inputStream = null;
        try {
            String newBucket = bucketName;
            if (oConvertUtils.isNotEmpty(bucket)) {
                newBucket = bucket;
            }
            initOSS(endPoint, accessKeyId, accessKeySecret);
            OSSObject ossObject = ossClient.getObject(newBucket, objectName);
            inputStream = new BufferedInputStream(ossObject.getObjectContent());
        } catch (Exception e) {
            log.info("文件获取失败{}", e.getMessage());
        }
        return inputStream;
    }

    /**
     * 获取OSS文件流（默认Bucket）
     */
    public static InputStream getOssFile(String objectName) {
        return getOssFile(objectName, null);
    }

    // ---------------------- 生成临时授权链接 ----------------------

    /**
     * 获取文件临时访问URL（带过期时间）
     */
    public static String getObjectURL(String bucketName, String objectName, Date expires) {
        initOSS(endPoint, accessKeyId, accessKeySecret);
        try {
            if (ossClient.doesObjectExist(bucketName, objectName)) {
                URL url = ossClient.generatePresignedUrl(bucketName, objectName, expires);
                return URLDecoder.decode(url.toString(), "UTF-8");
            }
        } catch (Exception e) {
            log.info("文件路径获取失败{}", e.getMessage());
        }
        return null;
    }

    // ---------------------- 初始化OSS客户端 ----------------------

    /**
     * 初始化 OSS 客户端（单例）
     */
    private static OSSClient initOSS(String endpoint, String accessKeyId, String accessKeySecret) {
        if (ossClient == null) {
            ossClient = new OSSClient(endpoint,
                    new DefaultCredentialProvider(accessKeyId, accessKeySecret),
                    new ClientConfiguration());
        }
        return ossClient;
    }

    // ---------------------- 流上传 ----------------------

    /**
     * 直接使用 InputStream 上传
     *
     * @param stream       文件流
     * @param relativePath 上传相对路径
     * @return 访问URL
     */
    public static String upload(InputStream stream, String relativePath) {
        String FILE_URL;
        initOSS(endPoint, accessKeyId, accessKeySecret);

        if (oConvertUtils.isNotEmpty(staticDomain) && staticDomain.toLowerCase().startsWith("http")) {
            FILE_URL = staticDomain + "/" + relativePath;
        } else {
            FILE_URL = "https://" + bucketName + "." + endPoint + "/" + relativePath;
        }

        PutObjectResult result = ossClient.putObject(bucketName, relativePath, stream);
        ossClient.setBucketAcl(bucketName, CannedAccessControlList.PublicRead);
        if (result != null) {
            log.info("------OSS文件上传成功------{}", relativePath);
        }
        return FILE_URL;
    }
}