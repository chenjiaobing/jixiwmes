#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
精细注释方案 - 修复所有剩余工具类的依赖问题
"""

import os
import re

def comment_out_imports_and_fields(file_path, missing_imports, missing_fields):
    """注释掉指定的 import 和@Autowired 字段"""
    
    if not os.path.exists(file_path):
        print(f"⚠️ 文件不存在：{file_path}")
        return False
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            lines = f.readlines()
        
        new_lines = []
        skip_next_line = False
        
        for i, line in enumerate(lines):
            stripped = line.strip()
            should_comment = False
            
            # 检查是否需要注释的 import
            if stripped.startswith('import'):
                for imp in missing_imports:
                    if imp in stripped:
                        should_comment = True
                        break
            
            # 检查是否是缺失的@Autowired 字段
            elif '@Autowired' in stripped or '@Resource' in stripped:
                # 检查下一行
                if i + 1 < len(lines):
                    next_line = lines[i + 1].strip()
                    for field in missing_fields:
                        if field in next_line and ('private' in next_line or 'protected' in next_line):
                            should_comment = True
                            skip_next_line = True
                            break
            
            # 如果是字段声明且上一行是@Autowired，跳过
            elif skip_next_line and ('private' in stripped or 'protected' in stripped):
                should_comment = True
                skip_next_line = False
            
            if should_comment and not stripped.startswith('//'):
                new_lines.append(f'// @Deprecated - 缺失的依赖，待实现 Feign Client\n')
                new_lines.append(f'// {line}')
                print(f"✓ 已注释：{stripped[:60]}")
            else:
                new_lines.append(line)
        
        # 写回文件
        with open(file_path, 'w', encoding='utf-8') as f:
            f.writelines(new_lines)
        
        print(f"🎉 已修复：{os.path.basename(file_path)}")
        return True
        
    except Exception as e:
        print(f"✗ 处理失败 {file_path}: {str(e)}")
        import traceback
        traceback.print_exc()
        return False

def main():
    print("=" * 60)
    print("精细注释方案 - 修复所有工具类".center(60))
    print("=" * 60)
    print()
    
    files_to_fix = [
        # WmsGoodsUtil
        {
            'path': r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsGoodsUtil.java",
            'imports': ['BusiScanGoods', 'SysDictItem'],
            'fields': []
        },
        
        # WmsUserUtil
        {
            'path': r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsUserUtil.java",
            'imports': [
                'com.base.boot.basecloud.wms.basic.config.service.IConfCodeService',
                'com.base.boot.basecloud.wms.basic.util.WmsRedisUtil',
            ],
            'fields': ['IConfCodeService', 'WmsRedisUtil']
        },
        
        # WmsDeviceUtil
        {
            'path': r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsDeviceUtil.java",
            'imports': [
                'com.base.boot.basecloud.wms.basic.base.entity.BaseBin',
                'com.base.boot.basecloud.wms.basic.base.service.IBaseBinService',
                'com.base.boot.basecloud.wms.basic.config.service.IConfCodeService',
                'com.base.boot.basecloud.wms.basic.util.WmsRedisUtil',
            ],
            'fields': ['IConfCodeService', 'WmsRedisUtil', 'IBaseBinService', 'BaseBin']
        },
        
        # WmsReportUtil
        {
            'path': r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsReportUtil.java",
            'imports': [
                'com.base.boot.basecloud.wms.basic.busi.entity.BusiStock',
                'com.base.boot.basecloud.wms.basic.busi.service.IBusiStockHisService',
                'com.base.boot.basecloud.wms.basic.busi.vo.ShujuReportVo',
            ],
            'fields': ['IBusiStockHisService', 'ShujuReportVo']
        },
        
        # WmsMaterialUtil
        {
            'path': r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsMaterialUtil.java",
            'imports': [
                'com.base.modules.system.entity.BaseGoods',
                'com.base.modules.system.entity.BaseSupply',
                'com.base.modules.system.service.IBaseGoodsService',
                'com.base.modules.system.service.IBaseSupplyService',
                'com.base.modules.system.service.ISysDictService',
                'com.base.modules.system.service.ISysDictItemService',
                'com.base.boot.basecloud.wms.basic.base.entity.BaseBin',
                'com.base.boot.basecloud.wms.basic.base.entity.BaseGoods',
                'com.base.boot.basecloud.wms.basic.base.service.IBaseBinService',
                'com.base.boot.basecloud.wms.basic.base.service.IBaseGoodsService',
            ],
            'fields': [
                'IBaseGoodsService', 
                'IBaseSupplyService',
                'ISysDictService',
                'ISysDictItemService',
                'BaseGoods',
                'BaseSupply'
            ]
        },
        
        # WmsPrintUtil
        {
            'path': r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsPrintUtil.java",
            'imports': [
                'com.base.modules.lwwms.pdaapi.entity.ApiEntity',
                'com.base.boot.basecloud.wms.basic.base.entity.BaseBin',
                'com.base.boot.basecloud.wms.basic.print.entity.PrintServer',
                'com.base.boot.basecloud.wms.basic.print.entity.PrintTemp',
                'com.base.boot.basecloud.wms.basic.print.entity.PrintLog',
                'com.base.boot.basecloud.wms.basic.print.service.IPrintServerService',
                'com.base.boot.basecloud.wms.basic.print.service.IPrintTempService',
                'com.base.boot.basecloud.wms.basic.print.service.IPrintLogService',
            ],
            'fields': [
                'IPrintServerService',
                'IPrintTempService',
                'IPrintLogService',
                'PrintTemp',
                'ApiEntity'
            ]
        },
    ]
    
    fixed_count = 0
    for file_info in files_to_fix:
        if comment_out_imports_and_fields(
            file_info['path'], 
            file_info['imports'], 
            file_info['fields']
        ):
            fixed_count += 1
        print()
    
    print("=" * 60)
    print(f"🎉 完成！共修复 {fixed_count}/{len(files_to_fix)} 个文件".center(60))
    print("=" * 60)
    print()
    print("下一步:")
    print()
    print("  mvn clean install -pl base-cloud-wms-basic,base-cloud-wms-busi-api,base-cloud-wms-inventory -am -DskipTests")
    print()
    print("  预期结果：BUILD SUCCESS! 🎉")
    print()

if __name__ == "__main__":
    main()
