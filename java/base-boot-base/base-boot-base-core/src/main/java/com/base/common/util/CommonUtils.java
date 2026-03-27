package com.base.common.util;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.toolkit.JdbcUtils;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.filter.FileTypeFilter;
import com.base.common.util.oss.OssBootUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.SpringContextUtils;
import org.jeecgframework.poi.util.PoiPublicUtil;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 通用工具类
 * 功能：文件上传、文件名处理、中文判断、数据库类型获取
 *
 * @author base-boot
 */
@Slf4j
public class CommonUtils {

    /**
     * 中文字符正则
     */
    private static final Pattern ZHONGWEN_PATTERN = Pattern.compile("[一-龥]");

    /**
     * 当前系统数据库类型（缓存）
     */
    private static String DB_TYPE = "";
    private static DbType dbTypeEnum = null;

    // ===================== 在线图片上传 =====================

    /**
     * 在线图片上传（支持本地/OSS/Minio）
     */
    public static String uploadOnlineImage(byte[] data, String basePath, String bizPath, String uploadType) {
        String fileName = "image" + Math.round(Math.random() * 100000000000L);
        fileName += "." + PoiPublicUtil.getFileExtendName(data);
        String dbPath = null;

        try {
            if (CommonConstant.UPLOAD_TYPE_LOCAL.equals(uploadType)) {
                // 本地上传
                File file = new File(basePath + File.separator + bizPath + File.separator);
                if (!file.exists()) {
                    file.mkdirs();
                }
                String savePath = file.getPath() + File.separator + fileName;
                File saveFile = new File(savePath);
                FileCopyUtils.copy(data, saveFile);
                dbPath = bizPath + File.separator + fileName;
            } else {
                // OSS / Minio
                InputStream in = new ByteArrayInputStream(data);
                String relativePath = bizPath + "/" + fileName;
                if (CommonConstant.UPLOAD_TYPE_MINIO.equals(uploadType)) {
                    dbPath = MinioUtil.upload(in, relativePath);
                } else if (CommonConstant.UPLOAD_TYPE_OSS.equals(uploadType)) {
                    dbPath = OssBootUtil.upload(in, relativePath);
                }
            }
        } catch (Exception e) {
            log.error("在线图片上传失败", e);
        }
        return dbPath;
    }

    // ===================== 文件名处理 =====================

    /**
     * 清理文件名（去除路径、特殊字符、空格）
     */
    public static String getFileName(String fileName) {
        // 去掉路径
        int unixSep = fileName.lastIndexOf('/');
        int winSep = fileName.lastIndexOf('\\');
        int pos = Math.max(winSep, unixSep);
        if (pos != -1) {
            fileName = fileName.substring(pos + 1);
        }

        // 过滤特殊字符
        fileName = fileName.replace("=", "")
                .replace(",", "")
                .replace("&", "")
                .replace("#", "")
                .replace("“", "")
                .replace("”", "");

        // 去掉空格
        fileName = fileName.replaceAll("\\s", "");
        return fileName;
    }

    // ===================== 中文判断 =====================

    /**
     * 判断字符串是否包含中文
     */
    public static boolean ifContainChinese(String str) {
        if (str.getBytes().length == str.length()) {
            return false;
        }
        Matcher m = ZHONGWEN_PATTERN.matcher(str);
        return m.find();
    }

    // ===================== 文件上传 =====================

    /**
     * 统一全局上传（OSS/Minio）
     */
    public static String upload(MultipartFile file, String bizPath, String uploadType) {
        if (CommonConstant.UPLOAD_TYPE_MINIO.equals(uploadType)) {
            return MinioUtil.upload(file, bizPath);
        } else {
            return OssBootUtil.upload(file, bizPath);
        }
    }

    /**
     * 统一全局上传（带自定义桶）
     */
    public static String upload(MultipartFile file, String bizPath, String uploadType, String customBucket) {
        if (CommonConstant.UPLOAD_TYPE_MINIO.equals(uploadType)) {
            return MinioUtil.upload(file, bizPath, customBucket);
        } else {
            return OssBootUtil.upload(file, bizPath, customBucket);
        }
    }

