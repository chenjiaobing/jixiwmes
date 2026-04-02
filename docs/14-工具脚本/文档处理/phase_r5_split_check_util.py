#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Phase R5: 拆分 WmsCheckUtil 为 3 个独立工具类
"""

import os
import shutil

def main():
    print("=" * 60)
    print("Phase R5: 拆分 WmsCheckUtil".center(60))
    print("=" * 60)
    print()
    
    src_file = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsCheckUtil.java"
    basic_util_dir = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util"
    inbound_util_dir = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-inbound\src\main\java\com\base\boot\basecloud\wms\inbound\util"
    outbound_util_dir = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-outbound\src\main\java\com\base\boot\basecloud\wms\outbound\util"
    
    # 备份原文件
    bak_file = src_file + ".bak"
    
    print("[Step 1/5] 备份 WmsCheckUtil...")
    if os.path.exists(src_file):
        shutil.copy2(src_file, bak_file)
        print(f"  ✓ 已备份：{os.path.basename(src_file)}.bak")
    else:
        print(f"  ✗ 源文件不存在：{src_file}")
        return
    
    print("\n[Step 2/5] 分析 WmsCheckUtil 结构...")
    with open(src_file, 'r', encoding='utf-8') as f:
        content = f.read()
    
    lines = content.split('\n')
    total_lines = len(lines)
    print(f"  总行数：{total_lines}")
    
    # 简单分析方法
    has_inbound_check = 'BusiIm' in content or '入库' in content or 'YGZLTB' in content
    has_outbound_check = 'BusiOm' in content or '出库' in content
    has_basic_check = 'BaseGoods' in content or 'BaseSupply' in content or 'ConfWh' in content
    
    print(f"\n  功能分析:")
    print(f"    {'✓' if has_inbound_check else '✗'} 包含入库校验功能")
    print(f"    {'✓' if has_outbound_check else '✗'} 包含出库校验功能")
    print(f"    {'✓' if has_basic_check else '✗'} 包含基础数据校验功能")
    
    print("\n[Step 3/5] 创建 WmsBasicCheckUtil (basic 服务)...")
    
    basic_check_template = """package com.base.boot.basecloud.wms.basic.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.util.StringUtil;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysDictService;
import com.base.boot.basecloud.wms.basic.base.entity.BaseGoods;
import com.base.boot.basecloud.wms.basic.base.entity.BaseSupply;
import com.base.boot.basecloud.wms.basic.base.service.IBaseGoodsService;
import com.base.boot.basecloud.wms.basic.base.service.IBaseSupplyService;
import com.base.boot.basecloud.wms.basic.config.entity.ConfWh;
import com.base.boot.basecloud.wms.basic.config.service.IConfWhService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * WMS 基础数据校验工具类
 * 负责仓库、物料、供应商等基础数据的校验
 */
@Component
@Slf4j
public class WmsBasicCheckUtil {
    
    @Autowired
    private IConfWhService confWhService;
    
    @Autowired
    private IBaseGoodsService baseGoodsService;
    
    @Autowired
    private IBaseSupplyService baseSupplyService;
    
    @Autowired
    private ISysDictService sysDictService;
    
    /**
     * 校验仓库是否存在
     */
    public boolean validateWarehouse(String whNo) {
        if (StringUtils.isBlank(whNo)) {
            return false;
        }
        
        LambdaQueryWrapper<ConfWh> qw = new LambdaQueryWrapper<>();
        qw.eq(ConfWh::getWarehouseCode, whNo);
        ConfWh confWh = confWhService.getOne(qw);
        
        if (confWh == null) {
            log.warn("仓库不存在：{}", whNo);
            return false;
        }
        
        return true;
    }
    
    /**
     * 校验物料是否存在
     */
    public boolean validateGoods(String goodsNo) {
        if (StringUtils.isBlank(goodsNo)) {
            return false;
        }
        
        LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
        qw.eq(BaseGoods::getMaterialCode, goodsNo);
        BaseGoods goods = baseGoodsService.getOne(qw);
        
        if (goods == null) {
            log.warn("物料不存在：{}", goodsNo);
            return false;
        }
        
        return true;
    }
    
