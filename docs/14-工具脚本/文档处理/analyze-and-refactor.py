"""
LWWmsCheckUtil.java 自动化重构脚本
功能：
1. 分析方法调用关系
2. 识别可提取的功能模块
3. 生成重构建议报告
4. 自动创建新文件结构
"""

import os
import re
from collections import defaultdict

FILE_PATH = r"D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\LWWmsCheckUtil.java"
OUTPUT_DIR = r"D:\项目代码\jixiwmes\java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\validators"

def analyze_methods():
    """分析文件中的所有方法"""
    with open(FILE_PATH, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # 匹配方法定义
    method_pattern = r'(public|private|protected)\s+(static\s+)?(\w+(?:<[^>]+>)?)\s+(\w+)\s*\([^)]*\)\s*(?:throws\s+\w+(?:,\s*\w+)*)?\s*\{'
    methods = re.finditer(method_pattern, content)
    
    method_list = []
    for m in methods:
        access_mod = m.group(1)
        return_type = m.group(3)
        method_name = m.group(4)
        start_pos = m.start()
        
        # 计算方法行数（简单估算）
        brace_count = 0
        line_count = 0
        in_method = False
        
        for i, char in enumerate(content[start_pos:]):
            if char == '{':
                brace_count += 1
                in_method = True
            elif char == '}':
                brace_count -= 1
            
            if in_method:
                if char == '\n':
                    line_count += 1
                
                if brace_count == 0:
                    break
        
        method_list.append({
            'name': method_name,
            'access': access_mod,
            'return_type': return_type,
            'lines': line_count,
            'start': start_pos
        })
    
    return method_list

def categorize_methods(methods):
    """将方法按功能分类"""
    categories = {
        'check': [],      # 检查类
        'validate': [],   # 验证类
        'save': [],       # 保存类
        'update': [],     # 更新类
        'query': [],      # 查询类
        'util': [],       # 工具类
        'other': []       # 其他
    }
    
    keywords = {
        'check': ['check', 'verify', 'validate'],
        'validate': ['valid', 'auth'],
        'save': ['save', 'insert', 'create', 'add'],
        'update': ['update', 'edit', 'modify'],
        'query': ['query', 'get', 'list', 'find', 'search'],
        'util': ['util', 'helper', 'build']
    }
    
    for method in methods:
        name_lower = method['name'].lower()
        categorized = False
        
        for category, kws in keywords.items():
            if any(kw in name_lower for kw in kws):
                categories[category].append(method)
                categorized = True
                break
        
        if not categorized:
            categories['other'].append(method)
    
    return categories

def generate_report(methods, categories):
    """生成重构建议报告"""
    report = []
    report.append("=" * 80)
    report.append("LWWmsCheckUtil.java 重构分析报告")
    report.append("=" * 80)
    report.append("")
    
    # 总体统计
    report.append(f"总方法数：{len(methods)}")
    report.append(f"超过 100 行的方法：{sum(1 for m in methods if m['lines'] > 100)}")
    report.append(f"超过 50 行的方法：{sum(1 for m in methods if m['lines'] > 50)}")
    report.append("")
    
    # 大方法列表
    large_methods = [m for m in methods if m['lines'] > 100]
    large_methods.sort(key=lambda x: x['lines'], reverse=True)
    
    report.append("TOP 20 大方法:")
    report.append("-" * 80)
    for i, method in enumerate(large_methods[:20], 1):
        report.append(f"{i:2d}. {method['name']:40s} ({method['lines']:4d}行) - {method['access']} {method['return_type']}")
    report.append("")
    
    # 按功能分类
    report.append("\n方法分类统计:")
    report.append("-" * 80)
    for category, cat_methods in categories.items():
        report.append(f"\n{category.upper()} 类方法 ({len(cat_methods)}个):")
        for method in cat_methods[:10]:  # 只显示前 10 个
            report.append(f"  - {method['name']} ({method['lines']}行)")
        if len(cat_methods) > 10:
            report.append(f"  ... 还有 {len(cat_methods) - 10} 个方法")
    
    return "\n".join(report)

def create_validator_structure():
    """创建 Validator 类的基础结构"""
    if not os.path.exists(OUTPUT_DIR):
        os.makedirs(OUTPUT_DIR)
    
    validators = {
        'BasicInfoValidator': '基础信息验证器',
        'StockValidator': '库存验证器',
        'TaskValidator': '任务验证器',
        'PalletValidator': '托盘验证器',
        'QualityValidator': '质量验证器',
        'ShipmentValidator': '发货验证器'
    }
    
    for class_name, description in validators.items():
        file_path = os.path.join(OUTPUT_DIR, f"{class_name}.java")
        
        code = f"""package com.base.modules.lwwms.pdaapi.validators;

import com.base.modules.lwwms.pdaapi.entity.ApiEntity;
import org.jeecg.common.system.vo.LoginUser;
import org.springframework.stereotype.Component;

/**
 * {description}
 * 从 LWWmsCheckUtil 拆分而来
 */
@Component
public class {class_name} {{
    
    /**
     * 执行验证
     * @param apiEntity API 实体
     * @param login 登录用户
     * @return 错误消息，空表示验证通过
     */
    public String validate(ApiEntity apiEntity, LoginUser login) {{
        // TODO: 实现验证逻辑
        return "";
    }}
}}
"""
        
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(code)
        
        print(f"✅ 创建：{file_path}")

if __name__ == '__main__':
    print("开始分析 LWWmsCheckUtil.java...")
    
    methods = analyze_methods()
    categories = categorize_methods(methods)
    
    # 生成报告
    report = generate_report(methods, categories)
    
    # 保存报告
    report_path = "LWWMS_CHECK_UTIL_ANALYSIS_REPORT.txt"
    with open(report_path, 'w', encoding='utf-8') as f:
        f.write(report)
    
    print(f"\n分析报告已保存到：{report_path}")
    print("\n" + report)
    
    # 创建 Validator 结构
    print("\n\n正在创建 Validator 类结构...")
    create_validator_structure()
    
    print("\n✅ 分析完成！")
