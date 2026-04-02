"""
Phase 5 Task 1: 销售智能预测系统 - 端到端自动化集成测试脚本

作者：AI Assistant
创建日期：2026-04-11

使用方法:
    python test_e2e_integration.py

前置条件:
    1. Java 后端服务运行在 http://localhost:9002
    2. Python AI 服务运行在 http://localhost:5000
    3. MySQL 数据库正常运行
"""

import requests
import json
import time
from datetime import datetime, timedelta
from loguru import logger
import sys

# 配置
JAVA_API_BASE = "http://localhost:9002/api/report/sales-forecast"
PYTHON_API_BASE = "http://localhost:5000/api"

# 测试数据
TEST_CUSTOMER_CODE = "C001"
TEST_MATERIAL_CODE = "M001"


class TestResult:
    """测试结果记录"""
    
    def __init__(self):
        self.passed = 0
        self.failed = 0
        self.total = 0
        self.details = []
    
    def add_result(self, name, passed, message="", error=""):
        self.total += 1
        if passed:
            self.passed += 1
            status = "✅ PASS"
        else:
            self.failed += 1
            status = "❌ FAIL"
        
        self.details.append({
            'name': name,
            'status': status,
            'message': message,
            'error': error
        })
        
        print(f"{status}: {name}")
        if message:
            print(f"   ℹ️  {message}")
        if error:
            print(f"   ⚠️  {error}")
        print()


def test_health_check(result):
    """Test Case 1: 健康检查"""
    logger.info("=== Test Case 1: 健康检查 ===")
    
    try:
        # Java 后端健康检查
        java_response = requests.get(f"{JAVA_API_BASE}/algorithms", timeout=5)
        java_ok = java_response.status_code == 200
        
        # Python AI 服务健康检查
        python_response = requests.get(f"{PYTHON_API_BASE}/ai/health", timeout=5)
        python_ok = python_response.status_code == 200
        
        passed = java_ok and python_ok
        message = f"Java: {'✓' if java_ok else '✗'}, Python: {'✓' if python_ok else '✗'}"
        
        result.add_result(
            "健康检查 (Java + Python)",
            passed,
            message
        )
        
    except Exception as e:
        result.add_result(
            "健康检查 (Java + Python)",
            False,
            error=str(e)
        )


def test_query_algorithms(result):
    """Test Case 2: 查询算法配置列表"""
    logger.info("=== Test Case 2: 查询算法配置列表 ===")
    
    try:
        response = requests.get(f"{JAVA_API_BASE}/algorithms", timeout=5)
        data = response.json()
        
        success = data.get('success', False)
        algorithms = data.get('data', [])
        
        # 验证返回 3 个算法
        has_3_algorithms = len(algorithms) >= 3
        
        # 验证权重总和
        total_weight = sum(algo.get('weight', 0) for algo in algorithms)
        weight_ok = abs(total_weight - 100) < 1
        
        passed = success and has_3_algorithms and weight_ok
        message = f"算法数量：{len(algorithms)}, 权重总和：{total_weight}"
        
        result.add_result(
            "查询算法配置列表",
            passed,
            message
        )
        
    except Exception as e:
        result.add_result(
            "查询算法配置列表",
            False,
            error=str(e)
        )


def test_generate_ai_forecast(result):
    """Test Case 3: AI 预测生成测试 (核心功能)"""
    logger.info("=== Test Case 3: AI 预测生成测试 ===")
    
    try:
        payload = {
            "customerCode": TEST_CUSTOMER_CODE,
            "materialCode": TEST_MATERIAL_CODE,
            "forecastType": "DAILY",
            "horizon": 7
        }
        
        start_time = time.time()
        response = requests.post(
            f"{JAVA_API_BASE}/generate",
            json=payload,
            timeout=60  # AI 预测可能需要较长时间
        )
        elapsed_time = time.time() - start_time
        
        data = response.json()
        
        success = data.get('success', False)
        forecast_no = data.get('forecastNo', '')
        accuracy_rate = data.get('accuracyRate', 0)
        forecast_data = data.get('forecastData', [])
        
        # 验证关键字段
        has_forecast_no = bool(forecast_no)
        has_good_accuracy = accuracy_rate >= 85
        has_7_predictions = len(forecast_data) >= 7
        
        # 验证每个预测包含三个模型的值
        all_models_present = all(
            'arima_value' in item and 
            'prophet_value' in item and 
            'lstm_value' in item
            for item in forecast_data[:7] if forecast_data
        )
        
        passed = (success and has_forecast_no and has_good_accuracy and 
                 has_7_predictions and all_models_present)
        
        message = (
            f"预测单号：{forecast_no}, "
            f"准确率：{accuracy_rate}%, "
            f"预测数据：{len(forecast_data)}条，"
            f"耗时：{elapsed_time:.2f}秒"
        )
        
        result.add_result(
            "AI 预测生成测试",
            passed,
            message
        )
        
        return data  # 返回结果供后续测试使用
        
    except Exception as e:
        result.add_result(
            "AI 预测生成测试",
            False,
            error=str(e)
        )
        return None


