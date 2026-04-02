package com.base.modules.wms.busi.service;

import com.base.modules.wms.busi.entity.BusiCheckInfo;
import com.base.modules.wms.busi.entity.BusiCheckLog;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.BusiTaskIm;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 检验记录表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiCheckLogService extends IService<BusiCheckLog> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BusiCheckLog busiCheckLog, List<BusiCheckInfo> busiCheckInfoList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BusiCheckLog busiCheckLog, List<BusiCheckInfo> busiCheckInfoList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

    void generateCheckLog(BusiTaskIm taskJianyan);
}
