package com.base.modules.lwwms.pda.service;

import com.base.modules.lwwms.pda.entity.BusiLwPda01;
import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.wms.busi.entity.BusiImBox;

/**
 * @Description: busi_lw_pda01
 * @Author: base-boot
 * @Date:   2023-06-08
 * @Version: V1.0
 */
public interface IBusiLwPda01Service extends IService<BusiLwPda01> {

    BusiLwPda01 queryBystockNO(String query05);
    boolean save(BusiLwPda01 busiLwPda01);
}
