#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
WMS Phase 4 - 库存服务包路径自动替换脚本
"""

import os

def replace_in_file(file_path, old_pattern, new_pattern):
    """替换文件中的包路径"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        if old_pattern in content:
            new_content = content.replace(old_pattern, new_pattern)
            
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(new_content)
            
            return True
        return False
    except Exception as e:
        print(f"  ✗ 处理失败 {file_path}: {str(e)}")
        return False

def main():
    print("=" * 60)
    print("WMS Phase 4 - 库存服务包路径替换".center(60))
    print("=" * 60)
    print()
    
    java_base = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-inventory\src\main\java"
    resources_base = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-inventory\src\main\resources"
    
    old_package = "com.base.modules.wms.busi"
    new_package = "com.base.boot.basecloud.wms.inventory"
    
    print(f"[Step 1/2] 替换 Java 文件包路径...")
    print(f"  源：{old_package}")
    print(f"  目标：{new_package}")
    print()
    
    total_files = 0
    modified_files = 0
    
    for root, dirs, files in os.walk(java_base):
        for file in files:
            if file.endswith('.java'):
                total_files += 1
                file_path = os.path.join(root, file)
                
                if replace_in_file(file_path, old_package, new_package):
                    modified_files += 1
                    
                    if modified_files % 20 == 0:
                        print(f"  处理中... {modified_files} 个文件")
    
    print()
    print(f"✓ Java 文件包路径修改完成！")
    print(f"  总文件数：{total_files}")
    print(f"  已修改：{modified_files}")
    print()
    
    print(f"[Step 2/2] 替换 Mapper XML namespace...")
    
    mapper_path = os.path.join(resources_base, "mapper")
    xml_modified = 0
    
    if os.path.exists(mapper_path):
        for root, dirs, files in os.walk(mapper_path):
            for file in files:
                if file.endswith('.xml'):
                    file_path = os.path.join(root, file)
                    
                    old_ns = f'namespace="com.base.modules.wms.busi'
                    new_ns = f'namespace="com.base.boot.basecloud.wms.inventory'
                    
                    if replace_in_file(file_path, old_ns, new_ns):
                        xml_modified += 1
        
        print(f"  ✓ Mapper XML namespace 修改完成：{xml_modified} 个文件")
    else:
        print(f"  ℹ Mapper XML 目录不存在，跳过")
    
    print()
    print("=" * 60)
    print("🎉 Phase 4 包路径替换完成！".center(60))
    print("=" * 60)
    print()
    print("下一步操作:")
    print()
    print("  1. 添加依赖到 pom.xml:")
    print("     <dependency>")
    print("         <groupId>com.base.boot</groupId>")
    print("         <artifactId>base-cloud-wms-basic</artifactId>")
    print("         <version>2.4.6</version>")
    print("     </dependency>")
    print()
    print("  2. Maven 编译验证:")
    print("     mvn clean package -pl base-cloud-wms-inventory -am -DskipTests")
    print()

if __name__ == "__main__":
    main()
