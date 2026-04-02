#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
MES 模块集成验证脚本
用于快速验证 MES 模块是否成功集成到 base-cloud-system-start 微服务中
"""

import os
import sys
import subprocess
import time
import requests
from pathlib import Path

# 颜色定义
class Colors:
    HEADER = '\033[95m'
    OKBLUE = '\033[94m'
    OKCYAN = '\033[96m'
    OKGREEN = '\033[92m'
    WARNING = '\033[93m'
    FAIL = '\033[91m'
    ENDC = '\033[0m'
    BOLD = '\033[1m'
    UNDERLINE = '\033[4m'

def print_header(text):
    """打印标题"""
    print(f"\n{Colors.HEADER}{Colors.BOLD}{'=' * 60}{Colors.ENDC}")
    print(f"{Colors.HEADER}{Colors.BOLD}{text.center(60)}{Colors.ENDC}")
    print(f"{Colors.HEADER}{Colors.BOLD}{'=' * 60}{Colors.ENDC}\n")

def print_success(text):
    """打印成功信息"""
    print(f"{Colors.OKGREEN}✓ {text}{Colors.ENDC}")

def print_error(text):
    """打印错误信息"""
    print(f"{Colors.FAIL}✗ {text}{Colors.ENDC}")

def print_info(text):
    """打印普通信息"""
    print(f"{Colors.OKCYAN}ℹ {text}{Colors.ENDC}")

def print_warning(text):
    """打印警告信息"""
    print(f"{Colors.WARNING}⚠ {text}{Colors.ENDC}")

def check_file_exists(file_path, description):
    """检查文件是否存在"""
    if os.path.exists(file_path):
        print_success(f"{description} 文件存在：{file_path}")
        return True
    else:
        print_error(f"{description} 文件不存在：{file_path}")
        return False

def check_content_in_file(file_path, search_text, description):
    """检查文件中是否包含指定内容"""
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
    """执行 Maven 命令"""
    print_info(f"正在执行：{description}")
    print(f"命令：{command}")
    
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
            print(result.stderr)
            return False
    except Exception as e:
        print_error(f"执行失败：{str(e)}")
        return False

def check_port_listening(port):
    """检查端口是否被监听"""
    try:
        import socket
        sock = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        sock.settimeout(2)
        result = sock.connect_ex(('localhost', port))
        sock.close()
        return result == 0
    except:
        return False

def test_api_endpoint(base_url, endpoint, description):
    """测试 API 接口"""
    url = f"{base_url}{endpoint}"
    try:
        response = requests.get(url, timeout=5)
        if response.status_code == 200:
            print_success(f"{description} - {response.status_code}")
            return True
        elif response.status_code == 401 or response.status_code == 403:
            print_warning(f"{description} - {response.status_code} (需要认证)")
            return True  # 需要认证也算正常
        else:
            print_error(f"{description} - {response.status_code}")
            return False
    except requests.exceptions.ConnectionError:
        print_error(f"{description} - 无法连接")
        return False
    except Exception as e:
        print_error(f"{description} - 异常：{str(e)}")
        return False

def main():
    """主函数"""
    print_header("MES 模块集成验证工具")
    
    # 项目根目录
    project_root = r"D:\项目代码\jixiwmes\java"
    module_dir = os.path.join(project_root, "base-cloud-module", "base-cloud-system-start")
    
    if not os.path.exists(module_dir):
        print_error(f"模块目录不存在：{module_dir}")
        return False
    
    os.chdir(module_dir)
    print_info(f"工作目录：{module_dir}\n")
    
    # 验证步骤
    total_steps = 7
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
            ("@ComponentScan", "组件扫描注解"),
            ("com.base", "基础包路径"),
        ]
        
        step_passed = True
        for search_text, desc in checks:
            if not check_content_in_file(startup_file, search_text, desc):
                step_passed = False
        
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
        checks = [
            ("base-boot-module-mes", "MES 模块依赖"),
            ("<artifactId>base-cloud-system-start</artifactId>", "正确的 artifactId"),
        ]
        
        step_passed = True
        for search_text, desc in checks:
            if not check_content_in_file(pom_file, search_text, desc):
                step_passed = False
        
        if step_passed:
            passed_steps += 1
            print_success("Maven 依赖检查通过\n")
        else:
            print_warning("Maven 依赖检查未完全通过\n")
    
    # Step 3: 检查 Nacos 配置示例
    current_step += 1
    print_header(f"Step {current_step}/{total_steps}: 检查 Nacos 配置示例")
    
    nacos_example = os.path.join(module_dir, "src", "main", "resources", "nacos-config-example.yaml")
    if check_file_exists(nacos_example, "Nacos 配置示例"):
        checks = [
            ("mybatis-plus:", "MyBatis Plus 配置"),
            ("com.base.modules.mes.mapper", "MES Mapper 路径"),
            ("com.base.modules.mes.domain", "MES Domain 包路径"),
            ("activiti:", "Activiti 配置"),
        ]
        
        step_passed = True
        for search_text, desc in checks:
            if not check_content_in_file(nacos_example, search_text, desc):
                step_passed = False
        
        if step_passed:
            passed_steps += 1
            print_success("Nacos 配置示例检查通过\n")
        else:
            print_warning("Nacos 配置示例检查未完全通过\n")
    
    # Step 4: 编译项目
    current_step += 1
    print_header(f"Step {current_step}/{total_steps}: 编译项目")
    
    if run_maven_command("mvn clean compile -q", "编译项目"):
        passed_steps += 1
        print_success("项目编译成功\n")
    else:
        print_warning("项目编译失败，请检查错误信息\n")
    
    # Step 5: 打包项目
    current_step += 1
    print_header(f"Step {current_step}/{total_steps}: 打包项目")
    
    jar_path = os.path.join(module_dir, "target", "base-cloud-system-start-2.4.6.jar")
    if os.path.exists(jar_path):
        print_success(f"JAR 包已存在：{jar_path}")
        passed_steps += 1
    else:
        print_info("JAR 包不存在，尝试打包...")
        if run_maven_command("mvn clean package -DskipTests -q", "打包项目"):
            if os.path.exists(jar_path):
                passed_steps += 1
                print_success(f"JAR 包创建成功：{jar_path}\n")
            else:
                print_warning("打包成功但 JAR 包不存在\n")
        else:
            print_warning("打包失败\n")
    
    # Step 6: 检查 MES 模块文件
    current_step += 1
    print_header(f"Step {current_step}/{total_steps}: 检查 MES 模块文件")
    
    mes_module_dir = os.path.join(project_root, "base-boot-module-mes")
    if os.path.exists(mes_module_dir):
        print_success(f"MES 模块目录存在：{mes_module_dir}")
        
        # 检查关键目录
        dirs_to_check = [
            "src/main/java/com/base/modules/mes/controller",
            "src/main/java/com/base/modules/mes/service",
            "src/main/java/com/base/modules/mes/mapper",
            "src/main/java/com/base/modules/mes/domain",
        ]
        
        all_exist = True
        for dir_path in dirs_to_check:
            full_path = os.path.join(mes_module_dir, dir_path)
            if os.path.exists(full_path):
                print_success(f"  ✓ {dir_path}")
            else:
                print_error(f"  ✗ {dir_path}")
                all_exist = False
        
        if all_exist:
            passed_steps += 1
        print()
    else:
        print_error(f"MES 模块目录不存在：{mes_module_dir}\n")
    
    # Step 7: 检查集成指南文档
    current_step += 1
    print_header(f"Step {current_step}/{total_steps}: 检查集成指南文档")
    
    guide_file = os.path.join(project_root, "MES_INTEGRATION_GUIDE.md")
    if check_file_exists(guide_file, "集成指南文档"):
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
        print("1. 登录 Nacos 控制台创建 base-dev-mssql.yaml 配置文件")
        print("2. 修改数据库连接信息")
        print("3. 启动服务：java -jar target/base-cloud-system-start-2.4.6.jar")
        print("4. 访问 Swagger UI: http://localhost:9001/doc.html")
        return True
    else:
        print_warning(f"⚠ 有 {total_steps - passed_steps} 个步骤未通过，请检查上述输出")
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
        import traceback
        traceback.print_exc()
        sys.exit(1)
