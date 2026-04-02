#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复 Service 和 Mapper 层的包路径问题
"""

import os

def fix_imports_in_file(file_path):
    """修复单个文件的导入"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        original_content = content
        
        # 需要替换的包路径映射
        import_map = {
            'com.base.boot.basecloud.wms.basic.base.entity.': 
                'com.base.boot.basecloud.wms.busi.entity.',
            
            'com.base.boot.basecloud.wms.basic.base.service.': 
                'com.base.boot.basecloud.wms.busi.service.',
            
            'com.base.boot.basecloud.wms.basic.base.mapper.': 
                'com.base.boot.basecloud.wms.busi.mapper.',
            
            'com.base.boot.basecloud.wms.basic.base.vo.': 
                'com.base.boot.basecloud.wms.busi.vo.',
            
            'com.base.boot.basecloud.wms.basic.busi.entity.': 
                'com.base.boot.basecloud.wms.busi.entity.',
            
            'com.base.boot.basecloud.wms.basic.busi.service.': 
                'com.base.boot.basecloud.wms.busi.service.',
            
            'com.base.boot.basecloud.wms.basic.busi.mapper.': 
                'com.base.boot.basecloud.wms.busi.mapper.',
            
            'com.base.boot.basecloud.wms.basic.busi.webapi.entity.': 
                'com.base.boot.basecloud.wms.busi.entity.',
            
            'com.base.boot.basecloud.wms.basic.busi.webapi.service.': 
                'com.base.boot.basecloud.wms.busi.service.',
            
            'com.base.modules.system.vo.': 
                'com.base.modules.system.vo.',  # 这个保持不变，需要 system 模块
            
            'com.base.modules.wms.busi.entity.': 
                'com.base.boot.basecloud.wms.busi.entity.',
            
            'com.base.modules.wms.busi.service.': 
                'com.base.boot.basecloud.wms.busi.service.',
        }
        
        replaced_count = 0
        for old_import, new_import in import_map.items():
            if old_import in content:
                content = content.replace(old_import, new_import)
                replaced_count += 1
        
        if content != original_content:
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(content)
            return replaced_count
        else:
            return 0
            
    except Exception as e:
        print(f"  ✗ 处理失败 {file_path}: {str(e)}")
        return -1

def find_and_fix_files(base_dir, sub_dirs, extensions=['.java']):
    """查找并修复指定目录下的所有文件"""
    total_replaced = 0
    
    for sub_dir in sub_dirs:
        dir_path = os.path.join(base_dir, sub_dir)
        if not os.path.exists(dir_path):
            continue
        
        for root, dirs, files in os.walk(dir_path):
            for file in files:
                if any(file.endswith(ext) for ext in extensions):
                    file_path = os.path.join(root, file)
                    count = fix_imports_in_file(file_path)
                    if count > 0:
                        print(f"  ✓ {os.path.relpath(file_path, base_dir)} - 修复了 {count} 个导入")
                        total_replaced += count
    
    return total_replaced

def main():
    print("=" * 60)
    print("修复 Service 和 Mapper 层包路径".center(60))
    print("=" * 60)
    print()
    
    base_dir = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic"
    
    # 需要修复的子目录
    service_dirs = ['service', 'service/impl']
    mapper_dirs = ['mapper']
    
    print("[Step 1/2] 修复 Service 层...")
    service_count = find_and_fix_files(base_dir, service_dirs)
    
    print("\n[Step 2/2] 修复 Mapper 层...")
    mapper_count = find_and_fix_files(base_dir, mapper_dirs)
    
    print()
    print("=" * 60)
    print(f"🎉 Service/Mapper 层修复完成！共替换 {service_count + mapper_count} 个导入".center(60))
    print(f"  Service 层：{service_count} 个".center(60))
    print(f"  Mapper 层：{mapper_count} 个".center(60))
    print("=" * 60)
    print()
    print("下一步操作:")
    print()
    print("  1. 修复 Controller 层的引用")
    print("     python fix_controller_imports.py")
    print()
    print("  2. 重新编译验证")
    print("     mvn clean install -pl base-cloud-wms-basic -am -DskipTests")
    print()

if __name__ == "__main__":
    main()
