package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiShouhuoConfirm;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Map;

/**
 * @Description: 收货确认表
 * @Author: base-boot
 * @Date:   2022-07-27
 * @Version: V1.0
 */
public interface IBusiShouhuoConfirmService extends IService<BusiShouhuoConfirm> {

    void generateShouConfirm(String taskImHisId,String tarType);

    Map<String, String> getJjdTotalNum(String workNo);

    BusiShouhuoConfirm getByLinkNo(String linkNo,String linkLineItemNo);
}
