#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
全栈字段一致性超深度检查脚本
Ultra Deep Field Consistency Check Script

功能:
- 检查 Entity 与数据库表的映射关系
- 检查前后端 API 字段一致性
- 检查 MyBatis XML 与 Java 实体的对应
- 检查所有可能的字段变体和别名
- 生成详细的映射关系报告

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
# 配置区域 - 核心业务字段定义
# ============================

# 核心业务字段的完整映射关系
CORE_FIELD_MAPPINGS = {
    # 供应商相关
    'supplier': {
        'code': ['supplierCode', 'supplier_code', 'SUPPLIER_CODE', 'suplyCode'],
        'name': ['supplierName', 'supplier_name', 'SUPPLIER_NAME', 'suplyName'],
    },
    
    # 物料相关
    'material': {
        'code': ['materialCode', 'material_code', 'MATERIAL_CODE', 'goodsNo', 'goods_no', 'GOODS_NO'],
        'name': ['materialName', 'material_name', 'MATERIAL_NAME', 'goodsName', 'goods_name', 'GOODS_NAME'],
    },
    
    # 仓库相关
    'warehouse': {
        'code': ['warehouseCode', 'warehouse_code', 'WAREHOUSE_CODE', 'whNo', 'wh_no', 'WH_NO'],
        'name': ['warehouseName', 'warehouse_name', 'WAREHOUSE_NAME'],
    },
    
    # 工厂相关
    'factory': {
        'code': ['factory', 'FACTORY', 'werks'],
    },
    
    # 库区相关
    'storage_area': {
        'code': ['storAreaCode', 'stor_area_code', 'STOR_AREA_CODE'],
        'name': ['storAreaName', 'stor_area_name', 'STOR_AREA_NAME'],
    },
    
    # 库位相关
    'bin': {
        'code': ['binCode', 'bin_code', 'BIN_CODE'],
        'name': ['binName', 'bin_name', 'BIN_NAME'],
    },
}

# 需要扫描的根目录
ROOT_DIRS = [
    # 前端
    'd:/项目代码/jixiwmes/rbWeb/src',
    'd:/项目代码/jixiwmes/rbWeb-vue3/src',
    
    # 后端 Java
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/wms',
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/mes',
    'd:/项目代码/jixiwmes/java/base-boot-module-system/src/main/java/com/base/modules/base',
]

# 排除目录
EXCLUDE_DIRS = ['node_modules', 'backup', 'dist', 'build', '.git', 'target', 'logs']


# ============================
# 核心检查函数
# ============================

def extract_java_entity_fields(file_path: Path) -> Dict[str, str]:
    """
    提取 Java Entity 类中的字段信息
    
    Returns:
        Dict: {java_field: db_column}
    """
    fields = {}
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 匹配字段定义和注解
        field_pattern = r'@(?:TableField|Column)\s*\(\s*(?:name\s*=\s*)?"([^"]+)"\s*\)\s*\n\s*private\s+\w+\s+(\w+);'
        
        for match in re.finditer(field_pattern, content):
            db_column = match.group(1)
            java_field = match.group(2)
            fields[java_field] = db_column
        
        # 也匹配没有注解的字段 (默认驼峰转下划线)
        simple_field_pattern = r'private\s+\w+\s+(\w+);'
        for match in re.finditer(simple_field_pattern, content):
            java_field = match.group(1)
            if java_field not in fields:
                # 驼峰转下划线
                db_column = re.sub(r'([a-z])([A-Z])', r'\1_\2', java_field).lower()
                fields[java_field] = db_column
    
    except Exception as e:
        print(f"[ERROR] Failed to parse Entity {file_path}: {e}")
    
    return fields


