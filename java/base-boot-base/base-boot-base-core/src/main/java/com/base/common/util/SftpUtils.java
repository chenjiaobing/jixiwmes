package com.base.common.util;

import com.jcraft.jsch.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.*;

public class SftpUtils {

    /**
     * 获取ChannelSftp
     */
    public static ChannelSftp getConnectIP(Session sshSession,String host, String sOnlineSftpPort, String username, String password) {
        int port = 0;
        if (!("".equals(sOnlineSftpPort)) && null != sOnlineSftpPort) {
            port = Integer.parseInt(sOnlineSftpPort);
        }
        ChannelSftp sftp = null;
        try {
            JSch jsch = new JSch();
            jsch.getSession(username, host, port);
            sshSession = jsch.getSession(username, host, port);
            sshSession.setPassword(password);
            Properties sshConfig = new Properties();
            sshConfig.put("StrictHostKeyChecking", "no");
            sshSession.setConfig(sshConfig);
            sshSession.connect();
            Channel channel = sshSession.openChannel("sftp");
            channel.connect();
            sftp = (ChannelSftp) channel;
        } catch (Exception e) {
            //e.printStackTrace();
        }
        return sftp;
    }

    /**
     * 上传
     */
    public static boolean upload(String directory, String uploadFile,String uploadname, ChannelSftp sftp,Session sshSession) {
        try {
            File file = new File(uploadFile);
            upload(directory, new FileInputStream(file), uploadname, sftp, sshSession);
        }catch (Exception e) {
            //e.printStackTrace();
            return false;
        }
        return true;
    }

    public static boolean upload(String directory, InputStream uploadFile, String uploadname, ChannelSftp sftp, Session sshSession) {
        try {
            createDir(directory,sftp);
            sftp.put(uploadFile, uploadname);
        } catch (Exception e) {
            //e.printStackTrace();
            return false;
        } finally {
            if (sftp.isConnected()) {
                sftp.disconnect();
            }
            if(sshSession!=null){
                sshSession.disconnect();
            }
        }
        return true;
    }

    /**
     * 下载
     */
    public static boolean download(String directory, String downloadFile, String saveFile, ChannelSftp sftp,Session sshSession) {
        try {
            sftp.cd(directory);
            File file = new File(saveFile);
            sftp.get(downloadFile, new FileOutputStream(file));
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            if (sftp.isConnected()) {
                sftp.disconnect();
            }
            if(sshSession!=null){
                sshSession.disconnect();
            }

        }
        return true;
    }


    public static Map<String,List<String>> downloadBatch(String directory, String whitefile, String savepath, ChannelSftp sftp, Session sshSession) {
        Map<String,List<String>> ret = new HashMap<>();
        List<String> sftplist = new ArrayList<>();
        List<String> locallist = new ArrayList<>();
        if(!savepath.endsWith("/")){
            savepath = savepath+"/";
        }
        try {
            sftp.cd(directory);
            ListIterator a = sftp.ls(directory).listIterator();
            String uuid = UUIDGenerator.generate();
            while (a.hasNext()) {
                String sftpname = (String) a.next();
                String filepre = sftpname.substring(0,sftpname.lastIndexOf("."));
                String filehz = sftpname.substring(sftpname.lastIndexOf(".")+1);
                String localname = filepre+uuid+"."+filehz;
                String localsavepath = savepath + localname;
                File file = new File(localsavepath);
                sftp.get(sftpname, new FileOutputStream(file));
                sftplist.add(sftpname);
                locallist.add(localname);
            }
            if(sftplist!=null && sftplist.size()>0){
                ret.put("sftp",sftplist);
                ret.put("local",locallist);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ret;
        } finally {
            if (sftp.isConnected()) {
                sftp.disconnect();
            }
            if(sshSession!=null){
                sshSession.disconnect();
            }
        }
        return ret;
    }

    public static InputStream getStream(String directory, String downloadFile,ChannelSftp sftp,Session sshSession) {
        try {
            sftp.cd(directory);
            String[] tmp = downloadFile.split("/");
            for(int i=0;i<tmp.length-1;i++){
                sftp.cd(tmp[i]);
            }
            return sftp.get(tmp[tmp.length-1]);
        } catch (Exception e) {
            //e.printStackTrace();
            return null;
        } finally {
            if (sftp.isConnected()) {
                sftp.disconnect();
            }
            if(sshSession!=null){
                sshSession.disconnect();
            }
        }
    }

    /**
     * 查看
     */
    public static List<String> check(String directory, ChannelSftp sftp,Session sshSession) {
        List<String> fileList = new ArrayList<>();
        try {
            sftp.cd(directory);
            ListIterator a = sftp.ls(directory).listIterator();
            while (a.hasNext()) {
                fileList.add((String) a.next());
            }

        } catch (Exception e) {
            //e.printStackTrace();
        } finally {
            if (sftp.isConnected()) {
                sftp.disconnect();
            }
            if(sshSession!=null){
                sshSession.disconnect();
            }
        }
        return fileList;
    }
    /**
     * 获取某名字开头的文件名
     */
    public static String getStartFileName(String filename,String directory, ChannelSftp sftp,Session sshSession) {
        String findfile = "";
        try {
            sftp.cd(directory);
            ListIterator a = sftp.ls(directory).listIterator();
            while (a.hasNext()) {
                String file = (String)a.next();
                if(file!=null && file.startsWith(filename)){
                    findfile = file;
                    break;
                }
            }

        } catch (Exception e) {
            //e.printStackTrace();
        } finally {
            if (sftp.isConnected()) {
                sftp.disconnect();
            }
            if(sshSession!=null){
                sshSession.disconnect();
            }
        }
        return findfile;
    }

    /**
     * 删除
     */
    public static void delete(String directory, String deleteFile, ChannelSftp sftp,Session sshSession) {
        try {
            sftp.cd(directory);
            sftp.rm(deleteFile);
        } catch (Exception e) {
            //e.printStackTrace();
        } finally {
            if (sftp.isConnected()) {
                sftp.disconnect();
            }
            if(sshSession!=null){
                sshSession.disconnect();
            }
        }
    }

    /**
     * 创建一个文件目录
     */
    public static void createDir(String createpath, ChannelSftp sftp){
        try {
            if (isDirExist(createpath,sftp)) {
                sftp.cd(createpath);
                return;
            }
            String[] pathArry = createpath.split("/");
            StringBuffer filePath = new StringBuffer("/");
            for (String path : pathArry) {
                if (path.equals("")) {
                    continue;
                }
                filePath.append(path + "/");
                if (isDirExist(filePath.toString(),sftp)) {
                    sftp.cd(filePath.toString());
                } else {
                    // 建立目录
                    sftp.mkdir(filePath.toString());
                    // 进入并设置为当前目录
                    sftp.cd(filePath.toString());
                }
            }
            sftp.cd(createpath);
        } catch (Exception e) {
            //e.printStackTrace();
        }
    }

    /**
     * 判断目录是否存在
     */
    public static boolean isDirExist(String directory,ChannelSftp sftp) {
        boolean isDirExistFlag = false;
        try {
            SftpATTRS sftpATTRS = sftp.lstat(directory);
            isDirExistFlag = true;
            return sftpATTRS.isDir();
        } catch (Exception e) {
            if (e.getMessage().equalsIgnoreCase("no such file")) {
                isDirExistFlag = false;
            }
        }
        return isDirExistFlag;
    }



//    public static void main(String[] args) {
//        Session sshSession = null;
//        ChannelSftp ftp = getConnectIP(sshSession,"127.0.0.1", "22", "", "");
//        check("", ftp,sshSession);
//    }
}
