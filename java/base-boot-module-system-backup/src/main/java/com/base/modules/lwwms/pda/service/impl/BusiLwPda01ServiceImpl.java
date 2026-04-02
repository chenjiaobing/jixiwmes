package com.base.modules.lwwms.pda.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.modules.lwwms.pda.entity.BusiLwPda01;
import com.base.modules.lwwms.pda.entity.BusiLwPda01His;
import com.base.modules.lwwms.pda.mapper.BusiLwPda01Mapper;
import com.base.modules.lwwms.pda.service.IBusiLwPda01HisService;
import com.base.modules.lwwms.pda.service.IBusiLwPda01Service;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @Description: busi_lw_pda01
 * @Author: base-boot
 * @Date:   2023-06-08
 * @Version: V1.0
 */
@Service
public class BusiLwPda01ServiceImpl extends ServiceImpl<BusiLwPda01Mapper, BusiLwPda01> implements IBusiLwPda01Service {

    @Autowired
    private IBusiLwPda01HisService lwPda01HisService;
    @Autowired
    private BusiLwPda01Mapper lwPda01Mapper;

    /**
     * 重新保存方法每次保存都同时插入到历史表
     * @param busiLwPda01
     * @return
     */
    @Override
    public boolean save(BusiLwPda01 busiLwPda01) {
        BusiLwPda01His pda01His = new BusiLwPda01His();
        BeanUtils.copyProperties(busiLwPda01,pda01His);
        lwPda01HisService.save(pda01His);
        return lwPda01Mapper.insert(busiLwPda01) > 0;
    }

    @Override
    public BusiLwPda01 queryBystockNO(String query05) {
        QueryWrapper<BusiLwPda01> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("query05",query05);
        queryWrapper.orderByDesc("create_time" );
        List<BusiLwPda01> list = this.list(queryWrapper);
        if (CollectionUtils.isEmpty(list)){
            return null;
        }else {
            return list.get(0);
        }
    }
}
