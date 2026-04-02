#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
MES 模块集成验证脚本（简化版）
用于快速验证 MES 模块是否成功集成到 base-cloud-system-start 微服务中
"""

import os
import sys
import subprocess

# 颜色定义
class Colors:
    HEADER = '\033[95m'
    OKBLUE = '\033[94m'
    OKCYAN = '\033[96m'
    OKGREEN = '\033[92m'
    FAIL = '\033[91m'
    ENDC = '\033[0m'
    BOLD = '\033[1m'

def print_header(text):
    print(f"\n{Colors.HEADER}{Colors.BOLD}{'=' * 60}{Colors.ENDC}")
    print(f"{Colors.HEADER}{Colors.BOLD}{text.center(60)}{Colors.ENDC}")
    print(f"{Colors.HEADER}{Colors.BOLD}{'=' * 60}{Colors.ENDC}\n")

def print_success(text):
    print(f"{Colors.OKGREEN}✓ {text}{Colors.ENDC}")

def print_error(text):
    print(f"{Colors.FAIL}✗ {text}{Colors.ENDC}")

def print_info(text):
    print(f"{Colors.OKCYAN}ℹ {text}{Colors.ENDC}")

def check_file_exists(file_path, description):
    if os.path.exists(file_path):
        print_success(f"{description} 文件存在")
        return True
    else:
        print_error(f"{description} 文件不存在")
        return False

def check_content_in_file(file_path, search_text, description):
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
            if search_text in content:
                print_success(f"{description}")
                return True
            else:
                print_error(f"{description} - 未找到")
                return False
    except Exception as e:
        print_error(f"读取文件失败：{str(e)}")
        return False

def run_maven_command(command, description):
    print_info(f"正在执行：{description}")
    
    try:
        result = subprocess.run(
            command,
            shell=True,
            capture_output=True,
            text=True,
            encoding='utf-8',
            errors='ignore'
        )
        
        if result.returncode == 0:
            print_success(f"{description} - 成功")
            return True
        else:
            print_error(f"{description} - 失败")
            return False
    except Exception as e:
        print_error(f"执行失败：{str(e)}")
        return False

def main():
    print_header("MES 模块集成验证工具")
    
    project_root = r"D:\项目代码\jixiwmes\java"
    module_dir = os.path.join(project_root, "base-cloud-module", "base-cloud-system-start")
    
    if not os.path.exists(module_dir):
        print_error(f"模块目录不存在：{module_dir}")
        return False
    
    os.chdir(module_dir)
    print_info(f"工作目录：{module_dir}\n")
    
    total_steps = 6
    passed_steps = 0
    current_step = 0
    
    # Step 1: 检查启动类配置
    current_step += 1
    print_header(f"Step {current_step}/{total_steps}: 检查启动类配置")
    
    startup_file = os.path.join(module_dir, "src", "main", "java", "com", "base", "BaseSystemCloudApplication.java")
    if check_file_exists(startup_file, "启动类"):
        checks = [
            ("@MapperScan", "Mapper 扫描注解"),
            ("com.base.modules.mes.mapper", "MES Mapper 路径"),
        ]
        
        step_passed = all(check_content_in_file(startup_file, search_text, desc) for search_text, desc in checks)
        if step_passed:
            passed_steps += 1
            print_success("启动类配置检查通过\n")
        else:
            print_warning("启动类配置检查未完全通过\n")
    
    # Step 2: 检查 POM 依赖
    current_step += 1
    print_header(f"Step {current_step}/{total_steps}: 检查 Maven 依赖")
    
    pom_file = os.path.join(module_dir, "pom.xml")
    if check_file_exists(pom_file, "POM 文件"):
        if check_content_in_file(pom_file, "base-boot-module-mes", "MES 模块依赖"):
            passed_steps += 1
            print_success("Maven 依赖检查通过\n")
        else:
            print_warning("Maven 依赖检查未完全通过\n")
    
    # Step 3: 检查 Nacos 配置示例
    current_step += 1
    print_header(f"Step {current_step}/{total_steps}: 检查配置文件")
    
    nacos_example = os.path.join(module_dir, "src", "main", "resources", "nacos-config-example.yaml")
    guide_file = os.path.join(project_root, "MES_INTEGRATION_GUIDE.md")
    
    config_ok = check_file_exists(nacos_example, "Nacos 配置示例")
    guide_ok = check_file_exists(guide_file, "集成指南文档")
    
    if config_ok and guide_ok:
        passed_steps += 1
        print_success("配置文件检查通过\n")
    else:
        print_warning("配置文件检查未完全通过\n")
    
    # Step 4: 编译项目
    current_step += 1
    print_header(f"Step {current_step}/{total_steps}: 编译项目")
    
    if run_maven_command("mvn clean compile -q", "编译项目"):
        passed_steps += 1
        print_success("项目编译成功\n")
    else:
        print_warning("项目编译失败\n")
    
    # Step 5: 检查 MES 模块目录
    current_step += 1
    print_header(f"Step {current_step}/{total_steps}: 检查 MES 模块结构")
    
    mes_module_dir = os.path.join(project_root, "base-boot-module-mes")
    if os.path.exists(mes_module_dir):
        print_success(f"MES 模块目录存在")
        
        dirs_to_check = [
            "controller",
            "service", 
            "mapper",
            "domain",
        ]
        
        all_exist = True
        for dir_name in dirs_to_check:
            dir_path = os.path.join(mes_module_dir, "src", "main", "java", "com", "base", "modules", "mes", dir_name)
            if os.path.exists(dir_path):
                print_success(f"  ✓ {dir_name}/")
            else:
                print_error(f"  ✗ {dir_name}/")
                all_exist = False
        
        if all_exist:
            passed_steps += 1
        print()
    else:
        print_error(f"MES 模块目录不存在\n")
    
    # Step 6: 检查集成指南
    current_step += 1
    print_header(f"Step {current_step}/{total_steps}: 检查文档")
    
    if check_file_exists(guide_file, "MES_INTEGRATION_GUIDE.md"):
        passed_steps += 1
        print_success("集成指南文档存在\n")
    else:
        print_warning("集成指南文档不存在\n")
    
    # 总结
    print_header("验证结果总结")
    print(f"通过的步骤：{passed_steps}/{total_steps}")
    print(f"完成率：{passed_steps/total_steps*100:.1f}%\n")
    
    if passed_steps == total_steps:
        print_success("🎉 所有验证步骤通过！MES 模块已成功集成！")
        print("\n下一步操作:")
        print("1. 登录 Nacos 控制台 (http://localhost:8848/nacos)")
        print("2. 创建配置文件：base-dev-mssql.yaml")
        print("3. 复制内容：src/main/resources/nacos-config-example.yaml")
        print("4. 修改数据库连接信息")
        print("5. 发布配置")
        print("6. 启动服务：java -jar target/base-cloud-system-start-2.4.6.jar")
        print("7. 访问 Swagger UI: http://localhost:9001/doc.html")
        return True
    else:
        print_error(f"⚠ 有 {total_steps - passed_steps} 个步骤未通过，请检查上述输出")
        return False

if __name__ == "__main__":
    try:
        success = main()
        sys.exit(0 if success else 1)
    except KeyboardInterrupt:
        print("\n\n验证被用户中断")
        sys.exit(1)
    except Exception as e:
        print_error(f"验证过程中发生异常：{str(e)}")
        sys.exit(1)
