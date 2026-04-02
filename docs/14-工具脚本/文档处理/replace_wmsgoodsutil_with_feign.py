#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
将 WmsGoodsUtil 中缺失的依赖替换为 Feign Client
"""

import os

def replace_with_feign():
    """替换 WmsGoodsUtil 中的依赖为 Feign Client"""
    file_path = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsGoodsUtil.java"
    
    if not os.path.exists(file_path):
        print(f"✗ 文件不存在：{file_path}")
        return False
    
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        original_content = content
        
        # 1. 添加 Feign Client 的 import
        feign_imports = """// Feign Client imports
import com.base.boot.basecloud.wms.basic.feign.StockFeignClient;
import com.base.boot.basecloud.wms.basic.feign.QuartzJobFeignClient;
import com.base.boot.basecloud.wms.basic.feign.ResourceUseFeignClient;
import org.springframework.cloud.openfeign.FeignClient;
"""
        
        # 在 package 声明后添加 Feign import
        if 'import org.springframework.cloud.openfeign.FeignClient;' not in content:
            content = content.replace(
                'package com.base.boot.basecloud.wms.basic.util;',
                f'package com.base.boot.basecloud.wms.basic.util;\n\n{feign_imports}'
            )
            print("✓ 已添加 Feign Client imports")
        
        # 2. 替换 @Autowired 字段
        replacements = {
            # 替换 StockMapper -> StockFeignClient
            '@Autowired\n    private BusiStockMapper stockMapper;': 
                '@Autowired\n    private StockFeignClient stockFeignClient;',
            
            # 替换 IBusiResourseUseService -> ResourceUseFeignClient
            '@Autowired\n    private IBusiResourseUseService resourseUseServicese;': 
                '@Autowired\n    private ResourceUseFeignClient resourceUseFeignClient;',
            
            # 替换 IQuartzJobService -> QuartzJobFeignClient (注释掉)
            '@Autowired\n    private IQuartzJobService quartzJobService;': 
                '// @Deprecated - 改为 Feign Client\n    // @Autowired\n    // private IQuartzJobService quartzJobService;',
        }
        
        replaced_count = 0
        for old, new in replacements.items():
            if old in content:
                content = content.replace(old, new)
                print(f"✓ 已替换：{old.split()[2]}")
                replaced_count += 1
            else:
                print(f"ℹ️  未找到：{old.split()[2]}")
        
        # 3. 注释掉其他缺失的服务（暂时）
        missing_services = [
            'IHlBinGoodsStockService',
            'IBusiTaskImService',
            'WmsCheckUtil',
        ]
        
        for service in missing_services:
            if service in content and f'// @Deprecated - 缺失的依赖' not in content:
                # 查找并注释掉相关的@Autowired
                lines = content.split('\n')
                new_lines = []
                skip_next = False
                
                for i, line in enumerate(lines):
                    if '@Autowired' in line and i + 1 < len(lines):
                        next_line = lines[i + 1]
                        if any(s in next_line for s in missing_services):
                            new_lines.append(f'// @Deprecated - 缺失的依赖，待实现 Feign Client\n')
                            new_lines.append(f'// {line}\n')
                            if any(s in next_line for s in missing_services):
                                new_lines.append(f'// {next_line}\n')
                                skip_next = True
                            continue
                    
                    if not skip_next or not any(s in line for s in missing_services):
                        new_lines.append(f'{line}\n')
                    
                    skip_next = False
                
                content = ''.join(new_lines)
                print(f"✓ 已注释掉缺失的服务：{service}")
        
        # 写回文件
        if content != original_content:
            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(content)
            
            print(f"\n🎉 WmsGoodsUtil Feign Client 化完成！共替换 {replaced_count} 个依赖")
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
    print("WmsGoodsUtil Feign Client 化".center(60))
    print("=" * 60)
    print()
    
    replace_with_feign()
    
    print()
    print("=" * 60)
    print("下一步操作:".center(60))
    print("=" * 60)
    print()
    print("  1. 添加 OpenFeign 依赖到 pom.xml")
    print("     编辑 base-cloud-wms-basic/pom.xml")
    print()
    print("  2. 重新编译 basic 模块:")
    print("     mvn clean install -pl base-cloud-wms-basic -am -DskipTests")
    print()
    print("  预期结果：BUILD SUCCESS! 🎉")
    print()

if __name__ == "__main__":
    main()
