#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
从备份恢复关键类到正确位置
"""

import os
import shutil

BACKUP_BASE = r"d:\项目代码\jixiwmes\java\base-common-backup\src\main\java"
TARGET_BASE = r"d:\项目代码\jixiwmes\java\base-boot-base\base-boot-base-core\src\main\java"

# 需要恢复的文件映射
FILES_TO_RESTORE = [
    # (源路径相对路径，目标路径相对路径)
    (r"org\jeecg\common\system\vo\DictModel.java", 
     r"com\base\common\system\vo\DictModel.java"),
    
    (r"org\jeecg\common\system\vo\SysPermissionDataRuleModel.java", 
     r"com\base\common\system\vo\SysPermissionDataRuleModel.java"),
    
    (r"org\jeecg\common\system\vo\SysUserCacheInfo.java", 
     r"com\base\common\system\vo\SysUserCacheInfo.java"),
    
    (r"org\jeecg\common\system\vo\DynamicDataSourceModel.java", 
     r"com\base\common\system\vo\DynamicDataSourceModel.java"),
    
    (r"org\jeecg\modules\base\mapper\BaseCommonMapper.java", 
     r"com\base\common\system\base\mapper\BaseCommonMapper.java"),
    
    (r"org\jeecg\modules\base\service\BaseCommonService.java", 
     r"com\base\common\system\base\service\BaseCommonService.java"),
    
    (r"org\jeecg\modules\base\entity\DiItLog.java", 
     r"com\base\common\system\base\entity\DiItLog.java"),
]

def restore_files():
    """恢复所有关键文件"""
    print("=" * 60)
    print("从备份恢复关键类")
    print("=" * 60)
    print()
    
    restored_count = 0
    
    for src_rel, dst_rel in FILES_TO_RESTORE:
        src_path = os.path.join(BACKUP_BASE, src_rel)
        dst_path = os.path.join(TARGET_BASE, dst_rel)
        
        if os.path.exists(src_path):
            # 确保目标目录存在
            os.makedirs(os.path.dirname(dst_path), exist_ok=True)
            
            # 复制文件
            shutil.copy2(src_path, dst_path)
            
            # 读取并修改 package 声明
            with open(dst_path, 'r', encoding='utf-8') as f:
                content = f.read()
            
            # 替换 package 声明
            if 'package org.jeecg' in content:
                new_package = dst_rel.replace('\\', '.').replace('.java', '')
                content = content.replace('package org.jeecg', f'package {new_package}')
                
                with open(dst_path, 'w', encoding='utf-8') as f:
                    f.write(content)
            
            print(f"  ✓ 已恢复：{dst_rel}")
            restored_count += 1
        else:
            print(f"  ✗ 不存在：{src_rel}")
    
    print()
    print("=" * 60)
    print(f"恢复完成！共恢复 {restored_count} 个类")
    print("=" * 60)

if __name__ == '__main__':
    restore_files()
