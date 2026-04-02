#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
替换 API 模块中的包路径
"""

import os

def replace_in_file(file_path, old_patterns, new_pattern):
    """替换文件中的多个包路径模式"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        modified = False
        for old_pattern in old_patterns:
            if old_pattern in content:
                content = content.replace(old_pattern, new_pattern)
                modified = True
        
        if modified:
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(content)
            return True
        return False
    except Exception as e:
        print(f"  ✗ 处理失败 {file_path}: {str(e)}")
        return False

def main():
    print("=" * 60)
    print("替换 API 模块包路径".center(60))
    print("=" * 60)
    print()
    
    api_entity = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-busi-api\src\main\java\com\base\boot\basecloud\wms\busi\entity"
    
    # 需要替换的旧包路径模式
    old_patterns = [
        'package com.base.boot.basecloud.wms.inbound.entity;',
        'package com.base.boot.basecloud.wms.outbound.entity;',
        'package com.base.boot.basecloud.wms.inventory.entity;'
    ]
    
    new_pattern = 'package com.base.boot.basecloud.wms.busi.entity;'
    
    print(f"[处理中] 替换 Entity 类的包路径...")
    print()
    
    total_files = 0
    modified_files = 0
    
    for root, dirs, files in os.walk(api_entity):
        for file in files:
            if file.endswith('.java'):
                total_files += 1
                file_path = os.path.join(root, file)
                
                if replace_in_file(file_path, old_patterns, new_pattern):
                    modified_files += 1
                    print(f"  ✓ 修改：{file}")
    
    print()
    print("=" * 60)
    print(f"🎉 包路径替换完成！".center(60))
    print(f"  总文件数：{total_files}".center(60))
    print(f"  已修改：{modified_files}".center(60))
    print("=" * 60)
    print()
    print("下一步操作:")
    print()
    print("  安装 API 模块到本地 Maven 仓库:")
    print("  mvn clean install -pl base-cloud-wms-busi-api -am -DskipTests")
    print()

if __name__ == "__main__":
    main()
