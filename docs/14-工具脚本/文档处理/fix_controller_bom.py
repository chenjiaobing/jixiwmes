#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
无 BOM 方式修复 Controller 文件
"""

import os

def fix_controller_encoding(file_path):
    """以无 BOM 的 UTF-8 编码重写文件"""
    if not os.path.exists(file_path):
        print(f"✗ 文件不存在：{file_path}")
        return False
    
    try:
        # 读取内容（自动处理 BOM）
        with open(file_path, 'r', encoding='utf-8-sig') as f:
            content = f.read()
        
        # 替换有问题的引用
        replacements = {
            'WmsStockUtil': 'WmsStockUtil',  # 保持不变，后面再处理
        }
        
        for old, new in replacements.items():
            content = content.replace(old, new)
        
        # 写回（无 BOM）
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(content)
        
        print(f"✓ 已修复：{os.path.basename(file_path)}")
        return True
        
    except Exception as e:
        print(f"✗ 处理失败：{str(e)}")
        return False

def main():
    print("=" * 60)
    print("无 BOM 方式修复 Controller".center(60))
    print("=" * 60)
    print()
    
    controller_dir = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\controller"
    
    files_to_fix = [
        os.path.join(controller_dir, "BaseGoodsSupplyController.java"),
        os.path.join(controller_dir, "BaseBinController.java"),
    ]
    
    fixed_count = 0
    for file_path in files_to_fix:
        if fix_controller_encoding(file_path):
            fixed_count += 1
    
    print()
    print("=" * 60)
    print(f"🎉 完成！共修复 {fixed_count}/{len(files_to_fix)} 个文件".center(60))
    print("=" * 60)
    print()
    print("下一步:")
    print()
    print("  重新编译:")
    print("  mvn clean install -pl base-cloud-wms-basic,base-cloud-wms-busi-api -am -DskipTests")
    print()

if __name__ == "__main__":
    main()
