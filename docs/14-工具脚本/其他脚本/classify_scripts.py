#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
项目脚本文件智能分类整理
将所有的 .py, .bat, .ps1, .sh 脚本分类到 docs/scripts 目录
"""

import os
import shutil
from pathlib import Path
from datetime import datetime

PROJECT_ROOT = r"d:\项目代码\jixiwmes"

# 脚本分类规则
SCRIPT_CATEGORIES = {
    # === 文档处理脚本 ===
    'docs/14-工具脚本/文档处理': [
        'smart_classify_documents.py',
        'generate_category_indexes.py',
        'auto_replace',
        'copy_',
        'migrate-',
        'comment_',
        'cleanup_',
        'enhance_',
        'fix_',
        'verify_',
        'precise_',
        'simple_fix',
        'final_fix',
        'quick_fix',
        'check_',
        'replace_'
    ],
    
    # === AI 与预测脚本 ===
    'docs/10-AI 与预测/Python 服务': [
        'python/ai_forecast/',
        'arima_model',
        'sales_forecast',
        'predict',
        'forecast',
        '机器学习',
        '深度学习'
    ],
    
    # === 数据库脚本 ===
    'docs/13-变更记录/数据库变更': [
        '.sql',
        'database',
        'db_',
        'migration',
        '迁移',
        '更新'
    ],
    
    # === 构建部署脚本 ===
    'docs/11-部署运维/Docker': [
        'docker-compose',
        'Dockerfile',
        'docker_'
    ],
    
    'docs/11-部署运维/CI-CD': [
        'build-',
        'compile-',
        'compile_',
        'BUILD_',
        'continue_',
        'auto-replace-package',
        'update-package',
        'manual-replace',
        'check-package'
    ],
    
    # === 字段标准化脚本 ===
    'docs/05-字段标准化/脚本工具': [
        'batch_rename',
        'field_standardization',
        'FIELD_',
        '字段',
        'rename_field',
        'standardize'
    ],
    
    # === 测试脚本 ===
    'docs/12-问题排查/故障排查': [
        'test_',
        'TEST_',
        '_test.py',
        'AUTO_TEST',
        'diagnosis'
    ],
    
    # === WMS 相关脚本 ===
    'docs/07-WMS 模块/': [
        'wms',
        'BUSI_IM',
        'BUSI_OM',
        'BUSI_STOCK',
        '入库',
        '出库',
        '库存'
    ],
    
    # === MES 相关脚本 ===
    'docs/06-MES 模块/': [
        'mes',
        'MES_',
        '排班',
        '生产',
        'SCHEDULE'
    ],
    
    # === SRM 相关脚本 ===
    'docs/08-SRM 模块/': [
        'sup',
        'SUP_',
        'supplier',
        '采购',
        'purchase',
        'vendor'
    ],
}


def classify_script(file_path):
    """根据文件路径和名称智能分类脚本"""
    filename_upper = os.path.basename(file_path).upper()
    file_path_upper = file_path.upper()
    rel_path = os.path.relpath(file_path, PROJECT_ROOT).upper()
    
    # 1. 根据完整路径匹配
    for target_dir, keywords in SCRIPT_CATEGORIES.items():
        for keyword in keywords:
            if keyword.upper() in rel_path:
                return target_dir
    
    # 2. 根据文件名匹配
    for target_dir, keywords in SCRIPT_CATEGORIES.items():
        for keyword in keywords:
            if keyword.upper() in filename_upper:
                return target_dir
    
    # 3. 根据父目录判断
    parent_dir = os.path.dirname(file_path)
    
    if 'python' in parent_dir.lower():
        return 'docs/10-AI 与预测/Python 服务'
    elif 'java' in parent_dir.lower():
        return 'docs/14-工具脚本/文档处理'
    elif 'rbweb' in parent_dir.lower() and 'scripts' in parent_dir.lower():
        return 'docs/14-工具脚本/'
    
    # 4. 默认分类
    return 'docs/14-工具脚本/其他脚本'


def create_scripts_directory():
    """创建脚本分类目录结构"""
    print("=" * 80)
    print("📂 创建脚本分类目录")
    print("=" * 80)
    
    directories = [
        'docs/14-工具脚本/文档处理',
        'docs/14-工具脚本/Maven 编译',
        'docs/14-工具脚本/字段标准化',
        'docs/10-AI 与预测/Python 服务',
        'docs/13-变更记录/数据库变更',
        'docs/11-部署运维/Docker',
        'docs/11-部署运维/CI-CD',
        'docs/12-问题排查/故障排查',
        'docs/14-工具脚本/其他脚本'
    ]
    
    for directory in directories:
        dir_path = os.path.join(PROJECT_ROOT, directory.replace('/', '\\'))
        os.makedirs(dir_path, exist_ok=True)
        print(f"✅ {directory}/")
    
    print()


def move_and_classify_scripts(dry_run=True):
    """移动并分类所有脚本文件"""
    stats = {
        'total': 0,
        'moved': 0,
        'skipped': 0,
        'by_category': {}
    }
    
    print("=" * 80)
    print("📂 项目脚本文件智能分类整理")
    print("=" * 80)
    print()
    
    mode = "🔍 预览模式" if dry_run else "⚙️ 执行模式"
    print(f"当前模式：{mode}")
    print()
    
    # 遍历所有脚本文件
    for ext in ['*.py', '*.bat', '*.ps1', '*.sh']:
        for script in Path(PROJECT_ROOT).rglob(ext):
            # 跳过不需要处理的目录
            skip_dirs = ['node_modules', 'target', '.git', '__pycache__', 'docs']
            if any(skip in str(script) for skip in skip_dirs):
                continue
            
            stats['total'] += 1
            rel_path = os.path.relpath(str(script), PROJECT_ROOT)
            
            # 获取目标分类目录
            target_dir = classify_script(str(script))
            target_filename = f"{script.stem}{script.suffix}"
            target_path = os.path.join(PROJECT_ROOT, target_dir.replace('/', '\\'), target_filename)
            
            # 统计分类
            category = target_dir.split('/')[1] if '/' in target_dir else target_dir
            stats['by_category'][category] = stats['by_category'].get(category, 0) + 1
            
            if not dry_run:
                try:
                    # 确保目标目录存在
                    os.makedirs(os.path.dirname(target_path), exist_ok=True)
                    
                    # 如果目标文件已存在，添加序号
                    if os.path.exists(target_path):
                        base, ext = os.path.splitext(target_filename)
                        counter = 1
                        while os.path.exists(f"{base}_{counter}{ext}"):
                            counter += 1
                        target_path = f"{base}_{counter}{ext}"
                    
                    # 移动文件
                    shutil.move(str(script), target_path)
                    stats['moved'] += 1
                    
                    print(f"✅ {rel_path} → {target_dir}/")
                    
                except Exception as e:
                    print(f"❌ 移动失败 {rel_path}: {e}")
                    stats['skipped'] += 1
            else:
                print(f"📄 {rel_path} → {target_dir}/")
                stats['moved'] += 1
    
    print()
    print("=" * 80)
    print(f"共发现 {stats['total']} 个脚本文件")
    print(f"{'已' if not dry_run else '拟'}移动 {stats['moved']} 个脚本文件")
    if stats['skipped'] > 0:
        print(f"跳过 {stats['skipped']} 个脚本文件")
    print()
    print("分类统计:")
    for category, count in sorted(stats['by_category'].items(), key=lambda x: x[1], reverse=True):
        print(f"  {category}: {count} 个")
    print("=" * 80)
    
    return stats


def generate_scripts_index(stats):
    """生成脚本索引文档"""
    index_content = "# 🛠️ 项目脚本工具索引\n\n"
    index_content += f"**最后更新**: {datetime.now().strftime('%Y-%m-%d %H:%M')}  \n"
    index_content += f"**脚本总数**: {stats.get('total', 0)} 个\n\n"
    
    index_content += "---\n\n"
    
    index_content += "## 📂 脚本分类\n\n"
    
    categories = {
        '文档处理': '自动化文档分类、整理、生成的 Python 脚本',
        'Maven 编译': 'Maven 编译、构建相关的批处理和 PowerShell 脚本',
        '字段标准化': '字段重命名、标准化相关的脚本',
        'Python 服务': 'AI 预测、机器学习相关的 Python 服务',
        '数据库变更': 'SQL 迁移、数据库更新脚本',
        'CI-CD': '持续集成、持续部署相关的自动化脚本',
        '故障排查': '测试、诊断相关的脚本',
        '其他脚本': '其他工具脚本'
    }
    
    for category, description in categories.items():
        index_content += f"### {category}\n"
        index_content += f"{description}\n\n"
        
        # 查找该分类下的脚本
        category_dir = os.path.join(PROJECT_ROOT, 'docs', '14-工具脚本', category)
        if not os.path.exists(category_dir):
            category_dir = os.path.join(PROJECT_ROOT, 'docs', category.replace('/', '\\'))
        
        if os.path.exists(category_dir):
            scripts = [f for f in os.listdir(category_dir) if f.endswith(('.py', '.bat', '.ps1'))]
            if scripts:
                index_content += "| 脚本名 | 类型 | 说明 |\n"
                index_content += "|--------|------|------|\n"
                
                for script in sorted(scripts):
                    script_name = os.path.splitext(script)[0]
                    ext = os.path.splitext(script)[1]
                    script_type = 'Python' if ext == '.py' else '批处理' if ext == '.bat' else 'PowerShell'
                    
                    # 尝试从文件名推断功能
                    description_guess = guess_script_function(script_name)
                    
                    index_content += f"| [{script_name}]({script}) | {script_type} | {description_guess} |\n"
                
                index_content += "\n"
    
    index_content += "---\n\n"
    index_content += "## 💡 使用说明\n\n"
    index_content += "### 运行环境\n\n"
    index_content += "- **Python 脚本**: 需要 Python 3.x 环境\n"
    index_content += "- **批处理 (.bat)**: Windows 命令行直接运行\n"
    index_content += "- **PowerShell (.ps1)**: 需要 PowerShell 环境\n\n"
    
    index_content += "### 注意事项\n\n"
    index_content += "1. 运行前请确保有相应权限\n"
    index_content += "2. 部分脚本可能需要特定环境配置\n"
    index_content += "3. 建议先阅读脚本内容了解功能\n"
    index_content += "4. 重要操作前请做好备份\n\n"
    
    index_content += "## 🔙 返回目录\n\n"
    index_content += "- [返回主索引](../_INDEX.md)\n"
    index_content += "- [返回项目根目录](../../..)\n"
    
    # 写入索引文件
    index_path = os.path.join(PROJECT_ROOT, 'docs', '14-工具脚本', '_INDEX.md')
    os.makedirs(os.path.dirname(index_path), exist_ok=True)
    
    with open(index_path, 'w', encoding='utf-8') as f:
        f.write(index_content)
    
    print(f"\n📄 索引已生成：{index_path}")


def guess_script_function(script_name):
    """根据脚本名称猜测功能"""
    name_lower = script_name.lower()
    
    function_map = {
        'smart_classify': '智能文档分类',
        'generate_category': '生成分类索引',
        'auto_replace': '批量替换',
        'copy_': '文件复制',
        'migrate': '迁移工具',
        'comment': '注释处理',
        'cleanup': '清理工具',
        'enhance': '增强功能',
        'fix': '修复工具',
        'verify': '验证检查',
        'precise': '精确处理',
        'quick_fix': '快速修复',
        'final_fix': '最终修复',
        'check': '检查工具',
        'replace': '替换工具',
        'batch_rename': '批量重命名',
        'field_standardization': '字段标准化',
        'build': '构建工具',
        'compile': '编译工具',
        'test': '测试工具',
        'arima': 'ARIMA 预测模型',
        'sales_forecast': '销售预测',
        'predict': '预测工具'
    }
    
    for key, value in function_map.items():
        if key in name_lower:
            return value
    
    return '工具脚本'


def main():
    """主函数"""
    import sys
    
    dry_run = '--execute' not in sys.argv
    
    # Phase 1: 创建目录
    create_scripts_directory()
    
    # Phase 2: 预览
    print("\n" + "=" * 80)
    print("Phase 1: 预览分类效果")
    print("=" * 80 + "\n")
    
    stats_preview = move_and_classify_scripts(dry_run=True)
    
    # Phase 3: 询问是否执行
    print("\n" + "=" * 80)
    
    if dry_run:
        print("💡 提示：如果分类效果满意，请使用 --execute 参数执行实际移动")
        print("=" * 80)
    else:
        print("⚙️ 开始执行脚本文件移动...")
        print("=" * 80)
        
        stats = move_and_classify_scripts(dry_run=False)
        
        # Phase 4: 生成索引
        generate_scripts_index(stats)
        
        print("\n" + "=" * 80)
        print("✅ 脚本文件分类整理完成!")
        print("=" * 80)


if __name__ == '__main__':
    main()
