package com.base.boot.basecloud.wms.basic.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.base.common.api.vo.Result;
import com.base.common.util.lwutil.ResMI004;
import com.base.boot.basecloud.wms.basic.entity.BaseCustomer;
import com.base.boot.basecloud.wms.basic.mapper.BaseCustomerMapper;
import com.base.boot.basecloud.wms.basic.service.IBaseCustomerService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 客户信息
 * @Author: base-boot
 * @Date:   2022-03-13
 * @Version: V1.0
 */
@Service
public class BaseCustomerServiceImpl extends ServiceImpl<BaseCustomerMapper, BaseCustomer> implements IBaseCustomerService {

    @Override
    public Result<?> saveOrUpdateList(JSONArray resp) {
        List<BaseCustomer> saveList = new ArrayList<>();
        for (Object o : resp ) {
            JSONObject res = (JSONObject) o;
            ResMI004 resMI004 = res.toJavaObject(ResMI004.class);
            String partner = resMI004.getPartner();
            String nameOrg1 = resMI004.getNameOrg1();
            String region = resMI004.getRegion();
            String telNumber = resMI004.getTelNumber();
            BaseCustomer baseCustomer = new BaseCustomer();
            BeanUtils.copyProperties(resMI004,baseCustomer);
            baseCustomer.setCusNo(partner);
            baseCustomer.setCusZhName(nameOrg1);
            baseCustomer.setAddr(region);
            baseCustomer.setPhoneNum1(telNumber);
            QueryWrapper<BaseCustomer> queryWrapper= new QueryWrapper<>();
            queryWrapper.eq("cus_no",partner);
            List<BaseCustomer> list = this.list(queryWrapper);
            if (!CollectionUtils.isEmpty(list)){
                String id= list.get(0).getId();
                baseCustomer.setId(id);
            }
            saveList.add(baseCustomer);
        }
        this.saveOrUpdateBatch(saveList);
        return Result.OK("添加成功！");
    }
}
