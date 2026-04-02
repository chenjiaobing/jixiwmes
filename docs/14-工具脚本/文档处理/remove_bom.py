#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
移除 Java 文件的 UTF-8 BOM
"""
import sys

def remove_bom(file_path):
    """移除文件 BOM"""
    with open(file_path, 'rb') as f:
        content = f.read()
    
    # 检查并移除 UTF-8 BOM (EF BB BF)
    if content.startswith(b'\xef\xbb\xbf'):
        content = content[3:]
        with open(file_path, 'wb') as f:
            f.write(content)
        print(f"[OK] BOM removed: {file_path}")
        return True
    else:
        print(f"[INFO] No BOM found: {file_path}")
        return False

if __name__ == '__main__':
    if len(sys.argv) > 1:
        remove_bom(sys.argv[1])
    else:
        print("Usage: python remove_bom.py <file_path>")
