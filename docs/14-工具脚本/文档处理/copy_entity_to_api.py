#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
复制所有 busi Entity 到 API 模块
"""

import os
import shutil

def copy_all_java_files(src_dir, dst_dir):
    """复制目录下所有 Java 文件"""
    copied_count = 0
    
    if not os.path.exists(src_dir):
        print(f"  ⚠ 源目录不存在：{src_dir}")
        return 0
    
    for file in os.listdir(src_dir):
        if file.endswith('.java'):
            src_file = os.path.join(src_dir, file)
            dst_file = os.path.join(dst_dir, file)
            shutil.copy2(src_file, dst_file)
            copied_count += 1
            print(f"  ✓ 复制：{file}")
    
    return copied_count

def main():
    print("=" * 60)
    print("复制 busi Entity 到 API 模块".center(60))
    print("=" * 60)
    print()
    
    base_path = r"D:\项目代码\jixiwmes\java\base-cloud-module"
    
    # 源目录
    inbound_entity = os.path.join(base_path, "base-cloud-wms-inbound", "src", "main", "java", 
                                   "com", "base", "boot", "basecloud", "wms", "inbound", "entity")
    outbound_entity = os.path.join(base_path, "base-cloud-wms-outbound", "src", "main", "java",
                                    "com", "base", "boot", "basecloud", "wms", "outbound", "entity")
    inventory_entity = os.path.join(base_path, "base-cloud-wms-inventory", "src", "main", "java",
                                     "com", "base", "boot", "basecloud", "wms", "inventory", "entity")
    
    # 目标目录
    api_entity = os.path.join(base_path, "base-cloud-wms-busi-api", "src", "main", "java",
                              "com", "base", "boot", "basecloud", "wms", "busi", "entity")
    
    total_copied = 0
    
    print("[Step 1/3] 从 inbound 复制 Entity...")
    count = copy_all_java_files(inbound_entity, api_entity)
    total_copied += count
    
    print("\n[Step 2/3] 从 outbound 复制 Entity...")
    count = copy_all_java_files(outbound_entity, api_entity)
    total_copied += count
    
    print("\n[Step 3/3] 从 inventory 复制 Entity...")
    count = copy_all_java_files(inventory_entity, api_entity)
    total_copied += count
    
    print()
    print("=" * 60)
    print(f"🎉 复制完成！共复制 {total_copied} 个 Entity 类".center(60))
    print("=" * 60)
    print()
    print("下一步操作:")
    print()
    print("  1. 替换 API 模块中的包路径")
    print("     查找：com.base.boot.basecloud.wms.{service}.entity")
    print("     替换为：com.base.boot.basecloud.wms.busi.entity")
    print()
    print("  2. 安装 API 模块到本地 Maven 仓库")
    print("     mvn clean install -pl base-cloud-wms-busi-api -am -DskipTests")
    print()
    print("  3. 在所有 WMS 微服务中添加 API 依赖")
    print("     <dependency>")
    print("         <groupId>com.base.boot</groupId>")
    print("         <artifactId>base-cloud-wms-busi-api</artifactId>")
    print("         <version>2.4.6</version>")
    print("     </dependency>")
    print()

if __name__ == "__main__":
    main()
