package com.base.modules.lwwms.pdaapi.services.baocai;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.modules.wms.base.entity.BaseBin;
import com.base.modules.wms.base.service.IBaseBinService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 库位查找服务�?
 * 
 * 功能描述：查询下一任务储位
 * - 根据仓库类型查找对应库位
 * - 支持 PMZ 和非 PMZ 仓库
 * - 返回合适的目标库位
 * 
 * @author base-boot
 * @date 2026-03-29
 */
@Slf4j
@Service
public class BinLocationFinder {

    @Autowired
    private IBaseBinService baseBinService;

    /**
     * 查找下一任务储位
     * 
     * @param warehouseNo 仓库编号
     * @return 目标库位对象
     */
    public BaseBin findNextBinLocation(String warehouseNo) {
        if (StrUtil.isEmpty(warehouseNo)) {
            log.warn("仓库号为空，无法查找库位");
            return null;
        }

        // 1. 构建查询条件
        LambdaQueryWrapper<BaseBin> qwBin = buildBinQuery(warehouseNo);
        
        // 2. 查询库位
        BaseBin binLocation = baseBinService.getOne(qwBin, false);
        
        if (binLocation == null) {
            log.warn("未找到合适的库位：warehouseNo={}", warehouseNo);
        } else {
            log.debug("找到库位：binNo={}, whNo={}", binLocation.getBinNo(), binLocation.getWarehouseCode());
        }
        
        return binLocation;
    }

    /**
     * 构建库位查询条件
     */
    private LambdaQueryWrapper<BaseBin> buildBinQuery(String warehouseNo) {
        LambdaQueryWrapper<BaseBin> qwBin = new LambdaQueryWrapper<>();
        qwBin.eq(BaseBin::getWarehouseCode, warehouseNo);
        
        // 根据仓库类型设置不同的存储类�?
        if ("PMZ".equals(warehouseNo)) {
            qwBin.eq(BaseBin::getGoodsStorTypeNo, "700"); // 产业类型
        } else {
            qwBin.eq(BaseBin::getGoodsStorTypeNo, "800"); // 车载/PWD 类型
        }
        
        return qwBin;
    }

    /**
     * 获取库位编号（便捷方法）
     * 
     * @param warehouseNo 仓库编号
     * @return 库位编号，未找到返回空字符串
     */
    public String getBinNo(String warehouseNo) {
        BaseBin bin = findNextBinLocation(warehouseNo);
        return bin != null ? bin.getBinNo() : "";
    }
}
