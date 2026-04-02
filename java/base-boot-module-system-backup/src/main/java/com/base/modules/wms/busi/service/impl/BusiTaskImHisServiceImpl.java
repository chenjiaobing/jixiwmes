package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.CommonConstant;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.modules.wms.base.entity.BaseContainerType;
import com.base.modules.wms.base.entity.BaseGoodsSupply;
import com.base.modules.wms.base.entity.BaseGoodsTransportStor;
import com.base.modules.wms.base.service.IBaseContainerTypeService;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiTaskImHis;
import com.base.modules.wms.busi.mapper.BusiTaskImHisMapper;
import com.base.modules.wms.busi.service.IBusiImBoxService;
import com.base.modules.wms.busi.service.IBusiTaskImHisService;
import com.base.modules.wms.busi.vo.ShujuReportVo;
import com.base.modules.wms.util.WmsBuisUtil;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import com.base.modules.wms.util.WmsGoodsUtil;
import com.base.modules.wms.util.WmsReportUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 历史任务-入库
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Slf4j
@Service
public class BusiTaskImHisServiceImpl extends ServiceImpl<BusiTaskImHisMapper, BusiTaskImHis> implements IBusiTaskImHisService {
    ExecutorService executor = Executors.newFixedThreadPool(8);
    @Autowired
    private BusiTaskImHisMapper taskImHisMapper;
    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    @Autowired
    private IBaseContainerTypeService containerTypeService;

    @Autowired
    private WmsGoodsUtil goodsUtil;
    @Autowired
    private WmsReportUtil wmsReportUtil;
    @Autowired
    private WmsGenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBusiImBoxService busiImBoxService;
    @Override
    public String saveTaskImHis(BusiTaskIm taskIm, BigDecimal storNum) {

        BusiTaskImHis taskImHis = new BusiTaskImHis();
        BeanUtils.copyProperties(taskIm,taskImHis);
        taskImHis.setId(null);
        taskImHis.setCreateBy(null);
        taskImHis.setCreateTime(null);
        taskImHis.setUpdateBy(null);
        taskImHis.setUpdateTime(null);
        taskImHis.setCompleteNum(storNum);
        taskImHis.setTaskStatus(CommonConstant.TASK_STATUS_YWC);

        if(taskIm.getTaskType().equals(CommonConstant.TASK_TYPE_NARU)){
            LambdaQueryWrapper<BusiTaskImHis> qwTaskImHis = new LambdaQueryWrapper<>();
            qwTaskImHis.eq(BusiTaskImHis::getTaskNo,taskIm.getTaskNo());
            int count = this.count(qwTaskImHis);

            Date reqTime = null;
            if (count == 0) {
                reqTime = taskImHis.getReqTime();
            }else{
                reqTime = taskImHis.getOperTime();
            }
            taskImHis.setReqTime(reqTime);
        }

        String stackNo = taskImHis.getStackNo();

        try {
            LambdaUpdateWrapper<BaseContainerType> upCon = new LambdaUpdateWrapper<>();
            upCon.eq(BaseContainerType::getContainerNo,stackNo);
            upCon.set(BaseContainerType::getNowAddr,taskImHis.getTarStorage());
            upCon.set(BaseContainerType::getIsUse,1);
            containerTypeService.update(upCon);
        }catch (Exception e){}

        taskImHis.setOperTime(new Date());
        baseMapper.insert(taskImHis);
        wmsBuisUtil.genrecheckBytaskid(taskImHis.getId());
        return taskImHis.getId();
    }
    @Override
    public String saveTaskImHis(BusiTaskIm taskIm) {

        BusiTaskImHis taskImHis = new BusiTaskImHis();
        BeanUtils.copyProperties(taskIm,taskImHis);
        taskImHis.setId(null);
        taskImHis.setCreateBy(null);
        taskImHis.setCreateTime(null);
        taskImHis.setUpdateBy(null);
        taskImHis.setUpdateTime(null);
        taskImHis.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
        baseMapper.insert(taskImHis);
        return taskImHis.getId();
    }
    @Override
    public String saveTaskImHisLw(BusiTaskIm taskIm,BigDecimal completeNum) {
        BusiTaskImHis taskImHis = new BusiTaskImHis();
        BeanUtils.copyProperties(taskIm,taskImHis);
        taskImHis.setId(null);
        taskImHis.setCreateBy(null);
        taskImHis.setCreateTime(null);
        taskImHis.setUpdateBy(null);
        taskImHis.setUpdateTime(null);
        taskImHis.setCompleteNum(completeNum);
        taskImHis.setTaskStatus(CommonConstant.TASK_STATUS_YWC);
        long start = System.currentTimeMillis();
        baseMapper.insert(taskImHis);
        long end = System.currentTimeMillis();
        log.info("插入历史任务IO耗时15:"+(end-start)+" 单号:"+taskIm.getLinkNo());
        return taskImHis.getId();
    }

