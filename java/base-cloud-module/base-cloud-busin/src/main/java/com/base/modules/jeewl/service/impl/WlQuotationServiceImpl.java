package com.base.modules.jeewl.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.jeewl.entity.WlCus;
import com.base.modules.jeewl.entity.WlQuotatefeeDetail;
import com.base.modules.jeewl.entity.WlQuotation;
import com.base.modules.jeewl.mapper.WlQuotationMapper;
import com.base.modules.jeewl.service.IWlCusService;
import com.base.modules.jeewl.service.IWlQuotatefeeDetailService;
import com.base.modules.jeewl.service.IWlQuotationService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 报价单主表
 * @Author: base-boot
 * @Date:   2022-03-15
 * @Version: V1.0
 */
@Service
public class WlQuotationServiceImpl extends ServiceImpl<WlQuotationMapper, WlQuotation> implements IWlQuotationService {

    @Autowired
    private WlQuotationMapper quotationMapper;

    @Autowired
    private IWlCusService cusService;

    @Autowired
    private IWlQuotatefeeDetailService wlQuotatefeeDetailService;

    @Transactional
    @Override
    public void saveWlQuotation(WlQuotation wlQuotation) {

        //生成报价单号
        String nOCount = quotationMapper.queryMaxNo();
        if (StringUtils.isEmpty(nOCount)) {
            nOCount = "00001";
        }
        Integer nos = Convert.toInt(nOCount);
        String controlNo = "BJDH" + String.format("%05d", nos);
        wlQuotation.setQuotationCode(controlNo);
        String cusCode = wlQuotation.getCusCode();
        WlCus wlCus = cusService.lambdaQuery().eq(WlCus::getCusCode, cusCode).one();
        wlQuotation.setCusContact(wlCus.getCusContact());
        wlQuotation.setCusName(wlCus.getCusName());

        //添加报价费用详情
        List<WlQuotatefeeDetail> details = wlQuotation.getWlQuotatefeeDetails();
        if (CollectionUtil.isNotEmpty(details)){
            List<String> finalquotations = details.stream().map(WlQuotatefeeDetail::getFinalQuotation).collect(Collectors.toList());
            BigDecimal decimal = new BigDecimal("0");
            for (String finalquotation : finalquotations) {
                decimal = decimal.add(new BigDecimal(finalquotation));
            }
            wlQuotation.setQuote(decimal.toString());
            quotationMapper.insert(wlQuotation);
            for (WlQuotatefeeDetail detail : details) {
                detail.setParentId(wlQuotation.getId());
                detail.setQuotationCode(wlQuotation.getQuotationCode());
                wlQuotatefeeDetailService.save(detail);
            }
        }else {
            quotationMapper.insert(wlQuotation);
        }
    }

    @Transactional
    @Override
    public void updateWlQuotation(WlQuotation wlQuotation) {
        List<WlQuotatefeeDetail> details = wlQuotation.getWlQuotatefeeDetails();
        if (CollectionUtil.isNotEmpty(details)){
            List<String> finalquotations = details.stream().map(WlQuotatefeeDetail::getFinalQuotation).collect(Collectors.toList());
            BigDecimal decimal = new BigDecimal("0");
            for (String finalquotation : finalquotations) {
                decimal = decimal.add(new BigDecimal(finalquotation));
            }
            wlQuotation.setQuote(decimal.toString());
            quotationMapper.updateById(wlQuotation);
            wlQuotatefeeDetailService.remove(new LambdaQueryWrapper<WlQuotatefeeDetail>().eq(WlQuotatefeeDetail::getParentId,wlQuotation.getId()));
            for (WlQuotatefeeDetail detail : details) {
                detail.setParentId(wlQuotation.getId());
                detail.setQuotationCode(wlQuotation.getQuotationCode());
                wlQuotatefeeDetailService.save(detail);
            }
        }else {
            quotationMapper.updateById(wlQuotation);
        }
    }

    @Transactional
    @Override
    public void removeWlQuotation(String id) {
        wlQuotatefeeDetailService.remove(new LambdaQueryWrapper<WlQuotatefeeDetail>().eq(WlQuotatefeeDetail::getParentId,id));
        quotationMapper.deleteById(id);
    }
}