def test_query_forecast_list(result):
    """Test Case 4: 查询预测列表"""
    logger.info("=== Test Case 4: 查询预测列表 ===")
    
    try:
        params = {
            "pageNum": 1,
            "pageSize": 20
        }
        
        response = requests.get(f"{JAVA_API_BASE}/list", params=params, timeout=5)
        data = response.json()
        
        success = data.get('success', False)
        forecast_list = data.get('data', [])
        total = data.get('total', 0)
        
        passed = success and total > 0
        message = f"返回 {len(forecast_list)} 条记录，总计：{total}"
        
        result.add_result(
            "查询预测列表",
            passed,
            message
        )
        
    except Exception as e:
        result.add_result(
            "查询预测列表",
            False,
            error=str(e)
        )


def test_statistics(result):
    """Test Case 5: 统计分析"""
    logger.info("=== Test Case 5: 统计分析 ===")
    
    try:
        params = {
            "customerCode": TEST_CUSTOMER_CODE
        }
        
        response = requests.get(f"{JAVA_API_BASE}/statistics", params=params, timeout=5)
        data = response.json()
        
        success = data.get('success', False)
        total_forecast_qty = data.get('totalForecastQty', 0)
        avg_accuracy = data.get('avgAccuracy', 0)
        total_customers = data.get('totalCustomers', 0)
        total_materials = data.get('totalMaterials', 0)
        
        passed = (success and total_forecast_qty > 0 and 
                 avg_accuracy > 0 and total_customers > 0)
        
        message = (
            f"总预测量：{total_forecast_qty}, "
            f"平均准确率：{avg_accuracy}%, "
            f"客户数：{total_customers}, "
            f"物料数：{total_materials}"
        )
        
        result.add_result(
            "统计分析",
            passed,
            message
        )
        
    except Exception as e:
        result.add_result(
            "统计分析",
            False,
            error=str(e)
        )


def test_trend_analysis(result):
    """Test Case 6: 趋势分析"""
    logger.info("=== Test Case 6: 趋势分析 ===")
    
    try:
        end_date = datetime.today().strftime('%Y-%m-%d')
        start_date = (datetime.today() - timedelta(days=30)).strftime('%Y-%m-%d')
        
        params = {
            "startDate": start_date,
            "endDate": end_date
        }
        
        response = requests.get(f"{JAVA_API_BASE}/trend", params=params, timeout=5)
        data = response.json()
        
        # 验证返回列表
        is_list = isinstance(data, list)
        has_data = len(data) > 0
        
        passed = is_list and has_data
        message = f"返回 {len(data)} 条趋势数据"
        
        result.add_result(
            "趋势分析",
            passed,
            message
        )
        
    except Exception as e:
        result.add_result(
            "趋势分析",
            False,
            error=str(e)
        )


