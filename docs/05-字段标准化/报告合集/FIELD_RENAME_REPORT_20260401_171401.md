# 全栈字段命名标准化执行报告

**执行时间**: 2026-04-01 17:14:01
**执行模式**: 预览模式

## 📊 执行统计

- **修改文件数**: 175
- **总替换数**: 1291

## 📋 修改文件清单

- `baseuniapp\common\util\tools.js` (2 处)
- `baseuniapp\pages\lw\production.vue` (2 处)
- `baseuniapp\pages\lw\production2.vue` (2 处)
- `baseuniapp\pages\lw\productioncj.vue` (2 处)
- `java\base-boot-base\base-boot-base-core\src\main\java\org\jeecg\common\system\util\JwtUtil.java` (4 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\feign\LwDocument.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\feign\LwDocumentItem.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\Hl\controller\SupplyPlanController.java` (2 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\Hl\utils\EntityConverterUtil.java` (3 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\document\entity\LwDocument.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\document\entity\LwDocumentBomItem.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\document\entity\LwDocumentItem.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\LWWmsCheckUtil.java` (22 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\LWWmsTaskUtil.java` (16 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\services\ComprehensiveFunctionService.java` (2 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\services\TouliaoCoreService.java` (5 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\services\TuiKuService.java` (4 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\push\entity\LwPushItem.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\push\service\impl\LwPushItemServiceImpl.java` (37 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\quartz\job\LwGoodsTaskJob.java` (4 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\base\mapper\xml\BaseBinMapper.xml` (15 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\base\mapper\xml\BaseBomChildrenMapper.xml` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\base\mapper\xml\BaseGoodsMapper.xml` (18 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\async\WmsPdaAsyncUtil.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiBoardController.java` (3 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiCarSeqController.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiImController.java` (8 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiOmController.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiStockController.java` (2 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiStockFreezeController.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiTaskImController.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiTaskImHisController.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiWorkController.java` (3 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\CallingInterfaceControler.java` (4 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\entity\BusiGdScanLog.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\entity\BusiImBox.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\entity\BusiWork.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\entity\BusiWorkInfo.java` (1 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiCarSeqMapper.xml` (7 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiImBoxMapper.xml` (2 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiImMapper.xml` (8 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiOmInfoMapper.xml` (6 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiOmMapper.xml` (2 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiResourcePlanMapper.xml` (5 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiStockFreezeMapper.xml` (2 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiStockHisMapper.xml` (7 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiStockMapper.xml` (203 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiTaskImHisMapper.xml` (215 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiTaskImMapper.xml` (21 处)
- `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiOmServiceImpl.java` (2 处)

... 还有 125 个文件

## 🔧 替换规则

### 数据库层 (snake_case)

| 原字段 | 新字段 |
|--------|--------|
| WH_NO | warehouse_code |
| SUPLY_CODE/SUPPLY_CODE | supplier_code |
| SUPLY_NAME/SUPPLY_NAME | supplier_name |
| GOODS_NO | material_code |
| GOODS_NAME | material_name |
| werks | factory |

### 代码层 (camelCase)

| 原字段 | 新字段 |
|--------|--------|
| WHNO | warehouseCode |
| SUPLYCODE/SUPPLYCODE | supplierCode |
| SUPLYNAME/SUPPLYNAME | supplierName |
| GOODSNO | materialCode |
| GOODSNAME | materialName |
| werks | factory |

## ⚠️ 注意事项

1. 请检查修改的文件是否符合预期
2. 执行 Maven 编译验证无错误
3. 运行相关业务模块进行功能测试
4. 数据库字段重命名需单独执行 SQL 脚本

## 💡 下一步操作

预览完成！如需执行实际替换，请运行:

```bash
python batch_rename_fields_standardization.py --execute
```

执行后将:
- ✅ 自动备份所有待修改文件
- ✅ 执行批量替换
- ✅ 生成详细报告
