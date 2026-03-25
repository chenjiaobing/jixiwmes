package com.base.common.util;

import javax.mail.*;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class test {
    public static void main(String[] args) throws Exception {
        String fileName="爱拍报表.xls";
        String filehz = fileName.substring(fileName.lastIndexOf(".")+1);
        String filapre = fileName.substring(0,fileName.lastIndexOf("."));
        System.out.println(filapre);
        System.out.println(filehz);
        String path = "c:/test/oo/";
        System.out.println(path.startsWith("/"));
        System.out.println(path.endsWith("/"));
        System.out.printf("EEE:%s,'''';%s%n",null,"99");
//        String host = "imap.qq.com";
//        String username = "823920151@qq.com";
//        String password = "fcgogttyjansbebf";
//        Properties props = new Properties();
//        Session session = Session.getDefaultInstance(props, null);
//        Store store = session.getStore("imap");
//        store.connect(host,username, password);
//        Folder folder = store.getFolder("INBOX");
//        folder.open(Folder.READ_WRITE);
//        Message message[] = folder.getMessages();
//        PraseMimeMessage pmm = null;
//        for (int i = 0; i < message.length; i++) {
//            System.out.println("****************************************第"
//                    + (i + 1) + "封邮件**********************************");
//            pmm = new PraseMimeMessage((MimeMessage) message[i]);
//            System.out.println("主题 :" + pmm.getSubject());
//            System.out.println("是否新邮件 :" + pmm.isNew());
//            pmm.setDateFormat("yy年MM月dd日 HH:mm");
//            System.out.println("发送时间 :" + pmm.getSendDate());
//            System.out.println("是否回执 :" + pmm.getReplySign());
//            System.out.println("是否包含附件 :"
//                    + pmm.isContainAttach((Part) message[i]));
//            System.out.println("发件人 :" + pmm.getFrom1());
//            System.out.println("收件人 :" + pmm.getMailAddress("TO"));
//            System.out.println("抄送地址 :" + pmm.getMailAddress("CC"));
//            System.out.println("密送地址 :" + pmm.getMailAddress("BCC"));
//            System.out.println("邮件ID :" + i + ":" + pmm.getMessageId());
//            pmm.getMailContent((Part) message[i]); // 根据内容的不同解析邮件
//            pmm.setAttachPath("D:/ksafe"); // 设置邮件附件的保存路径
//            pmm.saveAttachMent((Part) message[i]); // 保存附件
////            System.out.println("邮件正文 :" + pmm.getBodyText());
//            System.out.println("*********************************第" + (i + 1)
//                    + "封邮件结束*************************************");
//        }
    }
}
