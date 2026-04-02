package com.base.modules.api;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.util.*;
import com.base.modules.base.entity.*;
import com.base.modules.base.service.*;
import com.jcraft.jsch.ChannelSftp;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.mm;
import org.jeecgframework.poi.excel.ExcelExportUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.mail.*;
import javax.mail.internet.MimeMessage;
import java.io.File;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service
public class FileApiImpl implements FileApi{

    @Autowired
    private IBaseMailConfigService baseMailConfigService;
    @Autowired
    private IBaseMailLogService baseMailLogService;
    @Autowired
    private IBaseSftpConfigService baseSftpConfigService;
    @Autowired
    private IBaseSftpLogService baseSftpLogService;
    @Autowired
    private IBaseReadConfigService baseReadConfigService;

    @Value("${base.path.upload}")
    private String upLoadPath;

    @Override
    public Result<?> downMailAttach(String group){
        Date start = new Date();
        LambdaQueryWrapper<BaseMailConfig> w1 =new LambdaQueryWrapper<>();
        if(StringUtil.isNotEmpty(group)){
            w1.eq(BaseMailConfig::getConfigGroup,group);
        }
        w1.isNotNull(BaseMailConfig::getConfigGroup);
        List<BaseMailConfig> configlist = baseMailConfigService.list(w1);
        List<BaseMailLog> loglist = new ArrayList<>();
        try {
            String dateformat = "yyyy-MM-dd HH:mm:ss";
            for (BaseMailConfig config : configlist) {
                if (StringUtil.isEmpty(config.getMailHost()) || StringUtil.isEmpty(config.getMailPass())
                        || StringUtil.isEmpty(config.getMailUser()) || StringUtil.isEmpty(config.getMailProtrol())) {
                    //配置不全，不进行下载
                    continue;
                }
                String savepath = FileUtils.formatFilePath(upLoadPath,config.getSavepath(),true);
                File filepath = new File(savepath);
                if(!filepath.exists()){
                    filepath.mkdirs();
                }
                Properties props = new Properties();
                Session session = Session.getDefaultInstance(props, null);
                //protrol一般为imap
                Store store = session.getStore(config.getMailProtrol());
                store.connect(config.getMailHost(), config.getMailUser(), config.getMailPass());
                Folder folder = store.getFolder("INBOX");
                //下载完就直接置为已读
                folder.open(Folder.READ_WRITE);
                Message[] message = folder.getMessages();
                PraseMimeMessage pmm = null;
                for (int i = 0; i < message.length; i++) {
                    if(!pmm.isNew()){
                        //如果是已读邮件，就不进行下载
                        continue;
                    }
                    //白名单邮件过滤
                    if("0".equals(config.getAllMail())){
                        if(StringUtil.isNotEmpty(config.getWhiteMail())){
                            if((","+config.getWhiteMail()+",").indexOf(","+pmm.getFrom1()+",")==-1){
                                log.error("拦截非白名单邮箱："+ pmm.getFrom1());
                                continue;
                            }
                        }
                    }
                    pmm = new PraseMimeMessage((MimeMessage) message[i]);
                    pmm.getMailContent((Part) message[i]); // 根据内容的不同解析邮件
                    pmm.setDateFormat(dateformat);
                    //保存附件到本地
                    pmm.setAttachPath(savepath); // 设置邮件附件的保存路径
                    pmm.saveAttachMent((Part) message[i]); // 保存附件
                    if("0".equals(config.getAllSave())){
                        if(StringUtil.isNotEmpty(config.getWhiteFile())){
                            List<String> filelist = pmm.getFilename();
                            for(String filename : filelist){
                                String filehz = filename.substring(filename.lastIndexOf(".")+1);
                                if((","+config.getWhiteFile()+",").indexOf(","+filehz+",")==-1){
                                    log.error("拦截非白名单文件："+ filename);
                                    //删除文件
                                    File file = new File(filename);
                                    file.delete();
                                    pmm.delFilename(filename);
                                }
                            }
                        }
                    }
                    if(pmm.getFilename().size()==0){
                        //没有文件，不存日志
                        continue;
                    }
                    List<String> filelist = pmm.getFilename();
                    //保存日志
                    for(String filename : filelist) {
                        BaseMailLog maillog = new BaseMailLog();
                        maillog.setConfigGroup(config.getConfigGroup());
                        maillog.setIsRead("0");
                        maillog.setMailAttach(filename);
                        maillog.setMailContent(pmm.getBodyText().length() > 500 ? pmm.getBodyText().substring(0, 500) : pmm.getBodyText());
                        maillog.setMailId(pmm.getMessageId());
                        maillog.setMailTitle(pmm.getSubject());
                        maillog.setRecMail(pmm.getMailAddress("TO"));
                        maillog.setSendMail(pmm.getFrom1());
                        maillog.setRecTime(DateUtils.str2Date(pmm.getSendDate(), new SimpleDateFormat(dateformat)));
                        baseMailLogService.save(maillog);
                        loglist.add(maillog);
                    }
                }
            }
            //反射调用文件读取
            this.readFile(loglist,null,"mail");
        }catch (Exception e){
            e.printStackTrace();
            log.error("邮件下载失败："+e.getMessage());
            return Result.error(e.getMessage());
        }
        Date end = new Date();
        return Result.OK("邮件下载成功,耗时="+(start.getTime()-end.getTime())+",下载邮件数:"+loglist.size());
    }

