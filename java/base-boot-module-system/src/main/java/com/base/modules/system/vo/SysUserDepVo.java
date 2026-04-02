package com.base.modules.system.vo;

import com.base.modules.wms.base.entity.BaseScheduleInfo;
import lombok.Data;

import java.util.List;

/**
 * @Author qinfeng
 * @Date 2020/1/2 21:58
 * @Description:
 * @Version 1.0
 */
@Data
public class SysUserDepVo {
    private String userId;
    private String departName;
    private String orgCode;
    private String realname;
    private String goodsGroup;
    private String confItem;
    private String userNo;
    private String warehouseCode;
    private String tenantId;
    private String priority;
    private String supplierCode;
    private String binGroup;
    private List<BaseScheduleInfo> scheduleInfo;
}
