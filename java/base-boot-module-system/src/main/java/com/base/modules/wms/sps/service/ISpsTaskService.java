package com.base.modules.wms.sps.service;

import com.base.modules.wms.busi.entity.BusiMesJoinEpc;
import com.base.modules.wms.sps.entity.SpsApiEntity;
import com.base.modules.wms.sps.entity.SpsBindingAgv;
import com.base.modules.wms.sps.entity.SpsDevice;

import java.util.Map;

public interface ISpsTaskService {

    String updateTask(SpsApiEntity param);

    String mspSwitch(String agvCode, String scanMacNo, String epc, String warehouseCode, String beLine);

    void fulfilTL(String agvCode,String binNo);

    void transferStock(String tarBinNo, String epc);

    Map<String, String> getMspLC(String lcNo, String planNo, String linkNo);

    SpsBindingAgv bindingAgv(SpsDevice agv, String belongLine, String lcNo, BusiMesJoinEpc epc);
    Map<String,String> getMspDL(String materialCode, String binNo, String taskNum, String oneNum, String agvCode);
}