    @Override
    public Result<?> downSftpAttach(String group){
        Date start = new Date();
        LambdaQueryWrapper<BaseSftpConfig> w1 =new LambdaQueryWrapper<>();
        if(StringUtil.isNotEmpty(group)){
            w1.eq(BaseSftpConfig::getConfigGroup,group);
        }
        w1.isNotNull(BaseSftpConfig::getConfigGroup);
        List<BaseSftpConfig> configlist = baseSftpConfigService.list(w1);
        List<BaseSftpLog> loglist = new ArrayList<>();
        try {
            for (BaseSftpConfig config : configlist) {
                if (StringUtil.isEmpty(config.getSftpIp()) || StringUtil.isEmpty(config.getSftpPass())
                        || StringUtil.isEmpty(config.getSftpPort()) || StringUtil.isEmpty(config.getSftpUser())) {
                    //配置不全，不进行下载
                    continue;
                }
                String savepath = FileUtils.formatFilePath(upLoadPath,config.getLocalPath(),true);
                File filepath = new File(savepath);
                if(!filepath.exists()){
                    filepath.mkdirs();
                }
                com.jcraft.jsch.Session sshSession = null;
                ChannelSftp ftp = SftpUtils.getConnectIP(sshSession, config.getSftpIp(), config.getSftpPort(), config.getSftpUser(), config.getSftpPass());
                Map<String,List<String>> filemap = SftpUtils.downloadBatch(config.getSftpPath(), config.getWhiteFile(), savepath, ftp, sshSession);
                if (filemap==null || filemap.size()==0) {
                    log.error("sftp下载失败:"+config.getSftpIp());
                    continue;
                }
                List<String> sftplist = filemap.get("sftp");
                List<String> locallist = filemap.get("local");
                for(int i=0;i<sftplist.size();i++) {
                    BaseSftpLog sftplog = new BaseSftpLog();
                    sftplog.setConfigGroup(config.getConfigGroup());
                    sftplog.setSftpIp(config.getSftpIp());
                    sftplog.setSftpPort(config.getSftpPort());
                    sftplog.setSftpPath(config.getSftpPath());
                    sftplog.setLocalPath(config.getLocalPath());
                    sftplog.setIsRead("0");
                    sftplog.setSftpFile(sftplist.get(i));
                    sftplog.setLocalFile(locallist.get(i));
                    baseSftpLogService.save(sftplog);
                    loglist.add(sftplog);
                }
            }
            //反射调用文件读取
            this.readFile(null,loglist,"sftp");
        }catch (Exception e){
            e.printStackTrace();
            log.error("邮件下载失败："+e.getMessage());
            return Result.error(e.getMessage());
        }
        Date end = new Date();
        return Result.OK("sftp下载成功,耗时="+(start.getTime()-end.getTime())+",下载附件数:"+loglist.size());
    }

