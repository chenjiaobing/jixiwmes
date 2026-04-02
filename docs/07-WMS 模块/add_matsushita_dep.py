# -*- coding: utf-8 -*-
"""
批量为 Service 文件添加 MatsushitaJipeiService 依赖
使用 UTF-8 无 BOM 编码保存
"""
import os
import re

def add_dependency(file_path, dependency_line):
    """在第一个@Autowired 后插入依赖"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # 查找第一个@Autowired 块的位置
        pattern = r'(@Autowired\r?\n\s+private [A-Z][^;]+;)'
        match = re.search(pattern, content)
        
        if match:
            first_autowired = match.group(1)
            insert_text = f"\n\n{dependency_line}"
            new_content = content.replace(first_autowired, first_autowired + insert_text)
            
            # 使用 UTF-8 无 BOM 编码保存
            with open(file_path, 'w', encoding='utf-8', newline='') as f:
                f.write(new_content)
            
            print(f"✅ {os.path.basename(file_path)} 已添加依赖")
            return True
        else:
            print(f"⚠️  {os.path.basename(file_path)} 未找到@Autowired")
            return False
            
    except Exception as e:
        print(f"❌ {os.path.basename(file_path)} 失败：{e}")
        return False

if __name__ == '__main__':
    # 配置要处理的文件
    files_to_process = [
        ("ZhuangcheBaocaiService.java", 
         "@Autowired\n    private com.base.modules.lwwms.pdaapi.service.MatsushitaJipeiService matsushitaJipeiService;"),
        ("ZhuangcheCancelService.java", 
         "@Autowired\n    private com.base.modules.lwwms.pdaapi.service.MatsushitaJipeiService matsushitaJipeiService;")
    ]
    
    print("🚀 开始批量添加 MatsushitaJipeiService 依赖...")
    print("=" * 60)
    
    success_count = 0
    for file_name, dep_line in files_to_process:
        file_path = os.path.join(os.path.dirname(__file__), file_name)
        if os.path.exists(file_path):
            if add_dependency(file_path, dep_line):
                success_count += 1
    
    print("=" * 60)
    print(f"✅ 完成：{success_count}/{len(files_to_process)} 个文件处理成功")
