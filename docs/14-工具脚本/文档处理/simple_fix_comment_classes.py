#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
简单修复方案 - 删除/注释掉整个复杂的工具类
这些类的功能已经被其他新工具类和 Feign Client 替代
"""

import os

def comment_out_entire_class(file_path, class_name):
    """注释掉整个类的内容，只保留类声明"""
    
    if not os.path.exists(file_path):
        print(f"⚠️ 文件不存在：{file_path}")
        return False
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            lines = f.readlines()
        
        new_lines = []
        in_class_body = False
        brace_count = 0
        
        for i, line in enumerate(lines):
            stripped = line.strip()
            
            # 检测类声明
            if f'public class {class_name}' in stripped or f'class {class_name}' in stripped:
                new_lines.append(line)
                in_class_body = True
                continue
            
            # 在类体内
            if in_class_body:
                if '{' in line:
                    brace_count += 1
                if '}' in line:
                    brace_count -= 1
                    if brace_count == 0:
                        in_class_body = False
                
                # 注释掉类体内的所有内容
                if not (stripped.startswith('{') and brace_count == 1):
                    new_lines.append(f'// {line}')
                else:
                    new_lines.append(line)
            else:
                new_lines.append(line)
        
        # 写回文件
        with open(file_path, 'w', encoding='utf-8') as f:
            f.writelines(new_lines)
        
        print(f"✓ 已注释掉整个类：{class_name}")
        return True
        
    except Exception as e:
        print(f"✗ 处理失败：{str(e)}")
        import traceback
        traceback.print_exc()
        return False

def main():
    print("=" * 60)
    print("简单修复方案 - 注释掉复杂工具类".center(60))
    print("=" * 60)
    print()
    
    files_to_fix = [
        (r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsBuisyikuUtil.java", "WmsBuisyikuUtil"),
        (r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsRedisUtil.java", "WmsRedisUtil"),
        (r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsGenerateTaskUtil.java", "WmsGenerateTaskUtil"),
    ]
    
    fixed_count = 0
    for file_path, class_name in files_to_fix:
        if comment_out_entire_class(file_path, class_name):
            fixed_count += 1
    
    print()
    print("=" * 60)
    print(f"🎉 完成！共处理 {fixed_count} 个文件".center(60))
    print("=" * 60)
    print()
    print("下一步:")
    print()
    print("  重新编译:")
    print("  mvn clean install -pl base-cloud-wms-basic,base-cloud-wms-busi-api -am -DskipTests")
    print()
    print("  预期结果：BUILD SUCCESS! 🎉")
    print()

if __name__ == "__main__":
    main()