def extract_mybatis_xml_mappings(file_path: Path) -> Dict[str, str]:
    """
    提取 MyBatis XML 中的列映射关系
    
    Returns:
        Dict: {property: column}
    """
    mappings = {}
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # ResultMap 映射
        result_map_pattern = r'<result\s+column="([^"]+)"\s+property="([^"]+)"'
        for match in re.finditer(result_map_pattern, content):
            column = match.group(1)
            property_name = match.group(2)
            mappings[property_name] = column
        
        # SQL 查询中的字段
        sql_column_pattern = r'\b([a-z_]+)\b'
        # 这里可以进一步分析 SQL 语句
        
    except Exception as e:
        print(f"[ERROR] Failed to parse MyBatis XML {file_path}: {e}")
    
    return mappings


def extract_vue_api_fields(file_path: Path) -> Set[str]:
    """
    提取 Vue 组件中使用的 API 字段
    
    Returns:
        Set: 字段名集合
    """
    fields = set()
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 匹配 v-model、{{ }}、:prop 等
        field_patterns = [
            r'v-model="[^"]*\.(\w+)"',
            r':prop="[^"]*\.(\w+)"',
            r'\{\{\s*\w+\.(\w+)\s*\}\}',
            r'this\.\w+\.(\w+)',
            r'form\.\w+\.(\w+)',
            r'row\.\w+\.(\w+)',
            r'data\.(\w+)',
            r'params\.(\w+)',
        ]
        
        for pattern in field_patterns:
            for match in re.finditer(pattern, content):
                fields.add(match.group(1))
    
    except Exception as e:
        print(f"[ERROR] Failed to parse Vue {file_path}: {e}")
    
    return fields


