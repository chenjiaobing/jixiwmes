"""
Phase 2 集成测试自动化脚本
测试销售计划驱动的完整闭环流程

使用方法:
python phase2_integration_test.py

依赖安装:
pip install requests
"""

import requests
import json
import time
from datetime import datetime, timedelta

# ==================== 配置信息 ====================
BASE_URL = "http://127.0.0.1:9002"
HEADERS = {
    "Content-Type": "application/json",
    "Token": "test_token_admin"  # 替换为实际 token
}

# 测试数据
TEST_DATA = {
    "product_code": "P001",
    "product_name": "智能手机 X1",
    "customer_code": "C001",
    "plan_quantity": 1000,
    "delivery_date": (datetime.now() + timedelta(days=30)).strftime("%Y-%m-%d"),
    "material_code": "M001",
    "material_name": "芯片 IC",
    "bom_quantity": 1  # 每个产品需要 1 个芯片
}

# ==================== 测试工具函数 ====================

def print_step(step_name):
    """打印测试步骤"""
    print(f"\n{'='*60}")
    print(f"📋 {step_name}")
    print(f"{'='*60}")

def print_result(success, message="", data=None):
    """打印测试结果"""
    if success:
        print(f"✅ PASS - {message}")
        if data:
            print(f"📦 Data: {json.dumps(data, indent=2, ensure_ascii=False)}")
    else:
        print(f"❌ FAIL - {message}")
    return success

def api_call(method, endpoint, params=None, data=None):
    """封装 API 调用"""
    url = f"{BASE_URL}{endpoint}"
    try:
        if method == "GET":
            response = requests.get(url, params=params, headers=HEADERS)
        elif method == "POST":
            response = requests.post(url, json=data, headers=HEADERS)
        
        response.raise_for_status()
        result = response.json()
        return result
    except Exception as e:
        return {"success": False, "message": str(e)}

# ==================== 测试用例 ====================

def test_01_create_sales_plan():
    """测试用例 1: 创建销售计划"""
    print_step("测试用例 1: 创建销售计划")
    
    payload = {
        "partCode": TEST_DATA["product_code"],
        "partName": TEST_DATA["product_name"],
        "num": TEST_DATA["plan_quantity"],
        "needTime": TEST_DATA["delivery_date"],
        "whCusCode": TEST_DATA["customer_code"],
        "status": "0"
    }
    
    result = api_call("POST", "/busi/busiDayPlan/add", data=payload)
    
    if result.get("success"):
        sales_plan_no = result.get("data")
        print_result(True, "销售计划创建成功", {"销售计划号": sales_plan_no})
        return sales_plan_no
    else:
        print_result(False, "销售计划创建失败", result.get("message"))
        return None

def test_02_generate_schedule(sales_plan_no):
    """测试用例 2: 生成生产排程"""
    print_step("测试用例 2: 生成生产排程")
    
    params = {
        "salesPlanNo": sales_plan_no,
        "scheduleType": "DAILY"
    }
    
    result = api_call("POST", "/busi/busiDayPlan/generateSchedule", params=params)
    
    if result.get("success"):
        message = result.get("message", "")
        print_result(True, f"排程生成成功 - {message}")
        return True
    else:
        print_result(False, "排程生成失败", result.get("message"))
        return False

def test_03_query_schedules(sales_plan_no):
    """测试用例 3: 查询排程列表"""
    print_step("测试用例 3: 查询排程列表")
    
    params = {
        "salesPlanNo": sales_plan_no,
        "current": 1,
        "size": 10
    }
    
    result = api_call("GET", "/busi/busiDayPlan/list", params=params)
    
    if result.get("success"):
        records = result.get("data", {}).get("records", [])
        print_result(True, f"查询到 {len(records)} 条排程记录")
        
        if records:
            first_schedule = records[0]
            schedule_id = first_schedule.get("id")
            print(f"📝 第一条排程 ID: {schedule_id}")
            return schedule_id
    else:
        print_result(False, "查询排程失败", result.get("message"))
    
    return None

