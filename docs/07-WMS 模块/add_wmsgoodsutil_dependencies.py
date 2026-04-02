#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
为 basic 模块添加 WmsGoodsUtil 所需的所有 Maven 依赖
"""

import xml.etree.ElementTree as ET
from xml.dom import minidom
import os

def add_dependencies():
    """添加缺失的依赖到 pom.xml"""
    pom_path = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\pom.xml"
    
    # 需要添加的依赖列表
    new_dependencies = [
        # System Local API - 已经添加
        {
            'groupId': 'com.base.boot',
            'artifactId': 'base-system-local-api',
            'version': '2.4.6'
        },
        
        # Hl 模块 (宏立)
        {
            'groupId': 'com.base.modules',
            'artifactId': 'base-boot-module-hl',
            'version': '2.4.6'
        },
        
        # LWWMS 模块 (物流 WMS)
        {
            'groupId': 'com.base.modules',
            'artifactId': 'base-boot-module-lwwms',
            'version': '2.4.6'
        },
        
        # Quartz 定时任务
        {
            'groupId': 'com.base.boot',
            'artifactId': 'base-quartz-local-api',
            'version': '2.4.6'
        },
        
        # WebAPI 相关
        {
            'groupId': 'com.base.boot',
            'artifactId': 'base-webapi-local-api',
            'version': '2.4.6'
        },
    ]
    
    try:
        # 读取 pom.xml
        tree = ET.parse(pom_path)
        root = tree.getroot()
        
        # 定义命名空间
        ns = {'maven': 'http://maven.apache.org/POM/4.0.0'}
        
        # 查找 dependencies 节点
        deps_node = root.find('.//maven:dependencies', ns)
        
        if deps_node is None:
            print("✗ 未找到 dependencies 节点")
            return False
        
        added_count = 0
        for dep in new_dependencies:
            # 检查依赖是否已存在
            existing = deps_node.find(
                f'.//maven:dependency[maven:artifactId="{dep["artifactId"]}"]',
                ns
            )
            
            if existing is None:
                # 创建新的 dependency 节点
                dep_elem = ET.SubElement(deps_node, 'dependency')
                
                group_id = ET.SubElement(dep_elem, 'groupId')
                group_id.text = dep['groupId']
                
                artifact_id = ET.SubElement(dep_elem, 'artifactId')
                artifact_id.text = dep['artifactId']
                
                version = ET.SubElement(dep_elem, 'version')
                version.text = dep['version']
                
                print(f"✓ 已添加依赖：{dep['groupId']}:{dep['artifactId']}:{dep['version']}")
                added_count += 1
            else:
                print(f"ℹ️  依赖已存在：{dep['artifactId']}")
        
        if added_count > 0:
            # 格式化输出
            xml_str = ET.tostring(root, encoding='unicode')
            dom = minidom.parseString(xml_str)
            pretty_xml = dom.toprettyxml(indent='\t')
            
            # 写回文件
            with open(pom_path, 'w', encoding='utf-8') as f:
                f.write(pretty_xml)
            
            print(f"\n🎉 成功添加 {added_count} 个依赖到 pom.xml")
            return True
        else:
            print("\nℹ️ 所有依赖都已存在")
            return True
            
    except Exception as e:
        print(f"✗ 处理失败：{str(e)}")
        return False

def main():
    print("=" * 60)
    print("添加 WmsGoodsUtil 所需的 Maven 依赖".center(60))
    print("=" * 60)
    print()
    
    add_dependencies()
    
    print()
    print("=" * 60)
    print("下一步操作:".center(60))
    print("=" * 60)
    print()
    print("  重新编译 basic 模块:")
    print("  mvn clean install -pl base-cloud-wms-basic -am -DskipTests")
    print()
    print("  预期结果：BUILD SUCCESS! 🎉")
    print()

if __name__ == "__main__":
    main()
