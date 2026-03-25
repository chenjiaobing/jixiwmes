package com.base.modules.jeeoms.service;

import com.base.modules.jeeoms.entity.BaseUserConf;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: base_user_conf
 * @Author: base-boot
 * @Date:   2022-07-28
 * @Version: V1.0
 */
public interface IBaseUserConfService extends IService<BaseUserConf> {


    BaseUserConf dataisolation(String workNo,String confItemType);
}
