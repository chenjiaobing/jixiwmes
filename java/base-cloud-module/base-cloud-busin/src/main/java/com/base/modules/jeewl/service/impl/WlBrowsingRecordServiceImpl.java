package com.base.modules.jeewl.service.impl;

import cn.hutool.core.util.NumberUtil;
import com.base.modules.jeewl.entity.WlBrowsingRecord;
import com.base.modules.jeewl.entity.WlQuotation;
import com.base.modules.jeewl.mapper.WlBrowsingRecordMapper;
import com.base.modules.jeewl.service.IWlBrowsingRecordService;
import com.base.modules.jeewl.service.IWlQuotationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 浏览记录表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Service
public class WlBrowsingRecordServiceImpl extends ServiceImpl<WlBrowsingRecordMapper, WlBrowsingRecord> implements IWlBrowsingRecordService {
    @Autowired
    private IWlQuotationService wlQuotationService;
    @Override
    public void saveWlBrowsingRecord(WlBrowsingRecord wlBrowsingRecord) {
        WlBrowsingRecord record = this.lambdaQuery().eq(WlBrowsingRecord::getQuotationCode, wlBrowsingRecord.getQuotationCode()).one();
        if (record == null) {
            WlQuotation quotation = wlQuotationService.lambdaQuery().eq(WlQuotation::getQuotationCode,wlBrowsingRecord.getQuotationCode()).one();
            wlBrowsingRecord.setCusCode(quotation.getCusCode());
            wlBrowsingRecord.setCusName(quotation.getCusName());
            wlBrowsingRecord.setTimeSpent("1");
            this.save(wlBrowsingRecord);
        }else {
            record.setTimeSpent(NumberUtil.add(record.getTimeSpent(), "1").toString());
            this.updateById(record);
        }
    }
}
