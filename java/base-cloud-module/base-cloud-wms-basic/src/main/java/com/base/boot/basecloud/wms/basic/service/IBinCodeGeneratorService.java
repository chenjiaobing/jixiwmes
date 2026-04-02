package com.base.boot.basecloud.wms.basic.service;

import com.base.boot.basecloud.wms.basic.entity.BaseBin;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 仓位编码生成服务
 * @Author: base-boot
 * @Date:   2024-01-01
 * @Version: V1.0
 */
public interface IBinCodeGeneratorService {

    /**
     * 生成高架库仓位编码
     * @param prefix 编码前缀
     * @param channelGroup 通道组别
     * @param level 货位层数
     * @param binNumber 货位编号
     * @return 生成的仓位编码
     */
    String generateHighRackBinCode(String prefix, int channelGroup, int level, int binNumber);

    /**
     * 生成平库仓位编码
     * @param prefix 编码前缀
     * @param binGroup 库位组别
     * @param binSequence 库位序列
     * @param side 左右标识（L/R）
     * @return 生成的仓位编码
     */
    String generateFlatWarehouseBinCode(String prefix, int binGroup, int binSequence, String side);

    /**
     * 批量生成仓位编码
     * @param prefix 编码前缀
     * @param warehouseType 仓库类型（G-高架库，A-平库）
     * @param params 生成参数
     * @return 生成的仓位编码列表
     */
    java.util.List<String> batchGenerateBinCodes(String prefix, String warehouseType, java.util.Map<String, Object> params);

}
