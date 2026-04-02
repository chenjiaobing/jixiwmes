package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.base.entity.BaseContainerType;
import com.base.modules.wms.base.service.IBaseContainerService;
import com.base.modules.wms.busi.entity.BusiResourseUse;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.mapper.BusiResourseUseMapper;
import com.base.modules.wms.busi.service.*;
import com.base.modules.wms.util.WmsBuisUtil;
import com.base.modules.wms.util.WmsContainerUtil;
import com.base.modules.wms.util.WmsUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 资源使用表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiResourseUseServiceImpl extends ServiceImpl<BusiResourseUseMapper, BusiResourseUse> implements IBusiResourseUseService {
    @Autowired
    private WmsBuisUtil wmsBuisUtil;
    @Autowired
    IBaseContainerService containerService;
    @Autowired
    private WmsContainerUtil wmsContainerUtil;
    @Autowired
    IBusiImService imService;
    @Autowired
    IBusiTaskImService taskImService;
    @Autowired
    private IBusiResourcePlanService busiResourcePlanService;
    @Override
    public void generateResource(BusiTaskIm onlineTask) {
        String stackNo = onlineTask.getStackNo();
        // 获取盛具类型
        BaseContainerType container = wmsContainerUtil.getByStackNo(stackNo);
        if (container == null){
            container = new BaseContainerType();
            container.setContainerType(CommonConstant.BUSI_COMT_TYPE_CODE);
        }
        BusiResourseUse resourceUse = new BusiResourseUse();
        resourceUse.setResourceType(container.getContainerType());
        resourceUse.setBeginTime(new Date());
        resourceUse.setUseNum(BigDecimal.ONE);
        resourceUse.setStatus(CommonConstant.RESOURCE_STATUS_OCCUPY);
        resourceUse.setLinkNo(onlineTask.getLinkNo());
        resourceUse.setLinkType(onlineTask.getTaskType());
        resourceUse.setLinkLineItemNo(onlineTask.getLineItemNo());
        resourceUse.setResourseNo(onlineTask.getStackNo());
        baseMapper.insert(resourceUse);
    }

    /**
     * 生成工时资源使用表
     * @param warehouseCode
     * @param taskNo
     * @param resourseNo
     */

    @Override
    public void generateResourse(String warehouseCode, String taskNo, String resourseNo){
        BusiTaskIm taskIm = taskImService.getByTaskNo(taskNo);
        // 生成当前任务的工时资源使用表
        long workTime = WmsUtil.computeWorkHours(wmsBuisUtil.getDefaultUnit(warehouseCode), taskIm.getLimitHour());
        // 使用表
        // 操作类型
        BusiResourseUse resourceUse = new BusiResourseUse();
        resourceUse.setResourceType(taskIm.getTaskType());
        resourceUse.setBeginTime(taskIm.getReqTime());
        resourceUse.setEndTime(new Date(taskIm.getReqTime().getTime() + workTime));
        resourceUse.setUseNum(taskIm.getLimitHour());
        resourceUse.setStatus(CommonConstant.RESOURCE_STATUS_OCCUPY);
        resourceUse.setLinkNo(taskIm.getLinkNo());
        resourceUse.setLinkType(taskIm.getTaskType());
        resourceUse.setLinkLineItemNo(taskIm.getLineItemNo());
        resourceUse.setResourseNo(resourseNo);
        save(resourceUse);
        try{
            busiResourcePlanService.changeResourcePalnStatus(taskIm);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * 生成仓位资源使用表
     * @param taskIm
     */
    @Override
    public void generateResourceBin(BusiTaskIm taskIm) {

        String binNo = taskIm.getTarStorage();
        String tarType = taskIm.getTarType();

        BusiResourseUse resourceUse = new BusiResourseUse();
        resourceUse.setResourceType(tarType);
        resourceUse.setBeginTime(new Date());
        resourceUse.setUseNum(BigDecimal.ONE);
        resourceUse.setStatus(CommonConstant.RESOURCE_STATUS_OCCUPY);
        resourceUse.setLinkNo(taskIm.getLinkNo());
        resourceUse.setLinkType(taskIm.getLinkType());
        resourceUse.setLinkLineItemNo(taskIm.getLineItemNo());
        resourceUse.setResourseNo(binNo);
        baseMapper.insert(resourceUse);
    }

    @Override
    public void releaseResourceBin(BusiTaskIm taskIm) {
        String linkNo = taskIm.getLinkNo();
        String lineItemNo = taskIm.getLineItemNo();
        LambdaUpdateWrapper<BusiResourseUse> qwRes = new LambdaUpdateWrapper<>();
        qwRes.eq(BusiResourseUse::getLinkNo,linkNo);
        qwRes.eq(BusiResourseUse::getLinkLineItemNo,lineItemNo);
        qwRes.set(BusiResourseUse::getStatus,CommonConstant.RESOURCE_STATUS_RELEASE);
        this.update(qwRes);
    }
}
