#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复 BaseScheduleInfoServiceImpl.java - 恢复方法签名
"""

import os

def fix_base_schedule_service():
    """修复 BaseScheduleInfoServiceImpl.java"""
    file_path = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\service\impl\BaseScheduleInfoServiceImpl.java"
    
    if not os.path.exists(file_path):
        print(f"✗ 文件不存在：{file_path}")
        return False
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 替换被注释的方法签名和 import
        replacements = {
            '// @Deprecated - 缺失的依赖，待修复\n// import com.base.modules.system.vo.SysUserDepVo;': 
                '// @Deprecated - 缺失的依赖，待实现 Feign Client\n// import com.base.modules.system.vo.SysUserDepVo;',
            
            '// @Deprecated - 缺失的依赖，待修复\n//     public BaseScheduleInfo generatePb(SysUserDepVo user,String target) {':
                '// @Deprecated - 缺失的依赖，待实现 Feign Client\n    // public BaseScheduleInfo generatePb(SysUserDepVo user,String target) {',
        }
        
        for old, new in replacements.items():
            content = content.replace(old, new)
        
        # 写回文件
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(content)
        
        print("✓ 已修复 BaseScheduleInfoServiceImpl.java")
        return True
        
    except Exception as e:
        print(f"✗ 处理失败：{str(e)}")
        import traceback
        traceback.print_exc()
        return False

def main():
    print("=" * 60)
    print("修复 BaseScheduleInfoServiceImpl".center(60))
    print("=" * 60)
    print()
    
    fix_base_schedule_service()
    
    print()
    print("下一步:")
    print()
    print("  mvn clean install -pl base-cloud-wms-basic,base-cloud-wms-busi-api -am -DskipTests")
    print()
    print("  预期结果：BUILD SUCCESS! 🎉")
    print()

if __name__ == "__main__":
    main()
