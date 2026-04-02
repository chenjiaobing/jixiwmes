#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
WMS Phase 1 - 自动包路径替换脚本
用于批量替换 base-cloud-wms-basic 模块的包路径
"""

import os
import re
import sys

def replace_in_file(file_path, old_pattern, new_pattern):
    """替换文件中的包路径"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 检查是否需要替换
        if old_pattern in content:
            # 替换
            new_content = content.replace(old_pattern, new_pattern)
            
            # 写回
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(new_content)
            
            return True
        return False
    except Exception as e:
        print(f"  ✗ 处理失败 {file_path}: {str(e)}")
        return False

def main():
    print("=" * 60)
    print("WMS Phase 1 - 自动包路径替换".center(60))
    print("=" * 60)
    print()
    
    # 路径配置
    java_base = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java"
    resources_base = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\resources"
    
    # 替换规则
    old_package = "com.base.modules.wms.base"
    new_package = "com.base.boot.basecloud.wms.basic"
    
    print(f"[Step 1/2] 替换 Java 文件包路径...")
    print(f"  源路径：{old_package}")
    print(f"  目标：{new_package}")
    print()
    
    # 统计
    total_files = 0
    modified_files = 0
    
    # 遍历所有 Java 文件
    for root, dirs, files in os.walk(java_base):
        for file in files:
            if file.endswith('.java'):
                total_files += 1
                file_path = os.path.join(root, file)
                
                if replace_in_file(file_path, old_package, new_package):
                    modified_files += 1
                    
                    if modified_files % 50 == 0:
                        print(f"  处理中... {modified_files} 个文件")
    
    print()
    print(f"  ✓ Java 文件包路径修改完成！")
    print(f"    总文件数：{total_files}")
    print(f"    已修改：{modified_files}")
    print()
    
    # 处理 XML 文件
    print(f"[Step 2/2] 替换 Mapper XML namespace...")
    
    mapper_path = os.path.join(resources_base, "mapper")
    xml_modified = 0
    
    if os.path.exists(mapper_path):
        for root, dirs, files in os.walk(mapper_path):
            for file in files:
                if file.endswith('.xml'):
                    file_path = os.path.join(root, file)
                    
                    # 替换 namespace
                    old_ns = f'namespace="com.base.modules.wms.base'
                    new_ns = f'namespace="com.base.boot.basecloud.wms.basic'
                    
                    if replace_in_file(file_path, old_ns, new_ns):
                        xml_modified += 1
        
        print(f"  ✓ Mapper XML namespace 修改完成：{xml_modified} 个文件")
    else:
        print(f"  ℹ Mapper XML 目录不存在，跳过")
    
    print()
    print("=" * 60)
    print("🎉 包路径替换完成！".center(60))
    print("=" * 60)
    print()
    print("下一步操作:")
    print()
    print("  运行 Maven 编译验证:")
    print("  cd D:\\项目代码\\jixiwmes\\java\\base-cloud-module")
    print("  mvn clean package -pl base-cloud-wms-basic -am -DskipTests")
    print()

if __name__ == "__main__":
    main()