    @Override
    public BigDecimal countCompleteNumByTaskNo(String taskNo, String linkLineItemNo) {
        return taskImHisMapper.countCompleteNumByTaskNo(taskNo, linkLineItemNo);
    }

    @Override
    public void deleteByImNo(String imNo) {
        taskImHisMapper.deleteByImNo(imNo);
    }

    //数据报表
    @Override
    public Page<ShujuReportVo> shujureport(Page<ShujuReportVo> page, Map<String,Object> params,String auth){
        String reporttype = (String)params.get("type");
        if(TASK_TYPE_NARU.equals(reporttype)){
            return shujuNaruListlist(page,params,auth);
        }else if(TASK_TYPE_SHANGXIAN.equals(reporttype)){
            return shujuShangxianListlist(page,params,auth);
        }else if(JM_REPORT_NAME_PANDIAN.equals(reporttype)){
            return shujuPandianListlist(page,params,auth);
        }else if(JM_REPORT_NAME_SONGJIAN.equals(reporttype)){
            return ShujuSongjianList(page,params,auth);
        }else if(JM_REPORT_NAME_NXBB.equals(reporttype)){
            return ShujuNixiangList(page,params,auth);
        }
        return null;
    }

    private Page<ShujuReportVo> ShujuNixiangList(Page<ShujuReportVo> page, Map<String, Object> params,String auth){
        return taskImHisMapper.ShujuNixiangList(page, params,auth);
    }
    private Page<ShujuReportVo> ShujuSongjianList(Page<ShujuReportVo> page, Map<String, Object> params,String auth){
        List<ShujuReportVo> reportVos = taskImHisMapper.ShujuSongjianList(page, params);
        return page.setRecords(reportVos);
    }
    private Page<ShujuReportVo> shujuPandianListlist(Page<ShujuReportVo> page, Map<String, Object> params,String auth){
        List<ShujuReportVo> reportVos = taskImHisMapper.ShujuPandianList(page, params,auth);
        List<ShujuReportVo> tzNums = taskImHisMapper.ShujuPandianTZList(page, params,auth);


        List<ShujuReportVo> collect = reportVos.stream().map(report -> {
            // 匹配区间内调账数量
            Optional<ShujuReportVo> first1 = tzNums.stream().filter(item -> {
                return item.getQuery02().equals(report.getQuery01())
                        && item.getQuery03().equals(report.getQuery03());

            }).findFirst();
            ShujuReportVo vo1 = null;
            if (first1.isPresent()){
                vo1 = first1.get();
            }
            if (vo1 != null) {
                report.setQuery11(vo1.getQuery01()); // 调账数量
            }


            return report;
        }).collect(Collectors.toList());
        return page.setRecords(collect);
    }

    private Page<ShujuReportVo> shujuShangxianListlist(Page<ShujuReportVo> page, Map<String, Object> params,String auth){

        List<ShujuReportVo> reportVos = taskImHisMapper.ShujuShangxianList(page, params,auth);
        params.put("isGenerate",BUSI_DEFAULT_STATUS_0);
        params.put("startTime","");
        params.put("endTime","");
        List<ShujuReportVo> xqNums = taskImHisMapper.ShujuNaruXQList(params);

        List<ShujuReportVo> collect = reportVos.stream().map(report -> {


            // 匹配历史需求数量
            Optional<ShujuReportVo> first1 = xqNums.stream().filter(item -> {
                return item.getQuery02().equals(report.getQuery03())
                        && (StringUtils.isNotBlank(item.getQuery03())? item.getQuery03() : "").equals(report.getQuery01());

            }).findFirst();
            ShujuReportVo vo1 = null;
            if (first1.isPresent()){
                vo1 = first1.get();
            }
            if (vo1 != null) {
                report.setQuery22(vo1.getQuery01());
                report.setQuery23(vo1.getQuery04());
            }

            return report;
        }).collect(Collectors.toList());


        return page.setRecords(reportVos);
    }
    private Page<ShujuReportVo> shujuNaruListlist(Page<ShujuReportVo> page, Map<String, Object> params,String auth){

        List<ShujuReportVo> reportVos = taskImHisMapper.ShujuNaruList(page, params,auth);
//        params.put("storageType","zt");
//        List<ShujuReportVo> ztNums = taskImHisMapper.ShujuNaruZTList(params,auth);
//
//        params.put("isGenerate",BUSI_DEFAULT_STATUS_0);
//        params.put("startTime","");
//        params.put("endTime","");
//        List<ShujuReportVo> wlxqNums = taskImHisMapper.ShujuNaruXQList(params);

//        List<ShujuReportVo> collect = reportVos.stream().map(report -> {
//
//            // 匹配在途数量
//            Optional<ShujuReportVo> first = ztNums.stream().filter(item -> {
//                return item.getQuery02().equals(report.getQuery03())
//                        && item.getQuery03().equals(report.getQuery01());
//
//            }).findFirst();
//            ShujuReportVo vo = null;
//            if (first.isPresent()){
//                vo = first.get();
//            }
//            if (vo != null) {
//                report.setQuery23(vo.getQuery01()); // 在途数量
//            }
//
//            // 匹配未来需求数量
//            Optional<ShujuReportVo> first1 = wlxqNums.stream().filter(item -> {
//                return item.getQuery02().equals(report.getQuery03())
//                        && (StringUtils.isNotBlank(item.getQuery03()) ? item.getQuery03() : "").equals(report.getQuery01());
//
//            }).findFirst();
//            ShujuReportVo vo1 = null;
//            if (first1.isPresent()){
//                vo1 = first1.get();
//            }
//            if (vo1 != null) {
//                report.setQuery24(vo1.getQuery01()); // 匹配未来需求数量
//                report.setQuery25(vo1.getQuery04()); // 匹配日平均需求数量
//            }
//
//            return report;
//        }).collect(Collectors.toList());


        return page.setRecords(reportVos);
    }



