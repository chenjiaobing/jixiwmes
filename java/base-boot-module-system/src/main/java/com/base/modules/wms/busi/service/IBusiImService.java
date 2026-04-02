package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiImInfo;
import com.base.modules.wms.busi.entity.BusiIm;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.config.entity.ConfStrategyWh;
import com.base.modules.wms.importpage.BusiImImport;

import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Description: 入库主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiImService extends IService<BusiIm> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BusiIm busiIm, List<BusiImInfo> busiImInfoList) throws InvocationTargetException, IllegalAccessException;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BusiIm busiIm, List<BusiImInfo> busiImInfoList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

	String getOperUser(Date expectTime, String bc, String operType, String imNo, String materialCode, String priority, BigDecimal bzgs, String warehouseCode, String binNo, String supplierCode);
	BigDecimal getWorkTime(BigDecimal planNum, String materialCode, String warehouseCode, String operType);
	String getWhStrategy(String warehouseCode, String operType, String goodsType, String stockType, String priority, String orderType);
	ConfStrategyWh getWhStrategy1(String warehouseCode, String operType, String goodsType, String stockType, String priority, String orderType);
	String getBinNo(String warehouseCode, String storType);
	String getOmBinNo(String warehouseCode, String storType);
	String generateTaskLineItemNo(String imNo, String linkType);
	void genall(String imNo);

	void generateTaskHis(String imNo) throws InvocationTargetException, IllegalAccessException;


	BusiIm getByImNo(String linkNo);

	void fulfillIm(String tableId);

	void generateImByPo(List<ApiEntity> list01) throws InvocationTargetException, IllegalAccessException;

	void generateImByPoDr(List<BusiImImport> list02) throws InvocationTargetException, IllegalAccessException ;

    List<Map<String,String>> getGyscssh();

    Map<String, String> getStatusTotal(List<String> list,String shPlace,String auth,String orderType);


	//bdt到货审核
    void check(String ids);

	BigDecimal getWorkTimeSj(String stackNo, String warehouseCode, String taskType);


	List<String> getUserName(String warehouseCode);

	List<BusiImInfo> getImInfoList(Integer pageSize,String shPlace,String isSync,String isSync1);


	void saveMain1(BusiIm busiIm, List<BusiImInfo> busiImInfoList,String isgenbox);

	void generateImDsf(BusiIm busiIm, List<BusiImInfo> busiImInfoList);
	void generateImDsf(BusiIm busiIm, BusiImInfo busiImInfo);

	void updateStatus(BusiIm im, BusiImInfo imInfo, String taskStatusYwc);

	/**
	 * 关闭入库预约，还原采购订单数量
	 * @param busiIm 入库预约信息
	 */
	void closeIm(BusiIm busiIm);
}
