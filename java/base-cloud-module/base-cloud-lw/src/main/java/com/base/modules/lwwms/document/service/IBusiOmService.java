package com.base.modules.lwwms.document.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.base.modules.lwwms.document.entity.BusiOm;

import java.io.Serializable;
import java.util.Collection;


/**
 * @Description: 出库主表
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
public interface IBusiOmService extends IService<BusiOm> {

    /**
     * 批量删除一对多
     */
    void delBatchMain(String id);

}
