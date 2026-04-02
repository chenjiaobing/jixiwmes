#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
WMS 工具类包路径替换脚本
"""

import os

def replace_in_file(file_path, old_pattern, new_pattern):
    """替换文件中的包路径"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        if old_pattern in content:
            new_content = content.replace(old_pattern, new_pattern)
            
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(new_content)
            
            return True
        return False
    except Exception as e:
        print(f"  ✗ 处理失败 {file_path}: {str(e)}")
        return False

def main():
    print("=" * 60)
    print("WMS 工具类包路径替换".center(60))
    print("=" * 60)
    print()
    
    util_path = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util"
    
    old_package = "com.base.modules.wms"
    new_package = "com.base.boot.basecloud.wms.basic"
    
    print(f"[处理中] 替换 util 目录下的包路径...")
    print(f"  源：{old_package}")
    print(f"  目标：{new_package}")
    print()
    
    total_files = 0
    modified_files = 0
    
    for root, dirs, files in os.walk(util_path):
        for file in files:
            if file.endswith('.java'):
                total_files += 1
                file_path = os.path.join(root, file)
                
                if replace_in_file(file_path, old_package, new_package):
                    modified_files += 1
    
    print()
    print(f"✓ 工具类包路径修改完成！")
    print(f"  总文件数：{total_files}")
    print(f"  已修改：{modified_files}")
    print()
    print("=" * 60)

if __name__ == "__main__":
    main()
