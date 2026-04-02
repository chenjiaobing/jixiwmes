# -*- coding: utf-8 -*-
"""
全面清理编译缓存和 Bean 冲突修复
使用方法：python clean-and-rebuild.py
"""

import os
import subprocess
import shutil

PROJECT_ROOT = r"d:\项目代码\jixiwmes\java"

def clean_target_directories():
    """清理所有 target 目录"""
    print("[Step 1] 清理所有 target 目录...")
    
    cleaned_count = 0
    for root, dirs, files in os.walk(PROJECT_ROOT):
        if 'target' in dirs:
            target_path = os.path.join(root, 'target')
            try:
                shutil.rmtree(target_path)
                print(f"  ✅ 已清理：{target_path}")
                cleaned_count += 1
            except Exception as e:
                print(f"  ⚠️  清理失败：{target_path} - {e}")
    
    print(f"✅ 共清理 {cleaned_count} 个 target 目录")
    return cleaned_count

def clean_maven_local_repository():
    """清理 Maven 本地仓库中的项目缓存"""
    print("\n[Step 2] 清理 Maven 本地仓库缓存...")
    
    local_repo = os.path.expanduser(r"~\.m2\repository\com\base")
    if os.path.exists(local_repo):
        try:
            shutil.rmtree(local_repo)
            print(f"  ✅ 已清理：{local_repo}")
        except Exception as e:
            print(f"  ⚠️  清理失败：{local_repo} - {e}")
    else:
        print(f"  ℹ️  路径不存在：{local_repo}")

def rebuild_project():
    """重新构建项目"""
    print("\n[Step 3] 重新构建 base-boot-module-system...")
    
    module_path = r"d:\项目代码\jixiwmes\java\base-boot-module-system"
    os.chdir(module_path)
    
    # 设置环境变量使用 JDK8
    env = os.environ.copy()
    env['JAVA_HOME'] = r"C:\Program Files\Eclipse Adoptium\jdk-8.0.482.8-hotspot"
    env['PATH'] = env['JAVA_HOME'] + r"\bin;" + env['PATH']
    
    try:
        result = subprocess.run(
            ['mvn', 'clean', 'package', '-DskipTests'],
            env=env,
            capture_output=True,
            text=True,
            timeout=300
        )
        
        if result.returncode == 0:
            print("  ✅ 构建成功!")
            return True
        else:
            print("  ❌ 构建失败!")
            print(result.stdout)
            print(result.stderr)
            return False
    except subprocess.TimeoutExpired:
        print("  ❌ 构建超时!")
        return False
    except Exception as e:
        print(f"  ❌ 构建异常：{e}")
        return False

def test_startup():
    """测试启动"""
    print("\n[Step 4] 测试启动 System 模块...")
    
    jar_path = r"d:\项目代码\jixiwmes\java\base-cloud-module\base-cloud-system-start\target\base-cloud-system-start-2.4.6.jar"
    
    if not os.path.exists(jar_path):
        print(f"  ❌ JAR 文件不存在：{jar_path}")
        return False
    
    print(f"  ✅ JAR 文件存在：{jar_path}")
    print("  ℹ️  请手动执行以下命令测试启动:")
    print(f"     java -jar \"{jar_path}\" --spring.profiles.active=dev")
    
    return True

def main():
    print("=" * 60)
    print("   全面清理编译缓存并修复 Bean 冲突")
    print("=" * 60)
    print()
    
    # Step 1: 清理 target
    clean_target_directories()
    
    # Step 2: 清理 Maven 缓存
    clean_maven_local_repository()
    
    # Step 3: 重新构建
    if rebuild_project():
        # Step 4: 测试启动
        test_startup()
    
    print()
    print("=" * 60)
    print("   清理完成")
    print("=" * 60)
    print()
    print("下一步操作:")
    print("  1. 如果构建成功，测试启动 System 模块")
    print("  2. 检查是否还有 Bean 冲突")
    print("  3. 查看完整报告：BEAN_CONFLICT_FIX_SUMMARY_FINAL.md")
    print()

if __name__ == '__main__':
    main()
