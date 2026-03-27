package com.base.common.util;

import java.io.*;

/**
 * 文件操作工具类
 * 提供文件重命名、文件/文件夹拷贝、路径格式化等功能
 *
 * @author base-boot
 */
public class FileUtils {

    /**
     * 重命名文件
     *
     * @param path    文件夹路径
     * @param oldName 原文件名
     * @param newName 新文件名
     */
    public static void renameFile(String path, String oldName, String newName) {
        if (oldName.equals(newName)) {
            return;
        }

        File oldFile = new File(path + "/" + oldName);
        File newFile = new File(path + "/" + newName);

        if (!newFile.exists()) {
            oldFile.renameTo(newFile);
        }
    }

    /**
     * 拷贝文件
     *
     * @param srcPath  源文件路径
     * @param destDir  目标目录
     * @param fileName 目标文件名
     * @return 是否成功
     */
    public static boolean copyFile(String srcPath, String destDir, String fileName) {
        File srcFile = new File(srcPath);
        File destFolder = new File(destDir);

        if (!srcFile.exists()) {
            return false;
        }

        if (!destFolder.exists() && !destFolder.mkdirs()) {
            return false;
        }

        File destFile = new File(destDir + File.separator + fileName);

        try (FileInputStream fis = new FileInputStream(srcFile);
             FileOutputStream fos = new FileOutputStream(destFile)) {

            byte[] buffer = new byte[1024 * 5];
            int len;
            while ((len = fis.read(buffer)) != -1) {
                fos.write(buffer, 0, len);
            }
            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 拷贝文件夹（递归）
     *
     * @param srcDir  源文件夹
     * @param destDir 目标文件夹
     * @return 是否成功
     */
    public static boolean copyFolder(String srcDir, String destDir) {
        File srcFolder = new File(srcDir);
        File destFolder = new File(destDir);

        if (!srcFolder.exists() || !srcFolder.isDirectory()) {
            return false;
        }

        if (!destFolder.exists() && !destFolder.mkdirs()) {
            return false;
        }

        String[] files = srcFolder.list();
        if (files == null) {
            return false;
        }

        for (String fileName : files) {
            File srcFile = new File(srcFolder, fileName);
            File destFile = new File(destFolder, fileName);

            if (srcFile.isDirectory()) {
                copyFolder(srcFile.getAbsolutePath(), destFile.getAbsolutePath());
            } else {
                copyFile(srcFile.getAbsolutePath(), destFolder.getAbsolutePath(), srcFile.getName());
            }
        }
        return true;
    }

    /**
     * 格式化文件存储路径（支持按日期分目录）
     *
     * @param basePath    基础路径
     * @param configPath  配置路径
     * @param addDay      是否添加日期目录
     * @return 格式化后的路径
     */
    public static String formatFilePath(String basePath, String configPath, boolean addDay) {
        if (StringUtil.isNotEmpty(configPath)) {
            if (!configPath.startsWith("/")) {
                basePath += "/";
            }
            basePath += configPath;
        }

        if (addDay) {
            if (!basePath.endsWith("/")) {
                basePath += "/";
            }
            basePath += DateUtils.getDate("yyyyMMdd");
        }

        return basePath;
    }
}