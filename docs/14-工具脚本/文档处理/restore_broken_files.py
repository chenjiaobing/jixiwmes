#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复被错误修改的 Java 文件
Fix incorrectly modified Java files

问题：字段标准化替换时，某些文件末尾被错误添加了重复的 package 和 class 声明
解决方案：从备份恢复这些文件
"""

import os
import shutil
from pathlib import Path
from datetime import datetime

# 需要恢复的文件列表 (相对于项目根目录)
BROKEN_FILES = [
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/service/ISupplierRiskService.java",
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/mapper/SupplierRiskMapper.java",
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/entity/SupplierRiskWarning.java",
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/entity/SupplierRiskAssessment.java",
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/service/impl/SupplierRiskServiceImpl.java",
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/entity/SupplierRiskIndicator.java",
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/controller/SupplierRiskController.java",
]

BACKUP_ROOT = Path("backup/complete_field_standardization")
PROJECT_ROOT = Path.cwd()


def restore_file(relative_path: str):
    """从备份恢复单个文件"""
    backup_path = BACKUP_ROOT / relative_path
    original_path = PROJECT_ROOT / relative_path
    
    if not backup_path.exists():
        print(f"[ERROR] Backup not found: {backup_path}")
        return False
    
    if not original_path.exists():
        print(f"[ERROR] Original file not found: {original_path}")
        return False
    
    # 读取备份文件
    with open(backup_path, 'r', encoding='utf-8') as f:
        backup_content = f.read()
    
    # 读取当前文件
    with open(original_path, 'r', encoding='utf-8') as f:
        current_content = f.read()
    
    # 检查是否真的有问题
    lines = current_content.split('\n')
    has_duplicate_package = any('package com.base.modules.wms.report' in line for line in lines[60:])
    
    if not has_duplicate_package:
        print(f"[INFO] File looks OK, skipping: {relative_path}")
        return True
    
    # 恢复备份
    try:
        with open(original_path, 'w', encoding='utf-8') as f:
            f.write(backup_content)
        print(f"[OK] Restored: {relative_path}")
        return True
    except Exception as e:
        print(f"[ERROR] Failed to restore {relative_path}: {e}")
        return False


def main():
    """主函数"""
    print("="*80)
    print("Restoring Broken Java Files")
    print("="*80)
    print(f"Time: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print("="*80)
    
    restored_count = 0
    failed_count = 0
    
    for relative_path in BROKEN_FILES:
        print(f"\nProcessing: {relative_path}")
        if restore_file(relative_path):
            restored_count += 1
        else:
            failed_count += 1
    
    print("\n" + "="*80)
    print("Summary")
    print("="*80)
    print(f"Total files: {len(BROKEN_FILES)}")
    print(f"Restored: {restored_count}")
    print(f"Failed: {failed_count}")
    print("="*80)
    
    if failed_count == 0:
        print("\n[SUCCESS] All files restored successfully!")
    else:
        print(f"\n[WARNING] {failed_count} files failed to restore")
    
    return failed_count == 0


if __name__ == '__main__':
    import sys
    success = main()
    sys.exit(0 if success else 1)
