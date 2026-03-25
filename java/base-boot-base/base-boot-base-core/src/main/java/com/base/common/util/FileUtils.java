package com.base.common.util;

import java.io.*;

public class FileUtils {

    /**
     * 重命名文件
     * @param path    文件夹路径
     * @param oldName 要重命名的文件名称
     * @param newName 重命名后的文件名称
     */
    public static void renameFile(String path, String oldName, String newName){
        if(!oldName.equals(newName)){
            File oldFile = new File(path+"/"+oldName);
            File newFile = new File(path+"/"+newName);
            if(newFile.exists()){
                //System.out.println(newName+"已经存在");
            } else {
                oldFile.renameTo(newFile);
            }
        }
    }

    /**
     * 拷贝文件
     * @param file1  要拷贝的文件路径
     * @param file2  要复制到的文件夹目录
     * @param filename
     * @return
     */
    public static boolean copyFile(String file1, String file2,String filename) {
        File in = new File(file1);
        File out = new File(file2);
        //要拷贝的文件
        if (!in.exists()) {
            //System.out.println(in.getAbsolutePath() + "要拷贝的文件路径错误！！！");
            return false;
        }
        //目标文件夹
        if (!out.exists()) {
            out.mkdirs();
        }
        FileInputStream fis = null;
        FileOutputStream fos = null;
        try {
            //创建读取 要拷贝的文件
            fis = new FileInputStream(in);
            //创建 要复制到的文件
            fos = new FileOutputStream(new File(file2 + "\\" + filename));
        } catch (FileNotFoundException e) {
            //e.printStackTrace();
        }
        int c;
        //创建字节数组
        byte[] b = new byte[1024 * 5];
        try {
            //写入文件
            while ((c = fis.read(b)) != -1) {
                fos.write(b, 0, c);
            }
            fis.close();
            fos.flush();
            fos.close();
        } catch (IOException e) {
            //e.printStackTrace();
        }
        return false;
    }

    /**
     * 拷贝文件夹
     * @param file1 要拷贝的文件夹
     * @param file2 拷贝的文件夹
     * @return
     */
    public static boolean copyFolder(String file1, String file2) {
        File in = new File(file1);
        File out = new File(file2);
        //要拷贝的文件夹
        if (!in.exists()) {
            //System.out.println(in.getAbsolutePath() + "要拷贝的文件夹路径错误！！！");
            return false;
        }
        //目标文件夹
        if (!out.exists()) {
            out.mkdirs();
        }
        //要拷贝的文件夹下的文件或文件夹
        String[] file = in.list();
//		File[] file = in.listFiles();
        FileInputStream fis = null;
        FileOutputStream fos = null;
        File temp = null;
        for (int i = 0; i < file.length; i++) {

            if (file1.endsWith(File.separator)) {
                temp = new File(file1 + file[i]);
            } else {
                temp = new File(file1 + File.separator + file[i]);
            }
            //是文件
            if (temp.isFile()) {
                try {
                    //创建读取 要拷贝的文件
                    fis = new FileInputStream(temp.getAbsolutePath());
                    //创建写入 要拷贝的文件
                    fos = new FileOutputStream(new File(file2 + "\\" + temp.getName()));
                } catch (FileNotFoundException e) {
                    //e.printStackTrace();
                }
            } else if (temp.isDirectory()) {
                //是文件夹
                copyFolder(temp.getAbsolutePath(), file2 + "\\" + temp.getName());
            }
            int c;
            //创建字节数组
            byte[] b = new byte[1024 * 5];
            try {
                //写入文件
                while ((c = fis.read(b)) != -1) {
                    fos.write(b, 0, c);
                }
                fis.close();
                fos.flush();
                fos.close();
            } catch (IOException e) {
                //e.printStackTrace();
            }
        }
        return false;
    }

    public static String formatFilePath(String savepath,String configpath,boolean addday){
        if(StringUtil.isNotEmpty(configpath)){
            if(!configpath.startsWith("/")){
                savepath = savepath+"/";
            }
            savepath= savepath+configpath;
        }
        if(addday){
            if(!savepath.endsWith("/")){
                savepath = savepath+"/";
            }
            savepath=savepath+DateUtils.getDate("yyyyMMdd");
        }
        return savepath;
    }
}
