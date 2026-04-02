#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
添加 base-cloud-wms-busi-api 依赖到所有 WMS 模块
"""

import os
import re

def add_dependency_to_pom(pom_path):
    """在 pom.xml 中添加 API 依赖"""
    
    api_dependency = """        <!-- WMS Bussi API -->
        <dependency>
            <groupId>com.base.boot</groupId>
            <artifactId>base-cloud-wms-busi-api</artifactId>
            <version>2.4.6</version>
        </dependency>
"""
    
    try:
        with open(pom_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 检查是否已存在该依赖
        if 'base-cloud-wms-busi-api' in content:
            print(f"  ℹ️  {os.path.basename(os.path.dirname(pom_path))} - 依赖已存在，跳过")
            return False
        
        # 找到 dependencies 结束标签
        match = re.search(r'</dependencies>', content)
        if not match:
            print(f"  ✗ {os.path.basename(os.path.dirname(pom_path))} - 未找到</dependencies>")
            return False
        
        # 在</dependencies>之前插入
        insert_pos = match.start()
        new_content = content[:insert_pos] + api_dependency + content[insert_pos:]
        
        with open(pom_path, 'w', encoding='utf-8') as f:
            f.write(new_content)
        
        print(f"  ✓ {os.path.basename(os.path.dirname(pom_path))} - 依赖已添加")
        return True
        
    except Exception as e:
        print(f"  ✗ {os.path.basename(os.path.dirname(pom_path))} - 处理失败：{str(e)}")
        return False

def main():
    print("=" * 60)
    print("添加 base-cloud-wms-busi-api 依赖到所有 WMS 模块".center(60))
    print("=" * 60)
    print()
    
    base_path = r"D:\项目代码\jixiwmes\java\base-cloud-module"
    
    modules = [
        'base-cloud-wms-basic',
        'base-cloud-wms-inbound',
        'base-cloud-wms-outbound',
        'base-cloud-wms-inventory',
        'base-cloud-wms-pda',
        'base-cloud-wms-print',
        'base-cloud-wms-agv'
    ]
    
    added_count = 0
    
    for module in modules:
        pom_path = os.path.join(base_path, module, 'pom.xml')
        if os.path.exists(pom_path):
            if add_dependency_to_pom(pom_path):
                added_count += 1
        else:
            print(f"  ⚠ {module} - pom.xml 不存在")
    
    print()
    print("=" * 60)
    print(f"🎉 依赖添加完成！共添加 {added_count} 个模块".center(60))
    print("=" * 60)
    print()
    print("下一步操作:")
    print()
    print("  运行清理脚本:")
    print("  python cleanup_basic_busi.py")
    print()

if __name__ == "__main__":
    main()
