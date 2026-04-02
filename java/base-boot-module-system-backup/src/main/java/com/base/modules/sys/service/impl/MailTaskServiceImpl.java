package com.base.modules.sys.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.util.HttpUtils;
import com.base.common.util.RedisUtil;
import com.base.common.util.StringUtil;
import com.base.modules.message.handle.impl.EmailSendMsgHandle;
import com.base.modules.sys.entity.MailConfig;
import com.base.modules.sys.entity.MailTask;
import com.base.modules.sys.mapper.MailConfigMapper;
import com.base.modules.sys.mapper.MailTaskMapper;
import com.base.modules.sys.service.IMailTaskService;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: mail_task
 * @Author: jeecg-boot
 * @Date:   2024-03-28
 * @Version: V1.0
 */
@Service
public class MailTaskServiceImpl extends ServiceImpl<MailTaskMapper, MailTask> implements IMailTaskService {

    @Autowired
    private MailTaskMapper mailTaskMapper;
    @Autowired
    private MailConfigMapper mailConfigMapper;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public void sendmail(String group) throws Exception{
        List<MailConfig> configlist = mailConfigMapper.selectList(null);
        if(configlist==null || configlist.size()==0){
            throw new Exception("S005(001):邮箱配置缺失");
        }
        String hostpre = "";
        String username = "";
        String password = "";
        for(MailConfig config:configlist){
            if("MAIL_HOST".equals(config.getConfigCode())){
                hostpre = config.getConfigName();
            }
            if("USERNAME".equals(config.getConfigCode())){
                username = config.getConfigName();
            }
            if("PASSWORD".equals(config.getConfigCode())){
                password = config.getConfigName();
            }
        }
        if(StringUtil.isEmpty(hostpre)){
            throw new Exception("S005(002):邮箱配置缺失");
        }

        QueryWrapper<MailTask> w1 = new QueryWrapper<>();
        w1.eq("is_able","1");
        if(StringUtil.isNotEmpty(group)){
            w1.eq("task_group",group);
        }
        List<MailTask> tasklist = mailTaskMapper.selectList(w1);
        if(tasklist==null || tasklist.size()==0){
            throw new Exception("S005(003):无邮箱分组");
        }
        String token_key = "SYS:MAILTASK:TOKEN";
        String token = "";
        token = (String)redisUtil.get(token_key);
        if(StringUtil.isEmpty(token)){
            token = this.gettoken(hostpre,username,password);
            redisUtil.set(token_key,token,3600);
        }
        if(StringUtil.isEmpty(token)){
            throw new Exception("S005(004):系统用户配置错误");
        }
//        InputStream inputStream = null;
        Map inmap = new HashMap();
        EmailSendMsgHandle mail = new EmailSendMsgHandle();
        try {
            for (MailTask task : tasklist) {
                String url = hostpre;
                if ("1".equals(task.getIsOnline())) {
                    //在线报表
                    url+="/sys/cgreport/exportXls?reportId="+task.getReportId();
                } else {
                    //其他导出链接
                    url+=task.getLinkUrl();
                }
                if(StringUtil.isNotEmpty(task.getParams())) {
                    if (url.indexOf("?") == -1) {
                        url += "?" + task.getParams();
                    } else {
                        url += "&" + task.getParams();
                    }
                }
                ByteArrayResource bt = HttpUtils.downfile(url,inmap,token);
                if(bt!=null){
//                    ByteArrayResource bt =  new ByteArrayResource(IOUtils.toByteArray(inputStream));
                    mail.SendMsg(task.getToMail(),task.getMailTitle(),task.getMailContent(),bt,task.getAttachName(),task.getCcMail());
                }
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    private String gettoken(String host,String user,String password){
        String loginurl = host+"/sys/login";
        String token = "";
        JSONObject rejson = new JSONObject();
        rejson.put("username",user);
        rejson.put("password",password);
        String res = HttpUtils.doPost(loginurl,rejson.toJSONString());
        JSONObject json = JSON.parseObject(res);
        if("200".equals(json.getString("code"))){
            token = json.getJSONObject("result").getString("token");
        }
        return token;
    }
}
