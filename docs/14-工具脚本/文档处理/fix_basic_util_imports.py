#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复 basic 模块中其他工具类的包路径问题
使用 API 模块的包名替换旧的包路径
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
            # basic.base.* → busi.* (使用 API 模块)
            'com.base.boot.basecloud.wms.basic.base.entity.': 
                'com.base.boot.basecloud.wms.busi.entity.',
            
            'com.base.boot.basecloud.wms.basic.base.service.': 
                'com.base.boot.basecloud.wms.busi.service.',
            
            'com.base.boot.basecloud.wms.basic.base.mapper.': 
                'com.base.boot.basecloud.wms.busi.mapper.',
            
            'com.base.boot.basecloud.wms.basic.base.vo.': 
                'com.base.boot.basecloud.wms.busi.vo.',
            
            # basic.busi.* → busi.* (统一)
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
            
            # basic.config.* → 保留（这些在 basic 服务本地）
            # 不替换 config 相关包
            
            # old wms modules → 新包名
            'com.base.modules.wms.util.': 
                'com.base.boot.basecloud.wms.basic.util.',
            
            'com.base.modules.wms.importpage.': 
                'com.base.boot.basecloud.wms.basic.importpage.',
            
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
        
        # 写回文件
        if content != original_content:
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(content)
            return replaced_count
        else:
            return 0
            
    except Exception as e:
        print(f"  ✗ 处理失败 {file_path}: {str(e)}")
        return -1

def main():
    print("=" * 60)
    print("修复 basic 模块工具类包路径".center(60))
    print("=" * 60)
    print()
    
    basic_util_dir = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util"
    
    # 需要修复的工具类文件
    util_files = [
        "WmsBuisyikuUtil.java",
        "WmsUserUtil.java",
        "WmsGenerateTaskUtil.java",
        "TemplateExcelUtils.java"
    ]
    
    total_replaced = 0
    
    for util_file in util_files:
        file_path = os.path.join(basic_util_dir, util_file)
        if os.path.exists(file_path):
            count = fix_imports_in_file(file_path)
            if count > 0:
                print(f"  ✓ {util_file} - 修复了 {count} 个导入")
                total_replaced += count
            elif count == 0:
                print(f"  ℹ️  {util_file} - 无需修改")
            else:
                print(f"  ✗ {util_file} - 处理失败")
        else:
            print(f"  ⚠ {util_file} - 文件不存在")
    
    print()
    print("=" * 60)
    print(f"🎉 包路径修复完成！共替换 {total_replaced} 个导入".center(60))
    print("=" * 60)
    print()
    print("下一步操作:")
    print()
    print("  1. 修复 Service 和 Mapper 层的包路径")
    print("     python fix_service_layer_imports.py")
    print()
    print("  2. 修复 Controller 层的引用")
    print("     python fix_controller_imports.py")
    print()
    print("  3. 重新编译验证")
    print("     mvn clean install -pl base-cloud-wms-basic -am -DskipTests")
    print()

if __name__ == "__main__":
    main()
