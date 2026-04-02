package com.base.modules.wms.config.controller.api;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.common.aspect.annotation.AutoLog;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskImHis;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.IBusiTaskImHisService;
import com.base.modules.wms.busi.webapi.entity.ApiPDPostPage;
import com.base.modules.wms.busi.webapi.entity.ApiZZPDPostPage;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfChkUnit;
import com.base.modules.wms.config.service.IConfChkUnitService;
import com.base.modules.wms.util.MyBeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.*;

/**
 * @ClassName : com.base.modules.wms.config.controller.api.ChkTaskApiController
 * @Description :
 * Created by Liyd on 2022-05-22 16:21:00
 */
@Slf4j
@Component
public class ChkTaskApiController {

    @Autowired
    private IConfChkUnitService confChkUnitService;
    @Autowired
    private com.base.modules.wms.busi.webapi.webApiPostControler webApiPostControler;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;
    @Autowired
    private IBusiStockWvService busiStockWvService;
    /**
     * 定时根据盘点配置表生成盘点任务
     * @return
     */
    @AutoLog(value = "定时根据盘点配置表生成盘点任务")
    @PostMapping(value = "/doCreateChkTask")
    public Result<?> doCreateChkTask(@RequestBody JSONObject jSONObject){

        QueryWrapper<ConfChkUnit> qw = new QueryWrapper<ConfChkUnit>();
        qw.lt("next_exec_time", DateUtils.getDate("yyyy-MM-dd HH:mm:ss")).or().isNull("next_exec_time");
        qw.orderByAsc("create_time");
        List<ConfChkUnit> confList = confChkUnitService.list(qw);

        for (int i = 0; i < confList.size(); i++) {
            ConfChkUnit confChkUnit = confList.get(i);
            try {
                //根据配置生成对应的盘点任务
                createChkTask(confChkUnit);
                confChkUnit.setCurExecResult("成功");
                String isMovePlate = confChkUnit.getIsMovePlate();
                if("Y".equals(isMovePlate)){//生成动碰盘点

                    List<BusiTaskImHis> list = busiTaskImHisService.getTaskImHisByDPP(confChkUnit.getWarehouseCode(),confChkUnit.getStorTypeNo());

                    List<BusiStock> listall = new ArrayList<>();
                    ApiPDPostPage apiPDPostPage = new ApiPDPostPage();
                    apiPDPostPage.setPdType(confChkUnit.getChkType());
                    for (BusiTaskImHis busiTaskImHis : list) {
                        String binnoFrom = "";
                        String binnoTo = "";
                        String materialCode = "";
                        binnoFrom = busiTaskImHis.getSourceStorage();
                        binnoTo = busiTaskImHis.getTarStorage();
                        materialCode = busiTaskImHis.getMaterialCode();
                        QueryWrapper<BusiStockWv> stockWvQueryWrapper = new QueryWrapper<BusiStockWv>();
                        stockWvQueryWrapper.eq("STOR_TYPE_NO",confChkUnit.getStorTypeNo());
                        stockWvQueryWrapper.eq("storage_Code",binnoFrom).or().eq("storage_Code",binnoTo);
                        stockWvQueryWrapper.eq("goods_No",materialCode);
                        List<BusiStockWv> list1 = busiStockWvService.list(stockWvQueryWrapper);
                        if(!CollectionUtils.isEmpty(list1)){
                            List<BusiStock> temp = new ArrayList<>();
                            for (BusiStockWv busiStockWv : list1) {
                                BusiStock busiStock = new BusiStock();
                                MyBeanUtils.copyBeanNotNull2Bean(busiStockWv,busiStock);
                                temp.add(busiStock);
                            }
                            listall.addAll(temp);
                        }

                    }
                    apiPDPostPage.setList01(listall);
                    if(!CollectionUtils.isEmpty(listall)){
                        webApiPostControler.postpddata(apiPDPostPage,null);
                    }
                }

            }catch (Exception e){
                String errMessage = e.getMessage();
                log.info("配置id【"+confChkUnit.getId()+"】，时间="+DateUtils.getDate("yyyy-MM-dd HH:mm:ss")+"，异常信息="+errMessage);
                if(errMessage.length()>950){
                    errMessage = errMessage.substring(0,950);
                }
                confChkUnit.setCurExecResult("失败，异常信息="+errMessage);
                continue;
            }finally {
                //更新时间
                updateNextTaskTime(confChkUnit);
            }
        }
        return Result.OK();
    }

    private void createChkTask(ConfChkUnit confChkUnit) throws Exception {
        try{
            ApiPDPostPage apiPDPostPage = new ApiPDPostPage();
            apiPDPostPage.setPdType(confChkUnit.getChkType());
            BusiStock busiStock = new BusiStock();
            busiStock.setStorTypeNo(confChkUnit.getStorTypeNo());
            Page<BusiStock> page = new Page<BusiStock>(1, 999999);
            IPage<BusiStock> pageList = stockService.getStockKwkc(page,busiStock);
            apiPDPostPage.setList01(pageList.getRecords());
            webApiPostControler.postpddata(apiPDPostPage,null);
        }catch (Exception e){
            e.printStackTrace();
        }


    }


    private void updateNextTaskTime(ConfChkUnit confChkUnit) {
        Integer chkCycle = 1;
        if(StringUtils.isNotEmpty(confChkUnit.getChkCycle())){
            chkCycle = Integer.parseInt(confChkUnit.getChkCycle());
        }
        GregorianCalendar calendar = new GregorianCalendar();
        calendar.add(GregorianCalendar.DATE, chkCycle);
        calendar.set(Calendar.HOUR_OF_DAY, 6);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        log.info(confChkUnit.getId()+"下一次执行时间点为："+ calendar.getTime());
        confChkUnit.setNextExecTime(DateUtils.getDate(DateUtils.getMillis(calendar)));
        confChkUnitService.updateById(confChkUnit);
    }





}