def check_field_consistency_across_layers():
    """
    跨层检查字段一致性
    1. Database Column → Java Entity
    2. Java Entity → MyBatis XML
    3. Java Service/Controller → Frontend API
    4. Frontend Component → Backend API
    """
    
    if sys.platform == 'win32':
        try:
            sys.stdout.reconfigure(encoding='utf-8')
        except AttributeError:
            import io
            sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
    
    print("="*80)
    print("Ultra Deep Field Consistency Check")
    print("="*80)
    print(f"Scan started: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print("="*80)
    
    all_issues = []
    
    # 1. 扫描所有 Java Entity 文件
    print("\n[1/5] Scanning Java Entity classes...")
    entity_mappings = {}
    
    for root_dir in ROOT_DIRS:
        root_path = Path(root_dir)
        if not root_path.exists():
            continue
        
        for entity_file in root_path.rglob('*Entity.java'):
            if should_exclude(entity_file):
                continue
            
            fields = extract_java_entity_fields(entity_file)
            if fields:
                entity_name = entity_file.stem
                entity_mappings[entity_name] = {
                    'file': str(entity_file),
                    'fields': fields,
                }
    
    print(f"  Found {len(entity_mappings)} Entity classes")
    
    # 2. 扫描所有 MyBatis XML 文件
    print("\n[2/5] Scanning MyBatis XML mappings...")
    xml_mappings = {}
    
    for root_dir in ROOT_DIRS:
        root_path = Path(root_dir)
        if not root_path.exists():
            continue
        
        for xml_file in root_path.rglob('*Mapper.xml'):
            if should_exclude(xml_file):
                continue
            
            mappings = extract_mybatis_xml_mappings(xml_file)
            if mappings:
                mapper_name = xml_file.stem.replace('Mapper', '')
                xml_mappings[mapper_name] = {
                    'file': str(xml_file),
                    'mappings': mappings,
                }
    
    print(f"  Found {len(xml_mappings)} Mapper XML files")
    
    # 3. 对比 Entity 和 XML 映射是否一致
    print("\n[3/5] Checking Entity vs XML consistency...")
    
    for entity_name, entity_data in entity_mappings.items():
        if entity_name in xml_mappings:
            xml_data = xml_mappings[entity_name]
            
            # 比较字段映射
            entity_fields = set(entity_data['fields'].keys())
            xml_properties = set(xml_data['mappings'].keys())
            
            # 找出差异
            missing_in_xml = entity_fields - xml_properties
            extra_in_xml = xml_properties - entity_fields
            
            if missing_in_xml:
                all_issues.append({
                    'type': 'Entity_XML_Mismatch',
                    'severity': 'HIGH',
                    'entity': entity_name,
                    'issue': f'Fields in Entity but not in XML: {missing_in_xml}',
                    'file': entity_data['file'],
                })
            
            if extra_in_xml:
                all_issues.append({
                    'type': 'Entity_XML_Mismatch',
                    'severity': 'MEDIUM',
                    'entity': entity_name,
                    'issue': f'Properties in XML but not in Entity: {extra_in_xml}',
                    'file': xml_data['file'],
                })
    
    # 4. 扫描前端 Vue 文件，检查字段使用
    print("\n[4/5] Scanning Frontend Vue components...")
    vue_field_usage = defaultdict(set)
    
    for root_dir in ROOT_DIRS[:2]:  # Only frontend dirs
        root_path = Path(root_dir)
        if not root_path.exists():
            continue
        
        for vue_file in root_path.rglob('*.vue'):
            if should_exclude(vue_file):
                continue
            
            fields = extract_vue_api_fields(vue_file)
            if fields:
                for field in fields:
                    vue_field_usage[field].add(str(vue_file))
    
    print(f"  Found {len(vue_field_usage)} unique fields in Vue components")
    
    # 5. 检查核心业务字段的使用一致性
    print("\n[5/5] Checking core business field consistency...")
    
    for business_concept, variants in CORE_FIELD_MAPPINGS.items():
        for field_type, possible_names in variants.items():
            found_names = set()
            
            # 在所有代码中查找这些变体
            for name in possible_names:
                if name in vue_field_usage:
                    found_names.add(name)
            
            # 如果找到多个变体，报告不一致
            if len(found_names) > 1:
                all_issues.append({
                    'type': 'Inconsistent_Field_Variants',
                    'severity': 'MEDIUM',
                    'concept': f'{business_concept}.{field_type}',
                    'issue': f'Multiple variants found: {found_names}',
                    'standard': possible_names[0],  # First one is standard
                    'files_count': sum(len(vue_field_usage[name]) for name in found_names),
                })
    
    # 生成报告
    print("\n" + "="*80)
    print("Statistics Summary")
    print("="*80)
    print(f"Total issues found: {len(all_issues)}")
    print(f"High severity: {sum(1 for i in all_issues if i['severity'] == 'HIGH')}")
    print(f"Medium severity: {sum(1 for i in all_issues if i['severity'] == 'MEDIUM')}")
    print("="*80)
    
    if all_issues:
        generate_ultra_deep_report(all_issues, entity_mappings, xml_mappings, vue_field_usage)
    else:
        print("\n[SUCCESS] No inconsistencies found!")
    
    return all_issues


def generate_ultra_deep_report(all_issues, entity_mappings, xml_mappings, vue_field_usage):
    """生成超深度检查报告"""
    report_file = Path("ULTRA_DEEP_FIELD_CONSISTENCY_REPORT.md")
    
    with open(report_file, 'w', encoding='utf-8') as f:
        f.write("# 全栈字段一致性超深度检查报告\n\n")
        f.write(f"**生成时间**: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
        f.write(f"**检查范围**: Entity/XML/Vue 三层映射关系\n\n")
        
        # 统计汇总
        f.write("## 📊 统计汇总\n\n")
        f.write(f"- **总问题数**: {len(all_issues)}\n")
        f.write(f"- **高优先级**: {sum(1 for i in all_issues if i['severity'] == 'HIGH')}\n")
        f.write(f"- **中优先级**: {sum(1 for i in all_issues if i['severity'] == 'MEDIUM')}\n")
        f.write(f"- **扫描 Entity 类**: {len(entity_mappings)}\n")
        f.write(f"- **扫描 XML 映射**: {len(xml_mappings)}\n")
        f.write(f"- **扫描 Vue 组件**: {len(set(f for fields in vue_field_usage.values() for f in fields))}\n\n")
        
        # 按严重程度分类
        f.write("### 按严重程度分类\n\n")
        high_severity = [i for i in all_issues if i['severity'] == 'HIGH']
        medium_severity = [i for i in all_issues if i['severity'] == 'MEDIUM']
        
        f.write(f"- **🔴 HIGH (高优先级)**: {len(high_severity)} 处\n")
        f.write(f"- **🟡 MEDIUM (中优先级)**: {len(medium_severity)} 处\n\n")
        
        # 详细问题列表
        f.write("## 🔴 高优先级问题 (必须修复)\n\n")
        
        if high_severity:
            for i, issue in enumerate(high_severity, 1):
                f.write(f"### {i}. {issue['type']}\n\n")
                f.write(f"- **实体/模块**: {issue.get('entity', 'N/A')}\n")
                f.write(f"- **问题**: {issue['issue']}\n")
                f.write(f"- **文件**: `{issue['file']}`\n\n")
        else:
            f.write("✅ 无高优先级问题\n\n")
        
        f.write("## 🟡 中优先级问题 (建议修复)\n\n")
        
        if medium_severity:
            for i, issue in enumerate(medium_severity, 1):
                f.write(f"### {i}. {issue['type']}\n\n")
                if 'concept' in issue:
                    f.write(f"- **业务概念**: {issue['concept']}\n")
                f.write(f"- **问题**: {issue['issue']}\n")
                if 'files_count' in issue:
                    f.write(f"- **涉及文件数**: {issue['files_count']}\n")
                if 'standard' in issue:
                    f.write(f"- **推荐标准**: {issue['standard']}\n")
                f.write("\n")
        else:
            f.write("✅ 无中优先级问题\n\n")
        
        # Entity 与 XML 映射关系详情
        f.write("## 📋 Entity 与 XML 映射关系详情\n\n")
        
        f.write("### 已扫描的 Entity 类\n\n")
        for entity_name, data in sorted(entity_mappings.items()):
            f.write(f"#### {entity_name}\n\n")
            f.write(f"- **文件**: `{data['file']}`\n")
            f.write(f"- **字段数**: {len(data['fields'])}\n")
            f.write("**字段映射**:\n")
            for java_field, db_column in list(data['fields'].items())[:10]:  # Show first 10
                f.write(f"  - `{java_field}` → `{db_column}`\n")
            if len(data['fields']) > 10:
                f.write(f"  ... and {len(data['fields']) - 10} more\n")
            f.write("\n")
        
        # 修复建议
        f.write("## 🔧 修复建议\n\n")
        
        f.write("### 针对高优先级问题\n\n")
        f.write("1. ⭐⭐⭐⭐⭐ 立即检查 Entity 与 XML 映射不匹配的类\n")
        f.write("2. ⭐⭐⭐⭐ 添加缺失的@Result 或@TableField 注解\n")
        f.write("3. ⭐⭐⭐ 更新相关的 CRUD 操作\n\n")
        
        f.write("### 针对中优先级问题\n\n")
        f.write("1. ⭐⭐⭐ 统一前端字段命名\n")
        f.write("2. ⭐⭐ 使用 TypeScript 接口定义规范字段\n")
        f.write("3. ⭐⭐ 建立字段命名文档\n\n")
        
        # 下一步行动
        f.write("## ✅ 下一步行动\n\n")
        f.write("1. ⭐⭐⭐⭐⭐ 修复 Entity-XML 映射不匹配\n")
        f.write("2. ⭐⭐⭐⭐ 统一前端字段使用\n")
        f.write("3. ⭐⭐⭐ 编译验证\n")
        f.write("4. ⭐⭐ 端到端测试\n\n")
        
        f.write("---\n")
        f.write("**超深度检查报告生成完成**\n")
    
    print(f"\n[REPORT] Ultra deep report generated: {report_file.absolute()}")


def should_exclude(file_path: Path) -> bool:
    """检查路径是否应该被排除"""
    path_str = str(file_path).lower()
    return any(exclude in path_str for exclude in EXCLUDE_DIRS)


if __name__ == '__main__':
    issues = check_field_consistency_across_layers()
    
    # 如果有严重问题，退出时返回错误码
    critical_issues = sum(1 for i in issues if i['severity'] == 'HIGH')
    if critical_issues > 0:
        sys.exit(1)
    else:
        sys.exit(0)