    @Override
    public IPage<ShujuReportVo> zuoyeguochenglist(Page<ShujuReportVo> page, Map<String, Object> params,String auth) {
        String reporttype = (String)params.get("type");
        if(BUSI_REPORT_SHOUHUO.equals(reporttype)){
            return page.setRecords(taskImHisMapper.zuoyeShouhuolist(page,params));
        }else if(TASK_TYPE_SHANGJIA.equals(reporttype)){
            return page.setRecords(taskImHisMapper.zuoyeShangjialist(page,params));
        }else if(TASK_TYPE_FALIAO.equals(reporttype)){
            return page.setRecords(taskImHisMapper.zuoyeFaliaolist(page,params));
        }else if(TASK_TYPE_FANBAO.equals(reporttype)){
            return taskImHisMapper.zuoyeFanbaolist(page,params);
        }else if(TASK_TYPE_JIPEI.equals(reporttype)){
            return zuoyeJipeilist(page,params);
        }else if(BUSI_REPORT_ZY_SHANGXIAN.contains(reporttype)){
            return zuoyeShangxianlist(page,params);
        }else if(BUSI_REPORT_JIHUA.equals(reporttype)){
            return zuoyeJihualist(page,params,auth);
        }else if(BUSI_REPORT_STOCKHIS.equals(reporttype)){
            return stockhislist(page,params,auth);
        }else if(BUSI_REPORT_STOCKHISLW.equals(reporttype)){
            return stockhislwlist(page,params,auth);
        }


        return null;
    }
    private IPage<ShujuReportVo> stockhislist(Page<ShujuReportVo> page, Map<String, Object> params,String auth){
        Page<ShujuReportVo> jihualist = taskImHisMapper.stockhislist(page, params,auth);
        List<ShujuReportVo> records = jihualist.getRecords();
        List<ShujuReportVo> recordsre = new ArrayList<>();
        if (CollectionUtils.isEmpty(records)  ){
            return null;
        }
        for (ShujuReportVo record : records) {
            record.setStartTime(params.get("startTime").toString());
            record.setEndTime(params.get("endTime").toString());
            ShujuReportVo data = wmsReportUtil.getData(record);
            recordsre.add(data);
        }
        jihualist.setRecords(recordsre);
        return jihualist;
    }
    private IPage<ShujuReportVo> stockhislwlist(Page<ShujuReportVo> page, Map<String, Object> params,String auth){
        Page<ShujuReportVo> jihualist = taskImHisMapper.stockhislwlist(page, params,auth);
        return jihualist;
    }
    private IPage<ShujuReportVo> zuoyeJihualist(Page<ShujuReportVo> page, Map<String, Object> params,String auth){
//        Page<ShujuReportVo> jihualist = taskImHisMapper.zuoyeJihualist1(page, params,auth);
        Page<ShujuReportVo> jihualist = taskImHisMapper.zuoyeJihualist2(page, params,auth);

        List<ShujuReportVo> records = jihualist.getRecords();
        if (records == null || records.size() == 0){
            return null;
        }
//        List<String> goodsNos = records.stream().map(ShujuReportVo::getQuery04).collect(Collectors.toList());
//        List<String> omTypes = records.stream().map(ShujuReportVo::getQuery15).collect(Collectors.toList());
//        List<String> suplyCodes = records.stream().map(ShujuReportVo::getQuery03).collect(Collectors.toList());
//        List<String> jhsj = records.stream().map(ShujuReportVo::getQuery22).collect(Collectors.toList());
//
//        LambdaQueryWrapper<BaseGoods> qwGoods = new LambdaQueryWrapper<>();
//        qwGoods.in(BaseGoods::getMaterialCode,goodsNos);
//        List<BaseGoods> goodsList = goodsService.list(qwGoods);
//        Map<String, List<BaseGoods>> goodsMap = goodsList.stream().collect(Collectors.groupingBy(BaseGoods::getMaterialCode, Collectors.toList()));
//
//        QueryWrapper<BusiTaskIm> qwTask = new QueryWrapper<>();
//        qwTask.select("sum(complete_num) complete_num,sum(task_num) task_num,goods_no,link_type,suply_code,CONVERT(VARCHAR(20),isnull(appro_time,work_class_date),20) appro_user,task_type,task_status");
//        qwTask.in("goods_no",goodsNos);
//        qwTask.in("link_type",omTypes);
//        qwTask.in("suply_code",suplyCodes);
//        qwTask.in("CONVERT(VARCHAR(20),isnull(appro_time,work_class_date),20)",jhsj);
//        qwTask.groupBy("goods_no,link_type,suply_code,CONVERT(VARCHAR(20),isnull(appro_time,work_class_date),20),task_type,task_status");
//        List<BusiTaskIm> taskIms = taskImService.list(qwTask);
//        Map<String, List<BusiTaskIm>> taskMap = new HashMap<>();
//        if (!CollectionUtils.isEmpty(taskIms)) {
//            taskMap = taskIms.stream().collect(Collectors.groupingBy(item -> {
//                return item.getMaterialCode() + item.getLinkType() +
//                        item.getSupplierCode() + item.getApproUser() +
//                        item.getTaskType() + item.getTaskStatus();
//            }));
//        }
//        QueryWrapper<BusiTaskIm> qwTask1 = new QueryWrapper<>();
//        qwTask1.select("sum(complete_num) complete_num,sum(task_num) task_num,goods_no,link_type,suply_code,CONVERT(VARCHAR(20),isnull(appro_time,work_class_date),20) appro_user,task_status");
//        qwTask1.in("goods_no",goodsNos);
//        qwTask1.in("link_type",omTypes);
//        qwTask1.eq("is_yueku","1");
//        qwTask1.in("task_type",TASK_TYPE_PEISONG,TASK_TYPE_SHANGJIA);
//        qwTask1.in("tar_type","600","700","900","1000");
//        qwTask1.in("suply_code",suplyCodes);
//        qwTask1.in("CONVERT(VARCHAR(20),isnull(appro_time,work_class_date),20)",jhsj);
//        qwTask1.groupBy("goods_no,link_type,suply_code,CONVERT(VARCHAR(20),isnull(appro_time,work_class_date),20),task_status");
//        List<BusiTaskIm> taskIms1 = taskImService.list(qwTask1);
//        Map<String, List<BusiTaskIm>> taskMap1 = new HashMap<>();
//        if (!CollectionUtils.isEmpty(taskIms1)) {
//            taskMap1 = taskIms1.stream().collect(Collectors.groupingBy(item -> {
//                return item.getMaterialCode() + item.getLinkType() +
//                        item.getSupplierCode() + item.getApproUser() + item.getTaskStatus();
//            }));
//        }
//
//        for (ShujuReportVo record : records) {
//            String flywc = record.getQuery04() + record.getQuery15() + record.getQuery03() + record.getQuery22() + TASK_TYPE_FALIAO + TASK_STATUS_YWC;
//            String fbywc = record.getQuery04() + record.getQuery15() + record.getQuery03() + record.getQuery22() + TASK_TYPE_FANBAO + TASK_STATUS_YWC;
//            String jpywc = record.getQuery04() + record.getQuery15() + record.getQuery03() + record.getQuery22() + TASK_TYPE_JIPEI + TASK_STATUS_YWC;
//
//            String flwwc = record.getQuery04() + record.getQuery15() + record.getQuery03() + record.getQuery22() + TASK_TYPE_FALIAO+TASK_STATUS_WWC;
//            String fbwwc = record.getQuery04() + record.getQuery15() + record.getQuery03() + record.getQuery22() + TASK_TYPE_FANBAO+TASK_STATUS_WWC;
//            String jpwwc = record.getQuery04() + record.getQuery15() + record.getQuery03() + record.getQuery22() + TASK_TYPE_JIPEI+TASK_STATUS_WWC;
//            String ykwwc = record.getQuery04() + record.getQuery15() + record.getQuery03() + record.getQuery22() + TASK_TYPE_YUEKU+TASK_STATUS_WWC;
//
//            String ykywc = record.getQuery04() + record.getQuery15() + record.getQuery03() + record.getQuery22() + TASK_TYPE_YUEKU+TASK_STATUS_YWC;
//
//            String ykywc1 = record.getQuery04() + record.getQuery15() + record.getQuery03() + record.getQuery22() +TASK_STATUS_YWC;
//
//            List<BusiTaskIm> flywcs = taskMap.get(flywc);
//            List<BusiTaskIm> fbywcs = taskMap.get(fbywc);
//            List<BusiTaskIm> jpywcs = taskMap.get(jpywc);
//
//            List<BusiTaskIm> flwwcs = taskMap.get(flwwc);
//            List<BusiTaskIm> fbwwcs = taskMap.get(fbwwc);
//            List<BusiTaskIm> jpwwcs = taskMap.get(jpwwc);
//            List<BusiTaskIm> ykwwcs = taskMap.get(ykwwc);
//            List<BusiTaskIm> ykywcs = taskMap.get(ykywc);
//            List<BusiTaskIm> ykywcs1 = taskMap1.get(ykywc1);
//            int flkzxs = 0;
//            int fbkzxs = 0;
//            int jpkzxs = 0;
//            Integer planNum = omInfoService.getPlanNumAll(record);
//            if (!CollectionUtils.isEmpty(flwwcs)){
//                BusiTaskIm taskIm = flwwcs.get(0);
////                flkzxs += taskIm.getTaskNum().intValue();
//                record.setQuery09(taskIm.getTaskNum().intValue()+"");
//            }else{
//                record.setQuery09("0");
//            }
//            if (!CollectionUtils.isEmpty(fbwwcs)){
//                BusiTaskIm taskIm = fbwwcs.get(0);
//                fbkzxs += taskIm.getTaskNum().intValue();
//                record.setQuery11(taskIm.getTaskNum().intValue()+"");
//            }else{
//                record.setQuery11("0");
//            }
//            if (!CollectionUtils.isEmpty(jpwwcs)){
//                BusiTaskIm taskIm = jpwwcs.get(0);
//                jpkzxs += taskIm.getTaskNum().intValue();
//                record.setQuery13(taskIm.getTaskNum().intValue()+"");
//            }else{
//                record.setQuery13("0");
//            }
//
//            int ykywcsl1 = 0;
//            if (!CollectionUtils.isEmpty(ykywcs1)){
//                BusiTaskIm taskIm = ykywcs1.get(0);
//                ykywcsl1 = taskIm.getCompleteNum().intValue();
//            }
//
//            int yksl = 0;
//            int ykywcsl = 0;
//            if (!CollectionUtils.isEmpty(ykwwcs)){
//                BusiTaskIm taskIm = ykwwcs.get(0);
//                int wwc = taskIm.getTaskNum().intValue();
//                int ywc = taskIm.getCompleteNum().intValue();
//                yksl += wwc;
//                ykywcsl += ywc;
//            }
//            if (!CollectionUtils.isEmpty(ykywcs)){
//                BusiTaskIm taskIm = ykywcs.get(0);
//                int ywc = taskIm.getCompleteNum().intValue();
//                yksl += ywc;
//                ykywcsl += ywc;
//            }
//            record.setQuery16(yksl+"");
//            record.setQuery23(ykywcsl+"");
//
//
//            if (!CollectionUtils.isEmpty(flywcs)){
//                BusiTaskIm taskImHis = flywcs.get(0);
////                flkzxs += taskImHis.getCompleteNum().intValue();
//                record.setQuery08(taskImHis.getCompleteNum().intValue()+"");
//            }else{
//                record.setQuery08(0+"");
//            }
//            if (!CollectionUtils.isEmpty(fbywcs)){
//                BusiTaskIm taskImHis = fbywcs.get(0);
//                fbkzxs += taskImHis.getCompleteNum().intValue();
//                record.setQuery10(taskImHis.getCompleteNum().intValue()+"");
//            }else{
//                record.setQuery10("0");
//            }
//            int jpkzxywc = 0;
//            if (!CollectionUtils.isEmpty(jpywcs)){
//                BusiTaskIm taskImHis = jpywcs.get(0);
//                jpkzxs += taskImHis.getCompleteNum().intValue();
//                record.setQuery12(taskImHis.getCompleteNum().intValue()+"");
//                jpkzxywc = taskImHis.getCompleteNum().intValue();
//            }else{
//                record.setQuery12("0");
//            }
//
//            List<BaseGoods> goods = goodsMap.get(record.getQuery04());
//            String MaterialType = goods.get(0).getMaterialType();
//            ConfStrategyWh strategyWh = (ConfStrategyWh) wmsRedisUtil.queryConfTableType("conf_strategy_wh","100",TASK_TYPE_FALIAO,MaterialType,STOCK_STATUS_LP,"0",record.getQuery15(),null,null,null,null);
//
//            record.setQuery06((planNum != null ? planNum : 0) +""); // 翻包应执行数
//            BigDecimal fbyzx = new BigDecimal(record.getQuery06()).subtract(new BigDecimal(record.getQuery16()));
//            String flwcs = record.getQuery08();
//
//            flkzxs = flkzxs + ykywcsl + ((planNum != null ? planNum : 0) - yksl);
//            int flwcsI = Integer.parseInt(flwcs);
//            if (flwcsI == 0) {
//                flwcsI = jpkzxywc + ykywcsl1;
//            }else{
//                flwcsI = Integer.parseInt(flwcs) + ykywcsl1;
//            }
//
//            record.setQuery08(flwcsI + "");  // 发料完成数量
//            String storType1 = null;
//            if (strategyWh != null) {
//                storType1 = strategyWh.getStorType1();
//            }
//
//            if ("600".equals(storType1)){
//                record.setQuery17(planNum+""); // 翻包应执行数
//                record.setQuery19(planNum+""); // 集配应执行数量
//            }else{
//                record.setQuery17("0"); // 翻包应执行数
//                record.setQuery19("0"); // 集配应执行数量
//            }
//            record.setQuery24(flkzxs+""); // 发料可执行数量
//            record.setQuery18(fbkzxs+""); // 翻包可执行
//            record.setQuery20(jpkzxs+""); // 集配可执行数量
//        }

//        String[] filedName = new String[]{"query22"};
//        boolean[] isAsc = new boolean[]{true};
//        ListUtils.movingType(records,null,filedName,isAsc);

        return jihualist;
    }
    @Override
    public IPage<ShujuReportVo> shujuzongbiaolist(Page<ShujuReportVo> page, Map<String, Object> params,String auth) {
        List<ShujuReportVo> list = taskImHisMapper.shujuzongbiaolist(page,params,auth);
        return page.setRecords(list);
    }

