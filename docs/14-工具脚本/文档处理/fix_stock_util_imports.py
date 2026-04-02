#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
修复 WmsStockUtil 的导入路径 - 使用 API 模块
"""

def main():
    file_path = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-inventory\src\main\java\com\base\boot\basecloud\wms\inventory\util\WmsStockUtil.java"
    
    print("=" * 60)
    print("修复 WmsStockUtil 导入路径".center(60))
    print("=" * 60)
    print()
    
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # 需要替换的导入映射
    import_map = {
        # basic.base.entity.* → busi.entity (从 API 模块)
        'import com.base.boot.basecloud.wms.basic.base.entity.': 
            'import com.base.boot.basecloud.wms.busi.entity.',
        
        # basic.base.service.* → busi.service (从 API 模块，但 Service 接口应该通过 Feign 调用)
        'import com.base.boot.basecloud.wms.basic.base.service.': 
            'import com.base.boot.basecloud.wms.busi.service.',
        
        # basic.busi.entity.* → busi.entity (统一)
        'import com.base.boot.basecloud.wms.basic.busi.entity.': 
            'import com.base.boot.basecloud.wms.busi.entity.',
        
        # basic.busi.service.* → 这些应该移除或改为 Feign Client
        'import com.base.boot.basecloud.wms.basic.busi.service.IBusiStockService;': 
            '// TODO: 改为 Feign Client 调用\n    // import com.base.boot.basecloud.wms.basic.busi.service.IBusiStockService;',
        
        'import com.base.boot.basecloud.wms.basic.busi.service.IBusiTaskImService;': 
            '// TODO: 改为 Feign Client 调用\n    // import com.base.boot.basecloud.wms.basic.busi.service.IBusiTaskImService;',
        
        # basic.busi.webapi.entity.* → busi.entity
        'import com.base.boot.basecloud.wms.basic.busi.webapi.entity.BusiStockWv;': 
            'import com.base.boot.basecloud.wms.busi.entity.BusiStockWv;',
        
        # basic.busi.webapi.service.* → 改为 Feign Client
        'import com.base.boot.basecloud.wms.basic.busi.webapi.service.IBusiStockWvService;': 
            '// TODO: 改为 Feign Client 调用\n    // import com.base.boot.basecloud.wms.basic.busi.webapi.service.IBusiStockWvService;',
        
        # basic.config.* → 这些应该保留在 basic 服务，通过 Feign 调用
        'import com.base.boot.basecloud.wms.basic.config.entity.ConfStorType;': 
            '// TODO: 通过 Feign Client 调用 basic 服务的配置\n    // import com.base.boot.basecloud.wms.basic.config.entity.ConfStorType;',
    }
    
    replaced_count = 0
    for old_import, new_import in import_map.items():
        if old_import in content:
            content = content.replace(old_import, new_import)
            replaced_count += 1
            print(f"  ✓ 已替换：{old_import.split('.')[-1]}")
    
    # 写回文件
    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(content)
    
    print()
    print("=" * 60)
    print(f"🎉 导入路径修复完成！共替换 {replaced_count} 个导入".center(60))
    print("=" * 60)
    print()
    print("下一步操作:")
    print()
    print("  编译验证 inventory 模块:")
    print("  mvn clean install -pl base-cloud-wms-inventory -am -DskipTests")
    print()
    print("  注意：如果编译失败，需要:")
    print("  1. 检查是否所有 Entity 都使用了 API 模块的包名")
    print("  2. 确保 inventory/pom.xml 中添加了 base-cloud-wms-busi-api 依赖")
    print()

if __name__ == "__main__":
    main()
