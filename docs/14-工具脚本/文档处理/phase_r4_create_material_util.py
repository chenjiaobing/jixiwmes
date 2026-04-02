#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Phase R4: 创建 WmsMaterialUtil - 从 WmsGoodsUtil 拆分出物料功能
"""

import os
import shutil

def main():
    print("=" * 60)
    print("Phase R4: 创建 WmsMaterialUtil".center(60))
    print("=" * 60)
    print()
    
    src_file = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsGoodsUtil.java"
    dst_dir = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util"
    dst_file = os.path.join(dst_dir, "WmsMaterialUtil.java")
    
    # 备份原文件
    bak_file = src_file + ".bak2"
    
    print("[Step 1/4] 备份 WmsGoodsUtil...")
    if os.path.exists(src_file):
        shutil.copy2(src_file, bak_file)
        print(f"  ✓ 已备份：{os.path.basename(src_file)}.bak2")
    else:
        print(f"  ✗ 源文件不存在：{src_file}")
        return
    
    print("\n[Step 2/4] 分析 WmsGoodsUtil 结构...")
    with open(src_file, 'r', encoding='utf-8') as f:
        content = f.read()
    
    lines = content.split('\n')
    total_lines = len(lines)
    print(f"  总行数：{total_lines}")
    
    # 统计依赖
    problematic_imports = []
    for i, line in enumerate(lines[:150], 1):  # 只检查前 150 行（导入区域）
        if 'import' in line:
            # 需要移除的依赖
            if any(x in line for x in [
                'com.base.modules.Hl',
                'com.base.modules.quartz',
                'com.base.boot.basecloud.wms.basic.busi',
                'BusiStock',
                'BusiTaskIm'
            ]):
                problematic_imports.append((i, line.strip()))
    
    print(f"\n  ⚠️  发现 {len(problematic_imports)} 个需要处理的导入:")
    for line_num, imp in problematic_imports[:10]:
        print(f"     L{line_num}: {imp}")
    if len(problematic_imports) > 10:
        print(f"     ... 还有 {len(problematic_imports)-10} 个")
    
    print("\n[Step 3/4] 创建 WmsMaterialUtil 模板...")
    
    material_util_template = """package com.base.boot.basecloud.wms.basic.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.base.common.util.StringUtil;
import com.base.modules.system.entity.SysDict;
import com.base.modules.system.entity.SysDictItem;
import com.base.modules.system.service.ISysDictService;
import com.base.modules.system.service.ISysDictItemService;
import com.base.boot.basecloud.wms.basic.base.entity.BaseGoods;
import com.base.boot.basecloud.wms.basic.base.entity.BaseSupply;
import com.base.boot.basecloud.wms.basic.base.service.IBaseGoodsService;
import com.base.boot.basecloud.wms.basic.base.service.IBaseSupplyService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * WMS 物料工具类
 * 负责物料基础信息查询、供应商管理、BOM 基础操作
 */
@Component
@Slf4j
public class WmsMaterialUtil {
    
    @Autowired
    private IBaseGoodsService baseGoodsService;
    
    @Autowired
    private IBaseSupplyService baseSupplyService;
    
    @Autowired
    private ISysDictService sysDictService;
    
    @Autowired
    private ISysDictItemService sysDictItemService;
    
    /**
     * 根据物料编号查询物料信息
     */
    public BaseGoods getGoodsByNo(String goodsNo) {
        if (StringUtils.isBlank(goodsNo)) {
            return null;
        }
        
        LambdaQueryWrapper<BaseGoods> qw = new LambdaQueryWrapper<>();
        qw.eq(BaseGoods::getMaterialCode, goodsNo);
        return baseGoodsService.getOne(qw);
    }
    
    /**
     * 根据供应商编号查询供应商信息
     */
    public BaseSupply getSupplyByNo(String supplyNo) {
        if (StringUtils.isBlank(supplyNo)) {
            return null;
        }
        
        LambdaQueryWrapper<BaseSupply> qw = new LambdaQueryWrapper<>();
        qw.eq(BaseSupply::getSupplyNo, supplyNo);
        return baseSupplyService.getOne(qw);
    }
    
    /**
     * 字典翻译
     */
    public String translateDict(String dictCode, String dictItemCode) {
        if (StringUtils.isBlank(dictCode) || StringUtils.isBlank(dictItemCode)) {
            return "";
        }
        
        try {
            SysDictItem dictItem = sysDictItemService.getOne(
                new LambdaQueryWrapper<SysDictItem>()
                    .eq(SysDictItem::getDictCode, dictCode)
                    .eq(SysDictItem::getItemValue, dictItemCode)
            );
            return dictItem != null ? dictItem.getItemText() : "";
        } catch (Exception e) {
            log.error("字典翻译失败", e);
            return "";
        }
    }
}
"""
    
    with open(dst_file, 'w', encoding='utf-8') as f:
        f.write(material_util_template)
    
    print(f"  ✓ 已创建：{os.path.basename(dst_file)}")
    
    print("\n[Step 4/4] 生成迁移说明...")
    print()
    print("=" * 60)
    print("🎉 Phase R4 第一步完成！".center(60))
    print("=" * 60)
    print()
    print("下一步操作（手动）:")
    print()
    print("  1. 从 WmsGoodsUtil 中移动库存相关方法到 WmsStockUtil:")
    print("     - 所有涉及 BusiStock 的方法")
    print("     - 所有涉及 BusiStockWv 的方法")
    print()
    print("  2. 从 WmsGoodsUtil 中移除 Hl/quartz/bus i依赖")
    print("     - import com.base.modules.Hl.*")
    print("     - import com.base.modules.quartz.*")
    print("     - import com.base.boot.basecloud.wms.basic.busi.*")
    print()
    print("  3. 更新引用 WmsGoodsUtil 的地方改为引用 WmsMaterialUtil")
    print()
    print("  注意：由于 WmsGoodsUtil 有 1323 行代码，建议:")
    print("     A. 保留现有文件，后续逐步重构")
    print("     B. 先编译验证当前成果")
    print("     C. 继续执行 Phase R5")
    print()

if __name__ == "__main__":
    main()
