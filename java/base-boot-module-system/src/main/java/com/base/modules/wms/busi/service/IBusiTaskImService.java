package com.base.modules.wms.busi.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.busi.entity.*;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.vo.BusiTaskImVo;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.config.entity.ConfStorType;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 任务-入库
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiTaskImService extends IService<BusiTaskIm> {

    BusiTaskIm generateTaskIm(BusiTaskIm taskIm,String taskType,String stockType);
    BusiTaskIm generateTaskOm(BusiTaskIm taskIm) throws InvocationTargetException, IllegalAccessException;
    BusiTaskIm generateTaskOm(BusiStock stock,String warehouseCode,BusiTaskIm yueku) throws InvocationTargetException, IllegalAccessException;
    BusiTaskIm generateTaskJianyan(BusiTaskIm taskIm, String taskType, String stockType);
    ConfStorType getNextStoreType(String warehouseCode, String storeType);
    BusiTaskIm fulfilTask(BusiTaskIm taskIm, String stackNo) throws InvocationTargetException, IllegalAccessException;
    void deleteByImNo(String imNo);

    int getCountJyTaskNum(String linkNo, String materialCode);

    List<BusiTaskIm> getCountJyTasks(String linkNo, String materialCode);

    void ngGenerateJyTask(BusiTaskIm taskIm);

    void cancelTaskNum(BusiUnnormal busiUnnormal,String taskTypeCheck);

    void generateTaskShangjia(BusiStockWv stockWv, int lineItemNo);

    BusiTaskIm getByTaskNo(String taskNo);

    List<BusiTaskImVo> treeTaskImMenu(String taskType);

    Page<BusiTaskIm> getTaskList(Page<BusiTaskIm> page, BusiTaskImVo taskIm);

    List<Map<String, String>> getByByllbl();

    List<Map<String, String>> getCsrw();

    Map<String,String> getyczs();

    IPage<BusiTaskIm> getTaskListexpressNo(Page<BusiTaskIm> page,HashMap<String,String> map);

    List<BusiTaskIm> getTaskListexpressNo2(HashMap<String,String> map);

    List<BusiTaskIm> getTaskListecfj(HashMap<String,String> map);

    List<BusiDayPlan> getTaskListecfjxq(HashMap<String,String> map);

    List<BusiDayPlan> getTaskListecfjxq2(HashMap<String,String> map);

    IPage<BusiTaskIm> getAllChukuYwc(Page<BusiTaskIm> page,HashMap<String,String> map);


    BusiTaskIm getYuekuByGoodsNo(String taskNo);
    List<BusiTaskIm> getYuekuListByGoodsNo(String materialCode,String supplierCode,String warehouseCode);
    List<BusiTaskIm> getYuekuListByTaskNo(String taskNo);

    int getJianyanByStackNo(String stackNo);

    List<BusiTaskIm> getTaskListByUnique(String uniqueNo);

    IPage<BusiTaskIm> getTaskOccupation(Page<BusiTaskIm> page,HashMap<String,String> map);

    void startTask(BusiUnnormal busiUnnormal,String actStatus);

    int checkBinGroup(String linkNo, String stackNo, String binGroup);
    List<BusiTaskIm> selectList(Wrapper queryWrapper);

    List<BusiTaskIm> getYuekuByGoodsNoBegin(String taskNo);

    void generateJianyan(BusiImInfo imInfo,BusiIm im);

    BusiTaskIm generateShangjiaByBox(BusiStock stock,String lineItemNo);

    void generateTaskXbShangjia(String boxNo,BusiTaskIm taskIm);
    void BatchOpTaskType(String LinkNo,String userName,String taskType);

    BusiTaskIm getByLineItemNo(String linkNo);

    BusiTaskIm generateTaskImLw(BaseGoods goods,BusiIm im, BusiTaskIm taskIm4, String taskType1, String tarStockType);
}