    @Override
    public List<BusiTaskImHis> getTaskImHisByDPP(String whNo,String storTypeNo) {
        return taskImHisMapper.getTaskImHisByDPP(whNo,storTypeNo);
    }

    @Override
    public IPage<ShujuReportVo> shujuzongbiaolistDesc(Page<ShujuReportVo> page, Map<String, Object> params) {
        String reporttype = (String)params.get("type");
        if(BUSI_REPORT_NARULPDESC.equals(reporttype)){
            return page.setRecords(taskImHisMapper.ShujuNaruListDesc(page, params));
        }
        return null;
    }




    @Override
    public IPage<BusiTaskImHis> getListJoinIm(Page<BusiTaskImHis> page, BusiTaskImHis busiTaskImHis) {
        return taskImHisMapper.getListJoinIm(page,busiTaskImHis);
    }

    @Override
    public IPage<BusiTaskImHis> getListJoinOm(Page<BusiTaskImHis> page, BusiTaskImHis busiTaskImHis) {
        return taskImHisMapper.getListJoinOm(page,busiTaskImHis);
    }

    @Override
    public IPage<ShujuReportVo> shujuzongbiaolist2(Page<ShujuReportVo> page, Map<String, Object> params, String auth) {
        List<ShujuReportVo> list = taskImHisMapper.shujuzongbiaolist2(page,params,auth);
        return page.setRecords(list);
    }

