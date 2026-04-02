package com.base.modules.wms.mes.service.impl;

import com.base.modules.wms.mes.entity.MesInspectionItem;
import com.base.modules.wms.mes.mapper.MesInspectionItemMapper;
import com.base.modules.wms.mes.service.IMesInspectionItemService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Description: MES 检验项目服务实现
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
@Slf4j
@Service
public class MesInspectionItemServiceImpl extends ServiceImpl<MesInspectionItemMapper, MesInspectionItem> implements IMesInspectionItemService {

    @Override
    public boolean judgePass(String itemCode, String actualValue) {
        try {
            // 1. 查询检验项目
            LambdaQueryWrapper<MesInspectionItem> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(MesInspectionItem::getItemCode, itemCode);
            queryWrapper.eq(MesInspectionItem::getStatus, "1"); // 启用状态
            MesInspectionItem item = this.getOne(queryWrapper);
            
            if (item == null) {
                log.error("检验项目不存在或未启用：{}", itemCode);
                return false;
            }
            
            // 2. 解析实际值
            double actual = Double.parseDouble(actualValue);
            
            // 3. 获取标准值和上下限
            String upperLimit = item.getUpperLimit();
            String lowerLimit = item.getLowerLimit();
            
            // 4. 判定是否合格
            if (upperLimit != null && !upperLimit.isEmpty()) {
                double upper = Double.parseDouble(upperLimit);
                if (actual > upper) {
                    log.info("检验不合格：{}, 实际值:{}, 上限:{}", itemCode, actual, upper);
                    return false;
                }
            }
            
            if (lowerLimit != null && !lowerLimit.isEmpty()) {
                double lower = Double.parseDouble(lowerLimit);
                if (actual < lower) {
                    log.info("检验不合格：{}, 实际值:{}, 下限:{}", itemCode, actual, lower);
                    return false;
                }
            }
            
            log.info("检验合格：{}, 实际值:{}", itemCode, actual);
            return true;
        } catch (Exception e) {
            log.error("检验判定失败：{}", itemCode, e);
            return false;
        }
    }

    @Override
    public InspectionStandard getStandard(String itemCode) {
        MesInspectionItem item = this.getById(itemCode);
        if (item == null) {
            return null;
        }
        
        InspectionStandard standard = new InspectionStandard();
        standard.setStandardValue(item.getStandardValue());
        standard.setUpperLimit(item.getUpperLimit());
        standard.setLowerLimit(item.getLowerLimit());
        standard.setUnit(item.getUnit());
        
        return standard;
    }
}
