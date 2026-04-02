package com.base.modules.wms.ot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.modules.wms.busi.entity.BusiTaskIm;
import com.base.modules.wms.busi.entity.BusiUnnormal;
import com.base.modules.wms.busi.service.IBusiPlanService;
import com.base.modules.wms.busi.service.IBusiTaskYikuService;
import com.base.modules.wms.ot.entity.OtLyTask;
import com.base.modules.wms.ot.mapper.OtLyTaskMapper;
import com.base.modules.wms.ot.service.IOtLyTaskService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.base.common.constant.CommonConstant.*;

/**
 * @Description: 领用任务表
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Service
public class OtLyTaskServiceImpl extends ServiceImpl<OtLyTaskMapper, OtLyTask> implements IOtLyTaskService {

    @Autowired
    private IBusiPlanService planService;
    @Autowired
    private WmsGenerateCodeUtil generateCodeUtil;
    @Autowired
    private IBusiTaskYikuService taskYikuService;

    @Override
    public OtLyTask getByTaskNo(String omNo) {
        LambdaQueryWrapper<OtLyTask> qwLy = new LambdaQueryWrapper<>();
        qwLy.eq(OtLyTask::getTaskNo,omNo);
        return this.getOne(qwLy, false);
    }

    @Override
    public void generateLlByUnn(BusiUnnormal busiUnnormal, BusiTaskIm taskIm) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        OtLyTask lyTask = new OtLyTask();
        String taskNo = generateCodeUtil.generateCode(TASK_TYPE_LY, BASE_DEFAULT_CODE_TYPE_10);
        lyTask.setTaskNo(taskNo);
        lyTask.setTaskType(TASK_TYPE_LL);
        lyTask.setLinkNo(taskIm.getLinkNo());
        lyTask.setLinkType(taskIm.getLinkType());
        lyTask.setLinkLineItemNo(taskIm.getLinkLineItemNo());
        lyTask.setReqUser(login.getWorkNo());
        lyTask.setReqUserName(login.getRealname());
        lyTask.setOperUser(login.getWorkNo());
        lyTask.setOperUserName(login.getRealname());
        lyTask.setSupplierCode(taskIm.getSupplierCode());
        lyTask.setSupplierName(taskIm.getSupplierName());
        lyTask.setMaterialCode(taskIm.getMaterialCode());
        lyTask.setMaterialName(taskIm.getMaterialName());
        lyTask.setUnit(taskIm.getTaskUnit());
        lyTask.setNgNum(busiUnnormal.getUnnormalNum());
        lyTask.setReturnSum(busiUnnormal.getUnnormalNum());
        lyTask.setReturnBinNo(taskIm.getSourceStorage());
        lyTask.setRelDepNo(busiUnnormal.getRelDepNo());
        lyTask.setRelDepName(busiUnnormal.getRelDepName());
        lyTask.setStatus(TASK_DAYPLAN_STATUS_WWC);
        lyTask.setScrapStatus(busiUnnormal.getScrapStatus());
        lyTask.setLyType(TASK_TYPE_LL);
        lyTask.setWarehouseCode(taskIm.getWarehouseCode());
        lyTask.setCompleteNum(0);
        lyTask.setAttr5(taskIm.getStackNo());
        lyTask.setAttr1(taskIm.getImMaterialType());
        this.save(lyTask);
        planService.generatePlanByLy(lyTask);
        taskYikuService.generateTaskYiku(lyTask);
    }
}
