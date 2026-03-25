package com.base.modules.wms.busi.service;

import com.base.modules.lwwms.pda.entity.BusiLwPda01;
import com.base.modules.wms.busi.entity.BusiIm;
import com.base.modules.wms.busi.entity.BusiImBox;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.BusiImInfo;
import com.base.modules.wms.busi.pdaapi.entity.ApiEntity;
import com.base.modules.wms.busi.webapi.entity.BusiStockWv;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 入库箱标
 * @Author: base-boot
 * @Date:   2022-05-14
 * @Version: V1.0
 */
public interface IBusiImBoxService extends IService<BusiImBox> {

	List<BusiImBox> selectByMainId(String mainId);

	void generateBoxBiao(List<BusiImInfo> imInfos, BusiIm im);
	List<BusiImBox> generateBoxBiao1(List<BusiImInfo> imInfos, BusiIm im, String assboxcode);

	BusiImBox queryByBoxNo(String boxNo);

	BusiImBox selectBySum(ApiEntity busiStock);
	List<BusiImBox> selectgetStockNum(ApiEntity busiStock);

	List<BusiImBox> queryListByBoxNo(String boxNo);

    List<BusiImBox> listByLinkNoAndLinkLineItemNo(String linkNo, String lineItemNo);

	List<BusiImBox> generateBoxBiao2(List<BusiStockWv> list,String boxNum,String newGoodsNo,String assboxcode);

}
