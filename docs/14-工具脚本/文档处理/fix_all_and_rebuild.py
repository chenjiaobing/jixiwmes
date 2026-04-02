#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复 Controller 层的引用问题
并重新编译验证
"""

import os
import subprocess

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
            
            'com.base.boot.basecloud.wms.basic.base.vo.': 
                'com.base.boot.basecloud.wms.busi.vo.',
            
            'com.base.boot.basecloud.wms.basic.busi.entity.': 
                'com.base.boot.basecloud.wms.busi.entity.',
            
            'com.base.boot.basecloud.wms.basic.busi.service.': 
                'com.base.boot.basecloud.wms.busi.service.',
            
            'com.base.boot.basecloud.wms.basic.busi.webapi.entity.': 
                'com.base.boot.basecloud.wms.busi.entity.',
            
            'com.base.boot.basecloud.wms.basic.busi.webapi.service.': 
                'com.base.boot.basecloud.wms.busi.service.',
            
            'com.base.modules.system.entity.': 
                'com.base.modules.system.entity.',  # 保持不变，需要 system 模块
            
            'com.base.modules.system.service.': 
                'com.base.modules.system.service.',  # 保持不变
            
            'com.base.modules.wms.util.WmsCheckUtil': 
                'com.base.boot.basecloud.wms.basic.util.WmsBasicCheckUtil',
            
            'com.base.modules.wms.util.WmsGoodsUtil': 
                'com.base.boot.basecloud.wms.basic.util.WmsMaterialUtil',
            
            'com.base.modules.wms.util.WmsStockUtil': 
                'com.base.boot.basecloud.wms.inventory.util.WmsStockUtil',
            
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
    print("修复 Controller 层并重新编译".center(60))
    print("=" * 60)
    print()
    
    base_dir = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic"
    controller_dir = os.path.join(base_dir, 'controller')
    
    print("[Step 1/3] 修复 Controller 层...")
    total_replaced = 0
    
    if os.path.exists(controller_dir):
        for root, dirs, files in os.walk(controller_dir):
            for file in files:
                if file.endswith('.java'):
                    file_path = os.path.join(root, file)
                    count = fix_imports_in_file(file_path)
                    if count > 0:
                        print(f"  ✓ {os.path.relpath(file_path, base_dir)} - 修复了 {count} 个导入")
                        total_replaced += count
    
    print(f"\n  共替换：{total_replaced} 个导入")
    
    print("\n[Step 2/3] 清理 Maven 缓存...")
    print("  执行：mvn clean")
    
    try:
        result = subprocess.run(
            ['mvn', 'clean'],
            cwd=r'D:\项目代码\jixiwmes\java\base-cloud-module',
            capture_output=True,
            text=True,
            timeout=60
        )
        print("  ✓ Maven clean 完成")
    except Exception as e:
        print(f"  ⚠ Maven clean 警告：{str(e)}")
    
    print("\n[Step 3/3] 重新编译 basic 模块...")
    print("  执行：mvn clean install -pl base-cloud-wms-basic -am -DskipTests")
    print("  (这可能需要几分钟...)")
    print()
    
    try:
        result = subprocess.run(
            ['mvn', 'clean', 'install', '-pl', 'base-cloud-wms-basic', '-am', '-DskipTests'],
            cwd=r'D:\项目代码\jixiwmes\java\base-cloud-module',
            capture_output=True,
            text=True,
            timeout=300  # 5 分钟超时
        )
        
        # 检查编译结果
        if 'BUILD SUCCESS' in result.stdout or 'BUILD SUCCESS' in result.stderr:
            print("\n" + "=" * 60)
            print("🎉🎉🎉 编译成功！BUILD SUCCESS!".center(60))
            print("=" * 60)
            print()
            print("重构工作基本完成！")
            print()
            print("下一步:")
            print("  1. 运行完整测试")
            print("     mvn test -pl base-cloud-wms-basic")
            print()
            print("  2. 启动服务验证功能")
            print("     启动 basic 服务，访问 http://localhost:8081")
            print()
            print("  3. 继续完善其他模块（可选）")
            print("     inbound, outbound, inventory 等服务的详细测试")
            print()
        else:
            print("\n" + "=" * 60)
            print("⚠️  编译仍有错误，需要手动处理".center(60))
            print("=" * 60)
            print()
            print("请查看上面的错误信息，主要可能是:")
            print("  1. 还有未修复的包路径问题")
            print("  2. 缺少某些依赖模块（如 system 模块）")
            print("  3. 需要添加某些 import 语句")
            print()
            print("建议:")
            print("  - 根据错误信息逐个修复")
            print("  - 使用 IDE 的快速修复功能（Alt+Enter）")
            print("  - 检查是否所有需要的模块都已安装到本地 Maven 仓库")
            print()
            
    except subprocess.TimeoutExpired:
        print("\n⚠️  编译超时，可能代码量较大")
        print("  建议直接运行：mvn clean install -pl base-cloud-wms-basic -am -DskipTests")
    except Exception as e:
        print(f"\n✗ 编译过程出错：{str(e)}")

if __name__ == "__main__":
    main()
