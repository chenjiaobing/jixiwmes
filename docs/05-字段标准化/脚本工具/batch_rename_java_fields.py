#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
后端 Java 代码字段标准化批量替换脚本
Backend Java Code Field Standardization Script

功能:
- 批量替换 Java Entity/Mapper/Service/Controller 中的字段名
- 支持 @TableField、@Column、@Result 等注解
- 自动备份修改的文件
- 生成替换报告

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
# 配置区域
# ============================

# 字段重命名映射表 (正则表达式 -> 新名称)
RENAME_MAP = {
    # ==================== 供应商字段 ====================
    # 变量名和属性名
    r'\bsuplyCode\b': 'supplierCode',
    r'\bsuplyName\b': 'supplierName',
    
    # XML 和注解中的字段映射
    r'@TableField\("suplyCode"\)': '@TableField("supplier_code")',
    r'@TableField\("suplyName"\)': '@TableField("supplier_name")',
    r'@Column\("suplyCode"\)': '@Column("supplier_code")',
    r'@Column\(name\s*=\s*"suplyCode"\)': '@Column(name = "supplier_code")',
    r'@Column\(name\s*=\s*"suplyName"\)': '@Column(name = "supplier_name")',
    
    # MyBatis XML 映射
    r'column="suplyCode"': 'column="supplier_code"',
    r'column="suplyName"': 'column="supplier_name"',
    r'property="suplyCode"': 'property="supplier_code"',
    r'property="suplyName"': 'property="supplier_name"',
    
    # SQL 语句中的字段
    r'\bSUPPLYCODE\b': 'SUPPLIER_CODE',
    r'\bSUPPLYNAME\b': 'SUPPLIER_NAME',
    
    # ==================== 物料字段 ====================
    # 变量名和属性名
    r'\bgoodsNo\b': 'materialCode',
    r'\bgoodsName\b': 'materialName',
    
    # XML 和注解中的字段映射
    r'@TableField\("goodsNo"\)': '@TableField("material_code")',
    r'@TableField\("goodsName"\)': '@TableField("material_name")',
    r'@Column\("goodsNo"\)': '@Column("material_code")',
    r'@Column\(name\s*=\s*"goodsNo"\)': '@Column(name = "material_code")',
    r'@Column\(name\s*=\s*"goodsName"\)': '@Column(name = "material_name")',
    
    # MyBatis XML 映射
    r'column="goodsNo"': 'column="material_code"',
    r'column="goodsName"': 'column="material_name"',
    r'property="goodsNo"': 'property="material_code"',
    r'property="goodsName"': 'property="material_name"',
    
    # SQL 语句中的字段
    r'\bGOODSNO\b': 'MATERIAL_CODE',
    r'\bGOODSNAME\b': 'MATERIAL_NAME',
    
    # ==================== 工厂字段 ====================
    # 变量名和属性名
    r'\bwerks\b': 'factory',
    
    # XML 和注解中的字段映射
    r'@TableField\("werks"\)': '@TableField("factory")',
    r'@Column\("werks"\)': '@Column("factory")',
    r'@Column\(name\s*=\s*"werks"\)': '@Column(name = "factory")',
    
    # MyBatis XML 映射
    r'column="werks"': 'column="factory"',
    r'property="werks"': 'property="factory"',
    
    # SQL 语句中的字段
    r'\bWERKS\b': 'FACTORY',
}

# 需要扫描的根目录 (使用绝对路径)
ROOT_DIRS = [
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms',
    'd:/项目代码/jixiwmes/java/base-boot-module-system-backup/src/main/java/com/base/modules/wms',
]

# 需要扫描的文件扩展名
FILE_EXTENSIONS = ['.java', '.xml']

# 需要排除的目录
EXCLUDE_DIRS = [
    'node_modules',
    'backup',
    'dist',
    'build',
    '.git',
    'target',
    'logs',
    '.idea',
]

# 是否启用备份
ENABLE_BACKUP = True

