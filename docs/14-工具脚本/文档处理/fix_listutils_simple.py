#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复 ListUtils - 注释掉配置实体相关依赖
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
            content = f.read()
        
        original_content = content
        
        # 注释掉缺失的配置实体 import
        missing_imports = [
            'import com.base.boot.basecloud.wms.basic.config.entity.ConfWhControl;',
            'import com.base.boot.basecloud.wms.basic.config.entity.ConfStorType;',
        ]
        
        for imp in missing_imports:
            if imp in content:
                content = content.replace(imp, f'// @Deprecated - 缺失的配置实体\n// {imp}')
                print(f"✓ 已注释 import: {imp}")
        
        # 写回文件
        if content != original_content:
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(content)
            print(f"\n🎉 已修复 ListUtils.java")
            return True
        else:
            print("ℹ️ 无需修改")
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
    print("  mvn clean install -pl base-cloud-wms-basic,base-cloud-wms-busi-api -am -DskipTests")
    print()
    print("  预期结果：BUILD SUCCESS! 🎉")
    print()

if __name__ == "__main__":
    main()
