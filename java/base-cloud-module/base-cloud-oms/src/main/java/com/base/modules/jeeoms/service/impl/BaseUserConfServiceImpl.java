package com.base.modules.jeeoms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.constant.CommonConstant;
import com.base.modules.jeeoms.entity.BaseUserConf;
import com.base.modules.jeeoms.mapper.BaseUserConfMapper;
import com.base.modules.jeeoms.service.IBaseUserConfService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * @Description: base_user_conf
 * @Author: base-boot
 * @Date:   2022-07-28
 * @Version: V1.0
 */
@Service
public class BaseUserConfServiceImpl extends ServiceImpl<BaseUserConfMapper, BaseUserConf> implements IBaseUserConfService {

    @Override
    public BaseUserConf dataisolation(String workNo,String confItemType) {
        /*LoginUser login = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String workNo = login.getWorkNo();*/
        LambdaQueryWrapper<BaseUserConf> qwUser = new LambdaQueryWrapper<>();
        qwUser.eq(BaseUserConf::getUserNo,workNo);
//        qwUser.eq(BaseUserConf::getConfItemType, CommonConstant.USER_CONF_TYPE_DATA_AUTH); // dataAuth
        qwUser.eq(BaseUserConf::getConfItemType, confItemType); // dataAuth
        BaseUserConf baseUserConf = this.getOne(qwUser);
        if (baseUserConf != null){
            String supplyNo = baseUserConf.getSupplyNo();
            if (StringUtils.isBlank(supplyNo)){
                supplyNo = "-1";
            }
            List<String> supplyNos = Arrays.asList(supplyNo.split(","));
            if (!supplyNos.contains(CommonConstant.USER_DATA_AUTH_ADMIN)){
                baseUserConf.setSupplyNos(supplyNos);
                return baseUserConf;
            }
        }
        return baseUserConf;
    }
}
