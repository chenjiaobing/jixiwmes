#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
前后端未修正功能模块深度检查脚本
Unfixed Modules Deep Check Script

功能:
- 扫描所有前后端代码
- 识别仍在使用旧字段名的模块
- 按功能模块分组统计
- 生成详细的未修正清单

作者：AI Assistant
日期：2026-03-31
"""

import os
import re
import sys
from pathlib import Path
from datetime import datetime
from typing import Dict, List, Set, Tuple
from collections import defaultdict

# ============================
# 配置区域 - 旧字段名定义
# ============================

# 需要检查的旧字段名
OLD_FIELD_NAMES = {
    # 供应商相关
    'suplyCode': 'supplierCode',
    'suplyName': 'supplierName',
    
    # 物料相关
    'goodsNo': 'materialCode',
    'goodsName': 'materialName',
    
    # 工厂相关
    'werks': 'factory',
    
    # 仓库相关
    'wh_no': 'warehouseCode',
    'whNo': 'warehouseCode',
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
]

# 文件扩展名映射 (扩展名 -> 模块类型)
FILE_EXTENSION_MAP = {
    '.vue': 'Frontend-Vue',
    '.js': 'Frontend-JS',
    '.ts': 'Frontend-TS',
    '.java': 'Backend-Java',
    '.xml': 'Backend-MyBatis',
}

# 排除目录
EXCLUDE_DIRS = ['node_modules', 'backup', 'dist', 'build', '.git', 'target', 'logs']


# ============================
# 核心检查函数
# ============================

def should_exclude(file_path: Path) -> bool:
    """检查路径是否应该被排除"""
    path_str = str(file_path).lower()
    return any(exclude in path_str for exclude in EXCLUDE_DIRS)


def extract_module_info(file_path: Path) -> str:
    """
    从文件路径提取模块信息
    
    Examples:
        /views/wms/busi/BusiImList.vue → busi (入库模块)
        /entity/BusiStock.java → stock (库存模块)
        /mapper/xml/BusiImMapper.xml → im (入库模块)
    """
    path_str = str(file_path)
    
    # 尝试从路径中提取模块名
    patterns = [
        r'/wms/([^/]+)/',      # wms 后的第一个目录
        r'/mes/([^/]+)/',      # mes 后的第一个目录
        r'/base/([^/]+)/',     # base 后的第一个目录
        r'/views/([^/]+)/',    # views 后的第一个目录
    ]
    
    for pattern in patterns:
        match = re.search(pattern, path_str)
        if match:
            return match.group(1)
    
    # 如果都匹配不到，返回父目录名
    parts = path_str.split(os.sep)
    for i, part in enumerate(parts):
        if part in ['wms', 'mes', 'base', 'views']:
            if i + 1 < len(parts):
                return parts[i + 1]
    
    return 'unknown'


def scan_file_for_old_fields(file_path: Path) -> Dict[str, List[Tuple[int, str]]]:
    """
    扫描文件中的旧字段名
    
    Returns:
        Dict: {旧字段名：[(行号，上下文)]}
    """
    old_field_usage = defaultdict(list)
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            lines = f.readlines()
        
        for line_num, line in enumerate(lines, 1):
            for old_field in OLD_FIELD_NAMES.keys():
                # 使用正则表达式匹配完整单词
                pattern = r'\b' + re.escape(old_field) + r'\b'
                if re.search(pattern, line):
                    # 保存行号和上下文 (截取前 80 个字符)
                    context = line.strip()[:80]
                    old_field_usage[old_field].append((line_num, context))
    
    except Exception as e:
        print(f"[ERROR] Failed to scan {file_path}: {e}")
    
    return old_field_usage


def analyze_unfixed_modules():
    """分析未修正的功能模块"""
    
    # Windows 兼容性
    if sys.platform == 'win32':
        try:
            sys.stdout.reconfigure(encoding='utf-8')
        except AttributeError:
            import io
            sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
    
    print("="*80)
    print("Unfixed Modules Deep Check")
    print("="*80)
    print(f"Scan started: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print("="*80)
    
    # 数据结构
    all_issues = []
    module_stats = defaultdict(lambda: {
        'files_with_issues': set(),
        'field_usage': defaultdict(int),
        'total_occurrences': 0,
    })
    
    # 遍历所有根目录
    for root_dir in ROOT_DIRS:
        root_path = Path(root_dir)
        if not root_path.exists():
            print(f"\n[WARN] Directory not found: {root_path}")
            continue
        
        print(f"\n[INFO] Scanning: {root_dir}")
        print("-" * 80)
        
        dir_files = 0
        dir_issues = 0
        
        # 遍历所有文件
        for file_path in root_path.rglob('*'):
            # 检查文件扩展名
            if file_path.suffix not in FILE_EXTENSION_MAP:
                continue
            
            # 检查是否应该排除
            if should_exclude(file_path):
                continue
            
            # 扫描文件
            dir_files += 1
            old_field_usage = scan_file_for_old_fields(file_path)
            
            # 如果有发现问题
            if old_field_usage:
                dir_issues += 1
                
                # 提取模块信息
                module_name = extract_module_info(file_path)
                file_type = FILE_EXTENSION_MAP.get(file_path.suffix, 'Unknown')
                
                # 记录问题
                for old_field, occurrences in old_field_usage.items():
                    new_field = OLD_FIELD_NAMES[old_field]
                    
                    for line_num, context in occurrences:
                        issue = {
                            'file': str(file_path),
                            'module': module_name,
                            'file_type': file_type,
                            'old_field': old_field,
                            'new_field': new_field,
                            'line': line_num,
                            'context': context,
                        }
                        all_issues.append(issue)
                        
                        # 统计模块数据
                        module_stats[module_name]['files_with_issues'].add(str(file_path))
                        module_stats[module_name]['field_usage'][old_field] += 1
                        module_stats[module_name]['total_occurrences'] += 1
        
        print(f"Scanned: {dir_files} files, Found issues in: {dir_issues} files")
    
    # 汇总统计
    print("\n" + "="*80)
    print("Statistics Summary")
    print("="*80)
    print(f"Total files scanned: {sum(len(list(Path(d).rglob('*'))) for d in ROOT_DIRS if Path(d).exists())}")
    print(f"Files with issues: {len(set(i['file'] for i in all_issues))}")
    print(f"Total occurrences: {len(all_issues)}")
    print(f"Affected modules: {len(module_stats)}")
    print("="*80)
    
    if all_issues:
        generate_detailed_report(all_issues, module_stats)
    else:
        print("\n[SUCCESS] No unfixed modules found! All code is standardized.")
    
    return all_issues, module_stats


def generate_detailed_report(all_issues, module_stats):
    """生成详细的未修正模块报告"""
    report_file = Path("UNFIXED_MODULES_CHECK_REPORT.md")
    
    with open(report_file, 'w', encoding='utf-8') as f:
        f.write("# 前后端未修正功能模块检查报告\n\n")
        f.write(f"**生成时间**: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
        f.write(f"**扫描范围**: rbWeb + rbWeb-vue3 + Java 所有模块\n\n")
        
        # 统计汇总
        f.write("## 📊 统计汇总\n\n")
        
        total_files = len(set(i['file'] for i in all_issues))
        total_occurrences = len(all_issues)
        affected_modules = len(module_stats)
        
        f.write(f"- **存在问题文件数**: {total_files}\n")
        f.write(f"- **总问题数**: {total_occurrences}\n")
        f.write(f"- **影响模块数**: {affected_modules}\n\n")
        
        # 按字段类型统计
        f.write("### 按字段类型统计\n\n")
        field_counts = defaultdict(int)
        for issue in all_issues:
            field_counts[issue['old_field']] += 1
        
        f.write("| 旧字段名 | 应改为 | 出现次数 | 占比 |\n")
        f.write("|---------|--------|----------|------|\n")
        for field, count in sorted(field_counts.items(), key=lambda x: x[1], reverse=True):
            new_field = OLD_FIELD_NAMES[field]
            percentage = (count / total_occurrences * 100) if total_occurrences > 0 else 0
            f.write(f"| {field} | {new_field} | {count} | {percentage:.1f}% |\n")
        f.write("\n")
        
        # 按模块统计
        f.write("### 按功能模块统计 (Top 20)\n\n")
        f.write("| 模块名 | 问题文件数 | 问题总数 | 主要问题字段 |\n")
        f.write("|--------|-----------|---------|-------------|\n")
        
        sorted_modules = sorted(
            module_stats.items(), 
            key=lambda x: x[1]['total_occurrences'], 
            reverse=True
        )[:20]
        
        for module_name, stats in sorted_modules:
            files_count = len(stats['files_with_issues'])
            total = stats['total_occurrences']
            main_fields = ', '.join(
                f"{field}({count})" 
                for field, count in sorted(stats['field_usage'].items(), key=lambda x: x[1], reverse=True)[:3]
            )
            f.write(f"| {module_name} | {files_count} | {total} | {main_fields} |\n")
        f.write("\n")
        
        # 按项目分类
        f.write("### 按项目分类\n\n")
        vue2_issues = [i for i in all_issues if '/rbWeb/' in i['file']]
        vue3_issues = [i for i in all_issues if '/rbWeb-vue3/' in i['file']]
        java_issues = [i for i in all_issues if '/java/' in i['file']]
        
        f.write(f"- **rbWeb Vue2**: {len(vue2_issues)} 处问题\n")
        f.write(f"- **rbWeb-vue3 Vue3**: {len(vue3_issues)} 处问题\n")
        f.write(f"- **Java Backend**: {len(java_issues)} 处问题\n\n")
        
        # 详细列表 - 按模块分组
        f.write("## 📋 详细问题清单 (按模块分组)\n\n")
        
        for module_name, stats in sorted_modules:
            f.write(f"### {module_name} 模块 ⚠️\n\n")
            f.write(f"**问题统计**:\n")
            f.write(f"- 问题文件数：{len(stats['files_with_issues'])}\n")
            f.write(f"- 问题总数：{stats['total_occurrences']}\n")
            f.write(f"- 主要问题字段：")
            for field, count in sorted(stats['field_usage'].items(), key=lambda x: x[1], reverse=True):
                new_field = OLD_FIELD_NAMES[field]
                f.write(f"`{field}`→`{new_field}` ({count}次) ")
            f.write("\n\n")
            
            # 列出该模块的问题文件
            module_issues = [i for i in all_issues if i['module'] == module_name]
            by_file = defaultdict(list)
            for issue in module_issues:
                by_file[issue['file']].append(issue)
            
            f.write(f"**问题文件清单**:\n\n")
            for file_path, file_issues in sorted(by_file.items(), key=lambda x: len(x[1]), reverse=True)[:10]:
                # 转换为相对路径
                try:
                    rel_path = Path(file_path).relative_to(Path.cwd())
                except:
                    rel_path = Path(file_path)
                
                f.write(f"#### `{rel_path}`\n\n")
                f.write(f"问题数：{len(file_issues)}\n\n")
                
                # 按行号排序显示
                for issue in sorted(file_issues, key=lambda x: x['line']):
                    f.write(f"- **第 {issue['line']} 行**: ")
                    f.write(f"`{issue['old_field']}` → `{issue['new_field']}`\n")
                    f.write(f"  ```\n  {issue['context']}\n  ```\n\n")
            
            if len(by_file) > 10:
                f.write(f"... 还有 {len(by_file) - 10} 个文件，请查看完整扫描结果\n\n")
        
        # 修复建议
        f.write("## 🔧 修复建议\n\n")
        
        f.write("### 高优先级模块 (立即修复) ⭐⭐⭐⭐⭐\n\n")
        high_priority_modules = [m for m in sorted_modules if m[1]['total_occurrences'] > 50][:5]
        
        if high_priority_modules:
            f.write("以下模块问题最严重，建议优先修复:\n\n")
            for module_name, stats in high_priority_modules:
                f.write(f"1. **{module_name}** - {stats['total_occurrences']} 处问题\n")
                f.write(f"   - 问题文件：{len(stats['files_with_issues'])} 个\n")
                f.write(f"   - 主要问题：")
                for field, count in sorted(stats['field_usage'].items(), key=lambda x: x[1], reverse=True)[:3]:
                    f.write(f"`{field}`({count}次) ")
                f.write("\n\n")
        else:
            f.write("✅ 无高优先级问题模块\n\n")
        
        f.write("### 中优先级模块 (本周修复) ⭐⭐⭐⭐\n\n")
        medium_priority_modules = [m for m in sorted_modules if 10 <= m[1]['total_occurrences'] <= 50]
        
        if medium_priority_modules:
            f.write("以下模块问题较多，建议本周内修复:\n\n")
            for module_name, stats in medium_priority_modules[:5]:
                f.write(f"- **{module_name}** - {stats['total_occurrences']} 处问题\n")
        else:
            f.write("✅ 无中优先级问题模块\n\n")
        
        f.write("### 低优先级模块 (后续优化) ⭐⭐⭐\n\n")
        low_priority_modules = [m for m in sorted_modules if m[1]['total_occurrences'] < 10]
        
        if low_priority_modules:
            f.write(f"以下模块问题较少，可以在后续迭代中优化:\n\n")
            f.write(", ".join(m[0] for m in low_priority_modules[:10]))
            if len(low_priority_modules) > 10:
                f.write(f", ...等共 {len(low_priority_modules)} 个模块")
            f.write("\n\n")
        
        # 自动化修复工具
        f.write("## 🛠️ 自动化修复工具\n\n")
        f.write("可以使用以下脚本批量修复:\n\n")
        f.write("```bash\n")
        f.write("# 前端代码修复\n")
        f.write("cd d:/项目代码/jixiwmes\n")
        f.write("python java/batch_rename_fields.py\n\n")
        f.write("# 后端 Java 代码修复\n")
        f.write("python java/batch_rename_java_fields.py\n\n")
        f.write("# 命名风格统一化\n")
        f.write("python java/unify_field_naming_style.py\n")
        f.write("```\n\n")
        
        # 下一步行动
        f.write("## ✅ 下一步行动\n\n")
        f.write("### 今天执行 ⭐⭐⭐⭐⭐\n\n")
        f.write("1. **修复高优先级模块**\n")
        f.write("   - 选择问题最严重的 3-5 个模块\n")
        f.write("   - 使用自动化脚本批量替换\n")
        f.write("   - 手动检查关键文件\n\n")
        
        f.write("2. **编译验证**\n")
        f.write("   ```bash\n")
        f.write("   cd d:/项目代码/jixiwmes\\java\n")
        f.write("   mvn clean compile -DskipTests\n")
        f.write("   ```\n\n")
        
        f.write("3. **前端构建**\n")
        f.write("   ```bash\n")
        f.write("   cd d:/项目代码/jixiwmes\\rbWeb\n")
        f.write("   npm run build\n")
        f.write("   ```\n\n")
        
        f.write("### 明天执行 ⭐⭐⭐⭐\n\n")
        f.write("4. **功能测试**\n")
        f.write("   - 测试修复过的模块\n")
        f.write("   - 验证数据展示正常\n")
        f.write("   - 检查 API 调用成功\n\n")
        
        f.write("### 本周内执行 ⭐⭐⭐\n\n")
        f.write("5. **修复剩余模块**\n")
        f.write("   - 按优先级逐步修复\n")
        f.write("   - 每个模块修复后测试\n")
        f.write("   - 确保不影响现有功能\n\n")
        
        f.write("---\n")
        f.write("**未修正模块检查报告生成完成**\n")
    
    print(f"\n[REPORT] Detailed report generated: {report_file.absolute()}")


if __name__ == '__main__':
    issues, module_stats = analyze_unfixed_modules()
    
    # 如果有问题，退出时返回错误码
    if issues:
        sys.exit(1)
    else:
        sys.exit(0)
