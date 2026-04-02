#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
全栈字段一致性深度检查脚本
Full-Stack Field Consistency Deep Check Script

功能:
- 全面扫描前端 (rbWeb, rbWeb-vue3) 和后端 (java) 所有代码
- 检查字段命名的统一性
- 生成详细的不一致项报告
- 提供修复建议

作者：AI Assistant
日期：2026-03-31
"""

import os
import re
import sys
from pathlib import Path
from datetime import datetime
from typing import Dict, List, Tuple, Set
from collections import defaultdict

# ============================
# 配置区域 - 标准字段命名映射
# ============================

# 标准字段名 (目标命名)
STANDARD_FIELDS = {
    # 供应商相关
    'supplier_code': ['supplierCode', 'supplier_code', 'SUPPLIER_CODE'],
    'supplier_name': ['supplierName', 'supplier_name', 'SUPPLIER_NAME'],
    
    # 物料相关
    'material_code': ['materialCode', 'material_code', 'MATERIAL_CODE'],
    'material_name': ['materialName', 'material_name', 'MATERIAL_NAME'],
    
    # 仓库相关
    'warehouse_code': ['warehouseCode', 'warehouse_code', 'WAREHOUSE_CODE'],
    'warehouse_name': ['warehouseName', 'warehouse_name', 'WAREHOUSE_NAME'],
    'wh_no': ['whNo', 'wh_no', 'WH_NO'],
    
    # 工厂相关
    'factory': ['factory', 'FACTORY'],
    
    # 其他核心字段
    'goods_no': ['goodsNo', 'goods_no', 'GOODS_NO'],  # 旧命名，需要替换
    'goods_name': ['goodsName', 'goods_name', 'GOODS_NAME'],  # 旧命名，需要替换
}

# 非标准字段 (需要被替换的旧命名)
NON_STANDARD_PATTERNS = {
    # 供应商
    'suplyCode': 'supplierCode',
    'suplyName': 'supplierName',
    
    # 物料
    'goodsNo': 'materialCode',
    'goodsName': 'materialName',
    
    # 工厂
    'werks': 'factory',
}

# 需要扫描的根目录
ROOT_DIRS = [
    # 前端 Vue2
    'd:/项目代码/jixiwmes/rbWeb/src',
    
    # 前端 Vue3
    'd:/项目代码/jixiwmes/rbWeb-vue3/src',
    
    # 后端 Java
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms',
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/mes',
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/base',
    'd:/项目代码/jixiwmes/java/base-boot-module-system-backup/src/main/java/com/base/modules/wms',
]

# 需要扫描的文件扩展名
FILE_EXTENSIONS = {
    # 前端
    '.vue': 'Vue Component',
    '.js': 'JavaScript',
    '.ts': 'TypeScript',
    
    # 后端
    '.java': 'Java Class',
    '.xml': 'MyBatis XML',
}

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
    'unpackage',
]


# ============================
# 核心检查函数
# ============================

def should_exclude(file_path: Path) -> bool:
    """检查路径是否应该被排除"""
    path_str = str(file_path).lower()
    return any(exclude in path_str for exclude in EXCLUDE_DIRS)


def scan_file_for_inconsistencies(file_path: Path) -> List[Dict]:
    """
    扫描单个文件，查找不一致的字段命名
    
    Returns:
        List of inconsistency records
    """
    inconsistencies = []
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 检测非标准字段使用
        for non_standard, standard in NON_STANDARD_PATTERNS.items():
            # 使用正则表达式匹配完整的单词
            pattern = r'\b' + re.escape(non_standard) + r'\b'
            matches = re.findall(pattern, content)
            
            if matches:
                # 计算行号
                lines = content.split('\n')
                for line_num, line in enumerate(lines, 1):
                    if re.search(pattern, line):
                        inconsistencies.append({
                            'file': str(file_path),
                            'line': line_num,
                            'field_old': non_standard,
                            'field_new': standard,
                            'context': line.strip()[:100],  # 截取前 100 个字符作为上下文
                            'type': 'NonStandardField',
                        })
        
        # 检测同一概念的不同命名风格
        # 例如：同时存在 supplierCode 和 supplier_code
        field_variants = defaultdict(list)
        
        for standard_field, variants in STANDARD_FIELDS.items():
            for variant in variants:
                pattern = r'\b' + re.escape(variant) + r'\b'
                matches = re.finditer(pattern, content)
                
                for match in matches:
                    # 获取行号
                    line_num = content[:match.start()].count('\n') + 1
                    line = content.split('\n')[line_num - 1].strip()[:100]
                    
                    field_variants[standard_field].append({
                        'variant': variant,
                        'line': line_num,
                        'context': line,
                    })
        
        # 检查是否有多种变体同时存在
        for standard_field, variants in field_variants.items():
            unique_variants = set(v['variant'] for v in variants)
            if len(unique_variants) > 1:
                # 存在多种命名风格
                inconsistencies.append({
                    'file': str(file_path),
                    'line': variants[0]['line'],
                    'field_old': ', '.join(unique_variants),
                    'field_new': standard_field,
                    'context': f'Multiple variants: {unique_variants}',
                    'type': 'InconsistentStyle',
                })
    
    except Exception as e:
        print(f"[ERROR] Failed to scan {file_path}: {e}")
    
    return inconsistencies


def generate_detailed_report(all_inconsistencies: List[Dict]):
    """生成详细的 Markdown 格式报告"""
    report_file = Path("FIELD_CONSISTENCY_DEEP_CHECK_REPORT.md")
    
    with open(report_file, 'w', encoding='utf-8') as f:
        f.write("# 全栈字段一致性深度检查报告\n\n")
        f.write(f"**生成时间**: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
        f.write(f"**扫描范围**: 前端 (rbWeb, rbWeb-vue3) + 后端 (Java 所有模块)\n\n")
        
        # 统计汇总
        f.write("## 📊 统计汇总\n\n")
        
        total_issues = len(all_inconsistencies)
        by_type = defaultdict(int)
        by_field = defaultdict(int)
        by_project = defaultdict(int)
        
        for issue in all_inconsistencies:
            by_type[issue['type']] += 1
            by_field[issue['field_old']] += 1
            
            # 按项目分类
            if '/rbWeb/' in issue['file']:
                by_project['Frontend-Vue2'] += 1
            elif '/rbWeb-vue3/' in issue['file']:
                by_project['Frontend-Vue3'] += 1
            elif '/java/' in issue['file']:
                by_project['Backend-Java'] += 1
        
        f.write(f"- **总问题数**: {total_issues}\n")
        f.write(f"- **涉及文件数**: {len(set(i['file'] for i in all_inconsistencies))}\n\n")
        
        f.write("### 按问题类型分类\n\n")
        for issue_type, count in sorted(by_type.items(), key=lambda x: x[1], reverse=True):
            f.write(f"- **{issue_type}**: {count} 处\n")
        
        f.write("\n### 按字段分类 (Top 20)\n\n")
        f.write("| 旧字段 | 出现次数 | 应改为 |\n")
        f.write("|--------|----------|--------|\n")
        for field, count in sorted(by_field.items(), key=lambda x: x[1], reverse=True)[:20]:
            new_field = NON_STANDARD_PATTERNS.get(field, '统一风格')
            f.write(f"| {field} | {count} | {new_field} |\n")
        
        f.write("\n### 按项目分类\n\n")
        for project, count in sorted(by_project.items(), key=lambda x: x[1], reverse=True):
            f.write(f"- **{project}**: {count} 处\n")
        
        # 详细列表 - 按文件类型分组
        f.write("\n## 📋 详细问题清单\n\n")
        
        # 分组
        vue2_issues = [i for i in all_inconsistencies if '/rbWeb/' in i['file']]
        vue3_issues = [i for i in all_inconsistencies if '/rbWeb-vue3/' in i['file']]
        java_issues = [i for i in all_inconsistencies if '/java/' in i['file']]
        
        categories = [
            ("前端 Vue2 (rbWeb)", vue2_issues),
            ("前端 Vue3 (rbWeb-vue3)", vue3_issues),
            ("后端 Java", java_issues),
        ]
        
        for category_name, issues in categories:
            if not issues:
                continue
            
            f.write(f"### {category_name}\n\n")
            f.write(f"**问题数**: {len(issues)}\n\n")
            
            # 按文件分组
            by_file = defaultdict(list)
            for issue in issues:
                by_file[issue['file']].append(issue)
            
            # 输出每个文件的问题
            for file_path, file_issues in sorted(by_file.items(), key=lambda x: len(x[1]), reverse=True):
                # 转换为相对路径
                try:
                    rel_path = Path(file_path).relative_to(Path.cwd())
                except:
                    rel_path = Path(file_path)
                
                f.write(f"#### `{rel_path}` ({len(file_issues)} 处问题)\n\n")
                
                # 按行号排序
                for issue in sorted(file_issues, key=lambda x: x['line']):
                    f.write(f"- **第 {issue['line']} 行**: ")
                    f.write(f"`{issue['field_old']}` → `{issue['field_new']}`\n")
                    f.write(f"  ```\n  {issue['context']}\n  ```\n\n")
        
        # 修复建议
        f.write("\n## 🔧 修复建议\n\n")
        
        f.write("### 高优先级 (必须修复)\n\n")
        high_priority = [i for i in all_inconsistencies if i['type'] == 'NonStandardField']
        if high_priority:
            f.write(f"共 {len(high_priority)} 处非标准字段使用:\n\n")
            for field in set(i['field_old'] for i in high_priority):
                new_field = NON_STANDARD_PATTERNS.get(field, 'unknown')
                count = sum(1 for i in high_priority if i['field_old'] == field)
                f.write(f"- `{field}` → `{new_field}` ({count}处)\n")
        else:
            f.write("✅ 无高优先级问题\n")
        
        f.write("\n### 中优先级 (建议修复)\n\n")
        medium_priority = [i for i in all_inconsistencies if i['type'] == 'InconsistentStyle']
        if medium_priority:
            f.write(f"共 {len(medium_priority)} 处命名风格不一致:\n\n")
            f.write("建议统一使用 camelCase (小驼峰) 命名法:\n")
            f.write("- Java/JavaScript: `supplierCode`, `materialCode`\n")
            f.write("- 数据库：`supplier_code`, `material_code`\n")
            f.write("- 常量：`SUPPLIER_CODE`, `MATERIAL_CODE`\n")
        else:
            f.write("✅ 无中优先级问题\n")
        
        f.write("\n### 自动化修复工具\n\n")
        f.write("可以使用以下脚本批量修复:\n\n")
        f.write("```bash\n")
        f.write("# 前端代码修复\n")
        f.write("cd d:/项目代码/jixiwmes\n")
        f.write("python java/batch_rename_fields.py\n\n")
        f.write("# 后端 Java 代码修复\n")
        f.write("python java/batch_rename_java_fields.py\n")
        f.write("```\n")
        
        f.write("\n## ✅ 下一步行动\n\n")
        f.write("1. ⭐⭐⭐⭐⭐ 优先修复非标准字段 (`suplyCode`, `goodsNo` 等)\n")
        f.write("2. ⭐⭐⭐ 统一命名风格 (camelCase vs snake_case)\n")
        f.write("3. ⭐⭐ 更新数据库字段名 (执行 SQL 脚本)\n")
        f.write("4. ⭐⭐ 验证编译和运行\n\n")
        
        f.write("---\n")
        f.write("**报告生成完成**\n")
    
    print(f"\n[REPORT] Detailed report generated: {report_file.absolute()}")


def deep_scan_all_projects():
    """深度扫描所有项目"""
    # Windows 兼容性
    if sys.platform == 'win32':
        try:
            sys.stdout.reconfigure(encoding='utf-8')
        except AttributeError:
            import io
            sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
    
    print("="*80)
    print("Full-Stack Field Consistency Deep Check")
    print("="*80)
    print(f"Scan started: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print("="*80)
    
    all_inconsistencies = []
    total_files = 0
    
    # 遍历所有根目录
    for root_dir in ROOT_DIRS:
        root_path = Path(root_dir)
        if not root_path.exists():
            print(f"\n[WARN] Directory not found: {root_path}")
            continue
        
        print(f"\n[INFO] Scanning: {root_dir}")
        print("-" * 80)
        
        dir_files = 0
        dir_issues = []
        
        # 遍历所有文件
        for file_path in root_path.rglob('*'):
            # 检查文件扩展名
            if file_path.suffix not in FILE_EXTENSIONS:
                continue
            
            # 检查是否应该排除
            if should_exclude(file_path):
                continue
            
            # 扫描文件
            total_files += 1
            dir_files += 1
            
            issues = scan_file_for_inconsistencies(file_path)
            if issues:
                dir_issues.extend(issues)
                all_inconsistencies.extend(issues)
        
        print(f"Scanned: {dir_files} files, Found: {len(dir_issues)} issues")
    
    # 汇总统计
    print("\n" + "="*80)
    print("Statistics Summary")
    print("="*80)
    print(f"Total files scanned: {total_files}")
    print(f"Total inconsistencies found: {len(all_inconsistencies)}")
    print(f"Unique files with issues: {len(set(i['file'] for i in all_inconsistencies))}")
    print("="*80)
    
    if all_inconsistencies:
        # 生成详细报告
        generate_detailed_report(all_inconsistencies)
        
        # 输出简要摘要
        print("\n[SUMMARY]")
        print(f"- Non-standard fields (HIGH priority): {sum(1 for i in all_inconsistencies if i['type'] == 'NonStandardField')}")
        print(f"- Inconsistent styles (MEDIUM priority): {sum(1 for i in all_inconsistencies if i['type'] == 'InconsistentStyle')}")
        print(f"\nDetailed report saved to: FIELD_CONSISTENCY_DEEP_CHECK_REPORT.md")
    else:
        print("\n[SUCCESS] No inconsistencies found! All fields are standardized.")
    
    return all_inconsistencies


if __name__ == '__main__':
    inconsistencies = deep_scan_all_projects()
    
    # 如果有严重问题，退出时返回错误码
    critical_issues = sum(1 for i in inconsistencies if i['type'] == 'NonStandardField')
    if critical_issues > 0:
        sys.exit(1)
    else:
        sys.exit(0)
