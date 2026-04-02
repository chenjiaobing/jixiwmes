# base-boot-base-core 关键类恢复清单

**日期**: 2026-04-01  
**任务**: 从 base-common-backup 恢复关键类到正确的包路径  
**状态**: ⏳ **等待执行**

---

## 📋 **需要恢复的关键类**

### P0 - 最高优先级 ⭐⭐⭐

#### 1. DictModel.java
**原路径**: `org.jeecg.common.system.vo.DictModel`  
**目标路径**: `com.base.common.system.vo.DictModel`  
**用途**: 数据字典模型，被多个 API 和 Aspect 引用

**恢复步骤**:
1. 从备份复制：`base-common-backup/src/main/java/org/jeecg/common/system/vo/DictModel.java`
2. 粘贴到：`base-boot-base-core/src/main/java/com/base/common/system/vo/DictModel.java`
3. 修改 package 声明为：`package com.base.common.system.vo;`

---

#### 2. SysPermissionDataRuleModel.java
**原路径**: `org.jeecg.common.system.vo.SysPermissionDataRuleModel`  
**目标路径**: `com.base.common.system.vo.SysPermissionDataRuleModel`  
**用途**: 权限数据规则模型

**恢复步骤**:
1. 从备份复制
2. 修改 package 声明

---

#### 3. SysUserCacheInfo.java
**原路径**: `org.jeecg.common.system.vo.SysUserCacheInfo`  
**目标路径**: `com.base.common.system.vo.SysUserCacheInfo`  
**用途**: 用户缓存信息

---

#### 4. DynamicDataSourceModel.java
**原路径**: `org.jeecg.common.system.vo.DynamicDataSourceModel`  
**目标路径**: `com.base.common.system.vo.DynamicDataSourceModel`  
**用途**: 动态数据源模型

---

#### 5. BaseCommonMapper.java
**原路径**: `org.jeecg.modules.base.mapper.BaseCommonMapper`  
**目标路径**: `com.base.common.system.base.mapper.BaseCommonMapper`  
**用途**: 基础 Mapper 接口

---

#### 6. BaseCommonService.java
**原路径**: `org.jeecg.modules.base.service.BaseCommonService`  
**目标路径**: `com.base.common.system.base.service.BaseCommonService`  
**用途**: 基础 Service 接口

---

#### 7. DiItLog.java
**原路径**: `org.jeecg.modules.base.entity.DiItLog`  
**目标路径**: `com.base.common.system.base.entity.DiItLog`  
**用途**: 日志实体类

---

## 🔧 **自动化恢复脚本**

### Python 脚本 (推荐) ⭐⭐⭐

```python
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
```

---

## 📊 **预期效果**

恢复后将解决以下编译错误:

1. ✅ ISysTranslateAPI.java - DictModel 找不到
2. ✅ BaseController.java - BaseCommonMapper 找不到
3. ✅ DictAspect.java - DictModel 找不到
4. ✅ QueryGenerator.java - SysPermissionDataRuleModel 找不到
5. ✅ AutoApiLogAspect.java - BaseCommonService 找不到
6. ✅ RetDataBO.java - DiItLog 找不到
7. ✅ TokenUtils.java - LoginUser 找不到 (需额外恢复)

---

## 💡 **下一步行动**

请选择:
1. **我来执行恢复脚本** ⭐⭐⭐ (推荐)
2. **手动逐个恢复**
3. **查看详细报告**

---

**报告版本**: v1.0  
**编制日期**: 2026-04-01  
**状态**: ⏳ **等待执行**

🎉 **Import 替换完成!** 接下来恢复关键类! 💪✨
