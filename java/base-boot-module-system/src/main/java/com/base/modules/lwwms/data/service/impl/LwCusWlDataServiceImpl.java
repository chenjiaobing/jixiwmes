package com.base.modules.lwwms.data.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.base.common.api.vo.Result;
import com.base.modules.lwwms.data.entity.LwCusWlData;
import com.base.modules.lwwms.data.mapper.LwCusWlDataMapper;
import com.base.modules.lwwms.data.service.ILwCusWlDataService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 客户物料数据
 * @Author: base-boot
 * @Date:   2023-05-29
 * @Version: V1.0
 */
@Service
public class LwCusWlDataServiceImpl extends ServiceImpl<LwCusWlDataMapper, LwCusWlData> implements ILwCusWlDataService {

    @Override
    public Result<?> saveOrUpdateList(JSONArray resp) {
        List<LwCusWlData> saveList = new ArrayList<>();
        for (Object o : resp) {
            JSONObject res = (JSONObject) o;
            LwCusWlData cusWlData = res.toJavaObject(LwCusWlData.class);
            List<LwCusWlData> list = this.lambdaQuery()
                    .eq(LwCusWlData::getKunnr, cusWlData.getKunnr())
                    .eq(LwCusWlData::getVkorg, cusWlData.getVkorg())
                    .eq(LwCusWlData::getVtweg, cusWlData.getVtweg())
                    .eq(LwCusWlData::getMatnr, cusWlData.getMatnr())
                    .list();
            if (list != null && list.size() > 0) {
                String id = list.get(0).getId();
                cusWlData.setId(id);
            }
            saveList.add(cusWlData);
        }
        this.saveOrUpdateBatch(saveList);
        return Result.OK("添加成功！");
    }
}
