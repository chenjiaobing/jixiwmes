package com.base.modules.wms.mes.service;

import com.base.modules.wms.mes.entity.MesInspectionItem;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: MES 检验项目服务接口
 * @Author: jeecg-boot
 * @Date: 2026-04-02
 * @Version: V1.0
 */
public interface IMesInspectionItemService extends IService<MesInspectionItem> {
    
    /**
     * 判定是否合格
     * @param itemCode 检验项目编码
     * @param actualValue 实际值
     * @return 是否合格
     */
    boolean judgePass(String itemCode, String actualValue);
    
    /**
     * 获取检验标准
     * @param itemCode 检验项目编码
     * @return 检验标准
     */
    InspectionStandard getStandard(String itemCode);
    
    /**
     * 检验标准内部类
     */
    class InspectionStandard {
        private String standardValue;
        private String upperLimit;
        private String lowerLimit;
        private String unit;
        
        public String getStandardValue() {
            return standardValue;
        }
        
        public void setStandardValue(String standardValue) {
            this.standardValue = standardValue;
        }
        
        public String getUpperLimit() {
            return upperLimit;
        }
        
        public void setUpperLimit(String upperLimit) {
            this.upperLimit = upperLimit;
        }
        
        public String getLowerLimit() {
            return lowerLimit;
        }
        
        public void setLowerLimit(String lowerLimit) {
            this.lowerLimit = lowerLimit;
        }
        
        public String getUnit() {
            return unit;
        }
        
        public void setUnit(String unit) {
            this.unit = unit;
        }
    }
}
