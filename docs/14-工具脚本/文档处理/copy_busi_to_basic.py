#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
复制 busi 相关类到 basic 模块解决依赖问题
"""

import os
import shutil

def copy_files_recursive(src_dir, dst_dir, file_patterns):
    """递归复制符合模式的文件"""
    copied_count = 0
    
    for root, dirs, files in os.walk(src_dir):
        for file in files:
            # 检查文件名是否包含任何模式
            should_copy = any(pattern.lower() in file.lower() for pattern in file_patterns)
            
            if should_copy:
                # 创建目标目录
                rel_path = os.path.relpath(root, src_dir)
                dst_subdir = os.path.join(dst_dir, rel_path)
                os.makedirs(dst_subdir, exist_ok=True)
                
                # 复制文件
                src_file = os.path.join(root, file)
                dst_file = os.path.join(dst_subdir, file)
                shutil.copy2(src_file, dst_file)
                copied_count += 1
                
                print(f"  ✓ 复制：{file}")
    
    return copied_count

def main():
    print("=" * 60)
    print("复制 busi 相关类到 basic 模块".center(60))
    print("=" * 60)
    print()
    
    # 源目录
    inbound_base = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-inbound\src\main\java\com\base\boot\basecloud\wms\inbound"
    outbound_base = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-outbound\src\main\java\com\base\boot\basecloud\wms\outbound"
    inventory_base = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-inventory\src\main\java\com\base\boot\basecloud\wms\inventory"
    
    # 目标目录
    target_base = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\busi"
    
    # 需要复制的文件模式（从错误日志中提取）
    patterns_entity = [
        'BusiStock', 'BusiStockWv', 'BusiIm', 'BusiPo', 'BusiShouhuo',
        'BusiOm', 'BusiSale', 'BusiPandian', 'BusiDiaobo'
    ]
    
    patterns_service = [
        'IBusiStockService', 'IBusiStockWvService', 'IBusiTaskImService',
        'IBusiImService', 'IBusiPoService', 'IBusiShouhuoService',
        'IBusiOmService', 'IBusiSaleService', 'IBusiPandianService',
        'IBusiDiaoboService'
    ]
    
    patterns_mapper = [
        'BusiStockMapper', 'BusiStockWvMapper', 'BusiImMapper',
        'BusiPoMapper', 'BusiShouhuoMapper', 'BusiOmMapper',
        'BusiSaleMapper', 'BusiPandianMapper', 'BusiDiaoboMapper'
    ]
    
    total_copied = 0
    
    # 复制 Entity
    print("[Step 1/3] 复制 Entity 类...")
    for src_base in [inbound_base, outbound_base, inventory_base]:
        src_entity = os.path.join(src_base, "entity")
        if os.path.exists(src_entity):
            count = copy_files_recursive(src_entity, os.path.join(target_base, "entity"), patterns_entity)
            total_copied += count
    
    # 复制 Service 接口
    print("\n[Step 2/3] 复制 Service 接口...")
    for src_base in [inbound_base, outbound_base, inventory_base]:
        src_service = os.path.join(src_base, "service")
        if os.path.exists(src_service):
            count = copy_files_recursive(src_service, os.path.join(target_base, "service"), patterns_service)
            total_copied += count
    
    # 复制 Mapper 接口
    print("\n[Step 3/3] 复制 Mapper 接口...")
    for src_base in [inbound_base, outbound_base, inventory_base]:
        src_mapper = os.path.join(src_base, "mapper")
        if os.path.exists(src_mapper):
            count = copy_files_recursive(src_mapper, os.path.join(target_base, "mapper"), patterns_mapper)
            total_copied += count
    
    print()
    print("=" * 60)
    print(f"🎉 复制完成！共复制 {total_copied} 个文件".center(60))
    print("=" * 60)
    print()
    print("下一步操作:")
    print()
    print("  重新编译 Phase 1:")
    print("  mvn clean package -pl base-cloud-wms-basic -am -DskipTests")
    print()

if __name__ == "__main__":
    main()
