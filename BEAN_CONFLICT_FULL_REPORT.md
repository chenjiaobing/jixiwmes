# Bean 名称冲突全面检查报告

**生成时间**: 鍛ㄤ笁 2026/04/01 20:33:45.12  
**扫描范围**: base-boot-module-system  
**总文件数**: 1934  
**冲突数量**: 1  
**状态**: ⚠️ 待修复

---

## 📊 扫描统计

| 类别 | 数量 |
|------|------|
| 总扫描文件数 | 1934 |
| 发现冲突数 | 1 |
| 已修复数 | 0 |
| 待处理数 | 1 |

---

## 🔍 冲突详情

### 发现的 Bean 冲突列表 (1 个)

| 序号 | Bean 名称 | 冲突类数量 | 位置 |
|------|----------|------------|------|
| 1 | `baseBomServiceImpl` | 2 | modules\mes, modules\wms |

---

### Bean: `baseBomServiceImpl`

**冲突类**: 2 个

- **类名**: `BaseBomServiceImpl` 
  - 路径：`com\base\modules\mes\service\impl\BaseBomServiceImpl.java` 
  - 注解：``@Service` 

- **类名**: `BaseBomServiceImpl` 
  - 路径：`com\base\modules\wms\base\service\impl\BaseBomServiceImpl.java` 
  - 注解：``@Service` 

---

