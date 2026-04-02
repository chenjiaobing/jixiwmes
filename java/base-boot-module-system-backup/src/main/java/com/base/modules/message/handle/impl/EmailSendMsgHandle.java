package com.base.modules.message.handle.impl;

import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.common.util.oConvertUtils;
import com.base.config.StaticConfig;
import com.base.modules.message.handle.ISendMsgHandle;
import org.jeecg.common.util.SpringContextUtils;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

public class EmailSendMsgHandle implements ISendMsgHandle {
    static String emailFrom;

    public static void setEmailFrom(String emailFrom) {
        EmailSendMsgHandle.emailFrom = emailFrom;
    }

    @Override
    public void SendMsg(String es_receiver, String es_title, String es_content) {
        JavaMailSender mailSender = (JavaMailSender) SpringContextUtils.getBean("mailSender");
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = null;
        //update-begin-author：taoyan date:20200811 for:配置类数据获取
        if(oConvertUtils.isEmpty(emailFrom)){
            StaticConfig staticConfig = SpringContextUtils.getBean(StaticConfig.class);
            setEmailFrom(staticConfig.getEmailFrom());
        }
        //update-end-author：taoyan date:20200811 for:配置类数据获取
        try {
            helper = new MimeMessageHelper(message, true);
            // 设置发送方邮箱地址
            helper.setFrom(emailFrom);
            helper.setTo(es_receiver);
            helper.setSubject(es_title);
            helper.setText(es_content, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }


    @Override
    public void SendMsg(String es_receiver, String es_title, String es_content, ByteArrayResource bt,String attachname,String cc_user) {
        JavaMailSender mailSender = (JavaMailSender) SpringContextUtils.getBean("mailSender");
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = null;
        //update-begin-author：taoyan date:20200811 for:配置类数据获取
        if(oConvertUtils.isEmpty(emailFrom)){
            StaticConfig staticConfig = SpringContextUtils.getBean(StaticConfig.class);
            setEmailFrom(staticConfig.getEmailFrom());
        }
        //update-end-author：taoyan date:20200811 for:配置类数据获取
        try {
            helper = new MimeMessageHelper(message, true);
            // 设置发送方邮箱地址
            helper.setFrom(emailFrom);
            helper.setTo(es_receiver.split(","));
            if(StringUtil.isNotEmpty(cc_user)){
                helper.setCc(cc_user.split(","));
            }
            helper.setSubject(this.parsetext(es_title));
            if(bt!=null){
//                helper.addAttachment(attachname,inputStream);
                helper.addAttachment(this.parsetext(attachname),bt);
            }
            helper.setText(this.parsetext(es_content), true);
            mailSender.send(message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String parsetext(String text){
        if(StringUtil.isEmpty(text)){
            return text;
        }
        String day = DateUtils.formatDate("yyyyMMdd");
        String month = DateUtils.formatDate("yyyyMM");
        String year = DateUtils.formatDate("yyyy");
        return text.replace("${day}",day).replace("${month}",month).replace("${year}",year);
    }
}
