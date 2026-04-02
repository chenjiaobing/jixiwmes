#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
全量字段标准化一次性修复脚本
Complete Field Standardization One-Time Fix Script

功能:
- 一次性替换所有不规范的字段名
- 覆盖前后端所有代码
- 自动备份修改的文件
- 生成详细报告

作者：AI Assistant
日期：2026-03-31
"""

import os
import re
import sys
import shutil
from pathlib import Path
from datetime import datetime
from typing import Dict, List, Tuple

# ============================
# 配置区域 - 完整替换规则
# ============================

# 字段重命名映射表 (正则表达式 -> 新名称)
RENAME_MAP = {
    # ==================== 供应商字段 ====================
    r'\bsuplyCode\b': 'supplierCode',
    r'\bsuplyName\b': 'supplierName',
    
    # ==================== 物料字段 ====================
    r'\bgoodsNo\b': 'materialCode',
    r'\bgoodsName\b': 'materialName',
    
    # ==================== 工厂字段 ====================
    r'\bwerks\b': 'factory',
    
    # ==================== 仓库字段 ====================
    r'\bwh_no\b': 'warehouseCode',
    r'\bwhNo\b': 'warehouseCode',
    
    # ==================== XML 和注解特殊处理 ====================
    # MyBatis XML 中的 column 属性
    r'column="suplyCode"': 'column="supplier_code"',
    r'column="suplyName"': 'column="supplier_name"',
    r'column="goodsNo"': 'column="material_code"',
    r'column="goodsName"': 'column="material_name"',
    r'column="werks"': 'column="factory"',
    r'column="wh_no"': 'column="warehouse_code"',
    
    # property 属性
    r'property="suplyCode"': 'property="supplierCode"',
    r'property="suplyName"': 'property="supplierName"',
    r'property="goodsNo"': 'property="materialCode"',
    r'property="goodsName"': 'property="materialName"',
    r'property="werks"': 'property="factory"',
    r'property="wh_no"': 'property="warehouseCode"',
    
    # Java 注解
    r'@TableField\("suplyCode"\)': '@TableField("supplier_code")',
    r'@TableField\("suplyName"\)': '@TableField("supplier_name")',
    r'@TableField\("goodsNo"\)': '@TableField("material_code")',
    r'@TableField\("goodsName"\)': '@TableField("material_name")',
    r'@TableField\("werks"\)': '@TableField("factory")',
    r'@TableField\("wh_no"\)': '@TableField("warehouse_code")',
    
    r'@Column\("suplyCode"\)': '@Column("supplier_code")',
    r'@Column\("suplyName"\)': '@Column("supplier_name")',
    r'@Column\("goodsNo"\)': '@Column("material_code")',
    r'@Column\("goodsName"\)': '@Column("material_name")',
    r'@Column\("werks"\)': '@Column("factory")',
    r'@Column\("wh_no"\)': '@Column("warehouse_code")',
}

# 需要扫描的根目录 (使用绝对路径)
ROOT_DIRS = [
    # 前端 Vue2
    'd:/项目代码/jixiwmes/rbWeb/src',
    
    # 前端 Vue3
    'd:/项目代码/jixiwmes/rbWeb-vue3/src',
    
    # 后端 Java
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms',
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/mes',
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/base',
]

# 需要扫描的文件扩展名
FILE_EXTENSIONS = ['.vue', '.js', '.ts', '.java', '.xml']

# 需要排除的目录
EXCLUDE_DIRS = ['node_modules', 'backup', 'dist', 'build', '.git', 'target', 'logs']

# 是否启用备份
ENABLE_BACKUP = True

# 备份根目录
BACKUP_ROOT = 'backup/complete_field_standardization'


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
        # 尝试获取相对于当前工作目录的路径
        relative_path = file_path.relative_to(Path.cwd())
    except ValueError:
        # 如果不在当前工作目录下，使用相对路径的最后一部分
        relative_path = Path(file_path.anchor.replace('\\', '/').rstrip('/')) / str(file_path).replace(file_path.anchor, '').replace('\\', '/')
    
    backup_dir = Path(BACKUP_ROOT) / relative_path.parent
    backup_dir.mkdir(parents=True, exist_ok=True)
    
    # 复制文件
    backup_file = backup_dir / f"{file_path.stem}_backup_{datetime.now().strftime('%Y%m%d_%H%M%S')}{file_path.suffix}"
    shutil.copy2(file_path, backup_file)
    
    print(f"  📦 Backup: {backup_file}")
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


def scan_and_replace_all(dry_run: bool = False):
    """
    扫描并执行全量替换
    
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
    print("Complete Field Standardization One-Time Fix Script")
    print("="*80)
    print(f"Mode: {'DRY RUN (Preview)' if dry_run else 'ACTUAL MODIFY'}")
    print(f"Backup: {'ENABLED' if ENABLE_BACKUP else 'DISABLED'}")
    print(f"Rules: {len(RENAME_MAP)} replacement rules")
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
        
        dir_files = 0
        dir_modified = 0
        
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
            dir_files += 1
            
            is_modified, changes = process_file(file_path, dry_run)
            
            if is_modified:
                modified_files.append((file_path, changes))
                dir_modified += 1
                total_changes += len(changes)
        
        print(f"\nSubtotal: Scanned {dir_files} files, Modified {dir_modified} files")
    
    # 汇总统计
    print("\n" + "="*80)
    print("Statistics Summary")
    print("="*80)
    print(f"Total files scanned: {total_files}")
    print(f"Files to modify: {len(modified_files)}")
    print(f"Total changes: {total_changes}")
    print("="*80)
    
    if not dry_run and modified_files:
        print("\n[SUCCESS] Complete field standardization completed!")
        if ENABLE_BACKUP:
            print(f"Backup location: {BACKUP_ROOT}/")
        
        # 生成详细报告
        generate_final_report(modified_files)
    elif dry_run:
        print("\n[INFO] Above is preview result, no files were actually modified.")
        print("Run without --dry-run to apply all changes.")


