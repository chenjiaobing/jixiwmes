#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
清理 basic 模块中重复的 busi 类
"""

import os
import shutil

def remove_directory(dir_path, description):
    """删除目录"""
    if os.path.exists(dir_path):
        try:
            shutil.rmtree(dir_path)
            print(f"  ✓ 已删除：{description}")
            print(f"    路径：{dir_path}")
            return True
        except Exception as e:
            print(f"  ✗ 删除失败 {description}: {str(e)}")
            return False
    else:
        print(f"  ℹ️  目录不存在，跳过：{description}")
        return None

def main():
    print("=" * 60)
    print("清理 basic 模块中重复的 busi 类".center(60))
    print("=" * 60)
    print()
    
    basic_base = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic"
    
    print("[需要删除的目录]")
    print()
    
    deleted_count = 0
    
    # 删除 busi/entity
    dir_path = os.path.join(basic_base, "busi", "entity")
    if remove_directory(dir_path, "busi/entity"):
        deleted_count += 1
    
    # 删除 busi/service
    dir_path = os.path.join(basic_base, "busi", "service")
    if remove_directory(dir_path, "busi/service"):
        deleted_count += 1
    
    # 删除 busi/mapper
    dir_path = os.path.join(basic_base, "busi", "mapper")
    if remove_directory(dir_path, "busi/mapper"):
        deleted_count += 1
    
    # 删除空的 busi 目录
    dir_path = os.path.join(basic_base, "busi")
    if os.path.exists(dir_path) and not os.listdir(dir_path):
        try:
            os.rmdir(dir_path)
            print(f"  ✓ 已删除空目录：busi")
            print(f"    路径：{dir_path}")
        except:
            pass
    
    print()
    print("=" * 60)
    print(f"🎉 清理完成！共删除 {deleted_count} 个目录".center(60))
    print("=" * 60)
    print()
    print("下一步操作:")
    print()
    print("  重新编译验证:")
    print("  cd D:\\项目代码\\jixiwmes\\java\\base-cloud-module")
    print("  mvn clean install -pl base-cloud-wms-basic,base-cloud-wms-busi-api -am -DskipTests")
    print()
    print("  或编译所有 Phase 1-4:")
    print("  mvn clean install -pl 'base-cloud-wms-basic,base-cloud-wms-busi-api,base-cloud-wms-inbound,base-cloud-wms-outbound,base-cloud-wms-inventory' -am -DskipTests")
    print()

if __name__ == "__main__":
    main()