def test_04_execute_mrp(schedule_id):
    """测试用例 4: 执行 MRP 运算"""
    print_step("测试用例 4: 执行 MRP 运算")
    
    start_time = time.time()
    
    payload = {
        "dayPlanId": schedule_id
    }
    
    result = api_call("POST", "/busi/busiDayPlan/executeMRP", data=payload)
    
    elapsed_time = time.time() - start_time
    
    if result.get("success"):
        mrp_data = result.get("data", {})
        shortage_total = mrp_data.get("shortageTotal", 0)
        shortages = mrp_data.get("shortages", [])
        
        print_result(True, f"MRP 运算完成 (耗时：{elapsed_time:.2f}秒)", {
            "缺料总数": shortage_total,
            "缺料明细数": len(shortages)
        })
        
        return mrp_data
    else:
        print_result(False, "MRP 运算失败", result.get("message"))
        return None

def test_05_generate_purchase_req(sales_plan_no, shortages):
    """测试用例 5: 生成采购申请"""
    print_step("测试用例 5: 生成采购申请")
    
    if not shortages:
        print_result(True, "库存充足，无需生成采购申请")
        return None
    
    payload = {
        "shortages": json.dumps(shortages),
        "salesPlanNo": sales_plan_no
    }
    
    result = api_call("POST", "/busi/busiPoH/generatePurchaseRequisition", data=payload)
    
    if result.get("success"):
        purchase_req_nos = result.get("data", [])
        print_result(True, f"采购申请生成成功", {"采购申请号": purchase_req_nos})
        return purchase_req_nos[0] if purchase_req_nos else None
    else:
        print_result(False, "采购申请生成失败", result.get("message"))
        return None

def test_06_audit_purchase_req(purchase_req_no):
    """测试用例 6: 审核采购申请"""
    print_step("测试用例 6: 审核采购申请")
    
    payload = {
        "purchaseReqNo": purchase_req_no,
        "auditResult": "PASS",
        "auditRemark": "同意采购，请尽快下单 - 自动化测试"
    }
    
    result = api_call("POST", "/busi/busiPoH/auditPurchaseRequisition", data=payload)
    
    if result.get("success"):
        print_result(True, "采购申请审核通过")
        return True
    else:
        print_result(False, "采购申请审核失败", result.get("message"))
        return False

def test_07_convert_to_po(purchase_req_no):
    """测试用例 7: 转采购订单"""
    print_step("测试用例 7: 转采购订单")
    
    payload = {
        "purchaseReqNo": purchase_req_no
    }
    
    result = api_call("POST", "/busi/busiPoH/convertToPurchaseOrder", data=payload)
    
    if result.get("success"):
        po_no = result.get("data")
        print_result(True, f"采购订单转换成功", {"采购订单号": po_no})
        return po_no
    else:
        print_result(False, "采购订单转换失败", result.get("message"))
        return None

def test_08_trace_data(sales_plan_no):
    """测试用例 8: 数据追溯查询"""
    print_step("测试用例 8: 全程数据追溯")
    
    # 查询销售计划
    params = {"id": sales_plan_no}
    result = api_call("GET", "/busi/busiDayPlan/list", params=params)
    
    if result.get("success"):
        records = result.get("data", {}).get("records", [])
        if records:
            plan = records[0]
            print(f"✅ 销售计划：{sales_plan_no}")
            print(f"   状态：{'已排程' if plan.get('status') == '1' else '未排程'}")
            print(f"   数量：{plan.get('num')}")
    
    # 查询关联排程
    params = {"salesPlanNo": sales_plan_no, "current": 1, "size": 1}
    result = api_call("GET", "/busi/busiDayPlan/list", params=params)
    if result.get("success"):
        total = result.get("data", {}).get("total", 0)
        print(f"✅ 关联排程数：{total} 条")
    
    # 查询采购申请
    params = {"salesPlanNo": sales_plan_no, "poType": "PR"}
    result = api_call("GET", "/busi/busiPoH/list", params=params)
    if result.get("success"):
        total = result.get("data", {}).get("total", 0)
        print(f"✅ 关联采购申请：{total} 个")
    
    # 查询采购订单
    params = {"salesPlanNo": sales_plan_no, "poType": "PO"}
    result = api_call("GET", "/busi/busiPoH/list", params=params)
    if result.get("success"):
        total = result.get("data", {}).get("total", 0)
        print(f"✅ 关联采购订单：{total} 个")
    
    print_result(True, "数据追溯完成")