def generate_final_report(modified_files: List[Tuple[Path, List[str]]]):
    """生成最终的修复报告"""
    report_file = Path("COMPLETE_FIELD_STANDARDIZATION_FINAL_REPORT.md")
    
    with open(report_file, 'w', encoding='utf-8') as f:
        f.write("# 全量字段标准化最终修复报告\n\n")
        f.write(f"**生成时间**: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
        f.write(f"**执行策略**: 方案 A - 一次性全面修复\n")
        f.write(f"**总修改文件数**: {len(modified_files)}\n\n")
        
        # 统计汇总
        f.write("## 📊 统计汇总\n\n")
        
        total_changes = sum(len(changes) for _, changes in modified_files)
        f.write(f"- **总修改文件数**: {len(modified_files)}\n")
        f.write(f"- **总修改点数**: {total_changes}\n")
        f.write(f"- **备份文件数**: {len(modified_files)}\n\n")
        
        # 按替换规则分类统计
        f.write("### 按替换规则统计\n\n")
        rule_stats = defaultdict(int)
        for _, changes in modified_files:
            for change in changes:
                # 提取旧字段名
                match = re.search(r"'([^']+)' →", change)
                if match:
                    old_field = match.group(1)
                    rule_stats[old_field] += 1
        
        f.write("| 旧字段 | 新字段 | 修改次数 |\n")
        f.write("|--------|--------|----------|\n")
        for old_field, count in sorted(rule_stats.items(), key=lambda x: x[1], reverse=True):
            new_field = RENAME_MAP.get(f'\\b{old_field}\\b', 'N/A')
            if new_field == 'N/A':
                # 尝试从其他格式获取
                for pattern, replacement in RENAME_MAP.items():
                    if old_field in pattern:
                        new_field = replacement
                        break
            f.write(f"| {old_field} | {new_field} | {count} |\n")
        f.write("\n")
        
        # 按模块分类
        f.write("### 按功能模块统计\n\n")
        module_stats = defaultdict(lambda: {'files': set(), 'changes': 0})
        
        for file_path, changes in modified_files:
            module_name = extract_module_name(file_path)
            module_stats[module_name]['files'].add(str(file_path))
            module_stats[module_name]['changes'] += len(changes)
        
        f.write("| 模块名 | 文件数 | 修改点数 |\n")
        f.write("|--------|--------|---------|\n")
        for module_name, stats in sorted(module_stats.items(), key=lambda x: x[1]['changes'], reverse=True):
            f.write(f"| {module_name} | {len(stats['files'])} | {stats['changes']} |\n")
        f.write("\n")
        
        # 详细清单
        f.write("## 📋 详细修改清单\n\n")
        f.write("### 高优先级模块 (修改 > 50 处)\n\n")
        
        high_priority = [(m, s) for m, s in module_stats.items() if s['changes'] > 50]
        for module_name, stats in sorted(high_priority, key=lambda x: x[1]['changes'], reverse=True):
            f.write(f"#### {module_name} 模块 ⭐⭐⭐⭐⭐\n\n")
            f.write(f"- 文件数：{len(stats['files'])}\n")
            f.write(f"- 修改点数：{stats['changes']}\n\n")
            
            # 列出该模块的前 10 个文件
            module_files = [(fp, ch) for fp, ch in modified_files if extract_module_name(fp) == module_name]
            for file_path, changes in sorted(module_files, key=lambda x: len(x[1]), reverse=True)[:10]:
                try:
                    rel_path = file_path.relative_to(Path.cwd())
                except:
                    rel_path = file_path
                
                f.write(f"- `{rel_path}` ({len(changes)} 处)\n")
            if len(module_files) > 10:
                f.write(f"... 还有 {len(module_files) - 10} 个文件\n")
            f.write("\n")
        
        # 后续步骤
        f.write("## ✅ 后续步骤\n\n")
        f.write("### 立即执行 ⭐⭐⭐⭐⭐\n\n")
        f.write("1. **编译验证**\n")
        f.write("   ```bash\n")
        f.write("   cd d:/项目代码/jixiwmes/java\n")
        f.write("   mvn clean compile -DskipTests\n")
        f.write("   ```\n\n")
        
        f.write("2. **前端构建**\n")
        f.write("   ```bash\n")
        f.write("   cd d:/项目代码/jixiwmes/rbWeb\n")
        f.write("   npm run build\n")
        f.write("   \n")
        f.write("   cd d:/项目代码/jixiwmes/rbWeb-vue3\n")
        f.write("   npm run build\n")
        f.write("   ```\n\n")
        
        f.write("3. **快速功能测试**\n")
        f.write("   - 打开应用首页\n")
        f.write("   - 测试关键业务流程\n")
        f.write("   - 检查页面数据展示\n\n")
        
        f.write("### 明天执行 ⭐⭐⭐⭐\n\n")
        f.write("4. **端到端测试**\n")
        f.write("   - 采购管理流程\n")
        f.write("   - 收货管理流程\n")
        f.write("   - 库存管理流程\n")
        f.write("   - 发货管理流程\n\n")
        
        f.write("### 本周内执行 ⭐⭐⭐\n\n")
        f.write("5. **数据库脚本执行** (可选)\n")
        f.write("   - 在测试环境执行 V20260331__fix_field_naming_full.sql\n")
        f.write("   - 验证数据完整性\n")
        f.write("   - 更新索引和约束\n\n")
        
        f.write("6. **完整回归测试**\n")
        f.write("   - 所有业务模块\n")
        f.write("   - 所有报表功能\n")
        f.write("   - 所有接口调用\n\n")
        
        f.write("---\n")
        f.write("**全量字段标准化最终修复报告生成完成**\n")
    
    print(f"\n[REPORT] Final report generated: {report_file.absolute()}")


def extract_module_name(file_path: Path) -> str:
    """从文件路径提取模块名"""
    path_str = str(file_path)
    
    patterns = [
        r'/wms/([^/]+)/',
        r'/mes/([^/]+)/',
        r'/base/([^/]+)/',
        r'/views/([^/]+)/',
    ]
    
    for pattern in patterns:
        match = re.search(pattern, path_str)
        if match:
            return match.group(1)
    
    parts = path_str.split(os.sep)
    for i, part in enumerate(parts):
        if part in ['wms', 'mes', 'base', 'views']:
            if i + 1 < len(parts):
                return parts[i + 1]
    
    return 'unknown'


def main():
    """主函数"""
    import argparse
    
    parser = argparse.ArgumentParser(description='Complete Field Standardization Tool')
    parser.add_argument('--dry-run', action='store_true', help='Preview mode, do not modify files')
    parser.add_argument('--no-backup', action='store_true', help='Disable backup')
    
    args = parser.parse_args()
    
    if args.no_backup:
        global ENABLE_BACKUP
        ENABLE_BACKUP = False
    
    # 开始执行
    scan_and_replace_all(dry_run=args.dry_run)


if __name__ == '__main__':
    from collections import defaultdict
    main()