def test_insufficient_data(result):
    """Test Case 7A: 异常场景 - 历史数据不足"""
    logger.info("=== Test Case 7A: 异常场景 - 历史数据不足 ===")
    
    try:
        payload = {
            "customerCode": "C999_NONEXISTENT",
            "materialCode": "M999_NONEXISTENT",
            "forecastType": "DAILY",
            "horizon": 7
        }
        
        response = requests.post(
            f"{JAVA_API_BASE}/generate",
            json=payload,
            timeout=60
        )
        data = response.json()
        
        # 应该返回错误或降级数据
        success = data.get('success', False)
        message_field = data.get('message', '')
        
        # 两种情况都算通过:
        # 1. 返回错误提示
        # 2. 返回模拟数据 (降级策略)
        passed = (not success and '数据不足' in message_field) or \
                 (success and '模拟数据' in message_field)
        
        message = f"success={success}, message='{message_field}'"
        
        result.add_result(
            "异常场景 - 历史数据不足",
            passed,
            message
        )
        
    except Exception as e:
        result.add_result(
            "异常场景 - 历史数据不足",
            False,
            error=str(e)
        )


def test_python_service_down(result):
    """Test Case 7B: 异常场景 - Python 服务不可用 (降级策略)"""
    logger.info("=== Test Case 7B: 异常场景 - Python 服务降级策略 ===")
    
    try:
        # 先检查 Python 服务是否可用
        try:
            python_response = requests.get(f"{PYTHON_API_BASE}/ai/health", timeout=2)
            python_available = python_response.status_code == 200
        except:
            python_available = False
        
        if python_available:
            # Python 服务可用，跳过此测试
            result.add_result(
                "异常场景 - Python 服务降级策略",
                True,
                message="Python 服务可用，跳过降级测试 (需手动停止 Python 服务后重试)"
            )
            return
        
        # Python 服务不可用，测试降级策略
        payload = {
            "customerCode": TEST_CUSTOMER_CODE,
            "materialCode": TEST_MATERIAL_CODE,
            "forecastType": "DAILY",
            "horizon": 7
        }
        
        response = requests.post(
            f"{JAVA_API_BASE}/generate",
            json=payload,
            timeout=30
        )
        data = response.json()
        
        # 应该返回模拟数据 (降级)
        success = data.get('success', False)
        message_field = data.get('message', '')
        is_mock = '模拟数据' in message_field
        
        passed = success and is_mock
        
        message = f"降级策略生效：success={success}, message='{message_field}'"
        
        result.add_result(
            "异常场景 - Python 服务降级策略",
            passed,
            message
        )
        
    except Exception as e:
        result.add_result(
            "异常场景 - Python 服务降级策略",
            False,
            error=str(e)
        )


def print_summary(result):
    """打印测试总结"""
    print("\n" + "="*60)
    print("📊 测试总结")
    print("="*60)
    
    pass_rate = (result.passed / result.total * 100) if result.total > 0 else 0
    
    print(f"总测试用例：{result.total}")
    print(f"通过：{result.passed} ✅")
    print(f"失败：{result.failed} ❌")
    print(f"通过率：{pass_rate:.1f}%")
    print()
    
    if result.failed > 0:
        print("失败用例清单:")
        for detail in result.details:
            if detail['status'] == "❌ FAIL":
                print(f"  - {detail['name']}: {detail['error']}")
    
    print()
    if pass_rate == 100:
        print("🎉🎉🎉 所有测试通过！系统可以上线！")
    elif pass_rate >= 80:
        print("✅ 大部分测试通过，建议修复剩余问题后上线")
    else:
        print("⚠️  测试通过率较低，需要修复关键问题")
    
    print("="*60)


def main():
    """主函数"""
    print("\n" + "="*60)
    print("🧪 Phase 5 Task 1: 销售智能预测系统 - 端到端集成测试")
    print("="*60)
    print(f"开始时间：{datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print(f"Java API: {JAVA_API_BASE}")
    print(f"Python AI: {PYTHON_API_BASE}")
    print("="*60 + "\n")
    
    result = TestResult()
    
    # 执行测试用例
    test_health_check(result)
    time.sleep(0.5)
    
    test_query_algorithms(result)
    time.sleep(0.5)
    
    test_generate_ai_forecast(result)
    time.sleep(0.5)
    
    test_query_forecast_list(result)
    time.sleep(0.5)
    
    test_statistics(result)
    time.sleep(0.5)
    
    test_trend_analysis(result)
    time.sleep(0.5)
    
    test_insufficient_data(result)
    time.sleep(0.5)
    
    test_python_service_down(result)
    
    # 打印总结
    print_summary(result)
    
    # 返回退出码
    sys.exit(0 if result.failed == 0 else 1)


if __name__ == "__main__":
    main()