    @Override
    public void readFile(List<BaseMailLog> loglist, List<BaseSftpLog> loglist1, String readtype){
        List<BaseReadConfig> readlist = baseReadConfigService.list();
        Map<String,String> readmap = new HashMap<>();
        for(BaseReadConfig config : readlist){
            readmap.put(config.getReadType()+":"+config.getConfigGroup(),config.getClassName());
        }
        if("mail".equals(readtype)){
            for(BaseMailLog maillog : loglist){
                String classname = readmap.get(readtype+":"+maillog.getConfigGroup());
                try{
                    this.invokeReadMethod(classname,maillog.getMailAttach(),maillog.getId(),readtype);
                }catch (Exception e){
                    maillog.setAttr1(e.getMessage());
                    baseMailLogService.updateById(maillog);
                }
            }
        } else if("sftp".equals(readtype)){
            for(BaseSftpLog sftplog : loglist1){
                String classname = readmap.get(readtype+":"+sftplog.getConfigGroup());
                try{
                    this.invokeReadMethod(classname,sftplog.getLocalPath()+"/"+sftplog.getLocalFile(),sftplog.getId(),readtype);
                }catch (Exception e){
                    sftplog.setAttr1(e.getMessage());
                    baseSftpLogService.updateById(sftplog);
                }
            }
        }
    }

    private void invokeReadMethod(String classname,String attachpath,String logid,String readtype) throws Exception{
        if(StringUtil.isEmpty(classname)){
            log.error("文件读取无配置，logid="+logid);
            throw new Exception("S003(001):文件读取无配置");
        }
        String clazzname = classname.substring(0,classname.lastIndexOf("."));
        String methodname = classname.substring(classname.lastIndexOf(".")+1);
        try {
            Class<?> clazz = Class.forName(clazzname);
            Method method = clazz.getDeclaredMethod(methodname,String.class,String.class,String.class);
            Object obj = clazz.newInstance();
            Object result = method.invoke(obj,attachpath,logid,readtype);
        } catch (Exception e){
            e.printStackTrace();
            log.error("文件读取失败，反射失败："+e.getMessage());
            throw new Exception("S003(002):文件读取失败，反射失败");
        }
    }

    @Override
    public void saveLog(String id, String readtype, boolean success, Date startrime, Date endtime,String remark){
        if(startrime==null || endtime==null){
            log.error("日志保存传入时间为空，id="+id);
            return;
        }
        Long hs = startrime.getTime()-endtime.getTime();
        if("mail".equals(readtype)){
            BaseMailLog maillog = baseMailLogService.getById(id);
            if(maillog==null){
                log.error("保存maillog日志失败，id不存在："+id);
            }else{
                if(success){
                    //读取成功
                    maillog.setIsRead("1");
                }
                maillog.setReadTime(startrime);
                maillog.setReadTotal(hs+"");
                maillog.setAttr1(remark);
                baseMailLogService.updateById(maillog);
            }
        }else if("sftp".equals(readtype)){
            BaseSftpLog sftplog = baseSftpLogService.getById(id);
            if(sftplog==null){
                log.error("保存sftplog日志失败，id不存在："+id);
            }else{
                if(success){
                    //读取成功
                    sftplog.setIsRead("1");
                }
                sftplog.setReadTime(startrime);
                sftplog.setReadTotal(hs+"");
                sftplog.setAttr1(remark);
                baseSftpLogService.updateById(sftplog);
            }
        }
    }
}
