package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseUserConf;
import com.base.boot.basecloud.wms.basic.entity.BaseUser;
import com.baomidou.mybatisplus.extension.service.IService;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Description: 人员管理(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBaseUserService extends IService<BaseUser> {

	/**
	 * 添加一对多
	 *
	 */
    void saveMain(BaseUser baseUser, List<BaseUserConf> baseUserConfList) ;

	/**
	 * 修改一对多
	 *
	 */
    void updateMain(BaseUser baseUser, List<BaseUserConf> baseUserConfList);

	/**
	 * 删除一对多
	 */
    void delMain(String id);

	/**
	 * 批量删除一对多
	 */
    void delBatchMain(Collection<? extends Serializable> idList);

	BaseUser getByRfid(String rfid);

    List<BaseUser> getByOperType(String bc, String operType);

	List<Map<String, String>> getUserGZL(String taskType);

	List<Map<String, String>> getList(String workClass);
}
