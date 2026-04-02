#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
批量替换 org.jeecg 包路径为 com.base
使用 Python 避免 PowerShell 编码问题
"""

import os
import re

BASE_PATH = r"d:\项目代码\jixiwmes\java\base-boot-base\base-boot-base-core\src\main\java"

# 定义替换规则
REPLACEMENTS = {
    'org.jeecg.common.system.vo': 'com.base.common.system.vo',
    'org.jeecg.common.util': 'com.base.common.util',
    'org.jeecg.common.system.util': 'com.base.common.system.util',
    'org.jeecg.modules.base.mapper': 'com.base.common.system.base.mapper',
    'org.jeecg.modules.base.entity': 'com.base.common.system.base.entity',
    'org.jeecg.modules.base.service': 'com.base.common.system.base.service',
    'org.jeecg.modules.base.service.impl': 'com.base.common.system.base.service.impl',
}

def replace_in_file(file_path):
    """在文件中执行替换"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        modified = False
        for old_pattern, new_pattern in REPLACEMENTS.items():
            if old_pattern in content:
                content = content.replace(old_pattern, new_pattern)
                modified = True
        
        if modified:
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(content)
            return True
        return False
    except Exception as e:
        print(f"  ✗ 错误：{e}")
        return False

def main():
    print("=" * 60)
    print("批量替换 org.jeecg 导入为 com.base")
    print("=" * 60)
    print()
    
    total_files = 0
    modified_files = 0
    
    # 遍历所有 Java 文件
    for root, dirs, files in os.walk(BASE_PATH):
        for file in files:
            if file.endswith('.java'):
                total_files += 1
                file_path = os.path.join(root, file)
                
                if replace_in_file(file_path):
                    modified_files += 1
                    print(f"  ✓ {file}")
    
    print()
    print("=" * 60)
    print("批量替换完成!")
    print("=" * 60)
    print()
    print("统计:")
    print(f"  扫描文件总数：{total_files}")
    print(f"  修改文件数：{modified_files}")
    print()

if __name__ == '__main__':
    main()
