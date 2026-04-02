package com.base.boot.basecloud.wms.basic.mapper;

import com.base.boot.basecloud.wms.basic.entity.BaseGoods;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.boot.basecloud.wms.busi.entity.SXOnlineFive;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: 物料资料(主)
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface BaseGoodsMapper extends BaseMapper<BaseGoods> {
    int updateGoodsDel(String materialCode,String stat);
    List<SXOnlineFive> queryOnlineFiveList(@Param("busiStock") SXOnlineFive busiStock);

}