    /**
     * 本地文件上传
     */
    public static String uploadLocal(MultipartFile mf, String bizPath, String uploadpath) {
        try {
            // 文件类型安全过滤
            FileTypeFilter.fileTypeFilter(mf);
            String orgName = mf.getOriginalFilename();
            orgName = CommonUtils.getFileName(orgName);

            // 生成文件名
            String fileName;
            if (orgName.contains(".")) {
                fileName = orgName.substring(0, orgName.lastIndexOf("."))
                        + "_" + System.currentTimeMillis()
                        + orgName.substring(orgName.lastIndexOf("."));
            } else {
                fileName = orgName + "_" + System.currentTimeMillis();
            }

            // 创建目录
            File file = new File(uploadpath + File.separator + bizPath + File.separator);
            if (!file.exists()) {
                file.mkdirs();
            }

            // 保存文件
            String savePath = file.getPath() + File.separator + fileName;
            File saveFile = new File(savePath);
            FileCopyUtils.copy(mf.getBytes(), saveFile);

            // 拼接DB路径
            String dbPath = oConvertUtils.isNotEmpty(bizPath) ? bizPath + File.separator + fileName : fileName;
            return dbPath.replace("\\", "/");

        } catch (Exception e) {
            log.error("本地文件上传失败", e);
        }
        return "";
    }

    // ===================== 数据库类型获取 =====================

    /**
     * 获取数据库类型（已废弃，推荐用 getDatabaseTypeEnum）
     */
    @Deprecated
    public static String getDatabaseType() {
        if (oConvertUtils.isNotEmpty(DB_TYPE)) {
            return DB_TYPE;
        }
        try {
            DataSource dataSource = SpringContextUtils.getBean(DataSource.class);
            return getDatabaseTypeByDataSource(dataSource);
        } catch (Exception e) {
            log.warn("获取数据库类型失败", e);
            return "";
        }
    }

    /**
     * 获取数据库类型（MyBatis-Plus 枚举）
     */
    public static DbType getDatabaseTypeEnum() {
        if (dbTypeEnum != null) {
            return dbTypeEnum;
        }
        Connection connection = null;
        try {
            DataSource dataSource = SpringContextUtils.getBean(DataSource.class);
            connection = dataSource.getConnection();
            String url = connection.getMetaData().getURL();
            dbTypeEnum = JdbcUtils.getDbType(url);
            return dbTypeEnum;
        } catch (Exception e) {
            log.warn("获取数据库类型失败", e);
            return null;
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                log.error("关闭连接失败", e);
            }
        }
    }

    /**
     * 根据数据源获取数据库类型
     */
    private static String getDatabaseTypeByDataSource(DataSource dataSource) throws SQLException {
        if (oConvertUtils.isEmpty(DB_TYPE)) {
            try (Connection connection = dataSource.getConnection()) {
                DatabaseMetaData md = connection.getMetaData();
                String dbType = md.getDatabaseProductName().toLowerCase();

                if (dbType.contains("mysql")) {
                    DB_TYPE = DataBaseConstant.DB_TYPE_MYSQL;
                } else if (dbType.contains("oracle") || dbType.contains("dm")) {
                    DB_TYPE = DataBaseConstant.DB_TYPE_ORACLE;
                } else if (dbType.contains("sqlserver")) {
                    DB_TYPE = DataBaseConstant.DB_TYPE_SQLSERVER;
                } else if (dbType.contains("postgresql")) {
                    DB_TYPE = DataBaseConstant.DB_TYPE_POSTGRESQL;
                } else if (dbType.contains("mariadb")) {
                    DB_TYPE = DataBaseConstant.DB_TYPE_MARIADB;
                } else {
                    log.error("不支持的数据库类型: {}", dbType);
                }
            }
        }
        return DB_TYPE;
    }
}