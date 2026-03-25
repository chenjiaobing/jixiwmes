package com.base.modules.wms.ot.service;

import com.base.modules.wms.ot.entity.OtInspRecordSon;
import com.base.modules.wms.ot.entity.OtInspRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * @Description: 设备点检记录
 * @Author: base-boot
 * @Date:   2022-04-19
 * @Version: V1.0
 */
public interface IOtInspRecordService extends IService<OtInspRecord> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(OtInspRecord otInspRecord, List<OtInspRecordSon> otInspRecordSonList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(OtInspRecord otInspRecord, List<OtInspRecordSon> otInspRecordSonList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

}
