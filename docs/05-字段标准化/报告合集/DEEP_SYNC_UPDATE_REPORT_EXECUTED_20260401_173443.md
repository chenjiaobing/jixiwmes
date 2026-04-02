# 全栈字段命名标准化 - 深度同步更新报告

**执行时间**: 2026-04-01 17:34:43
**执行模式**: 实际执行

## 📊 执行统计

- **修改文件数**: 1471
- **字段变体替换**: 13696 处
- **Getter/Setter 替换**: 3837 处
- **总替换数**: 17533 处

- **备份目录**: d:\项目代码\jixiwmes\backup_deep_update_20260401_173438

## ✅ Getter/Setter 方法更新清单

共 142 个文件有 getter/setter 方法更新

| 文件名 | 更新数 |
|--------|--------|
| `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\LWWmsCheckUtil.java` | 303 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsGenerateTaskUtil.java` | 225 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskYikuServiceImpl.java` | 200 |
| `java\base-boot-module-system\src\main\java\com\base\modules\Hl\utils\EntityConverterUtil.java` | 173 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskImServiceImpl.java` | 148 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiStockServiceImpl.java` | 141 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiImController.java` | 136 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\webapi\webApiPostControler.java` | 124 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiOmController.java` | 120 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\WmsPdaServiceImpl.java` | 118 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiImServiceImpl.java` | 101 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiWorkController.java` | 85 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\CallingInterfaceControler.java` | 85 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\webapi\service\impl\LlwWebServiceImpl.java` | 70 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsBusiboxUtil.java` | 68 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskFanbaoServiceImpl.java` | 65 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\webapi\LwWebApiController.java` | 65 |
| `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\push\service\impl\LwPushItemServiceImpl.java` | 64 |
| `java\base-cloud-module\base-cloud-lw\src\main\java\com\base\modules\ws\service\impl\SapGoodsImpl.java` | 63 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiUnnormalController.java` | 58 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\print\controller\ApiPrintController.java` | 47 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\pdaapi\ApiPostControler.java` | 44 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsGoodsUtil.java` | 44 |
| `java\base-boot-module-system\src\main\java\com\base\modules\Hl\controller\SupplyPlanController.java` | 43 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiImBoxServiceImpl.java` | 41 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiDayPlanServiceImpl.java` | 38 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\base\service\impl\BaseGoodsServiceImpl.java` | 34 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BdtPushInterface.java` | 34 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskPandianServiceImpl.java` | 34 |
| `java\base-boot-module-system\src\main\java\com\base\modules\SXMD\controller\pdaPost.java` | 32 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiBoardController.java` | 32 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiOmServiceImpl.java` | 32 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsBuisUtil.java` | 31 |
| `java\base-boot-module-system\src\main\java\com\base\modules\Gm\GmController.java` | 30 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiStockController.java` | 30 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiTaskImController.java` | 30 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\reportapi\JmReportApi.java` | 28 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiShouhuoConfirmServiceImpl.java` | 26 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskImHisServiceImpl.java` | 26 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiUnnormalServiceImpl.java` | 24 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsBuisyikuUtil.java` | 24 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsCheckUtil.java` | 24 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\aps\controller\BusiQitaoMainController.java` | 23 |
| `java\base-boot-module-system\src\main\java\com\base\modules\Hl\controller\VBusiStockController.java` | 22 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\pdaapi\ApiGetControler.java` | 22 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiStockFreezeServiceImpl.java` | 21 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\sps\util\SpsGenerateUtil.java` | 20 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\report\mobile\controller\ApiReportController.java` | 19 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\async\WmsPdaAsyncUtil.java` | 18 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\sap\SapCallBackController.java` | 15 |

... 还有 92 个文件

## 🔧 字段变体更新清单

共 1427 个文件有字段变体更新

