package com.base.modules.jeewl.mapper;

import com.base.modules.jeewl.entity.WlQuotation;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;

/**
 * @Description: 报价单主表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
public interface WlQuotationMapper extends BaseMapper<WlQuotation> {

    @Select("SELECT RIGHT ( MAX( a.quotation_code ), 5 ) + 1 AS maxNumber FROM  wl_quotation a")
    public String queryMaxNo();

}
