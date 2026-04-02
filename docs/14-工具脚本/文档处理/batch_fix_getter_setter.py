#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
批量修复所有字段标准化后的 getter/setter 调用
"""

import re
from pathlib import Path

# 字段名映射 (旧 -> 新)
FIELD_MAPPINGS = {
    'suplyCode': 'supplierCode',
    'suplyName': 'supplierName',
    'goodsNo': 'materialCode',
    'goodsName': 'materialName',
}

def fix_java_file(file_path):
    """修复单个 Java 文件中的 getter/setter 调用"""
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    modified = False
    
    # 替换 getter 和 setter
    for old_field, new_field in FIELD_MAPPINGS.items():
        # Getter: getSupplierCode() -> getSupplierCode()
        old_getter = f'get{old_field[0].upper()}{old_field[1:]}()'
        new_getter = f'get{new_field[0].upper()}{new_field[1:]}()'
        
        if old_getter in content:
            content = content.replace(old_getter, new_getter)
            print(f"  [OK] {old_getter} -> {new_getter}")
            modified = True
        
        # Setter: setSupplierCode() -> setSupplierCode()
        old_setter = f'set{old_field[0].upper()}{old_field[1:]}('
        new_setter = f'set{new_field[0].upper()}{new_field[1:]}('
        
        if old_setter in content:
            content = content.replace(old_setter, new_setter)
            print(f"  [OK] {old_setter} -> {new_setter}")
            modified = True
    
    if modified:
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(content)
        return True
    return False

def main():
    print("="*80)
    print("Batch Fix Getter/Setter After Field Standardization")
    print("="*80)
    
    # 需要扫描的目录
    target_dirs = [
        Path("java/base-boot-module-system/src/main/java/com/base/modules"),
    ]
    
    fixed_count = 0
    total_files = 0
    
    for target_dir in target_dirs:
        if not target_dir.exists():
            continue
        
        print(f"\nScanning: {target_dir}")
        
        # 查找所有 Java 文件
        for java_file in target_dir.rglob("*.java"):
            total_files += 1
            try:
                if fix_java_file(java_file):
                    fixed_count += 1
            except Exception as e:
                print(f"  [ERROR] Failed to process {java_file}: {e}")
    
    print("\n" + "="*80)
    print(f"Total files scanned: {total_files}")
    print(f"Files fixed: {fixed_count}")
    print("="*80)

if __name__ == '__main__':
    main()
