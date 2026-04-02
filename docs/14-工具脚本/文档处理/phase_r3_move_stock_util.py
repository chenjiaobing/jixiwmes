#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Phase R3: 移动 WmsStockUtil 到 inventory 服务
"""

import os
import shutil

def main():
    print("=" * 60)
    print("Phase R3: 移动 WmsStockUtil 到 inventory".center(60))
    print("=" * 60)
    print()
    
    # 源文件路径
    src_file = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsStockUtil.java"
    
    # 目标路径
    dst_dir = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-inventory\src\main\java\com\base\boot\basecloud\wms\inventory\util"
    dst_file = os.path.join(dst_dir, "WmsStockUtil.java")
    
    # 备份路径
    bak_file = src_file + ".bak"
    
    print("[Step 1/5] 复制文件到 inventory 服务...")
    if os.path.exists(src_file):
        shutil.copy2(src_file, dst_file)
        print(f"  ✓ 已复制：{os.path.basename(src_file)}")
    else:
        print(f"  ✗ 源文件不存在：{src_file}")
        return
    
    print("\n[Step 2/5] 替换包路径...")
    with open(dst_file, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # 旧包路径
    old_package = "package com.base.boot.basecloud.wms.basic.util;"
    new_package = "package com.base.boot.basecloud.wms.inventory.util;"
    
    if old_package in content:
        content = content.replace(old_package, new_package)
        print(f"  ✓ 包路径已替换")
    else:
        print(f"  ⚠ 未找到包路径声明")
    
    # 写回文件
    with open(dst_file, 'w', encoding='utf-8') as f:
        f.write(content)
    
    print("\n[Step 3/5] 检查依赖导入...")
    # 统计需要修改的导入
    import_changes = []
    lines = content.split('\n')
    for line in lines:
        if 'import' in line and ('.basic.' in line):
            import_changes.append(line.strip())
    
    if import_changes:
        print(f"  ℹ️  发现 {len(import_changes)} 个 basic 包的导入:")
        for imp in import_changes[:5]:  # 只显示前 5 个
            print(f"     {imp}")
        if len(import_changes) > 5:
            print(f"     ... 还有 {len(import_changes)-5} 个")
    else:
        print(f"  ✓ 未发现 basic 包导入")
    
    print("\n[Step 4/5] 创建 Feign Client 接口模板...")
    feign_client_path = os.path.join(dst_dir, "WmsStockFeignClient.java")
    
    feign_content = """package com.base.boot.basecloud.wms.inventory.util;

import com.base.boot.basecloud.wms.busi.entity.BusiStock;
import com.base.boot.basecloud.wms.busi.entity.BusiStockWv;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * WMS Stock Feign Client - 供其他服务调用库存服务
 */
@FeignClient(name = "wms-inventory", url = "${feign.client.wms-inventory:}")
public interface WmsStockFeignClient {
    
    /**
     * 查询库存
     * @param whNo 仓库编号
     * @param binNo 库位编号
     * @return 库存列表
     */
    @GetMapping("/api/stock/query")
    List<BusiStockWv> getStock(
        @RequestParam("whNo") String whNo,
        @RequestParam("binNo") String binNo
    );
    
    /**
     * 根据唯一号查询库存
     * @param uniqueNo 唯一号
     * @return 库存对象
     */
    @GetMapping("/api/stock/getByUniqueNo")
    BusiStockWv getByUniqueNo(@RequestParam("uniqueNo") String uniqueNo);
}
"""
    
    with open(feign_client_path, 'w', encoding='utf-8') as f:
        f.write(feign_content)
    
    print(f"  ✓ 已创建：{os.path.basename(feign_client_path)}")
    
    print("\n[Step 5/5] 更新 inventory 服务的 pom.xml...")
    inventory_pom = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-inventory\pom.xml"
    
    if os.path.exists(inventory_pom):
        with open(inventory_pom, 'r', encoding='utf-8') as f:
            pom_content = f.read()
        
        # 检查是否已有 OpenFeign 依赖
        if 'spring-cloud-starter-openfeign' not in pom_content:
            print(f"  ℹ️  需要添加 OpenFeign 依赖到 inventory/pom.xml")
            print(f"     请手动添加以下依赖:")
            print()
            print("     <dependency>")
            print("         <groupId>org.springframework.cloud</groupId>")
            print("         <artifactId>spring-cloud-starter-openfeign</artifactId>")
            print("     </dependency>")
        else:
            print(f"  ✓ OpenFeign 依赖已存在")
    else:
        print(f"  ✗ 未找到 inventory/pom.xml")
    
    print()
    print("=" * 60)
    print("🎉 Phase R3 完成！".center(60))
    print("=" * 60)
    print()
    print("下一步操作:")
    print()
    print("  1. 编译 inventory 模块验证:")
    print("     mvn clean install -pl base-cloud-wms-inventory -am -DskipTests")
    print()
    print("  2. 在 basic 模块中创建 Feign Client 使用示例:")
    print("     @Autowired")
    print("     private WmsStockFeignClient wmsStockClient;")
    print()
    print("     List<BusiStockWv> stocks = wmsStockClient.getStock(\"WH001\", \"BIN001\");")
    print()
    print("  3. 移除 basic 模块中的 WmsStockUtil (先备份)")
    print("     cp WmsStockUtil.java WmsStockUtil.java.bak")
    print("     rm WmsStockUtil.java")
    print()

if __name__ == "__main__":
    main()
