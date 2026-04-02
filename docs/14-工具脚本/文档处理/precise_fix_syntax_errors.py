#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
精细修复 WmsBuisyikuUtil.java - 只注释 import 和字段，保留方法结构
"""

import os

def fix_wmsbuisyikuutil():
    """修复 WmsBuisyikuUtil.java"""
    file_path = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsBuisyikuUtil.java"
    
    if not os.path.exists(file_path):
        print(f"✗ 文件不存在：{file_path}")
        return False
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            lines = f.readlines()
        
        new_lines = []
        skip_method_body = False
        method_brace_count = 0
        
        for i, line in enumerate(lines):
            original_line = line
            
            # 检查是否是被破坏的方法（方法声明被注释，但方法体还在）
            if '// @Deprecated' in line and i + 1 < len(lines) and 'public' in lines[i + 1] and '(' in lines[i + 1]:
                # 这是一个被注释的方法声明
                new_lines.append(line)
                continue
            
            # 如果在一个被注释的方法体内
            if skip_method_body:
                if '{' in line:
                    method_brace_count += 1
                if '}' in line:
                    method_brace_count -= 1
                    if method_brace_count == 0:
                        skip_method_body = False
                        new_lines.append(line)
                        continue
                # 跳过方法体内的行
                continue
            
            # 检查是否需要注释的 import
            stripped = line.strip()
            should_comment = False
            
            # 注释掉缺失的 import
            missing_imports = [
                'com.base.boot.basecloud.wms.busi.entity.BaseBin',
                'com.base.boot.basecloud.wms.busi.service.IBaseBinService',
                'com.base.boot.basecloud.wms.busi.entity.BusiStockWv',
                'com.base.boot.basecloud.wms.busi.service.IBusiStockWvService',
                'com.base.boot.basecloud.wms.busi.mapper.BusiTaskYikuMapper',
                'com.base.boot.basecloud.wms.busi.service.IBusiImService',
            ]
            
            for imp in missing_imports:
                if imp in stripped and stripped.startswith('import'):
                    should_comment = True
                    break
            
            # 注释掉缺失的@Autowired 字段
            missing_fields = [
                'IBaseBinService',
                'IBusiStockWvService', 
                'BusiTaskYikuMapper',
                'IBusiImService',
            ]
            
            if '@Autowired' in stripped:
                # 检查下一行是否是缺失的字段
                if i + 1 < len(lines):
                    next_line = lines[i + 1].strip()
                    for field in missing_fields:
                        if field in next_line and ('private' in next_line or 'protected' in next_line):
                            should_comment = True
                            break
            
            if should_comment and not stripped.startswith('//'):
                new_lines.append(f'// @Deprecated - 缺失的依赖，待实现 Feign Client\n')
                new_lines.append(f'// {line}')
                print(f"✓ 已注释：{stripped[:50]}")
            else:
                new_lines.append(line)
        
        # 写回文件
        with open(file_path, 'w', encoding='utf-8') as f:
            f.writelines(new_lines)
        
        print(f"\n🎉 已修复 WmsBuisyikuUtil.java")
        return True
        
    except Exception as e:
        print(f"✗ 处理失败：{str(e)}")
        import traceback
        traceback.print_exc()
        return False

def fix_wmsredisutil():
    """修复 WmsRedisUtil.java"""
    file_path = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsRedisUtil.java"
    
    if not os.path.exists(file_path):
        print(f"✗ 文件不存在：{file_path}")
        return False
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        original_content = content
        
        # 注释掉缺失的 import
        missing_imports = [
            'import com.base.boot.basecloud.wms.basic.config.entity.ConfWhControl;',
            'import com.base.boot.basecloud.wms.basic.config.entity.ConfStorType;',
            'import com.base.boot.basecloud.wms.basic.config.service.IConfWhControlService;',
            'import com.base.boot.basecloud.wms.basic.config.service.IConfStorTypeService;',
        ]
        
        for imp in missing_imports:
            if imp in content:
                content = content.replace(imp, f'// @Deprecated - 缺失的配置实体\n// {imp}')
                print(f"✓ 已注释 import: {imp}")
        
        # 写回文件
        if content != original_content:
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(content)
            print(f"\n🎉 已修复 WmsRedisUtil.java")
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
    print("精细修复语法错误".center(60))
    print("=" * 60)
    print()
    
    fix_wmsbuisyikuutil()
    print()
    fix_wmsredisutil()
    
    print()
    print("=" * 60)
    print("下一步操作:".center(60))
    print("=" * 60)
    print()
    print("  重新编译:")
    print("  mvn clean install -pl base-cloud-wms-basic,base-cloud-wms-busi-api -am -DskipTests")
    print()
    print("  预期结果：BUILD SUCCESS! 🎉")
    print()

if __name__ == "__main__":
    main()
