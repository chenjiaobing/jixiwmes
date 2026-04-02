package com.base.modules.wms.busi.service.impl;

import com.base.modules.wms.busi.entity.BusiTaskGuiwei;
import com.base.modules.wms.busi.entity.BusiTaskGuiweiHis;
import com.base.modules.wms.busi.mapper.BusiTaskGuiweiHisMapper;
import com.base.modules.wms.busi.service.IBusiTaskGuiweiHisService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.math.BigDecimal;

/**
 * @Description: 历史任务-归位
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiTaskGuiweiHisServiceImpl extends ServiceImpl<BusiTaskGuiweiHisMapper, BusiTaskGuiweiHis> implements IBusiTaskGuiweiHisService {

    @Override
    public void saveTaskGuiweiHis(BusiTaskGuiwei guiwei, BigDecimal completeNum) {

        BusiTaskGuiweiHis guiweiHis = new BusiTaskGuiweiHis();
        BeanUtils.copyProperties(guiwei,guiweiHis);
        guiweiHis.setId(null);
        guiweiHis.setCreateBy(null);
        guiweiHis.setCreateTime(null);
        guiweiHis.setUpdateBy(null);
        guiweiHis.setUpdateTime(null);
        guiweiHis.setCompleteNum(completeNum);
        baseMapper.insert(guiweiHis);
    }
}
