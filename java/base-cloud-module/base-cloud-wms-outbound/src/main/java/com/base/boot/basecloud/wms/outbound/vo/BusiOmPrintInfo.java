package com.base.boot.basecloud.wms.outbound.vo;

import com.base.modules.wms.base.entity.BaseSupply;
import com.base.boot.basecloud.wms.outbound.entity.BusiOmInfo;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
/**
 * @Description: 出库主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Data
@ApiModel(value="BusiOmPrintInfo对象", description="日出库计划打印信息")
public class BusiOmPrintInfo {

	private java.lang.String id;

	private java.lang.String createBy;

	private java.util.Date createTime;

	private java.lang.String updateBy;

	private java.util.Date updateTime;

	private java.lang.String sysOrgCode;

	private java.lang.Integer isDel;

	private java.lang.String attr1;

	private java.lang.String attr2;

	private java.lang.String attr3;

	private java.lang.String attr4;

	private java.lang.String attr5;

	private java.lang.String tenantId;

	private java.lang.String omNo;

	private java.lang.String planNo;

	private java.lang.String planId;

	private java.util.Date endTime;

	private java.util.Date planTime;

	private java.lang.String planUser;

	private java.lang.String remark;

	private java.lang.String status;

	private java.lang.String omType;

	private java.lang.String priority;

	private java.lang.String warehouseCode;

	private java.lang.String linkNo;

	private java.lang.String linkType;

	private java.lang.String fileId;

	private java.lang.Integer printNum;

	private java.lang.String isGenerate;

	private java.lang.String outmType;

	private java.lang.String supplierCode;

	private java.lang.String supplierName;

	private java.lang.String idCard;

	private java.lang.String authName;

	private java.lang.String needDept;

	private java.lang.String workClass;

	private java.lang.String isSync;

	private java.lang.String isSync1;

	private java.lang.String omsOrderid;

	private java.lang.String typeoforder;

	private java.lang.String numberOfPrepackages;

	private java.lang.String orderRtStatus;

	private java.lang.String numberOfGoods;

	private java.lang.String numberOfOrder;

	private java.lang.String numberOfProduct;

	private java.lang.String productLink;

	private java.lang.String motorcyCle;

	private java.lang.String carNumber;

	private java.lang.String contAct;

	private BigDecimal sumvolume;

	private List<BusiOmInfo> infos;

	/**
	 * 供应商
	 */
	private BaseSupply baseSupplyOne;

	/**
	 * 需求方
	 */
	private BaseSupply baseSupplyTwo;
}
