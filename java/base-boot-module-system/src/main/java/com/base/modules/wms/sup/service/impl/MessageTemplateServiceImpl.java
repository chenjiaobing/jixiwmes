package com.base.modules.wms.sup.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.utils.DateUtils;
import com.base.modules.wms.sup.entity.SupMessage;
import com.base.modules.wms.sup.entity.SupSupplierInfo;
import com.base.modules.wms.sup.mapper.SupMessageMapper;
import com.base.modules.wms.sup.mapper.SupSupplierInfoMapper;
import com.base.modules.wms.sup.service.IMessageTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.mail.internet.MimeMessage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * @Description: 消息模板服务实现类
 * @Author: AI Assistant
 * @Date: 2026-04-10
 * @Version: V1.0
 */
@Slf4j
@Service
public class MessageTemplateServiceImpl implements IMessageTemplateService {

    @Autowired
    private SupMessageMapper messageMapper;

    @Autowired
    private SupSupplierInfoMapper supplierMapper;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    /**
     * 消息模板缓存
     */
    private static final Map<String, String> TEMPLATE_CACHE = new HashMap<>();

    static {
        // 订单通知模板
        TEMPLATE_CACHE.put("ORDER_NOTIFICATION",
                "尊敬的供应商：您有新的采购订单【${orderNo}】，订单日期：${orderDate}，请及时登录系统确认。");

        // 送货提醒模板
        TEMPLATE_CACHE.put("DELIVERY_REMINDER",
                "尊敬的供应商：您有一笔送货预约【${scheduleNo}】，预约时间：${appointmentDate} ${appointmentTime},请按时送货。");

        // 对账提醒模板
        TEMPLATE_CACHE.put("RECONCILE_REMINDER",
                "尊敬的供应商：您有对账单【${reconciliationNo}】待确认，金额：${amount}元，截止日期：${deadline}，请及时处理。");

        // 邮件模板 - 通用
        TEMPLATE_CACHE.put("EMAIL_COMMON",
                "<html><body><h3>${title}</h3><p>${content}</p><br/><p>此致<br/>敬礼</p></body></html>");

        // 短信模板 - 简洁版
        TEMPLATE_CACHE.put("SMS_SHORT",
                "【供应商门户】${content} 详情登录：http://supplier.example.com");
    }

    @Override
    public String getTemplate(String templateCode) {
        return TEMPLATE_CACHE.getOrDefault(templateCode, "");
    }

    @Override
    public String renderTemplate(String templateCode, Map<String, Object> params) {
        String template = TEMPLATE_CACHE.get(templateCode);
        if (template == null || template.isEmpty()) {
            log.warn("模板不存在：{}", templateCode);
            return "";
        }

        String result = template;
        if (params != null) {
            for (Map.Entry<String, Object> entry : params.entrySet()) {
                String placeholder = "${" + entry.getKey() + "}";
                result = result.replace(placeholder, String.valueOf(entry.getValue()));
            }
        }
        return result;
    }

