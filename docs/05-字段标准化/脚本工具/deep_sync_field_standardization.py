#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
全栈字段命名标准化 - 深度同步更新脚本
检查并更新所有 getter/setter 方法、相似字段变体、MyBatis XML 映射等
"""

import os
import re
import shutil
from datetime import datetime

# 配置项目根目录
PROJECT_ROOT = r"d:\项目代码\jixiwmes"

# 定义字段映射规则 (包含所有变体)
FIELD_MAPPINGS = {
    # 仓库编号相关
    'wh_no': 'warehouse_code',
    'WH_NO': 'warehouse_code',
    'whNo': 'warehouseCode',
    'WHNO': 'warehouseCode',
    'warehouse_no': 'warehouse_code',
    'warehouseNo': 'warehouseCode',
    
    # 供应商编码相关
    'su ply_code': 'supplier_code',
    'SUPLY_CODE': 'supplier_code',
    'supply_code': 'supplier_code',
    'SUPPLY_CODE': 'supplier_code',
    'suplyCode': 'supplierCode',
    'SUPLYCODE': 'supplierCode',
    'supplyCode': 'supplierCode',
    'SUPPLYCODE': 'supplierCode',
    'supplier_no': 'supplier_code',
    'supplierNo': 'supplierCode',
    'SUPPLIER_NO': 'supplier_code',
    
    # 供应商名称相关
    'su ply_name': 'supplier_name',
    'SUPLY_NAME': 'supplier_name',
    'supply_name': 'supplier_name',
    'SUPPLY_NAME': 'supplier_name',
    'suplyName': 'supplierName',
    'SUPLYNAME': 'supplierName',
    'supplyName': 'supplierName',
    'SUPPLYNAME': 'supplierName',
    
    # 物料编码相关
    'goods_no': 'material_code',
    'GOODS_NO': 'material_code',
    'goodsNo': 'materialCode',
    'GOODSNO': 'materialCode',
    'material_no': 'material_code',
    'materialNo': 'materialCode',
    'MATERIAL_NO': 'material_code',
    
    # 物料名称相关
    'goods_name': 'material_name',
    'GOODS_NAME': 'material_name',
    'goodsName': 'materialName',
    'GOODSNAME': 'materialName',
    'material_name': 'material_name',  # 已经是正确的
    'materialName': 'materialName',    # 已经是正确的
    
    # 工厂相关
    'werks': 'factory',
    'WERKS': 'factory',
    'plant': 'factory',
    'Plant': 'Factory',
    'factory_no': 'factory',
    'factoryNo': 'factory',
}

# Getter/Setter 映射规则
GETTER_SETTER_MAPPINGS = {
    # 仓库编号
    'getWhNo': 'getWarehouseCode',
    'setWhNo': 'setWarehouseCode',
    'getWHNO': 'getWarehouseCode',
    'setWHNO': 'setWarehouseCode',
    'getWarehouseNo': 'getWarehouseCode',
    'setWarehouseNo': 'setWarehouseCode',
    
    # 供应商编码
    'getSuplyCode': 'getSupplierCode',
    'setSuplyCode': 'setSupplierCode',
    'getSupplyCode': 'getSupplierCode',
    'setSupplyCode': 'setSupplierCode',
    'getSUPLYCODE': 'getSupplierCode',
    'setSUPLYCODE': 'setSupplierCode',
    'getSUPPLYCODE': 'getSupplierCode',
    'setSUPPLYCODE': 'setSupplierCode',
    'getSupplierNo': 'getSupplierCode',
    'setSupplierNo': 'setSupplierCode',
    
    # 供应商名称
    'getSuplyName': 'getSupplierName',
    'setSuplyName': 'setSupplierName',
    'getSupplyName': 'getSupplierName',
    'setSupplyName': 'setSupplierName',
    'getSUPLYNAME': 'getSupplierName',
    'setSUPLYNAME': 'setSupplierName',
    'getSUPPLYNAME': 'getSupplierName',
    'setSUPPLYNAME': 'setSupplierName',
    
    # 物料编码
    'getGoodsNo': 'getMaterialCode',
    'setGoodsNo': 'setMaterialCode',
    'getGOODSNO': 'getMaterialCode',
    'setGOODSNO': 'setMaterialCode',
    'getMaterialNo': 'getMaterialCode',
    'setMaterialNo': 'setMaterialCode',
    
    # 物料名称
    'getGoodsName': 'getMaterialName',
    'setGoodsName': 'setMaterialName',
    'getGOODSNAME': 'getMaterialName',
    'setGOODSNAME': 'setMaterialName',
    
    # 工厂
    'getWerks': 'getFactory',
    'setWerks': 'setFactory',
    'getWERKS': 'getFactory',
    'setWERKS': 'setFactory',
    'getPlant': 'getFactory',
    'setPlant': 'setFactory',
}

# 需要扫描的文件扩展名
TARGET_EXTENSIONS = ['.java', '.vue', '.js', '.xml', '.sql']

# 需要排除的目录
EXCLUDE_DIRS = ['node_modules', 'target', 'backup', '.git', 'logs', 'unpackage']


def should_exclude(path):
    """检查路径是否应该被排除"""
    return any(exclude in path for exclude in EXCLUDE_DIRS)


def backup_file(file_path, backup_dir):
    """备份文件到指定目录"""
    try:
        rel_path = os.path.relpath(file_path, PROJECT_ROOT)
        backup_path = os.path.join(backup_dir, rel_path)
        os.makedirs(os.path.dirname(backup_path), exist_ok=True)
        shutil.copy2(file_path, backup_path)
        return True
    except Exception as e:
        print(f"  ✗ 备份失败：{file_path} - {e}")
        return False


def replace_in_content(content, mappings):
    """在内容中执行替换"""
    replaced_count = 0
    original_content = content
    
    # 按长度降序排序，优先替换长的匹配项
    sorted_mappings = sorted(mappings.items(), key=lambda x: len(x[0]), reverse=True)
    
    for old_text, new_text in sorted_mappings:
        if old_text in content:
            count = content.count(old_text)
            content = content.replace(old_text, new_text)
            replaced_count += count
    
    return content, replaced_count


def scan_and_update(dry_run=True):
    """扫描并执行更新"""
    modified_files = []
    total_replacements = 0
    getter_setter_updates = []
    field_variant_updates = []
    
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    backup_dir = os.path.join(PROJECT_ROOT, f"backup_deep_update_{timestamp}")
    
    print("=" * 80)
    print("全栈字段命名标准化 - 深度同步更新")
    print("=" * 80)
    print()
    
    mode = "🔍 预览模式" if dry_run else "⚙️ 执行模式"
    print(f"当前模式：{mode}")
    print()
    
    # 如果不是预览模式，先创建备份
    if not dry_run:
        print(f"创建备份到：{backup_dir}")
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
            
            try:
                with open(file_path, 'r', encoding='utf-8') as f:
                    content = f.read()
                
                original_content = content
                
                # 1. 执行字段映射替换
                content, field_count = replace_in_content(content, FIELD_MAPPINGS)
                
                # 2. 执行 getter/setter 替换
                content, getter_setter_count = replace_in_content(content, GETTER_SETTER_MAPPINGS)
                
                total_count = field_count + getter_setter_count
                
                if total_count > 0:
                    # 记录修改信息
                    rel_path = os.path.relpath(file_path, PROJECT_ROOT)
                    
                    if getter_setter_count > 0:
                        getter_setter_updates.append({
                            'file': rel_path,
                            'count': getter_setter_count
                        })
                    
                    if field_count > 0:
                        field_variant_updates.append({
                            'file': rel_path,
                            'count': field_count
                        })
                    
                    modified_files.append({
                        'file': file_path,
                        'field_count': field_count,
                        'getter_setter_count': getter_setter_count,
                        'total': total_count
                    })
                    
                    total_replacements += total_count
                    
                    # 保存修改
                    if not dry_run:
                        # 备份文件
                        if not backup_file(file_path, backup_dir):
                            continue
                        
                        # 保存修改后的内容
                        with open(file_path, 'w', encoding='utf-8') as f:
                            f.write(content)
                        
                        print(f"  ✅ {rel_path} (字段:{field_count}, G/S:{getter_setter_count})")
                    else:
                        print(f"  📄 {rel_path} (字段:{field_count}, G/S:{getter_setter_count})")
                
            except Exception as e:
                pass
    
    print()
    print("=" * 80)
    print(f"共发现 {len(modified_files)} 个文件需要修改，总计 {total_replacements} 处替换")
    print("=" * 80)
    print()
    
    # 生成详细报告
    generate_report(modified_files, getter_setter_updates, field_variant_updates, 
                   backup_dir if not dry_run else None, dry_run)
    
    return modified_files, total_replacements


def generate_report(modified_files, getter_setter_updates, field_variant_updates, backup_dir, dry_run):
    """生成详细报告"""
    timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    report_file = os.path.join(PROJECT_ROOT, f"DEEP_SYNC_UPDATE_REPORT_{'DRY_RUN' if dry_run else 'EXECUTED'}_{datetime.now().strftime('%Y%m%d_%H%M%S')}.md")
    
    with open(report_file, 'w', encoding='utf-8') as f:
        f.write(f"# 全栈字段命名标准化 - 深度同步更新报告\n\n")
        f.write(f"**执行时间**: {timestamp}\n")
        f.write(f"**执行模式**: {'预览模式' if dry_run else '实际执行'}\n\n")
        
        f.write(f"## 📊 执行统计\n\n")
        f.write(f"- **修改文件数**: {len(modified_files)}\n")
        f.write(f"- **字段变体替换**: {sum(item['field_count'] for item in modified_files)} 处\n")
        f.write(f"- **Getter/Setter 替换**: {sum(item['getter_setter_count'] for item in modified_files)} 处\n")
        f.write(f"- **总替换数**: {sum(item['total'] for item in modified_files)} 处\n\n")
        
        if backup_dir:
            f.write(f"- **备份目录**: {backup_dir}\n\n")
        
        f.write(f"## ✅ Getter/Setter 方法更新清单\n\n")
        f.write(f"共 {len(getter_setter_updates)} 个文件有 getter/setter 方法更新\n\n")
        f.write(f"| 文件名 | 更新数 |\n")
        f.write(f"|--------|--------|\n")
        for item in sorted(getter_setter_updates, key=lambda x: x['count'], reverse=True)[:50]:
            f.write(f"| `{item['file']}` | {item['count']} |\n")
        if len(getter_setter_updates) > 50:
            f.write(f"\n... 还有 {len(getter_setter_updates) - 50} 个文件\n")
        
        f.write(f"\n## 🔧 字段变体更新清单\n\n")
        f.write(f"共 {len(field_variant_updates)} 个文件有字段变体更新\n\n")
        f.write(f"| 文件名 | 更新数 |\n")
        f.write(f"|--------|--------|\n")
        for item in sorted(field_variant_updates, key=lambda x: x['count'], reverse=True)[:50]:
            f.write(f"| `{item['file']}` | {item['count']} |\n")
        if len(field_variant_updates) > 50:
            f.write(f"\n... 还有 {len(field_variant_updates) - 50} 个文件\n")
        
        f.write(f"\n## 📋 完整修改文件清单\n\n")
        f.write(f"共 {len(modified_files)} 个文件\n\n")
        f.write(f"| 文件名 | 字段替换 | G/S 替换 | 总计 |\n")
        f.write(f"|--------|----------|---------|------|\n")
        for item in sorted(modified_files, key=lambda x: x['total'], reverse=True)[:100]:
            rel_path = os.path.relpath(item['file'], PROJECT_ROOT)
            f.write(f"| `{rel_path}` | {item['field_count']} | {item['getter_setter_count']} | {item['total']} |\n")
        if len(modified_files) > 100:
            f.write(f"\n... 还有 {len(modified_files) - 100} 个文件\n")
        
        f.write(f"\n## 💡 下一步操作\n\n")
        if dry_run:
            f.write(f"预览完成！如需执行实际更新，请运行:\n\n")
            f.write(f"```bash\n")
            f.write(f"python deep_sync_field_standardization.py --execute\n")
            f.write(f"```\n\n")
        else:
            f.write(f"✅ 实际执行完成！\n\n")
            f.write(f"**后续验证步骤**:\n")
            f.write(f"1. 检查备份文件是否完整\n")
            f.write(f"2. 执行 Maven 编译验证\n")
            f.write(f"3. 运行单元测试\n")
            f.write(f"4. 进行功能测试\n\n")
        
        f.write(f"## ⚠️ 注意事项\n\n")
        f.write(f"1. Getter/Setter 方法已批量替换，但需验证 Lombok @Data 注解是否生效\n")
        f.write(f"2. MyBatis XML 中的 resultMap 和 parameterType 已更新，需验证映射关系\n")
        f.write(f"3. 前端 Vue 组件中的字段引用已更新，需验证数据绑定\n")
        f.write(f"4. 常量类中的字段常量可能需要手动调整命名\n")
        f.write(f"5. 部分硬编码的字符串字面量可能需要手动检查和更新\n\n")
    
    print(f"📄 详细报告已生成：{report_file}")
    print()


if __name__ == '__main__':
    import sys
    
    print("\n" + "=" * 80)
    print("🚀 全栈字段命名标准化 - 深度同步更新工具")
    print("=" * 80)
    print()
    print("更新范围:")
    print("  1. Getter/Setter 方法同步")
    print("  2. 相似字段变体统一")
    print("  3. MyBatis XML 映射同步")
    print("  4. 注解字段更新")
    print("  5. 前端 Vue/JS 文件同步")
    print("  6. 常量定义更新")
    print()
    print("=" * 80)
    print()
    
    # 判断运行模式
    dry_run = '--execute' not in sys.argv
    
    if dry_run:
        print("💡 提示：使用 --execute 参数执行实际替换")
        print()
    
    # 执行扫描和更新
    modified_files, total_replacements = scan_and_update(dry_run=dry_run)
    
    print("=" * 80)
    print("✅ 执行完成!")
    print("=" * 80)
