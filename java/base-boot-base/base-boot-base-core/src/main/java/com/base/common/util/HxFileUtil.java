package com.base.common.util;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.Session;

import java.io.File;
import java.text.DecimalFormat;
import java.util.List;
import java.util.UUID;

public class HxFileUtil {

//    public static String sftpDown(String filename, String uploadpath, SysBaseRemoteApi sysBaseRemoteApi,boolean istar){
//        try {
//            String fileqz = filename.substring(0, filename.lastIndexOf("."));
//            File downpath = new File(uploadpath + ParamConstants.STP_DOWN_LOCAL_PATH);
//            if(!downpath.exists()){
//                downpath.mkdirs();
//            }
//            String downfile = uploadpath + ParamConstants.STP_DOWN_LOCAL_PATH + fileqz + UUID.randomUUID().toString() + ".tar";
//            String port = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_PORT);
//            String sftp_ip = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_IP);
//            String sftp_user = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_USER);
//            String sftp_pass = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_PASS);
//            String sftp_down_dict = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_DOWN_PATH);
//            Session sshSession = null;
//            ChannelSftp ftp = SftpUtils.getConnectIP(sshSession, sftp_ip, port, sftp_user, sftp_pass);
//            boolean f = SftpUtils.download(sftp_down_dict, filename, downfile, ftp, sshSession);
//            if (!f) {
//                return null;
//            }
//            if(istar){
//                //下载sftp文件进行解压
//                String untarpath = downfile.replace(".tar","");
//                TarUtils.dearchive(downfile,untarpath);
//            }
//            return downfile;
//        }catch(Exception e){
//            return null;
//        }
//    }
//
//
//    public static boolean sftpUp(String filename,String uploadname,SysBaseRemoteApi sysBaseRemoteApi){
//        try {
//            String port = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_PORT);
//            String sftp_ip = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_IP);
//            String sftp_pass = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_PASS);
//            String sftp_user = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_USER);
//            String sftp_up_dict = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_UP_PATH);
//            Session sshSession = null;
//            ChannelSftp ftp = SftpUtils.getConnectIP(sshSession, sftp_ip, port, sftp_user, sftp_pass);
//            boolean f = SftpUtils.upload(sftp_up_dict, filename, uploadname, ftp, sshSession);
//            return f;
//        }catch(Exception e){
//            return false;
//        }
//    }
//
//
//    public static boolean sftpUpTkTar(String filename, String uploadname, String uploadpath, SysBaseRemoteApi sysBaseRemoteApi, String[] filelist,String basepath){
//        try {
//            DecimalFormat df=new DecimalFormat("00");
//            File path = new File(basepath);
//            if(!path.exists()){
//                path.mkdirs();
//            }
//            //拷贝需要提交的文件到固定文件夹下
//            int index = 1;
//            for(String att : filelist){
//                String filetype = att.substring(att.lastIndexOf("."));
////                if("sftp".equals(uploadType)) {
////                    this.copySftpFile(att, basepath, "loan_purp_contract" + df.format(index) + filetype);
////                }else{
//                    FileUtils.copyFile(uploadpath+"/"+att,basepath,"loan_purp_contract" + df.format(index) + filetype);
////                }
//            }
//            TarUtils.archive(basepath,basepath+".tar");
//            String port = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_PORT);
//            String sftp_ip = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_IP);
//            String sftp_pass = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_PASS);
//            String sftp_user = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_USER);
//            String sftp_up_dict = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_UP_PATH);
//            Session sshSession = null;
//            ChannelSftp ftp = SftpUtils.getConnectIP(sshSession, sftp_ip, port, sftp_user, sftp_pass);
//            boolean f = SftpUtils.upload(sftp_up_dict, filename, uploadname, ftp, sshSession);
//            return f;
//        }catch(Exception e){
//            return false;
//        }
//    }
//
//    public static boolean sftpUpEsTar(String filename, String uploadname, String uploadpath, SysBaseRemoteApi sysBaseRemoteApi, List<String> filelist,String basepath){
//        try {
//            DecimalFormat df=new DecimalFormat("00");
//            File path = new File(basepath);
//            if(!path.exists()){
//                path.mkdirs();
//            }
//            //拷贝需要提交的文件到固定文件夹下
//            int index = 1;
//            for(String att : filelist){
//                String[] atts = att.split(",");
////                String filetype = att.substring(att.lastIndexOf("."));
////                if("sftp".equals(uploadType)) {
////                    this.copySftpFile(att, basepath, "loan_purp_contract" + df.format(index) + filetype);
////                }else{
//                FileUtils.copyFile(uploadpath+"/"+atts[0],basepath,atts[1]);
////                }
//            }
//            TarUtils.archive(basepath,basepath+".tar");
//            String port = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_PORT);
//            String sftp_ip = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_IP);
//            String sftp_pass = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_PASS);
//            String sftp_user = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_USER);
//            String sftp_up_dict = sysBaseRemoteApi.queryZdparamsByKey(ParamConstants.STP_UP_PATH);
//            Session sshSession = null;
//            ChannelSftp ftp = SftpUtils.getConnectIP(sshSession, sftp_ip, port, sftp_user, sftp_pass);
//            boolean f = SftpUtils.upload(sftp_up_dict, filename, uploadname, ftp, sshSession);
//            return f;
//        }catch(Exception e){
//            return false;
//        }
//    }
}