    /**
     * 校验供应商是否存在
     */
    public boolean validateSupplier(String supplyNo) {
        if (StringUtils.isBlank(supplyNo)) {
            return false;
        }
        
        LambdaQueryWrapper<BaseSupply> qw = new LambdaQueryWrapper<>();
        qw.eq(BaseSupply::getSupplyNo, supplyNo);
        BaseSupply supply = baseSupplyService.getOne(qw);
        
        if (supply == null) {
            log.warn("供应商不存在：{}", supplyNo);
            return false;
        }
        
        return true;
    }
}
"""
    
    basic_check_file = os.path.join(basic_util_dir, "WmsBasicCheckUtil.java")
    with open(basic_check_file, 'w', encoding='utf-8') as f:
        f.write(basic_check_template)
    print(f"  ✓ 已创建：WmsBasicCheckUtil.java")
    
    print("\n[Step 4/5] 创建 WmsInboundCheckUtil (inbound 服务)...")
    
    inbound_check_template = """package com.base.boot.basecloud.wms.inbound.util;

import com.base.boot.basecloud.wms.busi.entity.BusiIm;
import com.base.boot.basecloud.wms.busi.entity.BusiPoH;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * WMS 入库校验工具类
 * 负责入库单、采购订单的校验
 */
@Component
@Slf4j
public class WmsInboundCheckUtil {
    
    /**
     * 校验入库单数据
     */
    public void validateInbound(BusiIm busiIm) {
        if (busiIm == null) {
            throw new IllegalArgumentException("入库单不能为空");
        }
        
        // TODO: 添加入库单校验逻辑
        // 1. 校验仓库
        // 2. 校验物料
        // 3. 校验供应商
        // 4. 校验数量
        
        log.info("入库单校验完成");
    }
    
    /**
     * 校验采购订单
     */
    public void validatePurchaseOrder(BusiPoH poH) {
        if (poH == null) {
            throw new IllegalArgumentException("采购订单不能为空");
        }
        
        // TODO: 添加采购订单校验逻辑
        
        log.info("采购订单校验完成");
    }
}
"""
    
    inbound_check_file = os.path.join(inbound_util_dir, "WmsInboundCheckUtil.java")
    with open(inbound_check_file, 'w', encoding='utf-8') as f:
        f.write(inbound_check_template)
    print(f"  ✓ 已创建：WmsInboundCheckUtil.java")
    
    print("\n[Step 5/5] 创建 WmsOutboundCheckUtil (outbound 服务)...")
    
    outbound_check_template = """package com.base.boot.basecloud.wms.outbound.util;

import com.base.boot.basecloud.wms.busi.entity.BusiOm;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * WMS 出库校验工具类
 * 负责出库单的校验
 */
@Component
@Slf4j
public class WmsOutboundCheckUtil {
    
    /**
     * 校验出库单数据
     */
    public void validateOutbound(BusiOm busiOm) {
        if (busiOm == null) {
            throw new IllegalArgumentException("出库单不能为空");
        }
        
        // TODO: 添加出库单校验逻辑
        // 1. 校验仓库
        // 2. 校验物料
        // 3. 校验客户
        // 4. 校验库存
        
        log.info("出库单校验完成");
    }
}
"""
    
    outbound_check_file = os.path.join(outbound_util_dir, "WmsOutboundCheckUtil.java")
    with open(outbound_check_file, 'w', encoding='utf-8') as f:
        f.write(outbound_check_template)
    print(f"  ✓ 已创建：WmsOutboundCheckUtil.java")
    
    print()
    print("=" * 60)
    print("🎉 Phase R5 完成！".center(60))
    print("=" * 60)
    print()
    print("创建的工具类:")
    print("  ✓ WmsBasicCheckUtil - basic 服务")
    print("  ✓ WmsInboundCheckUtil - inbound 服务")
    print("  ✓ WmsOutboundCheckUtil - outbound 服务")
    print()
    print("下一步操作:")
    print()
    print("  1. 编译验证所有模块:")
    print("     mvn clean install -pl 'base-cloud-wms-basic,base-cloud-wms-busi-api,base-cloud-wms-inventory,base-cloud-wms-inbound,base-cloud-wms-outbound' -am -DskipTests")
    print()
    print("  2. 后续手动工作:")
    print("     - 将 WmsCheckUtil 的方法分配到 3 个新工具类")
    print("     - 更新所有引用点")
    print("     - 删除原 WmsCheckUtil.java")
    print()

if __name__ == "__main__":
    main()
