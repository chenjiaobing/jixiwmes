#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
复制缺失的 Entity 类到 API 模块
"""

import os
import shutil

def copy_entity(entity_name, src_base):
    """复制单个 Entity 类"""
    src = os.path.join(src_base, f"{entity_name}.java")
    dst_dir = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-busi-api\src\main\java\com\base\boot\basecloud\wms\busi\entity"
    dst = os.path.join(dst_dir, f"{entity_name}.java")
    
    if not os.path.exists(src):
        print(f"  ⚠ 源文件不存在：{src}")
        return False
    
    # 复制文件
    shutil.copy2(src, dst)
    
    # 替换包名
    with open(dst, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # 替换包路径
    new_content = content.replace('package com.base.modules.wms.busi.entity', 'package com.base.boot.basecloud.wms.busi.entity')
    
    with open(dst, 'w', encoding='utf-8') as f:
        f.write(new_content)
    
    print(f"  ✓ 已复制并修复：{entity_name}.java")
    return True

def main():
    print("=" * 60)
    print("复制缺失的 Entity 到 API 模块".center(60))
    print("=" * 60)
    print()
    
    # 需要复制的 Entity 列表
    entities = [
        "BaseBin",
        "BusiTaskYiku", 
        "BusiRfidIni",
        "ConfWhControl",
        "ConfStorType",
        "BusiStockWv",
    ]
    
    # 源目录
    src_base = r"D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\entity"
    
    copied_count = 0
    for entity in entities:
        try:
            if copy_entity(entity, src_base):
                copied_count += 1
        except Exception as e:
            print(f"  ✗ 复制失败 {entity}: {str(e)}")
    
    print()
    print("=" * 60)
    print(f"🎉 完成！共复制 {copied_count}/{len(entities)} 个 Entity".center(60))
    print("=" * 60)
    print()
    print("下一步:")
    print()
    print("  重新编译 basic 模块:")
    print("  mvn clean install -pl base-cloud-wms-basic,base-cloud-wms-busi-api -am -DskipTests")
    print()
    print("  预期结果：BUILD SUCCESS! 🎉")
    print()

if __name__ == "__main__":
    main()
