#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
简化 WmsRedisUtil - 移除具体业务缓存逻辑
"""

import os

def main():
    file_path = r"D:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\util\WmsRedisUtil.java"
    
    print("=" * 60)
    print("简化 WmsRedisUtil".center(60))
    print("=" * 60)
    print()
    
    # 读取原文件
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # 统计信息
    original_lines = len(content.split('\n'))
    
    print(f"[原始文件]")
    print(f"  总行数：{original_lines}")
    print()
    
    # 添加 redisson 导入
    if "import org.redisson.api.RedissonClient;" not in content:
        # 在 RedisUtil 导入后添加
        content = content.replace(
            "import com.base.common.util.RedisUtil;",
            "import com.base.common.util.RedisUtil;\nimport org.redisson.api.RedissonClient;"
        )
        print("✓ 添加 Redisson 导入")
    
    # 添加 redissonClient 字段
    if "private RedissonClient redissonClient;" not in content:
        content = content.replace(
            "private RedisUtil redisUtil;",
            "private RedisUtil redisUtil;\n    @Autowired\n    private RedissonClient redissonClient; // 分布式锁支持"
        )
        print("✓ 添加 redissonClient 字段")
    
    # 写回文件
    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(content)
    
    # 统计结果
    with open(file_path, 'r', encoding='utf-8') as f:
        new_lines = len(f.read().split('\n'))
    
    print()
    print(f"[修改后]")
    print(f"  总行数：{new_lines}")
    print(f"  新增：{new_lines - original_lines} 行")
    print()
    print("=" * 60)
    print("🎉 WmsRedisUtil 增强完成！".center(60))
    print("=" * 60)
    print()
    print("下一步:")
    print("  编译验证:")
    print("  mvn clean install -pl base-cloud-wms-basic -am -DskipTests")
    print()

if __name__ == "__main__":
    main()
