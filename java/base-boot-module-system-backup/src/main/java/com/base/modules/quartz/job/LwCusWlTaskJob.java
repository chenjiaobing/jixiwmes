package com.base.modules.quartz.job;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.common.util.lwutil.*;
import com.base.modules.lwwms.data.service.ILwCusWlDataService;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.di.service.IDiItDsService;
import com.base.modules.wms.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
@Slf4j
public class LwCusWlTaskJob implements Job {
    @Autowired
    private ILwCusWlDataService lwCusWlDataService;
    @Autowired
    private ISysDictService sysDictService;
    @Autowired
    private IDiItDsService diItDsService;

    private String parameter;

    public void setParameter(String parameter) {
        this.parameter = parameter;
    }

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info(String.format(" cuswltask开始时间:" + DateUtils.getTimestamp()));
        try{
            cuswltask(parameter);
            log.info(String.format(" cuswltask成功结束时间:" + DateUtils.getTimestamp()));
        }catch (Exception e){
            e.printStackTrace();
            log.info(String.format(" cuswltask失败结束时间:" + DateUtils.getTimestamp()));

        }

    }

    private void cuswltask(String beginVkorg){
        SDI020Req req = new SDI020Req();
        String updateType = sysDictService.queryDictUpdateType();

        if (StringUtil.isNotEmpty(beginVkorg)){
            req.setBeginVkorg(beginVkorg);
        }

        //判断获取起初数据还是增量数据
        if ("2".equals(updateType)){
            String date = DateUtil.convert2String(new Date(), "yyyyMMdd");
            String endTime = DateUtil.convert2String(new Date(), "HHmmSS");
            req.setBeginDate(date);
            req.setEndDate(date);
            req.setBeginTime("000000");
            req.setEndTime("235959");
        }else{
            String date = DateUtil.convert2String(new Date(), "yyyyMMdd");
            if (StringUtil.isEmpty(req.getBeginDate())) {
                req.setBeginDate("19900101");
            }
            if (StringUtil.isEmpty(req.getEndDate())) {
                req.setEndDate(date);
            }
            req.setBeginTime("000000");
            req.setEndTime("235959");

            String begindate = sysDictService.getTextByCode("SYS_DATA_UPDATE_DATE", "begindate");
            String enddate = sysDictService.getTextByCode("SYS_DATA_UPDATE_DATE", "enddate");
            if(StringUtil.isNotEmpty(begindate)){
                req.setBeginDate(begindate);
            }
            if(StringUtil.isNotEmpty(enddate)){
                req.setEndDate(enddate);
            }
        }
        ReqParamsBO paramsBO = diItDsService.selectBydiDsType("SAP");
        paramsBO.setZnumb("SDI020");
        String s = JSON.toJSONString(req);
        JSONObject jsonObject = JSONObject.parseObject(s);
        paramsBO.setReqparams(jsonObject);
        RetDataBO retDataBO = CallOutUtils.callOutSap(paramsBO,"",updateType+"job");
        String msgty = retDataBO.getMsgty();
        if ("S".equals(msgty)){
            JSONArray resp = retDataBO.getResp();
            lwCusWlDataService.saveOrUpdateList(resp);
        }
    }
}