| 文件名 | 更新数 |
|--------|--------|
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiStockMapper.xml` | 340 |
| `java\base-cloud-module\base-cloud-wms-inventory\src\main\java\com\base\boot\basecloud\wms\inventory\mapper\xml\BusiStockMapper.xml` | 340 |
| `rbWeb\src\views\wms\modeling\js\config.js` | 264 |
| `rbWeb-vue3\src\views\wms\modeling\js\config.js` | 264 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsGoodsUtil.java` | 183 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsGenerateTaskUtil.java` | 173 |
| `java\db\updatelog\V20260331__fix_field_naming_full.sql` | 129 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiStockServiceImpl.java` | 120 |
| `java\base-cloud-module\base-cloud-wms-inventory\src\main\java\com\base\boot\basecloud\wms\inventory\service\impl\BusiStockServiceImpl.java` | 120 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiTaskImHisMapper.xml` | 104 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiTaskImMapper.xml` | 99 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskImServiceImpl.java` | 96 |
| `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\LWWmsCheckUtil.java` | 84 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\BusiStockMapper.java` | 64 |
| `java\base-cloud-module\base-cloud-wms-inventory\src\main\java\com\base\boot\basecloud\wms\inventory\mapper\BusiStockMapper.java` | 64 |
| `java\db\updatelog\V20260331__verify_field_naming_complete.sql` | 64 |
| `java\db\updatelog\V20260412__fix_field_naming.sql` | 64 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiImServiceImpl.java` | 63 |
| `java\base-cloud-module\base-cloud-wms-inbound\src\main\java\com\base\boot\basecloud\wms\inbound\service\impl\BusiImServiceImpl.java` | 63 |
| `rbWeb\src\views\lwwms\busi\modules\BusiOmFormGM.vue` | 61 |
| `rbWeb-vue3\src\views\lwwms\busi\modules\BusiOmFormGM.vue` | 61 |
| `rbWeb\src\views\lwwms\busi\modules\BusiOmForm.vue` | 56 |
| `rbWeb\src\views\wms\busi\modules\BusiOmForm.vue` | 56 |
| `rbWeb-vue3\src\views\lwwms\busi\modules\BusiOmForm.vue` | 56 |
| `rbWeb-vue3\src\views\wms\busi\modules\BusiOmForm.vue` | 56 |
| `rbWeb\src\views\lwwms\busi\modules\HlBusiOmForm.vue` | 55 |
| `rbWeb\src\views\wms\busi\modules\HlBusiOmPanDianForm.vue` | 55 |
| `rbWeb-vue3\src\views\lwwms\busi\modules\HlBusiOmForm.vue` | 55 |
| `rbWeb-vue3\src\views\wms\busi\modules\HlBusiOmPanDianForm.vue` | 55 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiImController.java` | 54 |
| `java\base-cloud-module\base-cloud-wms-inbound\src\main\java\com\base\boot\basecloud\wms\inbound\controller\BusiImController.java` | 54 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\webapi\webApiPostControler.java` | 53 |
| `java\db\updatelog\BASE_INTER_EXP.sql` | 51 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskYikuServiceImpl.java` | 48 |
| `rbWeb\src\views\lwwms\document\modules\BusiOmForm.vue` | 45 |
| `rbWeb-vue3\src\views\lwwms\document\modules\BusiOmForm.vue` | 45 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiOmController.java` | 44 |
| `java\base-cloud-module\base-cloud-wms-outbound\src\main\java\com\base\boot\basecloud\wms\outbound\controller\BusiOmController.java` | 44 |
| `java\db\updatelog\V20260331__verify_field_naming.sql` | 43 |
| `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\services\KucunChaxunService.java` | 42 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\webapi\service\impl\LlwWebServiceImpl.java` | 36 |
| `java\db\updatelog\V20260402__create_supplier_portal_tables.sql` | 33 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\WmsPdaServiceImpl.java` | 32 |
| `java\base-cloud-module\base-cloud-lw\src\main\java\com\base\modules\ws\service\impl\SapGoodsImpl.java` | 31 |
| `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\services\ShangjiaService.java` | 30 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\webapi\LwWebApiController.java` | 30 |
| `rbWeb\src\views\lwwms\busi\modules\BusiImGysForm.vue` | 30 |
| `rbWeb-vue3\src\views\lwwms\busi\modules\BusiImGysForm.vue` | 30 |
| `rbWeb\src\views\lwwms\busi\modules\BusiImGysForm1.vue` | 29 |
| `rbWeb\src\views\wms\base\modules\BaseGoodsForm.vue` | 29 |

