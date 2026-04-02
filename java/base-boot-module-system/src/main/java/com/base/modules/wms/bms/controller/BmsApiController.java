package com.base.modules.wms.bms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.api.vo.Result;
import com.base.common.aspect.annotation.AutoLog;
import com.base.common.util.StringUtil;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.wms.bms.entity.BmsCostDetail;
import com.base.modules.wms.bms.entity.BmsCostRuleH;
import com.base.modules.wms.bms.entity.BmsCostRuleI;
import com.base.modules.wms.bms.entity.BmsCostSource;
import com.base.modules.wms.bms.service.IBmsCostDetailService;
import com.base.modules.wms.bms.service.IBmsCostRuleHService;
import com.base.modules.wms.bms.service.IBmsCostRuleIService;
import com.base.modules.wms.bms.service.IBmsCostSourceService;
import com.base.modules.wms.busi.service.impl.BdtPushInterface;
import com.base.modules.wms.util.DateUtil;
import com.base.modules.wms.util.WmsCheckUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.constant.CommonConstant2022.BMSCOSTTYPESKU;
import static com.base.common.constant.CommonConstantMSG.BMS_RULE_MSG;

@Api(tags = "费用管理控制器")
@RestController
@RequestMapping("/bms/api")
@Slf4j
public class BmsApiController {
    ExecutorService executor = Executors.newFixedThreadPool(8);
    @Autowired
    private com.base.modules.wms.dataCenter.controller.dataExchangeController dataExchangeController;
    @Autowired
    private IBmsCostSourceService bmsCostSourceService;
    @Autowired
    private IBmsCostDetailService bmsCostDetailService;
    @Autowired
    private IBmsCostRuleHService bmsCostRuleHService;
    @Autowired
    private IBmsCostRuleIService bmsCostRuleIService;
    @Autowired
    private BdtPushInterface bdtPushInterface;

    @Autowired
    private ISysDictService sysDictService;

    @Autowired
    private WmsCheckUtil wmsCheckUtil;

    /**
     * 设备调用，扫描通知
     *
     * @return
     */
    @AutoLog(value = "执行费用计算")
    @ApiOperation(value = "执行费用计算", notes = "执行费用计算")
    @GetMapping(value = "/run")
    public Result<?> bmsrun(@RequestParam("ruleno") String ruleno,
                            @RequestParam(value = "parain", required = false) String parain,
                            @RequestParam(value = "map", required = false) HashMap<String, String> map) {
        if(StringUtil.isEmpty(ruleno)){
            //数据字典中获取ruleno
            if(StringUtil.isNotEmpty(parain)){
                log.info("执行费用计算规则；parain：{}", parain);
                ruleno = sysDictService.queryDictTextByKey(DICT_RULENO_CONFIG, parain);
            }
        }
        log.info("执行费用计算规则；ruleno：{}", ruleno);
        try{
            log.info("执行费用计算规则；map：{}", map.toString());
        }catch (Exception e){
        }
        String[] split = ruleno.split(";");
        for (String s : split) {
            costruntask(s, map);
        }
        return Result.OK();
    }
    private String costruntask(String ruleno, HashMap<String, String> map) {
        String result = "";
        //1,先收集数据
         try {
             dataExchangeController.dataexchange(ruleno, map);
        } catch (Exception e) {
            e.printStackTrace();
        }
        //2,读取计费来源 读取未计算的费用来源
        LambdaQueryWrapper<BmsCostSource> queryWrapper = new LambdaQueryWrapper<>();
        //未计算费用来源
        queryWrapper.eq(BmsCostSource::getStatus, TASK_QTSTATUS_WJJ);
        //计算费用来源
        queryWrapper.eq(BmsCostSource::getCostSNo, ruleno);
        List<BmsCostSource> listbmsds = bmsCostSourceService.list(queryWrapper);
        //3,循环遍历计费来源，匹配计费规则，生成费用明细，并更新费用来源
        List<BmsCostDetail> list = new ArrayList<>();     //推送集合
        for (BmsCostSource bmsCostSource : listbmsds) {
            //4.1,赋值基本信息。
            BmsCostDetail bmsCostDetail = genbmscostdetailbybcs(bmsCostSource);
            //4.2,计算费用。
            bmsCostDetail = countcost(bmsCostSource, bmsCostDetail);
            //4.3,保存费用。
            bmsCostDetailService.save(bmsCostDetail);
            //4.4,更新费用来源。
            bmsCostSource.setStatus(BUSI_DEFAULT_STATUS_1);
            bmsCostSourceService.updateById(bmsCostSource);
            list.add(bmsCostDetail);
        }
        Boolean zdjy = wmsCheckUtil.getZdjy();
        if (zdjy) {
            executor.execute(new Runnable() {
                @Override
                public void run() {
                    for (BmsCostDetail bmsCostDetail : list) {
                        //计费推送
                        bdtPushInterface.pushFicoDetail(bmsCostDetail);
                    }

                }
            });
        }
        return result;
    }

