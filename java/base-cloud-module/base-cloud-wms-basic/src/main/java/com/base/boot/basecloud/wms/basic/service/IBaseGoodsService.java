package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.*;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.boot.basecloud.wms.busi.entity.SXOnlineFive;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 物料资料(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseGoodsService extends IService<BaseGoods> {

	List<SXOnlineFive> queryOnlineFiveList(SXOnlineFive busiStock);

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BaseGoods baseGoods, List<BaseGoodsStor> baseGoodsStorList, List<BaseGoodsSupply> baseGoodsSupplyList, List<BaseGoodsChangeUnit> baseGoodsChangeUnitList, List<BaseGoodsTransportStor> baseGoodsTransportStorList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BaseGoods baseGoods, List<BaseGoodsStor> baseGoodsStorList, List<BaseGoodsSupply> baseGoodsSupplyList, List<BaseGoodsChangeUnit> baseGoodsChangeUnitList, List<BaseGoodsTransportStor> baseGoodsTransportStorList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);
	void updateGoodsDel(String materialCode, String stat);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

    BaseGoods getByGoodsNo(String materialCode);


	BaseContainerType getContainerType (String containerType);

}
