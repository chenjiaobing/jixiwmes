package com.base.modules.lwwms.pdaapi.services;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.service.IBusiStockService;
import com.base.modules.wms.busi.service.IBusiTaskImHisService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.WmsStockUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 打包任务完成服务
 * 功能说明：仓库打包任务完成业�?
 * - 更新任务状�?
 * - 库存扣减与新�?
 * - 新任务生�?
 * - 打包人记�?
 *
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class KunbaoTaskCompleteService {

    @Autowired
    private IBusiTaskImService busiTaskImService;

    @Autowired
    private IBusiTaskImHisService busiTaskImHisService;

    @Autowired
    private IBusiStockWvService busiStockWvService;

    @Autowired
    private IBusiStockService busiStockService;

    /**
     * 完成打包任务
     * 
     * @param taskIms 任务列表
     * @param targetBin 目标库位
     * @param logSize 需要处理的总数量
     * @param imBatchNo 入库批次号（袋号）
     * @param sackCode 袋号
     * @param attr2 任务类型标识
     * @param mbStackNo 半码托盘号
     * @param storageType 存储类型
     */
    public void completeKunbaoTasks(List<BusiTaskIm> taskIms, BaseBin targetBin,
                                     BigDecimal logSize, String imBatchNo,
                                     String sackCode, String attr2,
                                     String mbStackNo, String storageType) {
        log.info("开始完成打包任务：taskCount={}, logSize={}", taskIms.size(), logSize);

        try {
            // 1. 获取当前用户
            LoginUser loginUser = getCurrentUser();

            // 2. 循环处理任务
            for (BusiTaskIm taskIm : taskIms) {
                // 更新原任务状态
                BigDecimal completedNum = updateTaskStatus(taskIm, logSize, loginUser.getUsername());

                // 扣减库存
                deductStock(taskIm, completedNum);

                // 添加新库存
                addNewStock(taskIm, targetBin, completedNum, imBatchNo, mbStackNo, storageType);

                // 生成新任务
                if (StrUtil.isNotEmpty(attr2) && !CommonConstantLW.SX_GAO_JIA_QU.equals(attr2)) {
                    createNewTask(taskIm, targetBin, completedNum, imBatchNo, mbStackNo, sackCode, attr2);
                }

                // 数量分配完毕，退出循环
                if (logSize.compareTo(BigDecimal.ZERO) == 0) {
                    break;
                }
            }

            log.info("打包任务完成");
        } catch (Exception e) {
            log.error("打包任务完成失败", e);
            throw new RuntimeException("T001(150):打包任务完成失败：" + e.getMessage());
        }
    }

    /**
     * 获取当前用户
     */
    private LoginUser getCurrentUser() {
        try {
            return (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            log.warn("获取当前用户失败，使用默认用户", e);
            LoginUser user = new LoginUser();
            user.setUsername("admin");
            return user;
        }
    }

    /**
     * 更新任务状态
     * 
     * @param taskIm 任务对象
     * @param logSize 待分配数量
     * @param username 操作人
     * @return 实际完成的数量
     */
    private BigDecimal updateTaskStatus(BusiTaskIm taskIm, BigDecimal logSize, String username) {
        BigDecimal wcNum = BigDecimal.ZERO;
        BigDecimal wqNum = taskIm.getTaskNum().subtract(taskIm.getCompleteNum());

        if (logSize.compareTo(wqNum) >= 0) {
            // 剩余数量足够完成整个任务
            taskIm.setCompleteNum(taskIm.getTaskNum());
            taskIm.setTaskStatus(CommonConstantLW.TASK_STATUS_YWC_EN);
            taskIm.setOperUser(username);
            wcNum = wqNum;
            logSize = logSize.subtract(wqNum);
        } else {
            // 只完成部分
            taskIm.setCompleteNum(taskIm.getCompleteNum().add(logSize));
            wcNum = logSize;
            logSize = BigDecimal.ZERO;
        }

        // 更新任务
        busiTaskImService.updateById(taskIm);

        // 保存历史
        busiTaskImHisService.saveTaskImHisLw(taskIm, wcNum);

        log.info("更新任务状态：taskNo={}, completeNum={}, status={}",
                taskIm.getTaskNo(), taskIm.getCompleteNum(), taskIm.getTaskStatus());

        return wcNum;
    }

    /**
     * 扣减库存
     * 
     * @param taskIm 任务对象
     * @param wcNum 需要扣减的数量
     */
    private void deductStock(BusiTaskIm taskIm, BigDecimal wcNum) {
        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiStockWv::getStackNo, taskIm.getStackNo());
        wrapper.eq(BusiStockWv::getMaterialCode, taskIm.getMaterialCode());
        wrapper.eq(BusiStockWv::getStorTypeNo, taskIm.getSourceType());
        wrapper.gt(BusiStockWv::getStockNum, BigDecimal.ZERO);

        List<BusiStockWv> stockWvs = busiStockWvService.list(wrapper);

        if (stockWvs == null || stockWvs.isEmpty()) {
            log.warn("未找到源库存：stackNo={}", taskIm.getStackNo());
            return;
        }

        // 智能扣减库存（跨多条记录）
        BigDecimal temp = wcNum;
        for (BusiStockWv stockWv : stockWvs) {
            if (temp.compareTo(stockWv.getStockNum()) >= 0) {
                busiStockService.saveFkc(stockWv, stockWv.getStockNum(), taskIm.getLinkNo());
                temp = temp.subtract(stockWv.getStockNum());
            } else {
                busiStockService.saveFkc(stockWv, temp, taskIm.getLinkNo());
                temp = BigDecimal.ZERO;
            }

            if (temp.compareTo(BigDecimal.ZERO) == 0) {
                break;
            }
        }

        log.info("库存扣减完成：wcNum={}", wcNum);
    }

    /**
     * 添加新库存
     * 
     * @param taskIm 任务对象
     * @param targetBin 目标库位
     * @param wcNum 新增数量
     * @param imBatchNo 入库批次号
     * @param mbStackNo 半码托盘号
     * @param storageType 存储类型
     */
    private void addNewStock(BusiTaskIm taskIm, BaseBin targetBin, BigDecimal wcNum,
                             String imBatchNo, String mbStackNo, String storageType) {
        LambdaQueryWrapper<BusiStockWv> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BusiStockWv::getStackNo, taskIm.getStackNo());
        wrapper.eq(BusiStockWv::getMaterialCode, taskIm.getMaterialCode());

        List<BusiStockWv> stockWvs = busiStockWvService.list(wrapper);
        if (stockWvs == null || stockWvs.isEmpty()) {
            return;
        }

        BusiStockWv template = stockWvs.get(0);

        BusiStock newStock = new BusiStock();
        BeanUtils.copyProperties(template, newStock);
        newStock.setStockNum(wcNum);
        newStock.setUseableNum(wcNum);

        // 设置栈号
        if (StrUtil.isNotBlank(mbStackNo)) {
            newStock.setStackNo(mbStackNo);
        } else {
            newStock.setStackNo(imBatchNo);
        }

        // 设置存储类型
        if (StrUtil.isNotBlank(storageType)) {
            newStock.setStorageType(storageType);
        }

        newStock.setStorageCode(targetBin.getBinNo());
        newStock.setStorTypeNo(targetBin.getGoodsStorTypeNo());
        newStock.setImBatchNo(imBatchNo);
        newStock.setUniqueNo(WmsStockUtil.getUniqueNo(newStock));

        busiStockService.save(newStock);

        log.info("添加新库存：materialCode={}, wcNum={}, binNo={}",
                taskIm.getMaterialCode(), wcNum, targetBin.getBinNo());
    }

    /**
     * 生成新任务
     * 
     * @param sourceTask 源任务
     * @param targetBin 目标库位
     * @param wcNum 任务数量
     * @param imBatchNo 入库批次号
     * @param mbStackNo 半码托盘号
     * @param sackCode 袋号
     * @param attr2 任务类型标识
     */
    private void createNewTask(BusiTaskIm sourceTask, BaseBin targetBin, BigDecimal wcNum,
                                String imBatchNo, String mbStackNo, String sackCode, String attr2) {
        BusiTaskIm newTask = new BusiTaskIm();
        BeanUtils.copyProperties(sourceTask, newTask);

        newTask.setAttr2(null);

        // 设置栈号
        if (StrUtil.isNotBlank(mbStackNo)) {
            newTask.setStackNo(mbStackNo);
        } else {
            newTask.setStackNo(imBatchNo);
        }

        newTask.setImBatchNo(imBatchNo);
        newTask.setSourceStackNo(sourceTask.getStackNo());
        newTask.setCompleteNum(BigDecimal.ZERO);
        newTask.setTaskNum(wcNum);
        newTask.setBoxNum(wcNum.intValue());
        newTask.setTaskStatus(CommonConstantLW.TASK_STATUS_WWC_EN);

        // 设置目标信息
        newTask.setTarType(targetBin.getGoodsStorTypeNo());
        newTask.setTarStorage(targetBin.getBinNo());
        newTask.setSourceType(targetBin.getGoodsStorTypeNo());
        newTask.setSourceStorage(targetBin.getBinNo());
        newTask.setAttr2(attr2);

        newTask.setId("");
        newTask.setCreateTime(null);
        newTask.setCreateBy("");
        newTask.setSackCode(sackCode);

        busiTaskImService.save(newTask);

        log.info("生成新任务：taskNo={}, attr2={}, wcNum={}", newTask.getTaskNo(), attr2, wcNum);
    }
}