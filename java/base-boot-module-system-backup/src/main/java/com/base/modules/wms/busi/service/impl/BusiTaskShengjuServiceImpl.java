package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.base.entity.BaseContainer;
import com.base.modules.wms.base.entity.BaseContainerType;
import com.base.modules.wms.base.service.IBaseContainerService;
import com.base.modules.wms.base.service.IBaseContainerTypeService;
import com.base.modules.wms.busi.entity.BusiStock;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiTaskShengju;
import com.base.modules.wms.busi.mapper.BusiTaskShengjuMapper;
import com.base.modules.wms.busi.service.IBusiImService;
import com.base.modules.wms.busi.service.IBusiOmService;
import com.base.modules.wms.busi.service.IBusiTaskImService;
import com.base.modules.wms.busi.service.IBusiTaskShengjuService;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import com.base.modules.wms.busi.webapi.service.IBusiStockWvService;
import com.base.modules.wms.util.WmsContainerUtil;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import com.base.modules.wms.util.WmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;

import static com.base.common.constant.CommonConstant.BASE_DEFAULT_LINE_ITEM_START_10;
import static com.base.common.constant.CommonConstant.USER_DATA_AUTH_ADMIN;

/**
 * @Description: 任务-盛具回空
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
@Slf4j
public class BusiTaskShengjuServiceImpl extends ServiceImpl<BusiTaskShengjuMapper, BusiTaskShengju> implements IBusiTaskShengjuService {

    @Autowired
    private IBusiTaskImService taskImService;
    @Autowired
    private IBusiImService imService;
    @Autowired
    private WmsGenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBaseContainerService containerService;
    @Autowired
    private IBaseContainerTypeService containerTypeService;
    @Autowired
    private IBusiStockWvService stockWvService;
    @Autowired
    private IBusiOmService omService;
    @Autowired
    private WmsContainerUtil wmsContainerUtil;
    /**
     * 翻包任务完成的时候查询当前任务托盘是否还有未完成的翻包任务，没有的话就发起一个托盘盛具回空任务
     * @param taskIm
     */
    @Override
    public void generateShangjuhuikong(BusiTaskIm taskIm) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        // 根据关联单号，物料件号，托盘号查询未完成任务
        String stackNo = taskIm.getStackNo();
        String linkNo = taskIm.getLinkNo();

        LambdaQueryWrapper<BusiStockWv> qwStock = new LambdaQueryWrapper<>();
        qwStock.eq(BusiStockWv::getStackNo,stackNo);
        qwStock.eq(BusiStockWv::getStorageCode,taskIm.getSourceStorage());
        qwStock.gt(BusiStockWv::getStockNum,0);
        int count = stockWvService.count(qwStock);

        if (count > 0){
            return;
        }

        // 生成盛具回空任务
        BusiTaskShengju shengju = new BusiTaskShengju();

        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_SHENGJU, CommonConstant.TASK_TYPE_HUIKONG);

        shengju.setTaskNo(code);
        shengju.setTaskType(CommonConstant.TASK_TYPE_HUIKONG);
        shengju.setLinkName("");
        shengju.setSourceType(taskIm.getSourceType());
        shengju.setSourceStorage(taskIm.getSourceStorage());
        shengju.setWarehouseCode(taskIm.getWarehouseCode());

        BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);

        // 更新盛具状态为未使用
        containerType.setIsUse("0");
        containerTypeService.updateById(containerType);

        String containerType1 = containerType.getContainerType();

        LambdaQueryWrapper<BaseContainer> qwCon = new LambdaQueryWrapper<>();
        qwCon.eq(BaseContainer::getContainerType,containerType1);
        BaseContainer container = containerService.getOne(qwCon, false);
        String storageArea = container.getStorageArea();
        String storeType = container.getStoreType();

        shengju.setTarType(storeType);
        shengju.setTarStorage(storageArea);

        shengju.setTaskNum(new BigDecimal("1"));
        shengju.setTaskUnit(containerType1);
        shengju.setCompleteNum(new BigDecimal("0"));
        shengju.setIsChange(0);

        shengju.setWorkClass(taskIm.getWorkClass());

        shengju.setReqUser(login.getWorkNo());
        shengju.setReqTime(new Date());

        BigDecimal workTime = imService.getWorkTimeSj(stackNo, taskIm.getWarehouseCode(),shengju.getTaskType());

        shengju.setOperTime(new Date());

        shengju.setStandardHour(workTime);
        shengju.setLimitHour(workTime);

        shengju.setPriority(taskIm.getPriority());
        shengju.setApproUser("");
        shengju.setApproTime(new Date());
        shengju.setDealStatus("");
        shengju.setIsUnnormal(0);
        shengju.setProduceBatchNo("");
        shengju.setImBatchNo("");
        shengju.setFileId("");
        shengju.setRemark("");
        shengju.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        shengju.setLinkNo(linkNo);
        shengju.setLinkType(taskIm.getLinkType());
        shengju.setLinkLineItemNo(taskIm.getLineItemNo());
        shengju.setLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
        shengju.setStackNo(stackNo);
        shengju.setSupplierCode(container.getOwnerNo());
        shengju.setSupplierName(container.getOwnerName());
        String userNo = imService.getOperUser(new Date(), taskIm.getWorkClass(), CommonConstant.TASK_TYPE_HUIKONG, code, null,CommonConstant.PRIORITY_0,workTime,shengju.getWarehouseCode(),shengju.getTarStorage(),shengju.getSupplierCode());
        shengju.setOperUser(userNo);
        this.save(shengju);
    }

    /**
     * 下线扫描盛具为空时发起盛具回空任务
     * @param stock
     */
    @Override
    public void generateShangjuhuikong(BusiStock stock) {
        LoginUser login = null;
        try {
            login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        } catch (Exception e) {
            login = new LoginUser();
            login.setWorkNo(USER_DATA_AUTH_ADMIN);
            login.setUsername(USER_DATA_AUTH_ADMIN);
            e.printStackTrace();
        }

        // 根据关联单号，物料件号，托盘号查询未完成任务
        String stackNo = stock.getStackNo();
        String uniqueNo = stock.getUniqueNo();

        BaseContainerType containerType = wmsContainerUtil.getByStackNo(stackNo);

        if (containerType == null){
            return;
        }
        LambdaQueryWrapper<BusiTaskIm> qwTask = new LambdaQueryWrapper<>();
        qwTask.eq(BusiTaskIm::getAttr4,uniqueNo);
        BusiTaskIm taskIm = taskImService.getOne(qwTask, false);

        // 生成盛具回空任务
        BusiTaskShengju shengju = new BusiTaskShengju();

        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_BUSI_TASK_SHENGJU, CommonConstant.TASK_TYPE_HUIKONG);

        shengju.setTaskNo(code);
        shengju.setTaskType(CommonConstant.TASK_TYPE_HUIKONG);
        shengju.setLinkName("");
        shengju.setSourceType(stock.getStorTypeNo());
        shengju.setSourceStorage(stock.getStorageCode());
        shengju.setWarehouseCode(stock.getWarehouseCode());


        String containerType1 = containerType.getContainerType();

        BaseContainer container = null;
        String storageArea = null;
        String storeType = null;
        if (StringUtils.isNotBlank(containerType1)) {
            LambdaQueryWrapper<BaseContainer> qwCon = new LambdaQueryWrapper<>();
            qwCon.eq(BaseContainer::getContainerType,containerType1);
            container = containerService.getOne(qwCon, false);
            storageArea = container.getStorageArea();
            storeType = container.getStoreType();
            shengju.setTarType(storeType);
            shengju.setTarStorage(storageArea);
            shengju.setSupplierCode(container.getOwnerNo());
            shengju.setSupplierName(container.getOwnerName());
        }

        shengju.setTaskNum(new BigDecimal("1"));
        shengju.setTaskUnit(containerType1);
        shengju.setCompleteNum(new BigDecimal("0"));
        shengju.setIsChange(0);
        String bc = WmsUtil.getBc(new Date());
        shengju.setWorkClass(bc);

        shengju.setReqUser(login.getWorkNo());
        shengju.setReqTime(new Date());


        if (taskIm != null) {
            shengju.setLinkNo(taskIm.getLinkNo());
            shengju.setLinkType(taskIm.getLinkType());
            shengju.setLinkLineItemNo(taskIm.getLineItemNo());
            shengju.setAttr1(taskIm.getWarehouseCode());
        }
        BigDecimal workTime = imService.getWorkTimeSj(stackNo, shengju.getAttr1(),shengju.getTaskType());
        shengju.setOperTime(new Date());

        shengju.setStandardHour(new BigDecimal("0"));
        shengju.setLimitHour(new BigDecimal("0"));

        shengju.setPriority("0");
        shengju.setApproUser("");
        shengju.setApproTime(new Date());
        shengju.setDealStatus("");
        shengju.setIsUnnormal(0);
        shengju.setProduceBatchNo("");
        shengju.setImBatchNo("");
        shengju.setFileId("");
        shengju.setRemark("");
        shengju.setTaskStatus(CommonConstant.TASK_STATUS_WWC);
        shengju.setLineItemNo(BASE_DEFAULT_LINE_ITEM_START_10);
//        shengju.setStackNo(stackNo);

        String userNo = imService.getOperUser(new Date(), bc, CommonConstant.TASK_TYPE_HUIKONG, code, null,CommonConstant.PRIORITY_0,workTime,shengju.getWarehouseCode(),shengju.getTarStorage(),shengju.getSupplierCode());
        shengju.setOperUser(userNo);
        this.save(shengju);
        log.info("生成盛具回空任务");
    }
}