# 备份根目录
BACKUP_ROOT = 'backup/java_field_standardization'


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
    print("Backend Java Code Field Standardization Script")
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
        
        # 生成详细报告
        generate_report(modified_files)
    elif dry_run:
        print("\n[INFO] Above is preview result, no files were actually modified.")
        print("Run without --dry-run to apply changes.")


def generate_report(modified_files: List[Tuple[Path, List[str]]]):
    """生成详细的替换报告"""
    report_file = Path("JAVA_FIELD_STANDARDIZATION_REPORT.md")
    
    with open(report_file, 'w', encoding='utf-8') as f:
        f.write("# Java 后端代码字段标准化报告\n\n")
        f.write(f"**生成时间**: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
        f.write(f"**总修改文件数**: {len(modified_files)}\n\n")
        
        f.write("## 修改文件清单\n\n")
        
        # 按类型分类
        entity_files = []
        mapper_files = []
        service_files = []
        controller_files = []
        xml_files = []
        other_files = []
        
        for file_path, changes in modified_files:
            path_str = str(file_path)
            if '/entity/' in path_str.lower():
                entity_files.append((file_path, changes))
            elif '/mapper/' in path_str.lower():
                mapper_files.append((file_path, changes))
            elif '/service/' in path_str.lower():
                service_files.append((file_path, changes))
            elif '/controller/' in path_str.lower():
                controller_files.append((file_path, changes))
            elif file_path.suffix == '.xml':
                xml_files.append((file_path, changes))
            else:
                other_files.append((file_path, changes))
        
        # 输出各类统计
        f.write(f"- **Entity 实体类**: {len(entity_files)} 个文件\n")
        f.write(f"- **Mapper 数据访问层**: {len(mapper_files)} 个文件\n")
        f.write(f"- **Service 服务层**: {len(service_files)} 个文件\n")
        f.write(f"- **Controller 控制器**: {len(controller_files)} 个文件\n")
        f.write(f"- **MyBatis XML**: {len(xml_files)} 个文件\n")
        f.write(f"- **其他**: {len(other_files)} 个文件\n\n")
        
        # 详细列表
        f.write("## 详细修改列表\n\n")
        
        categories = [
            ("Entity 实体类", entity_files),
            ("Mapper 数据访问层", mapper_files),
            ("Service 服务层", service_files),
            ("Controller 控制器", controller_files),
            ("MyBatis XML", xml_files),
            ("其他", other_files),
        ]
        
        for category_name, files in categories:
            if files:
                f.write(f"### {category_name}\n\n")
                for file_path, changes in files:
                    # 转换为相对路径
                    try:
                        rel_path = file_path.relative_to(Path.cwd())
                    except:
                        rel_path = file_path
                    
                    f.write(f"#### `{rel_path}`\n\n")
                    for change in changes:
                        f.write(f"- {change}\n")
                    f.write("\n")
        
        f.write("\n## 后续步骤\n\n")
        f.write("1. ✅ 编译验证：`mvn clean compile -DskipTests`\n")
        f.write("2. ✅ 运行单元测试：`mvn test`\n")
        f.write("3. ✅ 检查编译错误\n")
        f.write("4. ✅ 执行数据库脚本\n")
        f.write("5. ✅ 端到端测试\n\n")
        
        f.write("---\n")
        f.write("**报告生成完成**\n")
    
    print(f"\n[REPORT] Detailed report generated: {report_file.absolute()}")


def main():
    """主函数"""
    import argparse
    
    parser = argparse.ArgumentParser(description='Backend Java Code Field Standardization Tool')
    parser.add_argument('--dry-run', action='store_true', help='Preview mode, do not modify files')
    parser.add_argument('--no-backup', action='store_true', help='Disable backup')
    
    args = parser.parse_args()
    
    if args.no_backup:
        global ENABLE_BACKUP
        ENABLE_BACKUP = False
    
    # 开始执行
    scan_and_replace(dry_run=args.dry_run)


if __name__ == '__main__':
    main()
