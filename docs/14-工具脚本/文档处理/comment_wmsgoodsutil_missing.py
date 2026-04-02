#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
临时注释掉 WmsGoodsUtil 中缺失的依赖
"""

import os

def comment_out_missing_imports():
    """注释掉缺失的 import 和@Autowired 字段"""
    file_path = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsGoodsUtil.java"
    
    if not os.path.exists(file_path):
        print(f"✗ 文件不存在：{file_path}")
        return False
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            lines = f.readlines()
        
        modified = False
        new_lines = []
        
        # 需要注释掉的导入
        missing_imports = [
            'com.base.modules.Hl',
            'com.base.modules.lwwms',
            'com.base.modules.quartz',
            'com.base.boot.basecloud.wms.basic.busi',
            'com.base.boot.basecloud.wms.basic.base',
        ]
        
        # 需要注释掉的@Autowired 字段
        missing_autowired = [
            'private WmsCheckUtil wmsCheckUtil',
            'private IBusiResourseUseService resourseUseServicese',
            'private BusiStockMapper stockMapper',
            'private IHlBinGoodsStockService binGoodsStockService',
            'private IQuartzJobService quartzJobService',
            'private IBusiTaskImService busiTaskImService',
        ]
        
        skip_next_line = False
        
        for i, line in enumerate(lines):
            should_comment = False
            
            # 检查是否需要注释
            for missing in missing_imports:
                if missing in line and line.strip().startswith('import'):
                    should_comment = True
                    break
            
            for missing_field in missing_autowired:
                if missing_field in line:
                    should_comment = True
                    break
            
            # 如果是@Autowired，标记下一行也要注释
            if '@Autowired' in line.strip():
                # 检查下一行是否有缺失的字段
                if i + 1 < len(lines):
                    next_line = lines[i + 1]
                    for missing_field in missing_autowired:
                        if missing_field in next_line:
                            skip_next_line = True
                            break
            
            if should_comment or skip_next_line:
                if not line.strip().startswith('//'):
                    new_lines.append('// @Deprecated - 缺失的依赖，待修复\n')
                    new_lines.append('// ' + line)
                    modified = True
                    print(f"✓ 已注释第 {len(new_lines)} 行")
                else:
                    new_lines.append(line)
                skip_next_line = False
            else:
                new_lines.append(line)
        
        if modified:
            with open(file_path, 'w', encoding='utf-8') as f:
                f.writelines(new_lines)
            print(f"\n🎉 WmsGoodsUtil 修复完成！")
            return True
        else:
            print("ℹ️ 无需修改")
            return True
            
    except Exception as e:
        print(f"✗ 处理失败：{str(e)}")
        return False

def main():
    print("=" * 60)
    print("注释掉 WmsGoodsUtil 中缺失的依赖".center(60))
    print("=" * 60)
    print()
    
    comment_out_missing_imports()
    
    print()
    print("=" * 60)
    print("下一步操作:".center(60))
    print("=" * 60)
    print()
    print("  重新编译 basic 模块:")
    print("  mvn clean install -pl base-cloud-wms-basic -am -DskipTests")
    print()
    print("  预期结果：BUILD SUCCESS! 🎉")
    print()

if __name__ == "__main__":
    main()
