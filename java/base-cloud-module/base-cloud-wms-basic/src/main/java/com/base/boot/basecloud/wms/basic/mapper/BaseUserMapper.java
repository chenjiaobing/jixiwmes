package com.base.boot.basecloud.wms.basic.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import com.base.boot.basecloud.wms.basic.entity.BaseUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 人员管理(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BaseUserMapper extends BaseMapper<BaseUser> {

    BaseUser getByRfid(@Param("rfid") String rfid);

    List<BaseUser> getByOperType(String bc, String operType);

    List<Map<String, String>> getUserGZL(String taskType);

    List<Map<String, String>> getList(@Param("workClass") String workClass);
}
