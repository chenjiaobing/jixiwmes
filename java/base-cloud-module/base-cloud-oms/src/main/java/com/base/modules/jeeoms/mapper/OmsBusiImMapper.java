package com.base.modules.jeeoms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.base.modules.jeeoms.entity.BaseBomChildren;
import com.base.modules.jeeoms.entity.OmsBusiIm;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description: oms_busi_im
 * @Author: base-boot
 * @Date:   2022-07-29
 * @Version: V1.0
 */
public interface OmsBusiImMapper extends BaseMapper<OmsBusiIm> {
    List<OmsBusiIm> listOrderNum(@Param("datetoday") String datetoday);

    String selectGoodsNo(String materialCode);

    List<BaseBomChildren> selectBomb(String seq);

    String selectBaseBom(String materialCode,String wholeSupplyNo);

    int insetTest();
}
