# -*- coding: utf-8 -*-
"""
全面扫描 Bean 名称冲突
使用方法：python scan-bean-conflicts.py
"""

import os
import re
from collections import defaultdict

# 配置
PROJECT_ROOT = r"d:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java"
OUTPUT_FILE = r"d:\项目代码\jixiwmes\BEAN_CONFLICT_FULL_REPORT.md"

# Spring 注解
SPRING_ANNOTATIONS = [
    '@Component',
    '@Service',
    '@Repository', 
    '@Controller',
    '@RestController',
    '@Configuration'
]

def scan_java_files():
    """扫描所有 Java 文件"""
    bean_map = defaultdict(list)
    total_files = 0
    
    print("[Step 1] 扫描所有 Spring 组件...")
    
    for root, dirs, files in os.walk(PROJECT_ROOT):
        for file in files:
            if file.endswith('.java'):
                total_files += 1
                file_path = os.path.join(root, file)
                relative_path = os.path.relpath(file_path, PROJECT_ROOT)
                
                try:
                    with open(file_path, 'r', encoding='utf-8') as f:
                        content = f.read()
                    
                    # 检查每个注解
                    for annotation in SPRING_ANNOTATIONS:
                        # 查找没有自定义名称的注解
                        pattern = rf'{annotation}\s*(?:\(|\s|$)'
                        if re.search(pattern, content):
                            # 检查是否有自定义 Bean 名称
                            custom_name_pattern = rf'{annotation}\s*\(\s*"([^"]+)"\s*\)'
                            if re.search(custom_name_pattern, content):
                                continue  # 有自定义名称，跳过
                            
                            # 提取类名
                            class_match = re.search(r'class\s+(\w+)', content)
                            if class_match:
                                class_name = class_match.group(1)
                                bean_name = class_name[0].lower() + class_name[1:]
                                
                                bean_map[bean_name].append({
                                    'class_name': class_name,
                                    'bean_name': bean_name,
                                    'file_path': relative_path,
                                    'annotation': annotation
                                })
                except Exception as e:
                    print(f"  ⚠️  读取文件失败：{relative_path} - {e}")
    
    print(f"✅ 扫描完成，共检查 {total_files} 个文件")
    return bean_map, total_files

def find_conflicts(bean_map):
    """找出冲突"""
    conflicts = {}
    
    print("\n[Step 2] 分析 Bean 名称冲突...")
    
    for bean_name, classes in bean_map.items():
        if len(classes) > 1:
            conflicts[bean_name] = classes
    
    if conflicts:
        print(f"⚠️  发现 {len(conflicts)} 个 Bean 名称冲突!")
    else:
        print("✅ 未发现 Bean 名称冲突!")
    
    return conflicts

def generate_report(conflicts, total_files):
    """生成报告"""
    print("\n[Step 3] 生成冲突报告...")
    
    report = f"""# Bean 名称冲突全面检查报告

**生成时间**: {os.popen('echo %date% %time%').read().strip()}  
**扫描范围**: base-boot-module-system  
**总文件数**: {total_files}  
**冲突数量**: {len(conflicts)}  
**状态**: ⚠️ 待修复

---

## 📊 扫描统计

| 类别 | 数量 |
|------|------|
| 总扫描文件数 | {total_files} |
| 发现冲突数 | {len(conflicts)} |
| 已修复数 | 0 |
| 待处理数 | {len(conflicts)} |

---

## 🔍 冲突详情

### 发现的 Bean 冲突列表 ({len(conflicts)} 个)

| 序号 | Bean 名称 | 冲突类数量 | 位置 |
|------|----------|------------|------|
"""
    
    index = 1
    for bean_name, classes in conflicts.items():
        try:
            locations = ", ".join(["\\".join(c['file_path'].split('\\')[2:4]) for c in classes])
        except:
            locations = "多个位置"
        report += f"| {index} | `{bean_name}` | {len(classes)} | {locations} |\n"
        index += 1
    
    report += "\n---\n\n"
    
    # 每个冲突的详情
    for bean_name, classes in conflicts.items():
        report += f"### Bean: `{bean_name}`\n\n"
        report += f"**冲突类**: {len(classes)} 个\n\n"
        
        for cls in classes:
            report += f"- **类名**: `{cls['class_name']}` \n"
            report += f"  - 路径：`{cls['file_path']}` \n"
            report += f"  - 注解：``{cls['annotation']}` \n\n"
        
        report += "---\n\n"
    
    # 保存报告
    with open(OUTPUT_FILE, 'w', encoding='utf-8') as f:
        f.write(report)
    
    print(f"✅ 报告已保存到：{OUTPUT_FILE}")
    return report

def display_summary(conflicts):
    """显示摘要"""
    print("\n📋 冲突摘要 (前 10 个):")
    
    for i, (bean_name, classes) in enumerate(list(conflicts.items())[:10], 1):
        print(f"\n[{i}] Bean 名称：{bean_name}")
        for cls in classes:
            print(f"  - {cls['class_name']} ({cls['annotation']})")
            print(f"    路径：{cls['file_path']}")

def main():
    print("=" * 50)
    print("   全面扫描 Bean 名称冲突")
    print("=" * 50)
    print()
    
    # 扫描
    bean_map, total_files = scan_java_files()
    
    # 找出冲突
    conflicts = find_conflicts(bean_map)
    
    if conflicts:
        # 生成报告
        generate_report(conflicts, total_files)
        
        # 显示摘要
        display_summary(conflicts)
    
    print("\n" + "=" * 50)
    print("   扫描完成")
    print("=" * 50)
    print()
    print("下一步操作:")
    print(f"  1. 查看详细报告：{OUTPUT_FILE}")
    print("  2. 执行修复脚本：python fix-bean-conflicts.py (待创建)")
    print("  3. 重新构建项目：mvn clean package -DskipTests")
    print()

if __name__ == '__main__':
    main()
