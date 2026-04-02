# Java 后端代码字段标准化报告

**生成时间**: 2026-03-31 20:05:33
**总修改文件数**: 11

## 修改文件清单

- **Entity 实体类**: 0 个文件
- **Mapper 数据访问层**: 0 个文件
- **Service 服务层**: 0 个文件
- **Controller 控制器**: 0 个文件
- **MyBatis XML**: 11 个文件
- **其他**: 0 个文件

## 详细修改列表

### MyBatis XML

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiImInfoMapper.xml`

- 'suplyCode' → 'supplierCode' (3处)
- 'goodsNo' → 'materialCode' (3处)

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiOmInfoMapper.xml`

- 'suplyCode' → 'supplierCode' (4处)
- 'goodsNo' → 'materialCode' (4处)

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiResourcePlanMapper.xml`

- 'goodsNo' → 'materialCode' (3处)

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiStockHisMapper.xml`

- 'goodsNo' → 'materialCode' (1处)

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiStockMapper.xml`

- 'suplyCode' → 'supplierCode' (60处)
- 'suplyName' → 'supplierName' (33处)
- 'goodsNo' → 'materialCode' (75处)
- 'goodsName' → 'materialName' (33处)

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiTaskImHisMapper.xml`

- 'suplyCode' → 'supplierCode' (7处)
- 'goodsNo' → 'materialCode' (11处)

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiTaskImMapper.xml`

- 'suplyCode' → 'supplierCode' (6处)
- 'goodsNo' → 'materialCode' (30处)
- 'goodsName' → 'materialName' (6处)

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\base\mapper\xml\BaseBinMapper.xml`

- 'suplyCode' → 'supplierCode' (1处)
- 'goodsNo' → 'materialCode' (5处)

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\base\mapper\xml\BaseBomChildrenMapper.xml`

- 'goodsNo' → 'materialCode' (1处)

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\base\mapper\xml\BaseGoodsMapper.xml`

- 'goodsNo' → 'materialCode' (1处)

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\base\mapper\xml\BaseSupBinItemMapper.xml`

- 'suplyCode' → 'supplierCode' (9处)


## 后续步骤

1. ✅ 编译验证：`mvn clean compile -DskipTests`
2. ✅ 运行单元测试：`mvn test`
3. ✅ 检查编译错误
4. ✅ 执行数据库脚本
5. ✅ 端到端测试

---
**报告生成完成**
