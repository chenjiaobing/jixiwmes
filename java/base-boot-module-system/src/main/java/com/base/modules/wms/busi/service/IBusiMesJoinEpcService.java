package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiMesJoinEpc;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: busi_mes_join_epc
 * @Author: base-boot
 * @Date:   2022-12-07
 * @Version: V1.0
 */
public interface IBusiMesJoinEpcService extends IService<BusiMesJoinEpc> {

    BusiMesJoinEpc getByEpc(String epc);

    List<BusiMesJoinEpc> getListByMesNo(String mesNo);

    BusiMesJoinEpc getByVin(String vin);
}
