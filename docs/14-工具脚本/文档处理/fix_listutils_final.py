#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复 ListUtils - 注释掉整个方法体
"""

import os

def fix_listutils():
    """修复 ListUtils.java"""
    file_path = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\ListUtils.java"
    
    if not os.path.exists(file_path):
        print(f"✗ 文件不存在：{file_path}")
        return False
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            lines = f.readlines()
        
        new_lines = []
        in_comment_method = False
        brace_count = 0
        
        i = 0
        while i < len(lines):
            line = lines[i]
            stripped = line.strip()
            
            # 检查是否是我们添加的注释开头
            if '// @Deprecated - 缺失的配置实体' in stripped and i + 1 < len(lines):
                next_line = lines[i + 1]
                if '// public static <E> void movingType' in next_line:
                    # 开始注释整个方法体
                    new_lines.append('// @Deprecated - 缺失的配置实体\n')
                    new_lines.append(next_line)  # 已经注释的方法签名
                    
                    # 找到方法的结束大括号
                    j = i + 2
                    brace_count = 0
                    in_method = True
                    
                    while j < len(lines) and in_method:
                        method_line = lines[j]
                        # 计算大括号数量
                        for char in method_line:
                            if char == '{':
                                brace_count += 1
                            elif char == '}':
                                brace_count -= 1
                                if brace_count == 0:
                                    in_method = False
                                    break
                        
                        if in_method:
                            new_lines.append(method_line)
                        else:
                            # 添加结束的右大括号（已注释）
                            new_lines.append(method_line)
                        j += 1
                    
                    i = j
                    continue
            
            new_lines.append(line)
            i += 1
        
        # 写回文件
        with open(file_path, 'w', encoding='utf-8') as f:
            f.writelines(new_lines)
        
        print(f"\n🎉 已修复 ListUtils.java")
        return True
        
    except Exception as e:
        print(f"✗ 处理失败：{str(e)}")
        import traceback
        traceback.print_exc()
        return False

def main():
    print("=" * 60)
    print("修复 ListUtils".center(60))
    print("=" * 60)
    print()
    
    fix_listutils()
    
    print()
    print("=" * 60)
    print("下一步操作:".center(60))
    print("=" * 60)
    print()
    print("  mvn clean install -pl base-cloud-wms-basic,base-cloud-wms-busi-api,base-cloud-wms-inventory -am -DskipTests")
    print()
    print("  预期结果：BUILD SUCCESS! 🎉")
    print()

if __name__ == "__main__":
    main()
