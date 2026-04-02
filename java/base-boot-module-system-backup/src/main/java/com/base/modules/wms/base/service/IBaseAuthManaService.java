package com.base.modules.wms.base.service;

import com.base.modules.wms.base.entity.BaseAuthMana;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 授权人管理
 * @Author: base-boot
 * @Date:   2022-04-18
 * @Version: V1.0
 */
public interface IBaseAuthManaService extends IService<BaseAuthMana> {

    BaseAuthMana getByIdCard(String idCard);
}