... 还有 1377 个文件

## 📋 完整修改文件清单

共 1471 个文件

| 文件名 | 字段替换 | G/S 替换 | 总计 |
|--------|----------|---------|------|
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsGenerateTaskUtil.java` | 173 | 225 | 398 |
| `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\LWWmsCheckUtil.java` | 84 | 303 | 387 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiStockMapper.xml` | 340 | 0 | 340 |
| `java\base-cloud-module\base-cloud-wms-inventory\src\main\java\com\base\boot\basecloud\wms\inventory\mapper\xml\BusiStockMapper.xml` | 340 | 0 | 340 |
| `rbWeb\src\views\wms\modeling\js\config.js` | 264 | 0 | 264 |
| `rbWeb-vue3\src\views\wms\modeling\js\config.js` | 264 | 0 | 264 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiStockServiceImpl.java` | 120 | 141 | 261 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskYikuServiceImpl.java` | 48 | 200 | 248 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskImServiceImpl.java` | 96 | 148 | 244 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsGoodsUtil.java` | 183 | 44 | 227 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiImController.java` | 54 | 136 | 190 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\webapi\webApiPostControler.java` | 53 | 124 | 177 |
| `java\base-boot-module-system\src\main\java\com\base\modules\Hl\utils\EntityConverterUtil.java` | 1 | 173 | 174 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiOmController.java` | 44 | 120 | 164 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiImServiceImpl.java` | 63 | 101 | 164 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\WmsPdaServiceImpl.java` | 32 | 118 | 150 |
| `java\db\updatelog\V20260331__fix_field_naming_full.sql` | 129 | 0 | 129 |
| `java\base-cloud-module\base-cloud-wms-inventory\src\main\java\com\base\boot\basecloud\wms\inventory\service\impl\BusiStockServiceImpl.java` | 120 | 0 | 120 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\webapi\service\impl\LlwWebServiceImpl.java` | 36 | 70 | 106 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiTaskImHisMapper.xml` | 104 | 0 | 104 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiTaskImMapper.xml` | 99 | 0 | 99 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiWorkController.java` | 10 | 85 | 95 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\webapi\LwWebApiController.java` | 30 | 65 | 95 |
| `java\base-cloud-module\base-cloud-lw\src\main\java\com\base\modules\ws\service\impl\SapGoodsImpl.java` | 31 | 63 | 94 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\CallingInterfaceControler.java` | 6 | 85 | 91 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsBusiboxUtil.java` | 19 | 68 | 87 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskFanbaoServiceImpl.java` | 20 | 65 | 85 |
| `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\push\service\impl\LwPushItemServiceImpl.java` | 18 | 64 | 82 |
| `java\base-cloud-module\base-cloud-wms-inbound\src\main\java\com\base\boot\basecloud\wms\inbound\service\impl\BusiImServiceImpl.java` | 63 | 2 | 65 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\BusiStockMapper.java` | 64 | 0 | 64 |
| `java\base-cloud-module\base-cloud-wms-inventory\src\main\java\com\base\boot\basecloud\wms\inventory\mapper\BusiStockMapper.java` | 64 | 0 | 64 |
| `java\db\updatelog\V20260331__verify_field_naming_complete.sql` | 64 | 0 | 64 |
| `java\db\updatelog\V20260412__fix_field_naming.sql` | 64 | 0 | 64 |
| `rbWeb\src\views\lwwms\busi\modules\BusiOmFormGM.vue` | 61 | 0 | 61 |
| `rbWeb-vue3\src\views\lwwms\busi\modules\BusiOmFormGM.vue` | 61 | 0 | 61 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiUnnormalController.java` | 0 | 58 | 58 |
| `rbWeb\src\views\lwwms\busi\modules\BusiOmForm.vue` | 56 | 0 | 56 |
| `rbWeb\src\views\wms\busi\modules\BusiOmForm.vue` | 56 | 0 | 56 |
| `rbWeb-vue3\src\views\lwwms\busi\modules\BusiOmForm.vue` | 56 | 0 | 56 |
| `rbWeb-vue3\src\views\wms\busi\modules\BusiOmForm.vue` | 56 | 0 | 56 |
| `rbWeb\src\views\lwwms\busi\modules\HlBusiOmForm.vue` | 55 | 0 | 55 |
| `rbWeb\src\views\wms\busi\modules\HlBusiOmPanDianForm.vue` | 55 | 0 | 55 |
| `rbWeb-vue3\src\views\lwwms\busi\modules\HlBusiOmForm.vue` | 55 | 0 | 55 |
| `rbWeb-vue3\src\views\wms\busi\modules\HlBusiOmPanDianForm.vue` | 55 | 0 | 55 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\reportapi\JmReportApi.java` | 26 | 28 | 54 |
| `java\base-cloud-module\base-cloud-wms-inbound\src\main\java\com\base\boot\basecloud\wms\inbound\controller\BusiImController.java` | 54 | 0 | 54 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiDayPlanServiceImpl.java` | 15 | 38 | 53 |
| `java\db\updatelog\BASE_INTER_EXP.sql` | 51 | 0 | 51 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\aps\controller\BusiQitaoMainController.java` | 27 | 23 | 50 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiStockController.java` | 19 | 30 | 49 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiTaskImController.java` | 19 | 30 | 49 |
| `rbWeb\src\views\lwwms\document\modules\BusiOmForm.vue` | 45 | 4 | 49 |
| `rbWeb-vue3\src\views\lwwms\document\modules\BusiOmForm.vue` | 45 | 4 | 49 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskPandianServiceImpl.java` | 14 | 34 | 48 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\pdaapi\ApiGetControler.java` | 25 | 22 | 47 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\pdaapi\ApiPostControler.java` | 3 | 44 | 47 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\print\controller\ApiPrintController.java` | 0 | 47 | 47 |
| `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\services\KucunChaxunService.java` | 42 | 3 | 45 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskImHisServiceImpl.java` | 19 | 26 | 45 |
| `java\base-cloud-module\base-cloud-wms-outbound\src\main\java\com\base\boot\basecloud\wms\outbound\controller\BusiOmController.java` | 44 | 1 | 45 |
| `java\base-boot-module-system\src\main\java\com\base\modules\Hl\controller\SupplyPlanController.java` | 0 | 43 | 43 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiImBoxServiceImpl.java` | 2 | 41 | 43 |
| `java\db\updatelog\V20260331__verify_field_naming.sql` | 43 | 0 | 43 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\base\service\impl\BaseGoodsServiceImpl.java` | 4 | 34 | 38 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiOmServiceImpl.java` | 6 | 32 | 38 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\controller\BusiBoardController.java` | 5 | 32 | 37 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BdtPushInterface.java` | 2 | 34 | 36 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsBuisUtil.java` | 4 | 31 | 35 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiStockFreezeServiceImpl.java` | 13 | 21 | 34 |
| `java\db\updatelog\V20260402__create_supplier_portal_tables.sql` | 33 | 0 | 33 |
| `java\base-boot-module-system\src\main\java\com\base\modules\SXMD\controller\pdaPost.java` | 0 | 32 | 32 |
| `java\base-boot-module-system\src\main\java\com\base\modules\Gm\GmController.java` | 0 | 30 | 30 |
| `java\base-boot-module-system\src\main\java\com\base\modules\lwwms\pdaapi\services\ShangjiaService.java` | 30 | 0 | 30 |
| `rbWeb\src\views\lwwms\busi\modules\BusiImGysForm.vue` | 30 | 0 | 30 |
| `rbWeb-vue3\src\views\lwwms\busi\modules\BusiImGysForm.vue` | 30 | 0 | 30 |
| `java\base-boot-module-system\src\main\java\com\base\modules\quartz\job\SapSFZDataJob.java` | 15 | 14 | 29 |
| `rbWeb\src\views\lwwms\busi\modules\BusiImGysForm1.vue` | 29 | 0 | 29 |
| `rbWeb\src\views\wms\base\modules\BaseGoodsForm.vue` | 29 | 0 | 29 |
| `rbWeb-vue3\src\views\lwwms\busi\modules\BusiImGysForm1.vue` | 29 | 0 | 29 |
| `rbWeb-vue3\src\views\wms\base\modules\BaseGoodsForm.vue` | 29 | 0 | 29 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\IBusiStockService.java` | 28 | 0 | 28 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsStockUtil.java` | 18 | 10 | 28 |
| `rbWeb\src\views\lwwms\base\modules\BaseGoodsForm.vue` | 28 | 0 | 28 |
| `rbWeb\src\views\lwwms\base\modules\HlBaseGoodsForm.vue` | 28 | 0 | 28 |
| `rbWeb\src\views\wms\busi\BusiImOmLogList.vue` | 28 | 0 | 28 |
| `rbWeb\src\views\wms\busi\modules\BusiImDsfForm.vue` | 28 | 0 | 28 |
| `rbWeb\src\views\wms\busi\modules\BusiImForm.vue` | 28 | 0 | 28 |
| `rbWeb\src\views\wms\busi\modules\BusiImZjcForm.vue` | 28 | 0 | 28 |
| `rbWeb-vue3\src\views\lwwms\base\modules\BaseGoodsForm.vue` | 28 | 0 | 28 |
| `rbWeb-vue3\src\views\lwwms\base\modules\HlBaseGoodsForm.vue` | 28 | 0 | 28 |
| `rbWeb-vue3\src\views\wms\busi\BusiImOmLogList.vue` | 28 | 0 | 28 |
| `rbWeb-vue3\src\views\wms\busi\modules\BusiImDsfForm.vue` | 28 | 0 | 28 |
| `rbWeb-vue3\src\views\wms\busi\modules\BusiImForm.vue` | 28 | 0 | 28 |
| `rbWeb-vue3\src\views\wms\busi\modules\BusiImZjcForm.vue` | 28 | 0 | 28 |
| `baseuniapp\pages\taskgroup\receive\firstep.vue` | 27 | 0 | 27 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\base\mapper\xml\BaseSupBinItemMapper.xml` | 27 | 0 | 27 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\async\WmsPdaAsyncUtil.java` | 9 | 18 | 27 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\report\mobile\controller\ApiReportController.java` | 8 | 19 | 27 |
| `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsBuisyikuUtil.java` | 3 | 24 | 27 |
| `java\base-cloud-module\base-cloud-wms-basic\src\main\java\com\base\boot\basecloud\wms\basic\mapper\xml\BaseSupBinItemMapper.xml` | 27 | 0 | 27 |

... 还有 1371 个文件

## 💡 下一步操作

✅ 实际执行完成！

**后续验证步骤**:
1. 检查备份文件是否完整
2. 执行 Maven 编译验证
3. 运行单元测试
4. 进行功能测试

## ⚠️ 注意事项

1. Getter/Setter 方法已批量替换，但需验证 Lombok @Data 注解是否生效
2. MyBatis XML 中的 resultMap 和 parameterType 已更新，需验证映射关系
3. 前端 Vue 组件中的字段引用已更新，需验证数据绑定
4. 常量类中的字段常量可能需要手动调整命名
5. 部分硬编码的字符串字面量可能需要手动检查和更新

