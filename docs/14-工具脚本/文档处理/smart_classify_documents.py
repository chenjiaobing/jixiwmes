#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
项目文档智能分类脚本
根据文件路径和名称自动分类到对应的 docs 目录
"""

import os
import shutil
from pathlib import Path

PROJECT_ROOT = r"d:\项目代码\jixiwmes"

# 分类规则映射
CLASSIFICATION_RULES = {
    # === 后端开发 ===
    'docs/03-后端开发/构建指南': [
        'BUILD', 'COMPILE', 'MAVEN', 'STARTUP', '启动', '编译'
    ],
    'docs/03-后端开发/重构报告': [
        'REFACTOR', 'MERGE', 'MIGRATE', '重构', '合并', '迁移', '整合'
    ],
    'docs/03-后端开发/实体类': [
        'ENTITY', 'MODEL', 'DTO', 'VO', 'BO', '实体', '模型'
    ],
    'docs/03-后端开发/工具类': [
        'UTIL', 'HELPER', 'COMMON', '工具', '公共'
    ],
    
    # === 前端开发 ===
    'docs/04-前端开发/Vue2': [
        'rbWeb', 'VUE2', 'FRONTEND', '前端'
    ],
    'docs/04-前端开发/Vue3': [
        'rbWeb-vue3', 'VUE3', 'MIGRATION', 'Vue3 迁移'
    ],
    'docs/04-前端开发/UniApp': [
        'baseuniapp', 'UNIAPP', '移动端', 'MOBILE'
    ],
    'docs/04-前端开发/组件库': [
        'COMPONENT', 'UI', '组件', '界面'
    ],
    
    # === 字段标准化 ===
    'docs/05-字段标准化/报告合集': [
        'FIELD_STANDARDIZATION', 'FIELD_RENAME', 'FIELD_CONSISTENCY',
        '字段标准化', '字段重命名', '字段一致性'
    ],
    'docs/05-字段标准化/脚本工具': [
        'BATCH_RENAME', 'PYTHON', 'SCRIPT', '脚本', '工具'
    ],
    'docs/05-字段标准化/迁移指南': [
        'MIGRATION', 'SQL', '数据库迁移', '迁移指南'
    ],
    
    # === MES 模块 ===
    'docs/06-MES 模块/架构设计': [
        'MES_ARCHITECTURE', 'MES_DESIGN', 'MES 架构'
    ],
    'docs/06-MES 模块/生产排程': [
        'SCHEDULE', '排程', '计划', 'PRODUCTION'
    ],
    'docs/06-MES 模块/MRP 运算': [
        'MRP', '物料需求', 'BOM'
    ],
    'docs/06-MES 模块/实施指南': [
        'MES_IMPLEMENTATION', 'MES_GUIDE', 'MES 实施', '快速开始'
    ],
    
    # === WMS 模块 ===
    'docs/07-WMS 模块/入库管理': [
        'INBOUND', 'BUSI_IM', '入库', '收货'
    ],
    'docs/07-WMS 模块/出库管理': [
        'OUTBOUND', 'BUSI_OM', '出库', '发货'
    ],
    'docs/07-WMS 模块/库存管理': [
        'STOCK', 'INVENTORY', 'BUSI_STOCK', '库存'
    ],
    'docs/07-WMS 模块/PDA 操作': [
        'PDA', '移动设备', '手持终端'
    ],
    
    # === SRM 模块 ===
    'docs/08-SRM 模块/供应商管理': [
        'SUPPLIER', 'SRM_SUP', '供应商'
    ],
    'docs/08-SRM 模块/采购申请': [
        'PURCHASE_REQUISITION', 'PR', '采购申请'
    ],
    'docs/08-SRM 模块/采购订单': [
        'PURCHASE_ORDER', 'PO', 'BUSI_POH', '采购订单'
    ],
    'docs/08-SRM 模块/供应商协同': [
        'COLLABORATION', 'PORTAL', '协同', '门户'
    ],
    
    # === 报表系统 ===
    'docs/09-报表系统/销售报表': [
        'SALES_REPORT', '销售报表', '销售分析'
    ],
    'docs/09-报表系统/采购报表': [
        'PURCHASE_REPORT', '采购报表', '采购分析'
    ],
    'docs/09-报表系统/库存报表': [
        'STOCK_REPORT', '库存报表', '库存分析'
    ],
    'docs/09-报表系统/财务报表': [
        'FINANCIAL_REPORT', '财务报表', '财务分析'
    ],
    
    # === AI 与预测 ===
    'docs/10-AI 与预测/AI 算法': [
        'AI_ALGORITHM', '机器学习', '深度学习', '算法'
    ],
    'docs/10-AI 与预测/销售预测': [
        'SALES_FORECAST', 'FORECAST', 'PREDICT', '销售预测', '预测'
    ],
    'docs/10-AI 与预测/Python 服务': [
        'PYTHON_SERVICE', 'FLASK', 'FASTAPI', 'Python 服务'
    ],
    
    # === 部署运维 ===
    'docs/11-部署运维/Docker': [
        'DOCKER', 'CONTAINER', '容器化'
    ],
    'docs/11-部署运维/Nacos': [
        'NACOS', '注册中心', '配置中心'
    ],
    'docs/11-部署运维/CI-CD': [
        'CICD', 'JENKINS', 'GITHUB_ACTIONS', '持续集成', '持续部署'
    ],
    'docs/11-部署运维/监控告警': [
        'MONITOR', 'ALERT', '监控', '告警'
    ],
    
    # === 问题排查 ===
    'docs/12-问题排查/常见问题': [
        'FAQ', '常见问题', 'Q&A', '问答'
    ],
    'docs/12-问题排查/错误码手册': [
        'ERROR_CODE', '错误码', '异常代码'
    ],
    'docs/12-问题排查/故障排查': [
        'TROUBLESHOOTING', 'DEBUG', '排查', '调试'
    ],
    
    # === 变更记录 ===
    'docs/13-变更记录/版本发布': [
        'RELEASE', 'CHANGELOG', 'VERSION', '版本', '发布'
    ],
    'docs/13-变更记录/数据库变更': [
        'DATABASE_CHANGE', 'DB_MIGRATION', '数据库变更'
    ],
    'docs/13-变更记录/API 变更': [
        'API_CHANGE', '接口变更', 'REST_API'
    ],
}

# 特殊处理：已经整理到 doc/的文件
DOC_SUBDIR_MAPPING = {
    'doc/字段标准化/': 'docs/05-字段标准化/报告合集/',
    'doc/MES 模块/': 'docs/06-MES 模块/',
    'doc/开发规范/': 'docs/01-开发规范/',
    'doc/模块检查/': 'docs/12-问题排查/故障排查/',
    'doc/操作指引/': 'docs/01-开发规范/',
}


def classify_file(file_path):
    """根据文件路径和名称智能分类"""
    filename_upper = os.path.basename(file_path).upper()
    file_path_upper = file_path.upper()
    
    # 1. 先检查是否在已整理的 doc 目录下
    for doc_subdir, target_dir in DOC_SUBDIR_MAPPING.items():
        if doc_subdir.upper() in file_path_upper:
            return target_dir
    
    # 2. 根据文件名和路径匹配分类规则
    for target_dir, keywords in CLASSIFICATION_RULES.items():
        for keyword in keywords:
            if keyword.upper() in filename_upper or keyword.upper() in file_path_upper:
                return target_dir
    
    # 3. 根据父目录判断
    parent_dir = os.path.dirname(file_path)
    if 'java' in parent_dir.lower():
        return 'docs/03-后端开发/'
    elif 'rbweb' in parent_dir.lower() and 'vue3' not in parent_dir.lower():
        return 'docs/04-前端开发/Vue2/'
    elif 'rbweb-vue3' in parent_dir.lower():
        return 'docs/04-前端开发/Vue3/'
    elif 'baseuniapp' in parent_dir.lower():
        return 'docs/04-前端开发/UniApp/'
    
    # 4. 无法分类的放到项目总览
    return 'docs/00-项目总览/'


def move_and_classify_files(dry_run=True):
    """移动并分类所有 Markdown 文件"""
    stats = {
        'total': 0,
        'moved': 0,
        'skipped': 0,
        'by_category': {}
    }
    
    print("=" * 80)
    print("📂 项目文档智能分类整理")
    print("=" * 80)
    print()
    
    mode = "🔍 预览模式" if dry_run else "⚙️ 执行模式"
    print(f"当前模式：{mode}")
    print()
    
    # 遍历所有 .md 文件
    for root, dirs, files in os.walk(PROJECT_ROOT):
        # 跳过不需要处理的目录
        skip_dirs = ['node_modules', 'target', '.git', 'docs']
        dirs[:] = [d for d in dirs if d not in skip_dirs]
        
        for file in files:
            if not file.endswith('.md'):
                continue
            
            file_path = os.path.join(root, file)
            rel_path = os.path.relpath(file_path, PROJECT_ROOT)
            
            # 跳过 docs 目录本身
            if 'docs' in rel_path.split(os.sep)[0]:
                continue
            
            stats['total'] += 1
            
            # 获取目标分类目录
            target_dir = classify_file(file_path)
            target_path = os.path.join(PROJECT_ROOT, target_dir, file)
            
            # 统计分类
            category = target_dir.split('/')[1] if '/' in target_dir else target_dir
            stats['by_category'][category] = stats['by_category'].get(category, 0) + 1
            
            if not dry_run:
                try:
                    # 确保目标目录存在
                    os.makedirs(target_dir.replace('docs/', f'{PROJECT_ROOT}\\docs\\'), exist_ok=True)
                    
                    # 如果目标文件已存在，添加序号
                    if os.path.exists(target_path):
                        base, ext = os.path.splitext(file)
                        counter = 1
                        while os.path.exists(os.path.join(PROJECT_ROOT, target_dir, f"{base}_{counter}{ext}")):
                            counter += 1
                        target_path = os.path.join(PROJECT_ROOT, target_dir, f"{base}_{counter}{ext}")
                    
                    # 移动文件
                    shutil.move(file_path, target_path)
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
    print(f"共发现 {stats['total']} 个文档")
    print(f"{'已' if not dry_run else '拟'}移动 {stats['moved']} 个文档")
    if stats['skipped'] > 0:
        print(f"跳过 {stats['skipped']} 个文档")
    print()
    print("分类统计:")
    for category, count in sorted(stats['by_category'].items(), key=lambda x: x[1], reverse=True):
        print(f"  {category}: {count} 个")
    print("=" * 80)
    
    return stats


if __name__ == '__main__':
    import sys
    
    dry_run = '--execute' not in sys.argv
    
    if dry_run:
        print("\n💡 提示：使用 --execute 参数执行实际移动\n")
    
    stats = move_and_classify_files(dry_run=dry_run)
    
    # 生成报告
    report_time = Path(PROJECT_ROOT).stat().st_mtime
    from datetime import datetime
    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    
    report_file = os.path.join(PROJECT_ROOT, 'docs', f'DOCUMENT_CLASSIFICATION_{timestamp}.md')
    
    with open(report_file, 'w', encoding='utf-8') as f:
        f.write("# 项目文档分类整理执行报告\n\n")
        f.write(f"**执行时间**: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}\n")
        f.write(f"**执行模式**: {'预览模式' if dry_run else '实际执行'}\n\n")
        
        f.write("## 📊 执行统计\n\n")
        f.write(f"- **总文档数**: {stats['total']}\n")
        f.write(f"- **移动文档数**: {stats['moved']}\n")
        if stats['skipped'] > 0:
            f.write(f"- **跳过文档数**: {stats['skipped']}\n")
        f.write("\n### 按分类统计\n\n")
        f.write("| 分类 | 文档数 |\n")
        f.write("|------|--------|\n")
        for category, count in sorted(stats['by_category'].items(), key=lambda x: x[1], reverse=True):
            f.write(f"| {category} | {count} |\n")
        
        if not dry_run:
            f.write("\n## ✅ 下一步工作\n\n")
            f.write("1. 检查各分类目录下的文档是否完整\n")
            f.write("2. 为每个分类创建索引文档\n")
            f.write("3. 更新项目根目录的文档导航\n")
            f.write("4. 验证所有文档链接是否正确\n")
    
    print(f"\n📄 详细报告已生成：{report_file}")
    print("\n" + "=" * 80)
    print("✅ 执行完成!")
    print("=" * 80)
