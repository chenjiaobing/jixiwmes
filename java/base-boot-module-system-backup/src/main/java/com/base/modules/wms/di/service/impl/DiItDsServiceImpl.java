package com.base.modules.wms.di.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.util.lwutil.ReqParamsBO;
import com.base.common.util.lwutil.ReqSrmParamBO;
import com.base.modules.wms.di.entity.DiItDs;
import com.base.modules.wms.di.mapper.DiItDsMapper;
import com.base.modules.wms.di.service.IDiItDsService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @Description: 数据日志
 * @Author: base-boot
 * @Date:   2022-04-05
 * @Version: V1.0
 */
@Service
public class DiItDsServiceImpl extends ServiceImpl<DiItDsMapper, DiItDs> implements IDiItDsService {

    @Override
    public ReqParamsBO selectBydiDsType(String diDsType) {
        ReqParamsBO ret= null;
        QueryWrapper<DiItDs> queryWrapper = new QueryWrapper<>();
        queryWrapper.like("di_ds_type",diDsType);
        List<DiItDs> list = this.list(queryWrapper);
        if (!CollectionUtils.isEmpty(list)){
            ret= new ReqParamsBO();
            DiItDs diItDs  = list.get(0);
            String diItUrl = diItDs.getDiItUrl();
            String diItUser = diItDs.getDiItUser();
            String diItPsw = diItDs.getDiItPsw();
            ret.setUrl(diItUrl);
            ret.setUsername(diItUser);
            ret.setPassword(diItPsw);
        }
        return ret;
    }

    @Override
    public ReqSrmParamBO selectSrmBydiDsType(String diDsType) {
        ReqSrmParamBO ret=  null;

        QueryWrapper<DiItDs> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("di_ds_type",diDsType);
        List<DiItDs> list = this.list(queryWrapper);
        if (!CollectionUtils.isEmpty(list)){
            ret=  new ReqSrmParamBO();
            DiItDs diItDs = list.get(0);
            String diItUrl = diItDs.getDiItUrl();
            String diItUser = diItDs.getDiItUser();
            String diItPsw = diItDs.getDiItPsw();
            String attr1 = diItDs.getAttr1();
            String attr2 = diItDs.getAttr2();
            ret.setUrl(diItUrl);
            ret.setKey(diItUser);
            ret.setSecret(diItPsw);
            ret.setBus_account(attr1);
            ret.setInterface_code(attr2);
        }
        return ret;
    }
}
