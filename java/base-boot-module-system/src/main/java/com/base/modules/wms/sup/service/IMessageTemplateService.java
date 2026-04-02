package com.base.modules.wms.sup.service;

import java.util.Map;

/**
 * <p>
 * 消息模板服务接口
 * </p>
 *
 * @author AI Assistant
 * @since 2026-04-10
 */
public interface IMessageTemplateService {

    /**
     * 获取消息模板
     * @param templateCode 模板编码
     * @return 消息模板内容
     */
    String getTemplate(String templateCode);

    /**
     * 渲染消息模板
     * @param templateCode 模板编码
     * @param params 参数
     * @return 渲染后的消息内容
     */
    String renderTemplate(String templateCode, Map<String, Object> params);

    /**
     * 发送邮件消息
     * @param to 收件人邮箱
     * @param subject 主题
     * @param content 内容
     * @param templateCode 模板编码 (可选)
     * @param params 模板参数 (可选)
     */
    void sendEmail(String to, String subject, String content, 
                   String templateCode, Map<String, Object> params);

    /**
     * 发送短信消息
     * @param phone 手机号
     * @param content 内容
     * @param templateCode 模板编码 (可选)
     * @param params 模板参数 (可选)
     */
    void sendSms(String phone, String content, 
                 String templateCode, Map<String, Object> params);

    /**
     * 发送站内消息
     * @param supplierCode 供应商编码
     * @param messageType 消息类型
     * @param title 标题
     * @param content 内容
     */
    void sendInternalMessage(String supplierCode, String messageType, 
                             String title, String content);

    /**
     * 推送订单确认通知
     * @param supplierCode 供应商编码
     * @param orderNo 订单号
     * @param orderDate 订单日期
     */
    void pushOrderNotification(String supplierCode, String orderNo, String orderDate);

    /**
     * 推送送货提醒
     * @param supplierCode 供应商编码
     * @param scheduleNo 预约单号
     * @param appointmentDate 预约日期
     * @param appointmentTime 预约时间
     */
    void pushDeliveryReminder(String supplierCode, String scheduleNo, 
                              String appointmentDate, String appointmentTime);

    /**
     * 推送对账提醒
     * @param supplierCode 供应商编码
     * @param reconciliationNo 对账单号
     * @param amount 金额
     * @param deadline 截止日期
     */
    void pushReconciliationReminder(String supplierCode, String reconciliationNo, 
                                    String amount, String deadline);
}
