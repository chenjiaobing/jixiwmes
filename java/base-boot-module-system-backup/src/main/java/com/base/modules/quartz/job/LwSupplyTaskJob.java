package com.base.modules.quartz.job;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.common.util.lwutil.CallOutUtils;
import com.base.common.util.lwutil.MMI004Req;
import com.base.common.util.lwutil.ReqParamsBO;
import com.base.common.util.lwutil.RetDataBO;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.base.service.IBaseSupplyService;
import com.base.modules.wms.di.service.IDiItDsService;
import com.base.modules.wms.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Slf4j
@DisallowConcurrentExecution
public class LwSupplyTaskJob implements Job {
    @Autowired
    private IBaseSupplyService baseSupplyService;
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
        log.info(String.format(" supplyTask开始时间:" + DateUtils.getTimestamp()));
        try{
            supplyTask();
            log.info(String.format(" supplyTask成功结束时间:" + DateUtils.getTimestamp()));
        }catch (Exception e){
            e.printStackTrace();
            log.info(String.format(" supplyTask失败结束时间:" + DateUtils.getTimestamp()));

        }

    }

    private void supplyTask(){
        MMI004Req req = new MMI004Req();
        //L供应商 K 客户 ALL所有
        req.setZcxlx("L");
        String updateType = sysDictService.queryDictUpdateType();
        //判断获取起初数据还是增量数据
        if ("2".equals(updateType)) {
            String date = DateUtil.convert2String(new Date(), "yyyyMMdd");
            String endTime = DateUtil.convert2String(new Date(), "HHmmSS");
            req.setBegin_date(date);
            req.setEnd_date(date);
            req.setBegin_time("000000");
            req.setEnd_time("235959");
        }else {
            String date = DateUtil.convert2String(new Date(), "yyyyMMdd");
            String endTime = DateUtil.convert2String(new Date(), "HHmmSS");
            if (StringUtil.isEmpty(req.getBegin_date())){
                req.setBegin_date("19900101");
            }
            if (StringUtil.isEmpty(req.getEnd_date())){
                req.setEnd_date(date);
            }
            req.setBegin_time("000000");
            req.setEnd_time("235959");
            String begindate = sysDictService.getTextByCode("SYS_DATA_UPDATE_DATE", "begindate");
            String enddate = sysDictService.getTextByCode("SYS_DATA_UPDATE_DATE", "enddate");
            if(StringUtil.isNotEmpty(begindate)){
                req.setBegin_date(begindate);
            }
            if(StringUtil.isNotEmpty(enddate)){
                req.setEnd_date(enddate);
            }
        }
        ReqParamsBO paramsBO = diItDsService.selectBydiDsType("SAP");
        paramsBO.setZnumb("MMI004");
        String s = JSON.toJSONString(req);
        JSONObject jsonObject = JSONObject.parseObject(s);
        paramsBO.setReqparams(jsonObject);
        RetDataBO retDataBO = CallOutUtils.callOutSap(paramsBO,"",updateType+"job");
        String msgty = retDataBO.getMsgty();
        if ("S".equals(msgty)){
            JSONArray resp = retDataBO.getResp();
            baseSupplyService.saveOrUpdateList(resp);
        }
    }
}
