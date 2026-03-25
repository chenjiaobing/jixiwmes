package com.base.modules.lwwms.document.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.DataBaseConstant;
import com.base.common.util.CommonUtils;
import com.base.modules.lwwms.document.entity.BusiOm;
import com.base.modules.lwwms.document.mapper.BusiOmInfoMapper;
import com.base.modules.lwwms.document.mapper.BusiOmMapper;
import com.base.modules.lwwms.document.service.IBusiOmService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.util.Collection;

/**
 * @Description: 出库主表
 * @Author: base-boot
 * @Date: 2022-03-13
 * @Version: V1.0
 */
@Service
public class BusiOmServiceImpl extends ServiceImpl<BusiOmMapper, BusiOm> implements IBusiOmService {

    @Autowired
    private BusiOmInfoMapper busiOmInfoMapper;


    @Autowired
    private BusiOmMapper busiOmMapper;



    @Override
    public void delBatchMain(String id ) {


                busiOmInfoMapper.deleteByMainId(id);


    }

}
