package com.base.modules.jeeoms.util.orderConvert;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.modules.jeeoms.entity.*;
import com.base.modules.jeeoms.mapper.OmsSaleOrdersDetailMapper;
import com.base.modules.jeeoms.mapper.OmsSaleOrdersMapper;
import com.base.modules.jeeoms.service.*;
import org.jeecg.common.util.SpringContextUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;


//亚马逊订单转换
@Component
public class AmazonOrderConvert {

    IOmsOrderdownloadLogService loadLogService = (IOmsOrderdownloadLogService) SpringContextUtils.getApplicationContext().getBean("omsOrderdownloadLogServiceImpl");
    IOmsSaleOrdersService omsSaleOrdersService = (IOmsSaleOrdersService) SpringContextUtils.getApplicationContext().getBean("omsSaleOrdersServiceImpl");
    IOmsOrderdownloadConfigService loadConfigService = (IOmsOrderdownloadConfigService) SpringContextUtils.getApplicationContext().getBean("omsOrderdownloadConfigServiceImpl");
    IOmsOrderdownloadConfigDetailService configDetailService = (IOmsOrderdownloadConfigDetailService) SpringContextUtils.getApplicationContext().getBean("omsOrderdownloadConfigDetailServiceImpl");
    IOmsEcommerceAccountService omsEcommerceAccountService = (IOmsEcommerceAccountService) SpringContextUtils.getApplicationContext().getBean("omsEcommerceAccountServiceImpl");
    @Autowired
    private OmsSaleOrdersMapper omsSaleOrdersMapper;
    @Autowired
    private OmsSaleOrdersDetailMapper omsSaleOrdersDetailMapper;

    /**
     * 转json
     *
     * @param id
     */
    @Transactional
    public void amazonOrder(String id) {

        long startTime = System.currentTimeMillis();
        //拉下来的表
        OmsOrderdownloadLog orderdownloadLog = loadLogService.getById(id);
        //json串
        JSONObject jsonres = JSON.parseObject(orderdownloadLog.getOmsDownloadContent());

        String data = jsonres.get("data").toString();
        //子表数据
        JSONArray jsonObject1 = JSONArray.parseArray(data);

        //json串loadConfigs
        OmsOrderdownloadConfig loadConfigs = loadConfigService.lambdaQuery()
                //类型，编号
                .eq(OmsOrderdownloadConfig::getOmsOrderplatformType, orderdownloadLog.getOmsPlatformType())
                .eq(OmsOrderdownloadConfig::getOmsOrderplatformCode, orderdownloadLog.getOmsPlatformCode()).one();
        if (loadConfigs != null) {

            //覆盖是1 否0
            String omsKeyOverwrites = loadConfigs.getOmsKeyOverwrites();
            //主键字段
            String omsOrderId = loadConfigs.getOmsOrderId();
            //主表
            List<OmsOrderdownloadConfigDetail> configDetails1 = configDetailService.lambdaQuery()
                    .eq(OmsOrderdownloadConfigDetail::getOmsConfigId, loadConfigs.getId())
                    .eq(OmsOrderdownloadConfigDetail::getOmsOrderType, "1").list();

        }
    }
}

