package com.base.boot.basecloud.wms.basic.mapper;

import java.util.List;
import com.base.boot.basecloud.wms.basic.entity.BasePdaTaskConfSon;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Description: 任务配置表子
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
public interface BasePdaTaskConfSonMapper extends BaseMapper<BasePdaTaskConfSon> {

	boolean deleteByMainId(@Param("mainId") String mainId);

	List<BasePdaTaskConfSon> selectByMainId(@Param("mainId") String mainId);
}
