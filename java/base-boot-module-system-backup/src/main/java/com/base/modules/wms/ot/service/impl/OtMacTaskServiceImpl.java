package com.base.modules.wms.ot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.CommonConstant;
import com.base.modules.wms.busi.entity.BusiUnnormal;
import com.base.modules.wms.ot.entity.OtMacTask;
import com.base.modules.wms.ot.mapper.OtMacTaskMapper;
import com.base.modules.wms.ot.service.IOtMacTaskService;
import com.base.modules.wms.util.WmsGenerateCodeUtil;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.base.common.constant.CommonConstant.TASK_DAYPLAN_STATUS_WWC;
import static com.base.common.constant.CommonConstant.TASK_DAYPLAN_STATUS_YWC;

/**
 * @Description: 设备任务
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Service
public class OtMacTaskServiceImpl extends ServiceImpl<OtMacTaskMapper, OtMacTask> implements IOtMacTaskService {


    @Autowired
    private WmsGenerateCodeUtil generateCodeUtil;

    @Override
    public void generateMacTask(BusiUnnormal busiUnnormal) {
        LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String code = generateCodeUtil.generateCode(CommonConstant.TABLE_NAME_OT_MAC_TASK, CommonConstant.BASE_DEFAULT_CODE_TYPE_10);
        OtMacTask macTask = new OtMacTask();
        macTask.setTaskNo(code);
        macTask.setTaskType("sbwx");
        macTask.setItemTaskNo("");
        macTask.setItemTaskType("");
        macTask.setLinkNo(busiUnnormal.getLinkNo());
        macTask.setLinkType(busiUnnormal.getLinkType());
        macTask.setLinkLineItemNo(busiUnnormal.getLinkLineItemNo());
        macTask.setReqUser(login.getWorkNo());
        macTask.setReqUserName(login.getRealname());
        macTask.setStatus(TASK_DAYPLAN_STATUS_WWC);
        macTask.setMacNgNo("YC999");
        macTask.setMacNgDesc("异常上报");
        this.save(macTask);
    }

    @Override
    public void fulfillOtMacTask(String tableId) {
        OtMacTask macTask = new OtMacTask();
        macTask.setId(tableId);
        macTask.setStatus(TASK_DAYPLAN_STATUS_YWC);
        this.updateById(macTask);

    }
}