    private BmsCostDetail genbmscostdetailbybcs(BmsCostSource listbmsd) {
        BmsCostDetail bmsCostDetail = new BmsCostDetail();
        bmsCostDetail.setCreateBy(listbmsd.getCreateBy());
        bmsCostDetail.setCreateTime(listbmsd.getCreateTime());
        bmsCostDetail.setSysOrgCode(listbmsd.getSysOrgCode());
        bmsCostDetail.setIsDel(0);
        bmsCostDetail.setTenantId(listbmsd.getTenantId());
        bmsCostDetail.setCostSoNo(listbmsd.getCostSoNo());
        bmsCostDetail.setCostSoName(listbmsd.getCostSoName());
        bmsCostDetail.setCostObjType(listbmsd.getCostObjType());
        bmsCostDetail.setCostObjNo(listbmsd.getCostObjNo());
        bmsCostDetail.setCostObjName(listbmsd.getCostObjName());
        bmsCostDetail.setCostSoSum(listbmsd.getCostSoSum());
        bmsCostDetail.setCostSoUnit(listbmsd.getCostSoUnit());
        bmsCostDetail.setCostSoDate(listbmsd.getCostSoDate());
        bmsCostDetail.setWarehouseCode(listbmsd.getWarehouseCode());//仓库
        bmsCostDetail.setImNo(listbmsd.getImNo());//单号
        bmsCostDetail.setAttr1(listbmsd.getAttr1());//订单类型
        bmsCostDetail.setAttr2(listbmsd.getAttr2());//数据类型
        bmsCostDetail.setId(listbmsd.getId());
        bmsCostDetail.setStatus(TASK_DAYPLAN_STATUS_WSC);
        return bmsCostDetail;
    }

