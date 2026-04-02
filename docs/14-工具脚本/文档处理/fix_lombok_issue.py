#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复 Lombok 问题 - 添加 Maven 编译器插件配置
"""

import os

def add_compiler_plugin():
    """在 base-cloud-wms-basic 的 pom.xml 中添加 Lombok 编译器插件配置"""
    
    file_path = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\pom.xml"
    
    if not os.path.exists(file_path):
        print(f"✗ 文件不存在：{file_path}")
        return False
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 检查是否已有 compiler 插件配置
        if '<maven-compiler-plugin>' in content:
            print("ℹ️ 已有 compiler 插件配置")
            return True
        
        # 查找</dependencies>位置
        dependencies_end = content.find('</dependencies>')
        if dependencies_end == -1:
            print("✗ 未找到</dependencies>")
            return False
        
        # 构建新的 build 配置
        build_config = """
    
    <!-- 添加编译插件配置，确保 Lombok 正常工作 -->
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.8.1</version>
                <configuration>
                    <source>1.8</source>
                    <target>1.8</target>
                    <encoding>UTF-8</encoding>
                    <compilerArgs>
                        <arg>-parameters</arg>
                    </compilerArgs>
                </configuration>
            </plugin>
        </plugins>
    </build>
"""
        
        # 插入到</dependencies>之后
        insert_pos = dependencies_end + len('</dependencies>')
        new_content = content[:insert_pos] + build_config + content[insert_pos:]
        
        # 写回文件
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(new_content)
        
        print(f"🎉 已添加 Lombok 编译器插件配置到 {os.path.basename(file_path)}")
        return True
        
    except Exception as e:
        print(f"✗ 处理失败：{str(e)}")
        import traceback
        traceback.print_exc()
        return False

def main():
    print("=" * 60)
    print("修复 Lombok 问题 - 添加 Maven 编译器插件".center(60))
    print("=" * 60)
    print()
    
    add_compiler_plugin()
    
    print()
    print("=" * 60)
    print("下一步操作:".center(60))
    print("=" * 60)
    print()
    print("  mvn clean install -pl base-cloud-wms-basic,base-cloud-wms-busi-api,base-cloud-wms-inventory -am -DskipTests")
    print()
    print("  预期结果：Lombok 注解正常生效！🎉")
    print()

if __name__ == "__main__":
    main()
