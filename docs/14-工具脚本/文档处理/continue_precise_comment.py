#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
继续精细注释 - 处理剩余的最复杂工具类
"""

import os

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
    print("继续精细注释 - 处理剩余工具类".center(60))
    print("=" * 60)
    print()
    
    files_to_fix = [
        # WmsBasicCheckUtil - 配置和基础数据相关
        {
            'path': r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsBasicCheckUtil.java",
            'imports': [
                'com.base.modules.system.entity.BaseGoods',
                'com.base.modules.system.entity.BaseSupply',
                'com.base.modules.system.service.IBaseGoodsService',
                'com.base.modules.system.service.IBaseSupplyService',
                'com.base.modules.system.service.ISysDictService',
                'com.base.boot.basecloud.wms.basic.base.entity.BaseBin',
                'com.base.boot.basecloud.wms.basic.base.entity.BaseGoods',
                'com.base.boot.basecloud.wms.basic.base.service.IBaseBinService',
                'com.base.boot.basecloud.wms.basic.base.service.IBaseGoodsService',
                'com.base.boot.basecloud.wms.basic.config.entity.ConfWhControl',
                'com.base.boot.basecloud.wms.basic.config.service.IConfWhService',
                'com.base.boot.basecloud.wms.basic.config.service.IConfWhControlService',
            ],
            'fields': [
                'IConfWhService',
                'IBaseGoodsService',
                'IBaseSupplyService',
                'ISysDictService',
            ]
        },
        
        # WmsContainerUtil - 容器相关
        {
            'path': r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsContainerUtil.java",
            'imports': [
                'com.base.boot.basecloud.wms.basic.base.entity.BaseContainer',
                'com.base.boot.basecloud.wms.basic.base.entity.BaseContainerType',
                'com.base.boot.basecloud.wms.basic.base.service.IBaseContainerService',
                'com.base.boot.basecloud.wms.basic.base.service.IBaseContainerTypeService',
                'com.base.boot.basecloud.wms.basic.util.WmsRedisUtil',
            ],
            'fields': [
                'IBaseContainerService',
                'WmsRedisUtil',
                'IBaseContainerTypeService',
                'BaseContainerType',
                'BaseContainer'
            ]
        },
        
        # WmsUtil - 通用工具类
        {
            'path': r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsUtil.java",
            'imports': [
                'com.base.boot.basecloud.wms.basic.base.entity.BasePdaTaskConf',
                'com.base.boot.basecloud.wms.basic.busi.pdaapi.entity.BusiTaskIm',
                'com.base.boot.basecloud.wms.basic.comconf.entity.ComconfShift',
                'com.base.boot.basecloud.wms.basic.comconf.service.IComconfShiftService',
                'com.base.boot.basecloud.wms.basic.comconf.service.impl.ComconfShiftServiceImpl',
                'com.base.boot.basecloud.wms.basic.config.entity.ConfWhControl',
                'com.base.boot.basecloud.wms.basic.config.entity.ConfStorType',
            ],
            'fields': [
                'BasePdaTaskConf',
                'ComconfShift',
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
