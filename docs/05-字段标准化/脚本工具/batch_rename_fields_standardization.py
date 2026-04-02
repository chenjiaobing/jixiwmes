#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
全栈字段命名标准化批量替换脚本
将所有不规范字段统一为标准命名规范

映射规则:
数据库 (snake_case):
- WH_NO → warehouse_code
- SUPLY_CODE/SUPPLY_CODE → supplier_code  
- SUPLY_NAME/SUPPLY_NAME → supplier_name
- GOODS_NO → material_code
- GOODS_NAME → material_name
- werks → factory

代码层 (camelCase):
- WHNO → warehouseCode
- SUPLYCODE/SUPPLYCODE → supplierCode
- SUPLYNAME/SUPPLYNAME → supplierName
- GOODSNO → materialCode
- GOODSNAME → materialName
- werks → factory
"""

import os
import shutil
from datetime import datetime

# 配置项目根目录
PROJECT_ROOT = r"d:\项目代码\jixiwmes"

# 定义替换规则 (按优先级排序)
REPLACEMENT_RULES = {
    # Java/Vue 驼峰命名替换
    'WHNO': 'warehouseCode',
    'SUPLYCODE': 'supplierCode',
    'SUPPLYCODE': 'supplierCode',
    'SUPLYNAME': 'supplierName',
    'SUPPLYNAME': 'supplierName',
    'GOODSNO': 'materialCode',
    'GOODSNAME': 'materialName',
    
    # SQL/数据库下划线命名替换
    'WH_NO': 'warehouse_code',
    'SUPLY_CODE': 'supplier_code',
    'SUPPLY_CODE': 'supplier_code',
    'SUPLY_NAME': 'supplier_name',
    'SUPPLY_NAME': 'supplier_name',
    'GOODS_NO': 'material_code',
    'GOODS_NAME': 'material_name',
    'werks': 'factory',
}

# 需要扫描的文件扩展名
TARGET_EXTENSIONS = ['.java', '.vue', '.js', '.xml', '.sql']

# 需要排除的目录
EXCLUDE_DIRS = [
    'node_modules', 
    'target', 
    'backup', 
    '.git',
    'logs',
    'unpackage'
]


def should_exclude(path):
    """检查路径是否应该被排除"""
    return any(exclude in path for exclude in EXCLUDE_DIRS)


def backup_file(file_path, backup_dir):
    """备份文件到指定目录"""
    try:
        # 计算相对路径
        rel_path = os.path.relpath(file_path, PROJECT_ROOT)
        backup_path = os.path.join(backup_dir, rel_path)
        
        # 创建备份目录
        os.makedirs(os.path.dirname(backup_path), exist_ok=True)
        
        # 复制文件
        shutil.copy2(file_path, backup_path)
        return True
    except Exception as e:
        print(f"  ✗ 备份失败：{file_path} - {e}")
        return False


def replace_in_file(file_path, dry_run=False):
    """在文件中执行替换"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        original_content = content
        replaced_count = 0
        
        # 按顺序执行所有替换
        for old_text, new_text in REPLACEMENT_RULES.items():
            if old_text in content:
                count = content.count(old_text)
                content = content.replace(old_text, new_text)
                replaced_count += count
        
        # 如果有修改，保存文件
        if content != original_content:
            if not dry_run:
                with open(file_path, 'w', encoding='utf-8') as f:
                    f.write(content)
            return replaced_count
        return 0
        
    except Exception as e:
        print(f"  ✗ 处理失败：{file_path} - {e}")
        return 0


def scan_and_replace(dry_run=True):
    """扫描并执行替换"""
    modified_files = []
    total_replacements = 0
    
    print("=" * 80)
    print("全栈字段命名标准化批量替换")
    print("=" * 80)
    print()
    
    mode = "🔍 预览模式" if dry_run else "⚙️ 执行模式"
    print(f"当前模式：{mode}")
    print()
    
    # 遍历项目目录
    for root, dirs, files in os.walk(PROJECT_ROOT):
        # 跳过排除的目录
        dirs[:] = [d for d in dirs if not should_exclude(os.path.join(root, d))]
        
        for file in files:
            # 检查文件扩展名
            if not any(file.endswith(ext) for ext in TARGET_EXTENSIONS):
                continue
            
            file_path = os.path.join(root, file)
            
            # 统计替换数量
            count = replace_in_file(file_path, dry_run=dry_run)
            
            if count > 0:
                modified_files.append({
                    'file': file_path,
                    'count': count
                })
                total_replacements += count
                
                if dry_run:
                    print(f"  📄 {file_path} ({count} 处)")
    
    print()
    print("=" * 80)
    print(f"共发现 {len(modified_files)} 个文件需要修改，总计 {total_replacements} 处替换")
    print("=" * 80)
    print()
    
    return modified_files, total_replacements


def create_backup():
    """创建完整备份"""
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    backup_dir = os.path.join(PROJECT_ROOT, f"backup_field_rename_{timestamp}")
    
    print("=" * 80)
    print(f"创建备份到：{backup_dir}")
    print("=" * 80)
    print()
    
    backed_up_count = 0
    
    # 遍历所有待修改的文件
    for root, dirs, files in os.walk(PROJECT_ROOT):
        # 跳过排除的目录和备份目录本身
        dirs[:] = [d for d in dirs if not should_exclude(os.path.join(root, d)) and 'backup' not in d]
        
        for file in files:
            if not any(file.endswith(ext) for ext in TARGET_EXTENSIONS):
                continue
            
            file_path = os.path.join(root, file)
            
            # 检查是否需要替换
            try:
                with open(file_path, 'r', encoding='utf-8') as f:
                    content = f.read()
                
                if any(old_text in content for old_text in REPLACEMENT_RULES.keys()):
                    if backup_file(file_path, backup_dir):
                        backed_up_count += 1
                        
            except Exception as e:
                pass
    
    print(f"已备份 {backed_up_count} 个文件")
    print()
    return backup_dir


