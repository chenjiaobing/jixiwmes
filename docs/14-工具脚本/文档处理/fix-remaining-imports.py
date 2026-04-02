#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修正剩余的 import 路径问题
使用 Python 避免 PowerShell 编码问题
"""

import os

BASE_PATH = r"d:\项目代码\jixiwmes\java\base-boot-base\base-boot-base-core\src\main\java"

# 定义替换规则
REPLACEMENTS = {
    'com.base.common.utils.http.HttpUtils': 'com.base.common.util.HttpUtils',
    'com.base.common.utils.DateUtils': 'com.base.common.util.DateUtils',
    'com.base.common.utils.StringUtils': 'com.base.common.util.StringUtils',
    'com.base.common.utils.file.FileUtils': 'com.base.common.util.FileUtils',
    'com.base.common.utils.ip.IpUtils': 'com.base.common.util.IPUtils',
}

def fix_imports():
    """批量修正 import"""
    fixed_count = 0
    modified_files = []
    
    print("=" * 60)
    print("批量修正 import 路径")
    print("=" * 60)
    print()
    
    for root, dirs, files in os.walk(BASE_PATH):
        for file in files:
            if file.endswith('.java'):
                file_path = os.path.join(root, file)
                
                try:
                    with open(file_path, 'r', encoding='utf-8') as f:
                        content = f.read()
                    
                    modified = False
                    for old, new in REPLACEMENTS.items():
                        if old in content:
                            content = content.replace(old, new)
                            modified = True
                    
                    if modified:
                        with open(file_path, 'w', encoding='utf-8') as f:
                            f.write(content)
                        
                        modified_files.append(file)
                        fixed_count += 1
                        print(f"  ✓ {file}")
                
                except Exception as e:
                    print(f"  ✗ 错误：{file} - {e}")
    
    print()
    print("=" * 60)
    print(f"修正完成！共修改 {fixed_count} 个文件")
    print("=" * 60)
    print()
    print("已修改的文件:")
    for f in modified_files:
        print(f"  - {f}")
    print()

if __name__ == '__main__':
    fix_imports()
