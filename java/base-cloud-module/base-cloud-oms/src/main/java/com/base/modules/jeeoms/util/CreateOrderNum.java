package com.base.modules.jeeoms.util;

import com.base.common.util.DateUtils;

import java.text.SimpleDateFormat;

/**
 * @Description: 创建单号工具类
 * @author: lee
 * @date: 2022年07月07日 11:33
 */
public class CreateOrderNum {
    public static String createOrderNum(String ordertype,Integer count){
        String noticeid = null;
        int newcount = count + 1;

        if ("01".equals(ordertype)) {
            //销售出库
            noticeid = "XSCK"
                    + DateUtils.date2Str(new SimpleDateFormat("yyyyMMdd"))
                    + "-"
                    + String.format("%04d", newcount);
        } else if ("02".equals(ordertype)) {
            //销售拆单
            noticeid = "XSCD"
                    + DateUtils.date2Str(new SimpleDateFormat("yyyyMMdd"))
                    + "-"
                    + String.format("%04d", newcount);
        } else if ("03".equals(ordertype)) {
            //销售合单
            noticeid = "XSHD"
                    + DateUtils.date2Str(new SimpleDateFormat("yyyyMMdd"))
                    + "-"
                    + String.format("%04d", newcount);
        } else if ("04".equals(ordertype)) {
            //出库预约
            noticeid = "CKYY"
                    + DateUtils.date2Str(new SimpleDateFormat("yyyyMMdd"))
                    + "-"
                    + String.format("%04d", newcount);
        } else if ("05".equals(ordertype)) {
            //售后单据
            noticeid = "SHGL"
                    + DateUtils.date2Str(new SimpleDateFormat("yyyyMMdd"))
                    + "-"
                    + String.format("%04d", newcount);
        } else if ("06".equals(ordertype)) {
            //oms入库预约
            noticeid = "RKYY"
                    + DateUtils.date2Str(new SimpleDateFormat("yyyyMMdd"))
                    + "-"
                    + String.format("%04d", newcount);
        } else if ("07".equals(ordertype)) {
            noticeid = "CG"
                    + DateUtils.date2Str(new SimpleDateFormat("yyyyMMdd"))
                    + "-"
                    + String.format("%04d", newcount);
        } else {
            noticeid = "QT"
                    + DateUtils.date2Str(new SimpleDateFormat("yyyyMMdd"))
                    + "-"
                    + String.format("%04d", newcount);
        }
        return noticeid;
    }
}