if __name__ == '__main__':
    import sys
    
    print("\n" + "=" * 80)
    print("🚀 全栈字段命名标准化工具")
    print("=" * 80)
    print()
    print("映射规则:")
    print("  数据库层 (snake_case):")
    print("    WH_NO → warehouse_code")
    print("    SUPLY_CODE/SUPPLY_CODE → supplier_code")
    print("    SUPLY_NAME/SUPPLY_NAME → supplier_name")
    print("    GOODS_NO → material_code")
    print("    GOODS_NAME → material_name")
    print("    werks → factory")
    print()
    print("  代码层 (camelCase):")
    print("    WHNO → warehouseCode")
    print("    SUPLYCODE/SUPPLYCODE → supplierCode")
    print("    SUPLYNAME/SUPPLYNAME → supplierName")
    print("    GOODSNO → materialCode")
    print("    GOODSNAME → materialName")
    print("    werks → factory")
    print()
    print("=" * 80)
    print()
    
    # 判断运行模式
    dry_run = '--execute' not in sys.argv
    
    if dry_run:
        print("💡 提示：使用 --execute 参数执行实际替换")
        print()
    
    # 如果不是预览模式，先创建备份
    if not dry_run:
        backup_dir = create_backup()
        print()
    
    # 执行扫描和替换
    modified_files, total_replacements = scan_and_replace(dry_run=dry_run)
    
    # 生成报告
    report_time = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    report_file = os.path.join(PROJECT_ROOT, f"FIELD_RENAME_REPORT_{datetime.now().strftime('%Y%m%d_%H%M%S')}.md")
    
    with open(report_file, 'w', encoding='utf-8') as f:
        f.write(f"# 全栈字段命名标准化执行报告\n\n")
        f.write(f"**执行时间**: {report_time}\n")
        f.write(f"**执行模式**: {'实际执行' if not dry_run else '预览模式'}\n\n")
        f.write(f"## 📊 执行统计\n\n")
        f.write(f"- **修改文件数**: {len(modified_files)}\n")
        f.write(f"- **总替换数**: {total_replacements}\n\n")
        
        if not dry_run:
            f.write(f"- **备份目录**: {backup_dir}\n\n")
        
        f.write(f"## 📋 修改文件清单\n\n")
        for item in modified_files[:50]:  # 只显示前 50 个
            rel_path = os.path.relpath(item['file'], PROJECT_ROOT)
            f.write(f"- `{rel_path}` ({item['count']} 处)\n")
        
        if len(modified_files) > 50:
            f.write(f"\n... 还有 {len(modified_files) - 50} 个文件\n")
        
        f.write(f"\n## 🔧 替换规则\n\n")
        f.write(f"### 数据库层 (snake_case)\n\n")
        f.write(f"| 原字段 | 新字段 |\n")
        f.write(f"|--------|--------|\n")
        f.write(f"| WH_NO | warehouse_code |\n")
        f.write(f"| SUPLY_CODE/SUPPLY_CODE | supplier_code |\n")
        f.write(f"| SUPLY_NAME/SUPPLY_NAME | supplier_name |\n")
        f.write(f"| GOODS_NO | material_code |\n")
        f.write(f"| GOODS_NAME | material_name |\n")
        f.write(f"| werks | factory |\n\n")
        
        f.write(f"### 代码层 (camelCase)\n\n")
        f.write(f"| 原字段 | 新字段 |\n")
        f.write(f"|--------|--------|\n")
        f.write(f"| WHNO | warehouseCode |\n")
        f.write(f"| SUPLYCODE/SUPPLYCODE | supplierCode |\n")
        f.write(f"| SUPLYNAME/SUPPLYNAME | supplierName |\n")
        f.write(f"| GOODSNO | materialCode |\n")
        f.write(f"| GOODSNAME | materialName |\n")
        f.write(f"| werks | factory |\n\n")
        
        f.write(f"## ⚠️ 注意事项\n\n")
        f.write(f"1. 请检查修改的文件是否符合预期\n")
        f.write(f"2. 执行 Maven 编译验证无错误\n")
        f.write(f"3. 运行相关业务模块进行功能测试\n")
        f.write(f"4. 数据库字段重命名需单独执行 SQL 脚本\n\n")
        
        if dry_run:
            f.write(f"## 💡 下一步操作\n\n")
            f.write(f"预览完成！如需执行实际替换，请运行:\n\n")
            f.write(f"```bash\n")
            f.write(f"python batch_rename_fields_standardization.py --execute\n")
            f.write(f"```\n\n")
            f.write(f"执行后将:\n")
            f.write(f"- ✅ 自动备份所有待修改文件\n")
            f.write(f"- ✅ 执行批量替换\n")
            f.write(f"- ✅ 生成详细报告\n")
    
    print(f"📄 详细报告已生成：{report_file}")
    print()
    print("=" * 80)
    print("✅ 执行完成!")
    print("=" * 80)
