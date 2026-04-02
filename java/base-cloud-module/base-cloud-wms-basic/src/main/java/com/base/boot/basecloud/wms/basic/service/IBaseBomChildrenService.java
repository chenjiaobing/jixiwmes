package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseBomChildren;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * @Description: BOM子件管理
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseBomChildrenService extends IService<BaseBomChildren> {

	List<BaseBomChildren> selectByMainId(String mainId);
	List<BaseBomChildren> selectByMainIdOrGoodsNo(String seq, String GoodsNo);

    List<BaseBomChildren> getChildrenBySeqBinNo(String seq, String binNo);

    int checkNeedGoods(String needDate, String materialCode, String binNo);

    List<BaseBomChildren> listGroup(String mesNo, String binNo);
}
