#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
字段命名风格统一化脚本
Field Naming Style Unification Script

功能:
- 统一 whNo/wh_no/WH_NO 为 warehouseCode
- 统一 goods_no/GOODS_NO 为 materialCode
- 统一 goods_name/GOODS_NAME 为 materialName
- 保持 camelCase 命名法

作者：AI Assistant
日期：2026-03-31
"""

import os
import re
import sys
import shutil
from pathlib import Path
from datetime import datetime

# ============================
# 配置区域 - 命名风格统一映射
# ============================

# 字段重命名映射 (正则表达式 -> 新名称)
RENAME_MAP = {
    # ==================== 仓库编号统一为 warehouseCode ====================
    # snake_case → camelCase
    r'\bwh_no\b': 'warehouseCode',
    r'\bgoods_no\b': 'materialCode',
    r'\bgoods_name\b': 'materialName',
    
    # CONSTANT_CASE → camelCase (在字符串和注解中保留大写)
    # r'\bWH_NO\b': 'WAREHOUSE_CODE',  # 注释中的常量保持不变
    # r'\bGOODS_NO\b': 'MATERIAL_CODE',
    # r'\bGOODS_NAME\b': 'MATERIAL_NAME',
    
    # ==================== 特殊处理：注解和 XML 中的字段名 ====================
    # MyBatis XML 和 Java 注解中的 database column 通常用 snake_case
    r'column="wh_no"': 'column="warehouse_code"',
    r'property="wh_no"': 'property="warehouseCode"',
    r'@TableField\("wh_no"\)': '@TableField("warehouse_code")',
    r'@Column\("wh_no"\)': '@Column("warehouse_code")',
    
    r'column="goods_no"': 'column="material_code"',
    r'property="goods_no"': 'property="materialCode"',
    r'@TableField\("goods_no"\)': '@TableField("material_code")',
    r'@Column\("goods_no"\)': '@Column("material_code")',
    
    r'column="goods_name"': 'column="material_name"',
    r'property="goods_name"': 'property="materialName"',
    r'@TableField\("goods_name"\)': '@TableField("material_name")',
    r'@Column\("goods_name"\)': '@Column("material_name")',
}

# 需要扫描的根目录
ROOT_DIRS = [
    'd:/项目代码/jixiwmes/rbWeb/src',
    'd:/项目代码/jixiwmes/rbWeb-vue3/src',
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms',
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/mes',
]

# 需要扫描的文件扩展名
FILE_EXTENSIONS = ['.vue', '.js', '.ts', '.java', '.xml']

# 排除目录
EXCLUDE_DIRS = ['node_modules', 'backup', 'dist', 'build', '.git', 'target', 'logs']

# 是否启用备份
ENABLE_BACKUP = True
BACKUP_ROOT = 'backup/style_unification'


# ============================
# 核心功能函数
# ============================

def should_exclude(file_path: Path) -> bool:
    """检查路径是否应该被排除"""
    path_str = str(file_path).lower()
    return any(exclude in path_str for exclude in EXCLUDE_DIRS)


def create_backup(file_path: Path) -> Path:
    """创建文件备份"""
    if not ENABLE_BACKUP:
        return None
    
    try:
        relative_path = file_path.relative_to(Path.cwd())
    except ValueError:
        relative_path = Path(file_path.anchor.replace('\\', '/').rstrip('/')) / str(file_path).replace(file_path.anchor, '').replace('\\', '/')
    
    backup_dir = Path(BACKUP_ROOT) / relative_path.parent
    backup_dir.mkdir(parents=True, exist_ok=True)
    
    backup_file = backup_dir / f"{file_path.stem}_backup_{datetime.now().strftime('%Y%m%d_%H%M%S')}{file_path.suffix}"
    shutil.copy2(file_path, backup_file)
    
    print(f"  📦 Backup: {backup_file}")
    return backup_file


def process_file(file_path: Path, dry_run: bool = False):
    """处理单个文件"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        original_content = content
        changes_made = []
        
        # 应用所有重命名规则
        for pattern, replacement in RENAME_MAP.items():
            matches = re.findall(pattern, content)
            if matches:
                match_count = len(matches)
                content = re.sub(pattern, replacement, content)
                
                original_text = re.search(pattern, original_content)
                if original_text:
                    changes_made.append(f"'{original_text.group()}' → '{replacement}' ({match_count}处)")
        
        # 如果有修改
        if changes_made:
            if dry_run:
                print(f"\n[WARN] To be modified: {file_path}")
                for change in changes_made:
                    print(f"     {change}")
            else:
                try:
                    create_backup(file_path)
                except Exception as backup_error:
                    print(f"  [WARN] Backup failed: {backup_error}, continuing...")
                
                with open(file_path, 'w', encoding='utf-8') as f:
                    f.write(content)
                print(f"\n[OK] Modified: {file_path}")
                for change in changes_made:
                    print(f"     {change}")
            
            return True
        
        return False
    
    except Exception as e:
        print(f"\n[ERROR] Failed to process {file_path}: {e}")
        return False


def scan_and_unify(dry_run: bool = False):
    """扫描并统一命名风格"""
    if sys.platform == 'win32':
        try:
            sys.stdout.reconfigure(encoding='utf-8')
        except AttributeError:
            import io
            sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
    
    print("="*80)
    print("Field Naming Style Unification Script")
    print("="*80)
    print(f"Mode: {'DRY RUN (Preview)' if dry_run else 'ACTUAL MODIFY'}")
    print(f"Backup: {'ENABLED' if ENABLE_BACKUP else 'DISABLED'}")
    print("="*80)
    
    total_files = 0
    modified_files = 0
    total_changes = 0
    
    for root_dir in ROOT_DIRS:
        root_path = Path(root_dir)
        if not root_path.exists():
            print(f"\n[WARN] Directory not found: {root_path}")
            continue
        
        print(f"\n[INFO] Scanning: {root_dir}")
        print("-" * 80)
        
        dir_files = 0
        dir_modified = 0
        
        for file_path in root_path.rglob('*'):
            if file_path.suffix not in FILE_EXTENSIONS:
                continue
            
            if should_exclude(file_path):
                continue
            
            total_files += 1
            dir_files += 1
            
            if process_file(file_path, dry_run):
                modified_files += 1
                dir_modified += 1
                total_changes += 1
        
        print(f"Scanned: {dir_files} files, Modified: {dir_modified} files")
    
    print("\n" + "="*80)
    print("Statistics Summary")
    print("="*80)
    print(f"Total files scanned: {total_files}")
    print(f"Files modified: {modified_files}")
    print(f"Total changes: {total_changes}")
    print("="*80)
    
    if not dry_run and modified_files > 0:
        print("\n[SUCCESS] Style unification completed!")
        if ENABLE_BACKUP:
            print(f"Backup location: {BACKUP_ROOT}/")
    elif dry_run:
        print("\n[INFO] Above is preview result.")
        print("Run without --dry-run to apply changes.")


def main():
    import argparse
    
    parser = argparse.ArgumentParser(description='Field Naming Style Unification Tool')
    parser.add_argument('--dry-run', action='store_true', help='Preview mode')
    parser.add_argument('--no-backup', action='store_true', help='Disable backup')
    
    args = parser.parse_args()
    
    global ENABLE_BACKUP
    if args.no_backup:
        ENABLE_BACKUP = False
    
    scan_and_unify(dry_run=args.dry_run)


if __name__ == '__main__':
    main()
