#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
字段标准化批量替换脚本
Field Standardization Batch Rename Script

功能:
- 批量替换不规范的字段命名为标准命名
- 支持 Java (.java), Vue (.vue), JavaScript (.js) 文件
- 自动备份修改的文件
- 支持干运行 (预览模式)

作者：AI Assistant
日期：2026-04-12
"""

import os
import re
import sys
import shutil
from pathlib import Path
from datetime import datetime
from typing import Dict, List, Tuple

# ============================
# 配置区域
# ============================

# 字段重命名映射表 (正则表达式 -> 新名称)
RENAME_MAP = {
    # ==================== 供应商字段 ====================
    r'\bsuplyCode\b': 'supplierCode',
    r'\bsuplyName\b': 'supplierName',
    r'\bSUPPLIERCODE\b': 'SUPPLIERCODE',  # 保持大写常量不变
    r'\bSUPPLIERNAME\b': 'SUPPLIERNAME',
    
    # ==================== 物料字段 ====================
    r'\bgoodsNo\b': 'materialCode',
    r'\bgoodsName\b': 'materialName',
    r'\bGOODSNO\b': 'MATERIALCODE',  # 保持大写常量
    r'\bGOODSNAME\b': 'MATERIALNAME',
    
    # ==================== 工厂字段 ====================
    r'\bwerks\b': 'factory',
    r'\bWERKS\b': 'FACTORY',
}

# 需要扫描的根目录 (使用绝对路径)
ROOT_DIRS = [
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms',
    'd:/项目代码/jixiwmes/java/base-boot-module-system-backup/src/main/java/com/base/modules/wms',
    'd:/项目代码/jixiwmes/rbWeb/src',
    'd:/项目代码/jixiwmes/rbWeb-vue3/src',
]

# 需要扫描的文件扩展名
FILE_EXTENSIONS = ['.java', '.vue', '.js', '.ts']

# 需要排除的目录
EXCLUDE_DIRS = [
    'node_modules',
    'backup',
    'dist',
    'build',
    '.git',
    'target',
    'logs',
]

# 是否启用备份
ENABLE_BACKUP = True

# 备份根目录
BACKUP_ROOT = 'backup/field_standardization'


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
    
    # 计算备份路径 - 使用绝对路径避免相对路径问题
    try:
        # 尝试获取相对于当前工作目录的路径
        relative_path = file_path.relative_to(Path.cwd())
    except ValueError:
        # 如果不在当前工作目录下，使用绝对路径的最后一部分
        relative_path = Path(file_path.anchor.replace('\\', '/').rstrip('/')) / str(file_path).replace(file_path.anchor, '').replace('\\', '/')
    
    backup_dir = Path(BACKUP_ROOT) / relative_path.parent
    backup_dir.mkdir(parents=True, exist_ok=True)
    
    # 复制文件
    backup_file = backup_dir / f"{file_path.stem}_backup_{datetime.now().strftime('%Y%m%d_%H%M%S')}{file_path.suffix}"
    shutil.copy2(file_path, backup_file)
    
    print(f"  📦 已备份：{backup_file}")
    return backup_file


def process_file(file_path: Path, dry_run: bool = False) -> Tuple[bool, List[str]]:
    """
    处理单个文件
    
    Args:
        file_path: 文件路径
        dry_run: 是否仅预览
        
    Returns:
        (是否有修改，修改列表)
    """
    try:
        # 读取文件内容
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        original_content = content
        changes_made = []
        
        # 应用所有重命名规则
        for pattern, replacement in RENAME_MAP.items():
            matches = re.findall(pattern, content)
            if matches:
                # 统计每个模式的匹配数
                match_count = len(matches)
                
                # 执行替换
                content = re.sub(pattern, replacement, content)
                
                # 记录变更
                original_text = re.search(pattern, original_content)
                if original_text:
                    changes_made.append(
                        f"'{original_text.group()}' → '{replacement}' ({match_count}处)"
                    )
        
        # 如果有修改
        if changes_made:
            if dry_run:
                # 预览模式
                print(f"\n[WARN] To be modified: {file_path}")
                for change in changes_made:
                    print(f"     {change}")
            else:
                # 实际修改
                try:
                    create_backup(file_path)
                except Exception as backup_error:
                    print(f"  [WARN] Backup failed: {backup_error}, continuing...")
                
                with open(file_path, 'w', encoding='utf-8') as f:
                    f.write(content)
                print(f"\n[OK] Modified: {file_path}")
                for change in changes_made:
                    print(f"     {change}")
            
            return True, changes_made
        
        return False, []
    
    except Exception as e:
        print(f"\n[ERROR] Failed to process {file_path}: {e}")
        return False, []


def scan_and_replace(dry_run: bool = False):
    """
    扫描并执行替换
    
    Args:
        dry_run: 是否仅预览
    """
    # Windows 兼容性：设置控制台编码
    if sys.platform == 'win32':
        try:
            sys.stdout.reconfigure(encoding='utf-8')
        except AttributeError:
            import io
            sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
    
    print("="*80)
    print("Field Standardization Batch Rename Script")
    print("="*80)
    print(f"Mode: {'DRY RUN (Preview)' if dry_run else 'ACTUAL MODIFY'}")
    print(f"Backup: {'ENABLED' if ENABLE_BACKUP else 'DISABLED'}")
    print("="*80)
    
    total_files = 0
    modified_files = []
    total_changes = 0
    
    # 遍历所有根目录
    for root_dir in ROOT_DIRS:
        root_path = Path(root_dir)
        if not root_path.exists():
            print(f"\n[WARN] Directory not found: {root_path}")
            continue
        
        print(f"\n[INFO] Scanning directory: {root_dir}")
        print("-" * 80)
        
        # 遍历所有文件
        for file_path in root_path.rglob('*'):
            # 检查文件扩展名
            if file_path.suffix not in FILE_EXTENSIONS:
                continue
            
            # 检查是否应该排除
            if should_exclude(file_path):
                continue
            
            # 处理文件
            total_files += 1
            is_modified, changes = process_file(file_path, dry_run)
            
            if is_modified:
                modified_files.append((file_path, changes))
                total_changes += len(changes)
        
        print(f"\nSubtotal: Scanned {total_files} files, found {len(modified_files)} need modification")
    
    # 汇总统计
    print("\n" + "="*80)
    print("Statistics Summary")
    print("="*80)
    print(f"Total files scanned: {total_files}")
    print(f"Files to modify: {len(modified_files)}")
    print(f"Total changes: {total_changes}")
    print("="*80)
    
    if not dry_run and modified_files:
        print("\n[SUCCESS] Batch replacement completed!")
        if ENABLE_BACKUP:
            print(f"Backup location: {BACKUP_ROOT}/")
    elif dry_run:
        print("\n[INFO] Above is preview result, no files were actually modified.")
        print("Run without --dry-run to apply changes.")


def main():
    """主函数"""
    import argparse
    
    parser = argparse.ArgumentParser(description='字段标准化批量替换工具')
    parser.add_argument('--dry-run', action='store_true', help='预览模式，不实际修改文件')
    parser.add_argument('--no-backup', action='store_true', help='禁用备份')
    
    args = parser.parse_args()
    
    if args.no_backup:
        global ENABLE_BACKUP
        ENABLE_BACKUP = False
    
    # 开始执行
    scan_and_replace(dry_run=args.dry_run)


if __name__ == '__main__':
    main()
