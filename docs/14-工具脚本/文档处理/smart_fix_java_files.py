#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
智能恢复被损坏的 Java 文件
Smart restore of corrupted Java files
"""

import re
from pathlib import Path

BROKEN_FILES = [
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/service/ISupplierRiskService.java",
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/mapper/SupplierRiskMapper.java",
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/entity/SupplierRiskWarning.java",
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/entity/SupplierRiskAssessment.java",
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/service/impl/SupplierRiskServiceImpl.java",
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/entity/SupplierRiskIndicator.java",
]

def smart_fix_file(file_path):
    """智能修复文件"""
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    lines = content.split('\n')
    
    # 查找重复的 package 声明开始位置
    duplicate_start = -1
    for i in range(len(lines) - 1, max(0, len(lines) - 20), -1):
        if 'package com.base.modules.wms.report' in lines[i]:
            duplicate_start = i
            break
    
    if duplicate_start > 0:
        # 找到前面的 } 
        closing_brace_pos = -1
        for i in range(duplicate_start - 1, max(0, duplicate_start - 10), -1):
            if lines[i].strip() == '}':
                closing_brace_pos = i
                break
        
        if closing_brace_pos > 0:
            # 保留到第一个 } 为止的内容
            fixed_content = '\n'.join(lines[:closing_brace_pos + 1])
            
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(fixed_content)
            
            print(f"[OK] Fixed: {file_path}")
            return True
    
    # 检查是否缺少结尾的 }
    if not content.strip().endswith('}'):
        # 添加缺少的 }
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(content.rstrip() + '\n}\n')
        
        print(f"[OK] Added closing brace: {file_path}")
        return True
    
    print(f"[INFO] No fix needed: {file_path}")
    return True

def main():
    print("="*80)
    print("Smart Fix for Corrupted Java Files")
    print("="*80)
    
    success_count = 0
    for file_path in BROKEN_FILES:
        full_path = Path(file_path)
        if full_path.exists():
            if smart_fix_file(full_path):
                success_count += 1
        else:
            print(f"[ERROR] File not found: {full_path}")
    
    print(f"\n[COMPLETE] Fixed {success_count}/{len(BROKEN_FILES)} files!")

if __name__ == '__main__':
    main()