    private BmsCostDetail countcost(BmsCostSource listbmsd, BmsCostDetail bmsCostDetail) {
        //根据来源编号，计费对象类型 计费对象编号 来源日期 获取计费规则
        /**来源类型编号*/
        String costSNo = listbmsd.getCostSNo();
        String warehouseCode = listbmsd.getWarehouseCode();
        /**计费对象类型*/
        String costObjType = listbmsd.getCostObjType();
        /**计费对象编号*/
        String costObjNo = listbmsd.getCostObjNo();
        /**来源日期*/
        Date costSoDate = listbmsd.getCostSoDate();
        /**来源数量*/
        BigDecimal costSoSum = bmsCostDetail.getCostSoSum();
        LambdaQueryWrapper<BmsCostRuleH> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BmsCostRuleH::getCostSNo, costSNo);
        if(StringUtil.isNotEmpty(warehouseCode)){
            queryWrapper.eq(BmsCostRuleH::getWarehouseCode, warehouseCode);
        }
        queryWrapper.eq(BmsCostRuleH::getCostObjType, costObjType);
        queryWrapper.like(BmsCostRuleH::getCostObjNo, costObjNo);
        queryWrapper.le(BmsCostRuleH::getCostValidBegin, costSoDate);
        queryWrapper.ge(BmsCostRuleH::getCostValidEnd, costSoDate);
        BmsCostRuleH bmsCostRuleH = bmsCostRuleHService.getOne(queryWrapper, false);
        // 获取到计费规则，根据计费规则获取规则子表
        if (bmsCostRuleH == null) {
            //未查询到计费规则
            bmsCostDetail.setCostDesc(BMS_RULE_MSG);
            //未生成
            bmsCostDetail.setStatus(TASK_DAYPLAN_STATUS_WSC);
            return bmsCostDetail;
        }
        bmsCostDetail.setWarehouseCode(bmsCostRuleH.getWarehouseCode());
        bmsCostDetail.setCostNo(bmsCostRuleH.getCostNo());
        bmsCostDetail.setCostName(bmsCostRuleH.getCostName());
        bmsCostDetail.setCostDesc(bmsCostRuleH.getCostName());
        bmsCostDetail.setCostRuleNo(bmsCostRuleH.getCostRuleNo());
        bmsCostDetail.setCostRuleName(bmsCostRuleH.getCostRuleName());
        LambdaQueryWrapper<BmsCostRuleI> queryWrapperi = new LambdaQueryWrapper<>();
        queryWrapperi.eq(BmsCostRuleI::getContNo, bmsCostRuleH.getContNo());
        queryWrapperi.orderByAsc(BmsCostRuleI::getBeginSum);
        List<BmsCostRuleI> list = bmsCostRuleIService.list(queryWrapperi);
        //计费后不包含税价
        BigDecimal costbhsj = new BigDecimal("0");
        //计费后不包含税价
        BigDecimal costyhsj = new BigDecimal("0");
        boolean isbreak = false;
        for (BmsCostRuleI bmsCostRuleI : list) {
            bmsCostDetail.setCostRuleItemNo(bmsCostRuleI.getItemNo());//计费规则行目号
            bmsCostDetail.setCostTypeNo(bmsCostRuleI.getCostTypeNo());//计费类型
            bmsCostDetail.setCostUnit(bmsCostRuleI.getUnit());//计费单元
            bmsCostDetail.setCostHsj(bmsCostRuleI.getCostYhsj());//原含税价
            bmsCostDetail.setCostHb(bmsCostRuleI.getCostHb());//货币
            bmsCostDetail.setCostSl(bmsCostRuleI.getCostSl());//税率
            bmsCostDetail.setBeginSum(bmsCostRuleI.getBeginSum());//开始数量
            bmsCostDetail.setEndSum(bmsCostRuleI.getEndSum());//结束数量
            bmsCostDetail.setCostJfgz(bmsCostRuleI.getCostHsj());//含税价格
            //开始值
            BigDecimal beginSum = bmsCostRuleI.getBeginSum();
            //结束值
            BigDecimal endSum = bmsCostRuleI.getEndSum();
            //区间开始值
            BigDecimal qjbeginSum = bmsCostRuleI.getQjbeginSum();
            //区间结束值
            BigDecimal qjendSum = bmsCostRuleI.getQjendSum();
            //单位数量
            BigDecimal unitnumber = bmsCostRuleI.getUnitnumber();
            //递增单价
            BigDecimal qjPrice = bmsCostRuleI.getQjPrice();
            //原含税价
            BigDecimal costHsj = bmsCostDetail.getCostHsj();
            //含税价格
            BigDecimal costJfgz = bmsCostDetail.getCostJfgz();
            //
            if (qjbeginSum != null
                    && qjendSum != null
                    && unitnumber != null
                    && qjPrice != null) {
                if (costSoSum.compareTo(endSum) < 0) {//退出循环
                    isbreak = true;
                }
                    costbhsj = costbhsj.add(costJfgz)  ;
                    costyhsj = costyhsj.add(costHsj);
                 // 计算阶梯价
                if (costSoSum.compareTo(qjendSum) >= 0) {
                    BigDecimal qjsum = new BigDecimal("0");
                    qjsum = costSoSum.subtract(qjendSum);
                    BigDecimal divide = qjsum.divide(unitnumber);
                    BigDecimal dzprice = divide.multiply(qjPrice);
                    costbhsj = costbhsj.add(dzprice);
                    costyhsj = costyhsj.add(dzprice);
                }
                if (isbreak) {
                    break;
                }
            } else {
                costbhsj = costJfgz.multiply(costSoSum);
                costyhsj = costHsj.multiply(costSoSum);
            }
        }
        bmsCostDetail.setCostCoBhsj(costbhsj);
        bmsCostDetail.setCostCoYhsj(costyhsj);
        //存在则计算折扣
        if(StringUtil.isNotEmpty(bmsCostRuleH.getZhekouType())
                &&StringUtil.isNotEmpty(bmsCostRuleH.getZhekouTime())
                &&StringUtil.isNotEmpty(bmsCostRuleH.getZhekouLv())){
            String sku="";
            if(BMSCOSTTYPESKU.equals(bmsCostRuleH.getZhekouType())){
                sku = listbmsd.getMaterialCode();
            }
            int zhekouTime = 0;
            try {
                zhekouTime = Integer.parseInt(bmsCostRuleH.getZhekouTime());
            }catch (Exception e){

            }
            boolean b = useZhekou(costSNo,bmsCostRuleH.getCostObjNo(),sku,zhekouTime,listbmsd.getCreateTime());
            if(b){
                BigDecimal  zhekoulv = new BigDecimal("1");
                try{
                    zhekoulv =  new BigDecimal(bmsCostRuleH.getZhekouLv());
                }catch (Exception e){

                }
                bmsCostDetail.setZhekouLv(bmsCostRuleH.getZhekouLv());
                bmsCostDetail.setZhekouTime(bmsCostRuleH.getZhekouTime());
                bmsCostDetail.setZhekouType(bmsCostRuleH.getZhekouType());
                bmsCostDetail.setCostZhekouCoBhsj(zhekoulv.multiply(costbhsj));
                bmsCostDetail.setCostZhekouCoYhsj(zhekoulv.multiply(costyhsj));
            }
        }

        return bmsCostDetail;
    }

    private boolean useZhekou(String ruleno,String objno ,String sku,int zhekouTime,Date jifeiDate) {
        boolean useZhekou = false;
        QueryWrapper<BmsCostSource> queryWrapper =  new QueryWrapper<>();
        queryWrapper.eq("cost_s_no",ruleno);
        queryWrapper.eq("cost_obj_no",objno);
        if(StringUtil.isNotEmpty(sku)){
            queryWrapper.eq("material_code",sku);
        }
        queryWrapper.orderByAsc("create_by");
        Page<BmsCostSource> page = new Page<BmsCostSource>(1, 1);
        IPage<BmsCostSource> pageList = bmsCostSourceService.page(page, queryWrapper);
        BmsCostSource bmsCostSource = null;
        //        1,获取最早的一条计费记录
        try{
            if(CollectionUtils.isNotEmpty(pageList.getRecords())){
                bmsCostSource = pageList.getRecords().get(0);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        if(bmsCostSource==null){
            return true;
        }
        //        2,获取最早的时间
        Date createBy = bmsCostSource.getCreateTime();

        //        3,计算两个时间相差天数
        int i = DateUtil.diffDay(createBy, jifeiDate);

        //        4,时间小于等于折扣时间则返回true
        if(i<=zhekouTime){
            return true;
        }
        return useZhekou;
    }
  }
