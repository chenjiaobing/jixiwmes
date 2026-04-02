package com.base.modules.lwwms.pdaapi;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.constant.CommonConstant;
import com.base.common.util.DateUtils;
import com.base.common.util.StringUtil;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.entity.BaseGoods;
import com.base.modules.wms.base.service.*;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.base.common.constant.CommonConstant.*;
import static com.base.common.util.lwutil.constant.ReqTypeConstant.REQ_TYPE_WBCG_MATNR;

@Component
@Slf4j
public class LwWmsPdaUtil {
    @Autowired
    private IBusiTaskImService taskImService;
    @Autowired
    private IBusiTaskImHisService taskImHisService;
    @Autowired
    private IBusiStockService stockService;
    @Autowired
    private IBusiImInfoService imInfoService;
    @Autowired
    private IBusiImService imService;

    @Autowired
    private WmsRedisUtil wmsRedisUtil;
    @Autowired
    private IBaseBinService binService;
    @Autowired
    private WmsGoodsUtil wmsGoodsUtil;
    @Autowired
    private WmsStockUtil wmsStockUtil;
    @Autowired
    private RedissonClient redissonClient;

    public Object updaeTaskType01(ApiEntity apiEntity) {
        String listType = apiEntity.getListType();
        String newTaskNo = "";

        if (CommonConstant.TASK_TYPE_NARU.equals(listType)){
            String userNO = apiEntity.getUserNO();
            String operUser = apiEntity.getQuery06();
            String taskNo = apiEntity.getQuery01();
            String produceBatchNo = apiEntity.getQuery02();
            BigDecimal storNum = new BigDecimal(apiEntity.getQuery03());
            String stackNo = apiEntity.getQuery04();
            String prodDate = apiEntity.getQuery05();

            log.info("，任务单号：{},原厂批次:{},已完成数量:{},托盘码:{}",taskNo,produceBatchNo,storNum,stackNo);

            String key = "WMS:NARU:TASKNO" + taskNo;
            RLock lock = redissonClient.getLock(key);
            int day = 0;
            // 根据任务单号查询在线任务，更新数据
            LambdaQueryWrapper<BusiTaskIm> qw = new LambdaQueryWrapper<>();
            qw.eq(BusiTaskIm::getTaskNo,taskNo);
            qw.eq(BusiTaskIm::getTaskStatus,TASK_STATUS_YRC);
            qw.apply(" task_num > complete_num");
            BusiTaskIm taskIm = taskImService.getOne(qw);
            if (taskIm == null) {
                throw new JeecgBootException("T002(001):未找到任务");
            }

            // 根据任务关联的行项目号查询对应入库详细信息
            String linkLineItemNo = taskIm.getLinkLineItemNo();
            LambdaQueryWrapper<BusiImInfo> qw1 = new LambdaQueryWrapper<>();
            qw1.eq(BusiImInfo::getImNo,taskIm.getLinkNo());
            qw1.eq(BusiImInfo::getLineItemNo,linkLineItemNo);
            BusiImInfo imInfo = imInfoService.getOne(qw1);
            if (imInfo == null){
                throw new JeecgBootException("T002(002):未找到收货明细");
            }

            imInfo.setProductionTime(prodDate);
            imInfoService.updateById(imInfo);

            if (wmsStockUtil.isExist(stackNo,taskIm.getWarehouseCode())){
                throw new JeecgBootException("T002(003):请勿重复使用盛具");
            }
            taskIm.setImBatchNo(prodDate);
            String mianjianType = imInfo.getMianjianType();
            if (StringUtils.isBlank(mianjianType)){
                mianjianType = GOODS_JIANYAN_TYPE_MIANJIAN;
            }
            BusiIm im = imService.getByImNo(taskIm.getLinkNo());
            if (im == null){
                throw new JeecgBootException("T002(004):未找到收货单");
            }

            taskIm.setProduceBatchNo(StringUtils.isNotBlank(produceBatchNo) ? produceBatchNo : taskIm.getProduceBatchNo() );
            taskIm.setStackNo(stackNo);
            taskIm.setOperUser(operUser);
            taskIm.setOperTime(new Date());
            taskIm.setImDate(DateUtils.getDate("yyyy-MM-dd"));
            taskIm.setImBatchNo(prodDate);

            BigDecimal decimal;
            try {
                lock.tryLock(60, 60, TimeUnit.SECONDS);
                BusiTaskIm busiTaskIm = taskImService.getById(taskIm.getId());
                decimal = busiTaskIm.getCompleteNum() != null ? busiTaskIm.getCompleteNum() : BigDecimal.ZERO;
                taskIm.setCompleteNum(decimal.add(storNum));
                if (taskIm.getTaskNum().compareTo(taskIm.getCompleteNum()) <= 0) {
                    taskIm.setTaskStatus(TASK_STATUS_YWC);
                }
                taskImService.updateById(taskIm);
            }catch (Exception e){
                throw  new RuntimeException(e);
            }finally {
                if (lock.isHeldByCurrentThread()){
                    lock.unlock();
                }
            }
            BusiTaskIm taskIm3 = new BusiTaskIm();
            BeanUtils.copyProperties(taskIm,taskIm3);

            // 插入历史任务
            String hisId = taskImHisService.saveTaskImHisLw(taskIm3,storNum);

            String tarStockType = STOCK_STATUS_LP;
            if (!(CommonConstant.STOCK_STATUS_LP.equals(im.getAttr2()) || GOODS_JIANYAN_TYPE_MIANJIAN.equals(mianjianType))) {
                tarStockType = CommonConstant.STOCK_STATUS_JY;
            }

            if (StringUtils.isNotBlank(im.getAttr2())){
                tarStockType = im.getAttr2();
            }
            long startq1 = System.currentTimeMillis();
            stockService.saveFkc(taskIm.getAttr4(),storNum,taskIm.getLinkNo());
            String stockNo = stockService.saveStock(imInfo,taskIm,tarStockType,storNum, storNum);
            long endq1 = System.currentTimeMillis();
            log.info("{}{}收货完成耗时10:{}", taskNo, stackNo, endq1 - startq1);

            // 判断当前物料的任务是否全部完成
            if (TASK_STATUS_YWC.equals(taskIm.getTaskStatus())){
                // 判断一下当前收货单的任务是否全部完成 更新一下车辆排队表的实际结束时间
                LambdaQueryWrapper<BusiTaskIm> qwTaskIm = new LambdaQueryWrapper<>();
                qwTaskIm.eq(BusiTaskIm::getLinkNo,taskIm.getLinkNo());
                qwTaskIm.eq(BusiTaskIm::getTaskType, CommonConstant.TASK_TYPE_NARU);
                qwTaskIm.ne(BusiTaskIm::getTaskStatus, TASK_STATUS_YWC);
                int count = taskImService.count(qwTaskIm);
                if (count == 0) {
                    LambdaUpdateWrapper<BusiIm> qwIm = new LambdaUpdateWrapper<>();
                    qwIm.eq(BusiIm::getImNo,taskIm.getLinkNo());
                    qwIm.set(BusiIm::getStatus,TASK_DAYPLAN_STATUS_YWC);
                    imService.update(qwIm);
                    imInfo.setStatus(TASK_DAYPLAN_STATUS_YWC);
                    imInfoService.updateById(imInfo);
                }
            }

            imInfo.setActNum(taskIm.getCompleteNum());
            imInfo.setYsNum(taskIm.getCompleteNum());
            imInfo.setWsNum(taskIm.getTaskNum().subtract(taskIm.getCompleteNum()));
            imInfoService.updateById(imInfo);

            BaseGoods goods = wmsGoodsUtil.getGoods(taskIm.getMaterialCode());

            // 获取下一存储类型
            String storeType = imService.getWhStrategy(taskIm.getWarehouseCode(), taskIm.getTaskType(), goods.getGoodsType(),tarStockType,taskIm.getPriority(),taskIm.getLinkType());
            if (StringUtils.isBlank(storeType)){
                storeType = "300";
            }
            String taskType1 = TASK_TYPE_SHANGJIA;
            ConfStorType confStockTye1 = wmsRedisUtil.queryStorType(storeType, taskIm.getWarehouseCode());
            if (confStockTye1 == null){
                log.info("{}:{}:{}:{}:{}:{}:未找到目标存储类型", taskIm.getWarehouseCode(), taskIm.getTaskType(), goods.getGoodsType(), tarStockType, taskIm.getPriority(), taskIm.getLinkType());
            }else{
                taskType1 = confStockTye1.getImTaskType();
            }

            BusiTaskIm taskIm4 = new BusiTaskIm();
            BeanUtils.copyProperties(taskIm,taskIm4);
            taskIm4.setTaskNum(storNum);
            taskIm4.setAttr5(hisId);
            taskIm4.setAttr4(stockNo);

            long endq5 = System.currentTimeMillis();
            // 生成下一任务
            log.info("开始生成上架任务==》箱号：{}单号：{}", taskIm4.getStackNo(), taskIm4.getLinkNo());
            if(!REQ_TYPE_WBCG_MATNR.equals(taskIm4.getMaterialCode())){
                taskImService.generateTaskImLw(goods,im,taskIm4, taskType1, tarStockType);
            }
            long endq6 = System.currentTimeMillis();
            log.info("{}{}收货完成耗时15:{}", taskNo, stackNo, endq6 - endq5);
            log.info("生成上架任务结束==》箱号：{}单号：{}耗时{}", taskIm4.getStackNo(), taskIm4.getLinkNo(), endq6 - endq5);
        }else if (CommonConstant.TASK_TYPE_SHANGJIA.equals(listType)){ // 上架任务完成
            String userNO = apiEntity.getUserNO();
            String imNo = apiEntity.getQuery01();
            String binNo = apiEntity.getQuery02();
            String taskNo = apiEntity.getQuery03();
            String isFG = apiEntity.getQuery04();
            String stackNo = apiEntity.getQuery06();
            String WhNo = apiEntity.getQuery07();
            log.info("，收货单号：{},仓位码:{},上架任务单号:{},箱号:{}",imNo,binNo,taskNo,stackNo);

            BaseBin bin = null;
            if(StringUtil.isEmpty(WhNo)){
                bin =  binService.getByBinNoOrRfid(binNo);
            }else{
                bin =  binService.getByBinNoOrRfid(binNo,WhNo);
            }

            if(bin == null){
                log.info("仓位不存在，{}",binNo);
                return null;
            }

            LambdaQueryWrapper<BusiTaskIm> qw6 = new LambdaQueryWrapper<>();
            qw6.eq(BusiTaskIm::getTaskType,TASK_TYPE_SHANGJIA);
            qw6.eq(BusiTaskIm::getStackNo,stackNo);
            qw6.eq(BusiTaskIm::getTaskStatus, TASK_STATUS_WWC);
            List<BusiTaskIm> taskIms = taskImService.list(qw6);
            if (CollectionUtils.isEmpty(taskIms)){
                log.info("无上架任务，{}",stackNo);
                return null;
            }
            binNo = bin.getBinNo();
            String storTypeNo = bin.getGoodsStorTypeNo();
            stockService.stockYD(stackNo,taskIms.get(0).getLinkNo(),binNo,WhNo);
            for (BusiTaskIm taskIm : taskIms) {
                taskIm.setWarehouseCode(bin.getWarehouseCode());
                taskIm.setTarType(storTypeNo);
                taskIm.setTarStorage(binNo);
                // 更新任务完成数量
                taskIm.setCompleteNum(taskIm.getTaskNum());
                taskIm.setOperTime(new Date());
                taskIm.setOperUser(userNO);
                taskIm.setTaskStatus(TASK_STATUS_YWC);
                taskImService.updateById(taskIm);
                // 插入历史任务
                taskImHisService.saveTaskImHisLw(taskIm,taskIm.getCompleteNum());
            }
        }
        return null;
    }
}
