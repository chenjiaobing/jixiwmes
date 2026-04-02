#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
专门修复 WmsRedisUtil 的包路径问题
"""

import os

def fix_redis_util():
    """修复 WmsRedisUtil.java 的导入"""
    file_path = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsRedisUtil.java"
    
    if not os.path.exists(file_path):
        print(f"✗ 文件不存在：{file_path}")
        return False
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        original_content = content
        
        # 替换包路径
        import_map = {
            'com.base.boot.basecloud.wms.basic.base.entity.': 
                'com.base.boot.basecloud.wms.busi.entity.',
            
            'com.base.boot.basecloud.wms.basic.config.entity.': 
                'com.base.boot.basecloud.wms.basic.config.entity.',  # 保留 config
            
            'com.base.boot.basecloud.wms.basic.base.service.': 
                'com.base.boot.basecloud.wms.busi.service.',
        }
        
        replaced_count = 0
        for old_import, new_import in import_map.items():
            if old_import in content:
                count = content.count(old_import)
                content = content.replace(old_import, new_import)
                replaced_count += count
                print(f"  ✓ 替换了 {count} 个：{old_import[:50]}...")
        
        if content != original_content:
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(content)
            print(f"\n🎉 WmsRedisUtil 修复完成！共替换 {replaced_count} 个导入")
            return True
        else:
            print("ℹ️ 无需修改")
            return True
            
    except Exception as e:
        print(f"✗ 处理失败：{str(e)}")
        return False

if __name__ == "__main__":
    print("=" * 60)
    print("修复 WmsRedisUtil 包路径".center(60))
    print("=" * 60)
    print()
    
    fix_redis_util()
    
    print()
    print("=" * 60)
    print("下一步：重新编译".center(60))
    print("=" * 60)
