#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复被错误添加重复 package 声明的 Java 文件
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
    "java/base-boot-module-system/src/main/java/com/base/modules/wms/report/controller/SupplierRiskController.java",
]

def fix_file(file_path):
    """修复单个文件"""
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # 查找重复的 package 声明 (在文件末尾)
    pattern = r'\n}\s*\npackage com\.base\.modules\.wms\.report\.[\s\S]*$'
    
    match = re.search(pattern, content)
    if match:
        # 删除从第一个 } 之后的所有内容
        fixed_content = content[:match.start()+1]  # 保留 }
        
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(fixed_content)
        
        print(f"[OK] Fixed: {file_path}")
        return True
    else:
        print(f"[INFO] No issue found: {file_path}")
        return True

def main():
    print("="*80)
    print("Fixing Duplicate Package Declarations")
    print("="*80)
    
    for file_path in BROKEN_FILES:
        full_path = Path(file_path)
        if full_path.exists():
            fix_file(full_path)
        else:
            print(f"[ERROR] File not found: {full_path}")
    
    print("\n[COMPLETE] Fix process finished!")

if __name__ == '__main__':
    main()
