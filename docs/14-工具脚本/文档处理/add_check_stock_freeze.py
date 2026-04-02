# -*- coding: utf-8 -*-
"""
批量为 Service 文件添加 checkStockFreeze 方法实现
使用 UTF-8 无 BOM 编码保存
"""
import os
import re

def add_check_stock_freeze_method(file_path):
    """在文件末尾添加 checkStockFreeze 方法实现"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 查找最后一个}的位置（类的结束）
        last_brace_pos = content.rfind('}')
        
        if last_brace_pos != -1:
            # 准备要插入的方法
            method_code = """
    /**
     * 检查库存冻结状态（带降级处理）
     */
    private boolean checkStockFreeze(String stackNo) {
        try {
            return stockFreezeService.checkStockFreeze(stackNo);
        } catch (Exception e) {
            log.warn("检查冻结状态失败：stackNo={}", stackNo, e);
            return false; // 降级处理
        }
    }
}
"""
            # 替换最后一个}
            new_content = content[:last_brace_pos] + method_code
            
            # 使用 UTF-8 无 BOM 编码保存
            with open(file_path, 'w', encoding='utf-8', newline='') as f:
                f.write(new_content)
            
            print(f"✅ {os.path.basename(file_path)} 已添加 checkStockFreeze 方法")
            return True
        else:
            print(f"❌ {os.path.basename(file_path)} 未找到类结束符")
            return False
            
    except Exception as e:
        print(f"❌ {os.path.basename(file_path)} 失败：{e}")
        return False

if __name__ == '__main__':
    # 配置要处理的文件
    files_to_process = [
        "ShangjiaAgainService.java",
        "ZhuangcheBaocaiService.java", 
        "ZhuangcheCancelService.java",
        "KucunZhuanyiService.java",
        "LihuoBaocaiService.java"
    ]
    
    print("🚀 开始批量添加 checkStockFreeze 方法...")
    print("=" * 60)
    
    success_count = 0
    for file_name in files_to_process:
        file_path = os.path.join(os.path.dirname(__file__), file_name)
        if os.path.exists(file_path):
            if add_check_stock_freeze_method(file_path):
                success_count += 1
    
    print("=" * 60)
    print(f"✅ 完成：{success_count}/{len(files_to_process)} 个文件处理成功")
