package com.base.boot.basecloud.wms.basic.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.boot.basecloud.wms.basic.entity.BaseAuthMana;
import com.base.boot.basecloud.wms.basic.mapper.BaseAuthManaMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseAuthManaService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 授权人管理
 * @Author: base-boot
 * @Date:   2022-04-18
 * @Version: V1.0
 */
@Service
public class BaseAuthManaServiceImpl extends ServiceImpl<BaseAuthManaMapper, BaseAuthMana> implements IBaseAuthManaService {

    @Override
    public BaseAuthMana getByIdCard(String idCard) {
        LambdaQueryWrapper<BaseAuthMana> qwAuthMana = new LambdaQueryWrapper<>();
        qwAuthMana.eq(BaseAuthMana::getIdCard,idCard);
        return this.getOne(qwAuthMana,false);
    }
}