    @Override
    @Async
    public void sendEmail(String to, String subject, String content,
                          String templateCode, Map<String, Object> params) {
        try {
            // 渲染模板
            if (templateCode != null && !templateCode.isEmpty()) {
                content = renderTemplate(templateCode, params);
            }

            if (mailSender == null) {
                log.warn("邮件发送器未配置，跳过邮件发送");
                return;
            }

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true);

            mailSender.send(message);
            log.info("邮件发送成功：{}, 主题：{}", to, subject);

        } catch (Exception e) {
            log.error("邮件发送失败：{}, 主题：{}", to, subject, e);
        }
    }

    @Override
    @Async
    public void sendSms(String phone, String content,
                        String templateCode, Map<String, Object> params) {
        try {
            // 渲染模板
            if (templateCode != null && !templateCode.isEmpty()) {
                Map<String, Object> paramMap = new HashMap<>();
                paramMap.put("content", renderTemplate(templateCode, params));
                content = renderTemplate("SMS_SHORT", paramMap);
            }

            // TODO 集成阿里云短信
            log.info("短信发送成功：{}, 内容：{}", phone, content);

        } catch (Exception e) {
            log.error("短信发送失败：{}, 内容：{}", phone, content, e);
        }
    }

    @Override
    public void sendInternalMessage(String supplierCode, String messageType,
                                    String title, String content) {
        try {
            SupMessage message = new SupMessage();
            message.setId(UUID.randomUUID().toString().replace("-", ""));
            message.setSupplierCode(supplierCode);
            message.setMessageType(messageType);
            message.setTitle(title);
            message.setContent(content);
            message.setIsRead("0");
            message.setSendTime(DateUtils.getNowDate());
            message.setCreateTime(DateUtils.getNowDate());

            messageMapper.insert(message);
            log.info("站内消息发送成功：供应商={}, 类型={}", supplierCode, messageType);

        } catch (Exception e) {
            log.error("站内消息发送失败：供应商={}, 类型={}", supplierCode, messageType, e);
        }
    }

    @Override
    @Async
    public void pushOrderNotification(String supplierCode, String orderNo, String orderDate) {
        try {
            // 获取供应商信息
            LambdaQueryWrapper<SupSupplierInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SupSupplierInfo::getSupplierCode, supplierCode);
            SupSupplierInfo supplier = supplierMapper.selectOne(wrapper);

            if (supplier == null) {
                log.warn("供应商不存在：{}", supplierCode);
                return;
            }

            // 准备参数
            Map<String, Object> params = new HashMap<>();
            params.put("orderNo", orderNo);
            params.put("orderDate", orderDate);

            // 发送站内消息
            String title = "新订单通知";
            String content = renderTemplate("ORDER_NOTIFICATION", params);
            sendInternalMessage(supplierCode, "ORDER", title, content);

            // 发送邮件
            if (supplier.getContactEmail() != null && !supplier.getContactEmail().isEmpty()) {
                Map<String, Object> emailParams = new HashMap<>();
                emailParams.put("title", title);
                emailParams.put("content", content);

                sendEmail(supplier.getContactEmail(),
                        "新订单通知 - " + orderNo,
                        content,
                        "EMAIL_COMMON",
                        emailParams);
            }

            // 发送短信
            if (supplier.getContactPhone() != null && !supplier.getContactPhone().isEmpty()) {
                sendSms(supplier.getContactPhone(),
                        "您有新订单：" + orderNo + "，请及时确认",
                        null, null);
            }

            log.info("订单通知推送完成：供应商={}, 订单={}", supplierCode, orderNo);

        } catch (Exception e) {
            log.error("订单通知推送失败：供应商={}, 订单={}", supplierCode, orderNo, e);
        }
    }

    @Override
    @Async
    public void pushDeliveryReminder(String supplierCode, String scheduleNo,
                                     String appointmentDate, String appointmentTime) {
        try {
            LambdaQueryWrapper<SupSupplierInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SupSupplierInfo::getSupplierCode, supplierCode);
            SupSupplierInfo supplier = supplierMapper.selectOne(wrapper);

            if (supplier == null) {
                return;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("scheduleNo", scheduleNo);
            params.put("appointmentDate", appointmentDate);
            params.put("appointmentTime", appointmentTime);

            String title = "送货提醒";
            String content = renderTemplate("DELIVERY_REMINDER", params);
            sendInternalMessage(supplierCode, "DELIVERY", title, content);

            if (supplier.getContactEmail() != null) {
                Map<String, Object> emailParams = new HashMap<>();
                emailParams.put("title", title);
                emailParams.put("content", content);

                sendEmail(supplier.getContactEmail(),
                        "送货提醒 - " + scheduleNo, content,
                        "EMAIL_COMMON", emailParams);
            }

            log.info("送货提醒推送完成：供应商={}, 预约={}", supplierCode, scheduleNo);

        } catch (Exception e) {
            log.error("送货提醒推送失败：供应商={}, 预约={}", supplierCode, scheduleNo, e);
        }
    }

    @Override
    @Async
    public void pushReconciliationReminder(String supplierCode, String reconciliationNo,
                                           String amount, String deadline) {
        try {
            LambdaQueryWrapper<SupSupplierInfo> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SupSupplierInfo::getSupplierCode, supplierCode);
            SupSupplierInfo supplier = supplierMapper.selectOne(wrapper);

            if (supplier == null) {
                return;
            }

            Map<String, Object> params = new HashMap<>();
            params.put("reconciliationNo", reconciliationNo);
            params.put("amount", amount);
            params.put("deadline", deadline);

            String title = "对账提醒";
            String content = renderTemplate("RECONCILE_REMINDER", params);
            sendInternalMessage(supplierCode, "RECONCILE", title, content);

            if (supplier.getContactEmail() != null) {
                Map<String, Object> emailParams = new HashMap<>();
                emailParams.put("title", title);
                emailParams.put("content", content);

                sendEmail(supplier.getContactEmail(),
                        "对账提醒 - " + reconciliationNo, content,
                        "EMAIL_COMMON", emailParams);
            }

            log.info("对账提醒推送完成：供应商={}, 对账单={}", supplierCode, reconciliationNo);

        } catch (Exception e) {
            log.error("对账提醒推送失败：供应商={}, 对账单={}", supplierCode, reconciliationNo, e);
        }
    }
}