    @Override
    public Page<BusiTaskImHis> pageNolock(Page<BusiTaskImHis> page, QueryWrapper<BusiTaskImHis> wrapper) {
        Page<BusiTaskImHis> busiTaskImHisPage = new Page<>();
        if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_ORACLE)){
            busiTaskImHisPage = taskImHisMapper.pageNolockOracle(page, wrapper);
        }else {
            busiTaskImHisPage = taskImHisMapper.pageNolock(page, wrapper);
        }
        return busiTaskImHisPage;
    }

    @Override
    public List<BusiTaskImHis> listNolock(QueryWrapper<BusiTaskImHis> queryWrapper) {
        List<BusiTaskImHis> busiTaskImHisPage = new ArrayList<>();
        if (CommonUtils.getDatabaseTypeEnum().getDb().equalsIgnoreCase(DataBaseConstant.DB_TYPE_SQLSERVER)
        || CommonUtils.getDatabaseTypeEnum().getDb().equals(DataBaseConstant.DB_TYPE_SQLSERVERS)){
            busiTaskImHisPage = taskImHisMapper.listNolock(queryWrapper);
        }else {
            busiTaskImHisPage = this.list(queryWrapper);
        }
        return busiTaskImHisPage;
    }

    private IPage<ShujuReportVo> zuoyeShangxianlist(Page<ShujuReportVo> page, Map<String, Object> params){

        long l = System.currentTimeMillis();
        params.put("taskType",TASK_TYPE_SHANGXIAN);
        return taskImHisMapper.zuoyeJipeilist(page,params);
    }

    private IPage<ShujuReportVo> zuoyeJipeilist(Page<ShujuReportVo> page, Map<String, Object> params){

        long l = System.currentTimeMillis();
        params.put("taskType",TASK_TYPE_JIPEI);
        return taskImHisMapper.zuoyeJipeilist(page,params);
//
//        List<ShujuReportVo> listAll = pageAll.getRecords();
//
//        List<ShujuReportVo> listGroup = taskImHisMapper.zuoyeJipeilist1(params);
//        params.put("taskStatus","ywc");
//        List<ShujuReportVo> listywc = taskImHisMapper.zuoyeJipeilist2(params);
//        params.put("taskStatus","wwc");
//        List<ShujuReportVo> listwwc = taskImHisMapper.zuoyeJipeilist2(params);
//        long l1 = System.currentTimeMillis();
//        System.out.println(l1-l+"：查询消耗时间毫秒");
//
//        listAll.stream().map(user -> {
//
//            Optional<ShujuReportVo> first = listywc.stream().filter(item -> {
//                return item.getQuery17().equals(user.getQuery17())
//                        && item.getQuery16().equals(user.getQuery16())
//                        && item.getQuery18().equals(user.getQuery18())
//                        && "ywc".equals(item.getQuery20());
//
//            }).findFirst();
//            ShujuReportVo vo = null;
//            if (first.isPresent()){
//                vo = first.get();
//            }
//            Optional<ShujuReportVo> first1 = listwwc.stream().filter(item -> {
//                return item.getQuery17().equals(user.getQuery17())
//                        && item.getQuery16().equals(user.getQuery16())
//                        && item.getQuery18().equals(user.getQuery18())
//                        && "wwc".equals(item.getQuery20());
//
//            }).findFirst();
//            ShujuReportVo vo1 = null;
//            if (first1.isPresent()){
//                vo1 = first1.get();
//            }
//            Optional<ShujuReportVo> first2 = listGroup.stream().filter(item -> {
//                return item.getQuery17().equals(user.getQuery17())
//                        && item.getQuery16().equals(user.getQuery16())
//                        && item.getQuery18().equals(user.getQuery18())
//                        && "2".equals(item.getQuery19())
//                        && "ywc".equals(item.getQuery20());
//
//            }).findFirst();
//            ShujuReportVo vo2 = null;
//            if (first2.isPresent()){
//                vo2 = first2.get();
//            }
//            Optional<ShujuReportVo> first3 = listGroup.stream().filter(item -> {
//                return item.getQuery17().equals(user.getQuery17())
//                        && item.getQuery16().equals(user.getQuery16())
//                        && item.getQuery18().equals(user.getQuery18())
//                        && "1".equals(item.getQuery19())
//                        && "ywc".equals(item.getQuery20());
//
//            }).findFirst();
//            ShujuReportVo vo3 = null;
//            if (first3.isPresent()){
//                vo3 = first3.get();
//            }
//            Optional<ShujuReportVo> first4 = listGroup.stream().filter(item -> {
//                return item.getQuery17().equals(user.getQuery17())
//                        && item.getQuery16().equals(user.getQuery16())
//                        && item.getQuery18().equals(user.getQuery18())
//                        && "2".equals(item.getQuery19())
//                        && "wwc".equals(item.getQuery20());
//
//            }).findFirst();
//            ShujuReportVo vo4 = null;
//            if (first4.isPresent()){
//                vo4 = first4.get();
//            }
//            Optional<ShujuReportVo> first5 = listGroup.stream().filter(item -> {
//                return item.getQuery17().equals(user.getQuery17())
//                        && item.getQuery16().equals(user.getQuery16())
//                        && item.getQuery18().equals(user.getQuery18())
//                        && "1".equals(item.getQuery19())
//                        && "wwc".equals(item.getQuery20());
//
//            }).findFirst();
//
//            ShujuReportVo vo5 = null;
//            if (first5.isPresent()){
//                vo5 = first5.get();
//            }
//            user.setQuery04(vo2 != null ? vo2.getQuery04():"0");
//            user.setQuery05(vo3 != null ? vo3.getQuery05():"0");
//            user.setQuery07(vo4 != null ? vo4.getQuery07():"0");
//            user.setQuery08(vo5 != null ? vo5.getQuery08():"0");
//            user.setQuery10(vo1 != null ? vo1.getQuery10():"0");
//            if (vo != null) {
//                user.setQuery09(vo.getQuery09());
//                user.setQuery12(new BigDecimal(vo.getQuery11()).divide(new BigDecimal(user.getQuery11()),BigDecimal.ROUND_UP,BigDecimal.ROUND_CEILING).intValue() +"");
//                user.setQuery13(vo.getQuery13());
//                user.setQuery14(vo.getQuery14());
//                user.setQuery15(vo.getQuery15());
//            }
//
//            return user;
//        }).collect(Collectors.toList());
//        long l2 = System.currentTimeMillis();
//        System.out.println(l2-l1+"：拼装消耗时间毫秒");
//
//        return pageAll;
    }
    /**
     * PDA任务完成时获取打印信息
     * @param hisId
     * @return
     */
    public Map<String,String> getPrintMap(String hisId) {
        return getPrintMap(hisId,null);
    }
    /**
     * PDA任务完成时获取打印信息
     * @return
     */
    public Map<String,String> getPrintMap(BusiTaskIm taskIm) {
        BusiTaskImHis taskImHis = new BusiTaskImHis();
        BeanUtils.copyProperties(taskIm,taskImHis);
        return getPrintMap(taskImHis,null);
    }
    /**
     * PDA任务完成时获取打印信息
     * @param hisId
     * @return
     */
    public Map<String,String> getPrintMap(String hisId,String isPrint) {
        BusiTaskImHis taskImHis = this.getById(hisId);
        return getPrintMap(taskImHis,isPrint);
    }



    /**
     * PDA任务完成时获取打印信息
     * @param taskImHis
     * @return
     */
    public Map<String,String> getPrintMap(BusiTaskImHis taskImHis,String isPrint) {
        Map<String,String> map = new HashMap<>();
        if (taskImHis != null) {
            BaseGoodsTransportStor trans = goodsUtil.getGoodsTrans(taskImHis.getWarehouseCode(), taskImHis.getMaterialCode(), taskImHis.getSupplierCode(), taskImHis.getTarType());
            if (trans != null) {
                if (StringUtils.isBlank(isPrint)) {
                    isPrint = StringUtils.isNotBlank(trans.getBarCode()) ? trans.getBarCode() : "0";
                    if (TASK_TYPE_FANBAO.equals(taskImHis.getTaskType())){
                        isPrint = "1";
                    }
                }
                if (BUSI_DEFAULT_STATUS_1.equals(isPrint) && CommonConstant.BASE_YBZ.equals(trans.getTransportName1())){
                    BigDecimal boxNum = new BigDecimal(taskImHis.getBoxNum() != null ? taskImHis.getBoxNum() : 0);
                    if (boxNum.compareTo(BigDecimal.ZERO) == 0){
                        BaseGoodsSupply goodsSup = goodsUtil.getGoodsSup(taskImHis.getWarehouseCode(), taskImHis.getMaterialCode(), taskImHis.getSupplierCode());
                        if (goodsSup != null){
                            boxNum = new BigDecimal(StringUtils.isNotBlank(goodsSup.getEachDBoxNum()) ? goodsSup.getEachDBoxNum() : "0");
                        }
                    }
                    if (boxNum.compareTo(BigDecimal.ZERO) == 0){
                        boxNum = taskImHis.getTaskNum();
                    }
                    int j = taskImHis.getTaskNum().divide(boxNum, 0, RoundingMode.UP).intValue();
                    String dataiId = "";
                    for (int i = 0; i < j; i++){
                        String code = generateCodeUtil.generateCode(YBZXM, "10");
                        BusiImBox busiImBox = new BusiImBox();
                        busiImBox.setBoxNo(code);
                        if (i == (j-1) && ((taskImHis.getTaskNum().intValue()%boxNum.intValue()) > 0)) {
                            BigDecimal decimal = new BigDecimal(taskImHis.getTaskNum().intValue() % boxNum.intValue());
                            busiImBox.setBoxNum(decimal);
                            busiImBox.setStackNum(decimal);
                        }else{
                            busiImBox.setStackNum(boxNum);
                            busiImBox.setBoxNum(boxNum);
                        }
                        busiImBox.setWarehouseCode(taskImHis.getWarehouseCode());
                        busiImBox.setStackNo(code);
                        busiImBox.setBoxNo(code);
                        busiImBox.setLinkNo(taskImHis.getLinkNo());
                        busiImBox.setLinkType(taskImHis.getTaskType());
                        busiImBox.setAttr5(CommonConstant.TASK_TYPE_PRINT_YBZCK);
                        busiImBox.setLineLinkItemNo(taskImHis.getLineItemNo());
                        busiImBox.setInfoId(taskImHis.getId());
                        busiImBox.setType(taskImHis.getTaskType());
                        busiImBox.setSupplierCode(taskImHis.getSupplierCode());
                        busiImBox.setSupplierName(taskImHis.getSupplierName());
                        busiImBox.setMaterialCode(taskImHis.getMaterialCode());
                        busiImBox.setMaterialName(taskImHis.getMaterialName());
                        busiImBox.setUnit(taskImHis.getTaskUnit());
                        busiImBox.setProcharg(taskImHis.getProduceBatchNo());
                        busiImBox.setCharg(taskImHis.getImBatchNo());
                        busiImBox.setAttr3(taskImHis.getImMaterialType());
                        busiImBox.setAssboxno(taskImHis.getStackNo());
                        busiImBox.setUpdateTime(taskImHis.getApproTime());
                        busiImBoxService.save(busiImBox);

                        BaseContainerType containerType = new BaseContainerType();
                        containerType.setContainerNo(code);
                        containerType.setRfid(code);
                        containerType.setContainerType(CommonConstant.BASE_YBZ);
                        containerTypeService.save(containerType);
                        if (StringUtils.isBlank(dataiId)){
                            dataiId = busiImBox.getId();
                        }else{
                            dataiId = dataiId+","+busiImBox.getId();
                        }
                    }

                    map.put("dataType",CommonConstant.PREFIX_PRINT+taskImHis.getTaskType());
                    map.put("dataId",dataiId);
                    map.put("isPrint",isPrint);
                    map.put("goodsNo",taskImHis.getMaterialCode());
                    map.put("goodsName",taskImHis.getMaterialName());
                    map.put("containerType",trans.getTransportName1());
                }else{
                    map.put("dataType",CommonConstant.PREFIX_PRINT+taskImHis.getTaskType());
                    map.put("dataId",taskImHis.getId());
                    map.put("isPrint",isPrint);
                    map.put("goodsNo",taskImHis.getMaterialCode());
                    map.put("goodsName",taskImHis.getMaterialName());
                    map.put("containerType",trans.getTransportName1());
                }
            }
        }
        return map;
    }
}
