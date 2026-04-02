package com.base.boot.basecloud.wms.inventory.service.impl;

import com.base.boot.basecloud.wms.inventory.entity.BusiPandianCmpre;
import com.base.boot.basecloud.wms.inventory.mapper.BusiPandianCmpreMapper;
import com.base.boot.basecloud.wms.inventory.service.IBusiPandianCmpreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Map;

/**
 * @Description: 综合盘点
 * @Author: base-boot
 * @Date: 2022-04-19
 * @Version: V1.0
 */
@Service
public class BusiPandianCmpreServiceImpl extends ServiceImpl<BusiPandianCmpreMapper, BusiPandianCmpre> implements IBusiPandianCmpreService {

    @Autowired
    private BusiPandianCmpreMapper pandianCmpreMapper;

    @Override
    public void changeStatus(String id, String status) {
        BusiPandianCmpre busiPandianCmpre = this.getById(id);
        if (busiPandianCmpre != null) {
            busiPandianCmpre.setStatus(status);
            this.updateById(busiPandianCmpre);
        }
    }

    @Override
    public Map<String, String> getStatusTotal() {
        return pandianCmpreMapper.getStatusTotal();
    }
}