def test_performance_mrp(schedule_id):
    """性能测试：MRP 运算性能"""
    print_step("性能测试：MRP 运算性能")
    
    times = []
    for i in range(3):
        start_time = time.time()
        payload = {"dayPlanId": schedule_id}
        result = api_call("POST", "/busi/busiDayPlan/executeMRP", data=payload)
        elapsed = time.time() - start_time
        times.append(elapsed)
        print(f"  第{i+1}次运算：{elapsed:.2f}秒")
    
    avg_time = sum(times) / len(times)
    print(f"\n平均响应时间：{avg_time:.2f}秒")
    
    if avg_time < 5:
        print_result(True, "性能达标 (< 5 秒)")
        return True
    else:
        print_result(False, "性能不达标 (> 5 秒)")
        return False

# ==================== 主测试流程 ====================

def main():
    """主测试流程"""
    print("\n" + "="*80)
    print("🚀 Phase 2 集成测试开始")
    print("="*80)
    
    test_results = []
    
    # 测试流程
    sales_plan_no = test_01_create_sales_plan()
    test_results.append(("创建销售计划", sales_plan_no is not None))
    
    if sales_plan_no:
        if test_02_generate_schedule(sales_plan_no):
            test_results.append(("生成排程", True))
            
            schedule_id = test_03_query_schedules(sales_plan_no)
            test_results.append(("查询排程", schedule_id is not None))
            
            if schedule_id:
                mrp_result = test_04_execute_mrp(schedule_id)
                test_results.append(("执行 MRP", mrp_result is not None))
                
                if mrp_result:
                    shortages = mrp_result.get("shortages", [])
                    
                    # 如果没有缺料，模拟缺料场景
                    if not shortages:
                        print("\n💡 提示：库存充足，跳过采购申请测试")
                        test_results.append(("生成采购申请", "SKIP"))
                        test_results.append(("审核采购申请", "SKIP"))
                        test_results.append(("转采购订单", "SKIP"))
                    else:
                        purchase_req_no = test_05_generate_purchase_req(sales_plan_no, shortages)
                        test_results.append(("生成采购申请", purchase_req_no is not None))
                        
                        if purchase_req_no:
                            if test_06_audit_purchase_req(purchase_req_no):
                                test_results.append(("审核采购申请", True))
                                
                                po_no = test_07_convert_to_po(purchase_req_no)
                                test_results.append(("转采购订单", po_no is not None))
                
                # 数据追溯测试
                test_08_trace_data(sales_plan_no)
                test_results.append(("数据追溯", True))
    
    # 性能测试
    if schedule_id:
        perf_result = test_performance_mrp(schedule_id)
        test_results.append(("性能测试", perf_result))
    
    # 测试总结
    print("\n" + "="*80)
    print("📊 测试总结")
    print("="*80)
    
    passed = sum(1 for _, result in test_results if result is True)
    failed = sum(1 for _, result in test_results if result is False)
    skipped = sum(1 for _, result in test_results if result == "SKIP")
    total = len(test_results)
    
    print(f"\n总用例数：{total}")
    print(f"✅ 通过：{passed}")
    print(f"❌ 失败：{failed}")
    print(f"⏭️  跳过：{skipped}")
    print(f"通过率：{passed/(total-skipped)*100:.1f}%")
    
    print("\n详细结果:")
    for test_name, result in test_results:
        status = "✅ PASS" if result is True else ("❌ FAIL" if result is False else "⏭️ SKIP")
        print(f"  {status} - {test_name}")
    
    if failed == 0:
        print("\n🎉 所有测试通过！Phase 2 集成测试完成！")
        return True
    else:
        print(f"\n⚠️  有 {failed} 个测试失败，请检查问题")
        return False

if __name__ == "__main__":
    try:
        success = main()
        exit(0 if success else 1)
    except KeyboardInterrupt:
        print("\n\n⚠️  测试被用户中断")
        exit(1)
    except Exception as e:
        print(f"\n❌ 测试执行异常：{e}")
        exit(1)
