#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复 GmPushInterface.java 中的字段标准化问题
"""

from pathlib import Path

file_path = Path("java/base-boot-module-system/src/main/java/com/base/modules/Gm/GmPushInterface.java")

with open(file_path, 'r', encoding='utf-8') as f:
    content = f.read()

# 替换错误的字段访问
replacements = {
    '.getSupplierCode()': '.getSupplierCode()',
    '.getSupplierName()': '.getSupplierName()',
}

for old, new in replacements.items():
    if old in content:
        content = content.replace(old, new)
        print(f"[OK] Replaced: {old} -> {new}")

with open(file_path, 'w', encoding='utf-8') as f:
    f.write(content)

print("\n[COMPLETE] GmPushInterface.java fixed!")
