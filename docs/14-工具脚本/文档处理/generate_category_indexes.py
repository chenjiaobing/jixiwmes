#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
为 docs 目录下每个子分类生成索引文档
"""

import os
from pathlib import Path
from datetime import datetime

PROJECT_ROOT = r"d:\项目代码\jixiwmes"
DOCS_DIR = os.path.join(PROJECT_ROOT, "docs")


def generate_category_index(category_dir):
    """为单个分类目录生成索引文档"""
    
    category_name = os.path.basename(category_dir)
    index_file = os.path.join(category_dir, "_INDEX.md")
    
    # 收集该目录下的所有 .md 文件
    md_files = []
    sub_dirs = []
    
    for item in os.listdir(category_dir):
        item_path = os.path.join(category_dir, item)
        if os.path.isdir(item_path):
            sub_dirs.append(item)
        elif item.endswith('.md') and item != '_INDEX.md':
            md_files.append(item)
    
    # 统计子目录中的文件
    total_files = 0
    subdir_stats = {}
    
    for subdir in sub_dirs:
        subdir_path = os.path.join(category_dir, subdir)
        count = len([f for f in os.listdir(subdir_path) if f.endswith('.md')])
        subdir_stats[subdir] = count
        total_files += count
    
    total_files += len(md_files)
    
    # 生成索引内容
    content = f"# 📁 {category_name} - 文档索引\n\n"
    content += f"**最后更新**: {datetime.now().strftime('%Y-%m-%d %H:%M')}  \n"
    content += f"**文档总数**: {total_files} 个  \n"
    content += f"**子目录数**: {len(sub_dirs)} 个\n\n"
    
    content += "---\n\n"
    
    # 快速导航
    content += "## 🎯 快速导航\n\n"
    
    if sub_dirs:
        content += "### 子目录\n\n"
        for subdir in sorted(sub_dirs):
            count = subdir_stats.get(subdir, 0)
            content += f"- [{subdir}/](./{subdir}/) ({count} 个文档)\n"
        content += "\n"
    
    if md_files:
        content += "### 本目录文档\n\n"
        for md_file in sorted(md_files):
            file_name = os.path.splitext(md_file)[0]
            content += f"- [{file_name}]({md_file})\n"
        content += "\n"
    
    content += "---\n\n"
    
    # 详细列表
    if sub_dirs:
        content += "## 📂 子目录详情\n\n"
        
        for subdir in sorted(sub_dirs):
            subdir_path = os.path.join(category_dir, subdir)
            files_in_subdir = [f for f in os.listdir(subdir_path) if f.endswith('.md')]
            
            content += f"### {subdir}/ ({len(files_in_subdir)} 个)\n\n"
            
            if files_in_subdir:
                content += "| 文件名 | 大小 | 最后修改 |\n"
                content += "|--------|------|----------|\n"
                
                for filename in sorted(files_in_subdir):
                    file_path = os.path.join(subdir_path, filename)
                    try:
                        stat = os.stat(file_path)
                        size_kb = stat.st_size / 1024
                        mtime = datetime.fromtimestamp(stat.st_mtime).strftime('%Y-%m-%d')
                        
                        name_without_ext = os.path.splitext(filename)[0]
                        content += f"| [{name_without_ext}]({subdir}/{filename}) | {size_kb:.1f}KB | {mtime} |\n"
                    except Exception as e:
                        content += f"| {filename} | - | - |\n"
                
                content += "\n"
            else:
                content += "*暂无文档*\n\n"
    
    # 根目录文档
    if md_files:
        content += "## 📄 本目录文档\n\n"
        
        content += "| 文件名 | 大小 | 最后修改 |\n"
        content += "|--------|------|----------|\n"
        
        for filename in sorted(md_files):
            file_path = os.path.join(category_dir, filename)
            try:
                stat = os.stat(file_path)
                size_kb = stat.st_size / 1024
                mtime = datetime.fromtimestamp(stat.st_mtime).strftime('%Y-%m-%d')
                
                name_without_ext = os.path.splitext(filename)[0]
                content += f"| [{name_without_ext}]({filename}) | {size_kb:.1f}KB | {mtime} |\n"
            except Exception as e:
                content += f"| {filename} | - | - |\n"
        
        content += "\n"
    
    # 使用说明
    content += "---\n\n"
    content += "## 💡 使用说明\n\n"
    content += "- **浏览文档**: 点击上方的链接查看具体文档\n"
    content += "- **新增文档**: 将新文档放到对应的子目录中\n"
    content += "- **文档维护**: 定期清理过时文档，保持索引更新\n\n"
    
    # 返回上级
    content += "## 🔙 返回目录\n\n"
    content += "- [返回主索引](../../_INDEX.md)\n"
    content += "- [返回项目根目录](../../..)\n"
    
    # 写入文件
    with open(index_file, 'w', encoding='utf-8') as f:
        f.write(content)
    
    return total_files, len(sub_dirs)


def main():
    """主函数"""
    print("=" * 80)
    print("📂 批量生成分类索引文档")
    print("=" * 80)
    print()
    
    stats = {
        'total_categories': 0,
        'total_files': 0,
        'total_subdirs': 0,
        'success': 0,
        'failed': 0
    }
    
    # 遍历所有一级分类目录
    for item in sorted(os.listdir(DOCS_DIR)):
        item_path = os.path.join(DOCS_DIR, item)
        
        # 跳过文件和特殊文件
        if not os.path.isdir(item_path):
            continue
        
        # 跳过以数字开头的目录 (已经是分类目录了)
        if item[0].isdigit():
            stats['total_categories'] += 1
            
            print(f"处理：{item}/")
            
            try:
                total_files, total_subdirs = generate_category_index(item_path)
                
                stats['total_files'] += total_files
                stats['total_subdirs'] += total_subdirs
                stats['success'] += 1
                
                print(f"  ✅ 生成成功: {total_files} 个文档，{total_subdirs} 个子目录")
                
            except Exception as e:
                stats['failed'] += 1
                print(f"  ❌ 生成失败：{e}")
    
    print()
    print("=" * 80)
    print("📊 统计信息")
    print("=" * 80)
    print(f"总分类数：{stats['total_categories']}")
    print(f"成功：{stats['success']}")
    if stats['failed'] > 0:
        print(f"失败：{stats['failed']}")
    print(f"总文档数：{stats['total_files']}")
    print(f"总子目录数：{stats['total_subdirs']}")
    print("=" * 80)
    
    # 生成汇总报告
    report_time = datetime.now().strftime("%Y%m%d_%H%M%S")
    report_file = os.path.join(DOCS_DIR, f'CATEGORY_INDEX_GENERATION_{report_time}.md')
    
    with open(report_file, 'w', encoding='utf-8') as f:
        f.write("# 分类索引生成报告\n\n")
        f.write(f"**执行时间**: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n\n")
        f.write("## 📊 执行统计\n\n")
        f.write(f"- **总分类数**: {stats['total_categories']}\n")
        f.write(f"- **成功**: {stats['success']}\n")
        if stats['failed'] > 0:
            f.write(f"- **失败**: {stats['failed']}\n")
        f.write(f"- **总文档数**: {stats['total_files']}\n")
        f.write(f"- **总子目录数**: {stats['total_subdirs']}\n\n")
        f.write("## ✅ 生成的索引列表\n\n")
        
        for item in sorted(os.listdir(DOCS_DIR)):
            item_path = os.path.join(DOCS_DIR, item)
            if os.path.isdir(item_path) and item[0].isdigit():
                index_path = os.path.join(item_path, '_INDEX.md')
                if os.path.exists(index_path):
                    f.write(f"- [{item}/_INDEX.md]({item}/_INDEX.md)\n")
        
        f.write("\n## 🎉 状态\n\n")
        f.write("✅ 所有分类索引已生成完成!\n")
    
    print(f"\n📄 详细报告：{report_file}")
    print("\n" + "=" * 80)
    print("✅ 执行完成!")
    print("=" * 80)


if __name__ == '__main__':
    main()
