package com.base.modules.lwwms.pdaapi;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.constant.CommonConstantLW;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import com.base.modules.wms.busi.entity.*;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.config.entity.ConfStorType;
import com.base.modules.wms.util.*;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static com.base.common.constant.CommonConstant.*;

@Slf4j
@Component
public class LWWmsStockUtil {

    private final IBusiStockService busiStockService;
    private final IBusiStockWvService busiStockWvService;
    private final IBusiStockFreezeService stockFreezeService;
    private final IBaseBinService baseBinService;
    private final WmsRedisUtil wmsRedisUtil;
    private final WmsCheckUtil wmsCheckUtil;
    private final WmsGenerateCodeUtil generateCodeUtil;
    private final IBusiTaskYikuService busiTaskYikuService;
    private final IBusiImBoxService busiImBoxService;
    private final WmsBusiboxUtil wmsBusiboxUtil;
    private final ISysBaseAPI sysBaseAPI;

    public LWWmsStockUtil(IBusiStockService busiStockService, IBusiStockWvService busiStockWvService, IBusiStockFreezeService stockFreezeService, IBaseBinService baseBinService, WmsRedisUtil wmsRedisUtil, WmsCheckUtil wmsCheckUtil, WmsGenerateCodeUtil generateCodeUtil, IBusiTaskYikuService busiTaskYikuService, IBusiImBoxService busiImBoxService, WmsBusiboxUtil wmsBusiboxUtil, ISysBaseAPI sysBaseAPI) {
        this.busiStockService = busiStockService;
        this.busiStockWvService = busiStockWvService;
        this.stockFreezeService = stockFreezeService;
        this.baseBinService = baseBinService;
        this.wmsRedisUtil = wmsRedisUtil;
        this.wmsCheckUtil = wmsCheckUtil;
        this.generateCodeUtil = generateCodeUtil;
        this.busiTaskYikuService = busiTaskYikuService;
        this.busiImBoxService = busiImBoxService;
        this.wmsBusiboxUtil = wmsBusiboxUtil;
        this.sysBaseAPI = sysBaseAPI;
    }

    /**
     * 库存冻结检查
     */
    public boolean checkStockFreeze(String stackNo) {
        return stockFreezeService.checkStockFreeze(stackNo);
    }

    /**
     * 库存冻结检查（批量）
     */
    public boolean checkStockFreezeBatch(List<String> stackNos) {
        for (String stackNo : stackNos) {
            if (stockFreezeService.checkStockFreeze(stackNo)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 库存查询
     */
    public List<BusiStockWv> getStockByStackNo(String stackNo) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, stackNo);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        return busiStockWvService.list(qwStockWv);
    }

    /**
     * 库存查询（批量）
     */
    public List<BusiStockWv> getStockByStackNoBatch(List<String> stackNos) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getStackNo, stackNos);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        return busiStockWvService.list(qwStockWv);
    }

    /**
     * 检查仓位是否存在
     */
    public BaseBin checkBin(String binNo) {
        return baseBinService.getByBinNoOrRfid(binNo);
    }

    /**
     * 检查存储类型是否存在
     */
    public ConfStorType checkStorType(String goodsStorTypeNo, String warehouseCode) {
        return wmsRedisUtil.queryStorType(goodsStorTypeNo, warehouseCode);
    }

    /**
     * 检查仓库权限
     */
    public String checkwarehouseCodeauth(String warehouseCode, LoginUser login, String listType) {
        // 这里实现仓库权限检查逻辑
        // 暂时返回空字符串，表示无权限问题
        return "";
    }

    /**
     * 检查工单
     */
    public String checkworkno(String workNo, LoginUser login) {
        // 这里实施工单检查逻辑
        // 暂时返回空字符串，表示无工单问题
        return "";
    }

    /**
     * 库存移动
     */
    public void stockMove(String stackNo, String linkNo, String targetStorage, String linkType, String supCode, String supName, String remark) {
        busiStockService.lwStockYD(stackNo, linkNo, targetStorage, linkType, supCode, supName, remark);
    }

    /**
     * 库存移动（简化版）
     */
    public void stockMoveSimple(String stackNo, String linkNo, String targetStorage, String warehouseCode) {
        busiStockService.stockYD(stackNo, linkNo, targetStorage, warehouseCode);
    }

    /**
     * 库存类型变更
     */
    public void changeStorageType(List<BusiStockWv> stockList, String storageType) {
        busiStockService.changeStorageType(stockList, storageType);
    }

    /**
     * 更新库存存储编码
     */
    public void updateStockStorageCode(String stackNo, String storageCode) {
        busiStockService.updateStockStorageCode(stackNo, storageCode);
    }

    /**
     * 生成移库任务
     */
    public List<BusiTaskYiku> generateTaskYikuByUniqueNo(List<BusiImBox> boxList, String taskType, String uniqueNo, String targetStorage) {
        return busiTaskYikuService.generateTaskYikuByUniqueNo(boxList, taskType, uniqueNo, targetStorage);
    }

    /**
     * 执行移库操作
     */
    public void executeYikuTask(String taskId, String operator) {
        busiStockService.yikuUpdateStock(taskId, operator);
        busiStockService.fulfilYiku(taskId, operator);
    }

    /**
     * 批量执行移库操作
     */
    public void executeYikuTaskBatch(List<BusiTaskYiku> taskList, String operator) {
        for (BusiTaskYiku task : taskList) {
            executeYikuTask(task.getId(), operator);
        }
    }

    /**
     * 生成箱码
     */
    public List<BusiImBox> generateBoxBiao2(List<BusiStockWv> stockList, String spec, String remark, String originalStackNo) {
        return busiImBoxService.generateBoxBiao2(stockList, spec, remark, originalStackNo);
    }

    /**
     * 导入箱码
     */
    public Result<?> importBox(List<BusiImBox> boxList, String remark, String operator) {
        return wmsBusiboxUtil.importBox(boxList, remark, operator);
    }

    /**
     * 检查箱码是否被占用
     */
    public boolean checkBoxOccupied(String stackNo) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, stackNo);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.eq(BusiStockWv::getStorageType, STOCK_STATUS_ZY);
        return busiStockWvService.count(qwStockWv) > 0;
    }

    /**
     * 检查箱码是否被占用（批量）
     */
    public List<String> checkBoxOccupiedBatch(List<String> stackNos) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getStackNo, stackNos);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.eq(BusiStockWv::getStorageType, STOCK_STATUS_ZY);
        List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
        return list.stream().map(BusiStockWv::getStackNo).collect(Collectors.toList());
    }

    /**
     * 检查库存是否为检验库位
     */
    public boolean checkInspectionStock(String stackNo) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.eq(BusiStockWv::getStackNo, stackNo);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.eq(BusiStockWv::getStorageType, CommonConstantLW.BUSI_STOCK_TYPE_JY);
        return busiStockWvService.count(qwStockWv) > 0;
    }

    /**
     * 检查库存是否为检验库位（批量）
     */
    public List<String> checkInspectionStockBatch(List<String> stackNos) {
        LambdaQueryWrapper<BusiStockWv> qwStockWv = new LambdaQueryWrapper<>();
        qwStockWv.in(BusiStockWv::getStackNo, stackNos);
        qwStockWv.gt(BusiStockWv::getStockNum, 0);
        qwStockWv.eq(BusiStockWv::getStorageType, CommonConstantLW.BUSI_STOCK_TYPE_JY);
        List<BusiStockWv> list = busiStockWvService.list(qwStockWv);
        return list.stream().map(BusiStockWv::getStackNo).collect(Collectors.toList());
    }
}
