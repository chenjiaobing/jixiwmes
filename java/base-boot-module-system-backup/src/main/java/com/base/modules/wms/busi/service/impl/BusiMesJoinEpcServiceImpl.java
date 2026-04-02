package com.base.modules.wms.busi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.busi.entity.BusiMesJoinEpc;
import com.base.modules.wms.busi.mapper.BusiMesJoinEpcMapper;
import com.base.modules.wms.busi.service.IBusiMesJoinEpcService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * @Description: busi_mes_join_epc
 * @Author: base-boot
 * @Date:   2022-12-07
 * @Version: V1.0
 */
@Service
public class BusiMesJoinEpcServiceImpl extends ServiceImpl<BusiMesJoinEpcMapper, BusiMesJoinEpc> implements IBusiMesJoinEpcService {

    @Override
    public BusiMesJoinEpc getByEpc(String epc) {
        LambdaQueryWrapper<BusiMesJoinEpc> qwEpc = new LambdaQueryWrapper<>();
        qwEpc.eq(BusiMesJoinEpc::getEpc,epc);
        return getOne(qwEpc,false);
    }
    @Override
    public BusiMesJoinEpc getByVin(String vin) {
        LambdaQueryWrapper<BusiMesJoinEpc> qwEpc = new LambdaQueryWrapper<>();
        qwEpc.eq(BusiMesJoinEpc::getVin,vin);
        return getOne(qwEpc,false);
    }

    @Override
    public List<BusiMesJoinEpc> getListByMesNo(String mesNo) {
        LambdaQueryWrapper<BusiMesJoinEpc> qwMes = new LambdaQueryWrapper<>();
        qwMes.eq(BusiMesJoinEpc::getMesNo,mesNo);
        return list(qwMes);
    }
}
