# 前后端未修正功能模块检查报告

**生成时间**: 2026-03-31 20:32:36
**扫描范围**: rbWeb + rbWeb-vue3 + Java 所有模块

## 📊 统计汇总

- **存在问题文件数**: 438
- **总问题数**: 1443
- **影响模块数**: 6

### 按字段类型统计

| 旧字段名 | 应改为 | 出现次数 | 占比 |
|---------|--------|----------|------|
| whNo | warehouseCode | 1443 | 100.0% |

### 按功能模块统计 (Top 20)

| 模块名 | 问题文件数 | 问题总数 | 主要问题字段 |
|--------|-----------|---------|-------------|
| modules | 165 | 778 | whNo(778) |
| wms | 190 | 469 | whNo(469) |
| lwwms | 62 | 146 | whNo(146) |
| oms | 16 | 36 | whNo(36) |
| activiti | 4 | 8 | whNo(8) |
| report | 1 | 6 | whNo(6) |

### 按项目分类

- **rbWeb Vue2**: 0 处问题
- **rbWeb-vue3 Vue3**: 0 处问题
- **Java Backend**: 0 处问题

## 📋 详细问题清单 (按模块分组)

### modules 模块 ⚠️

**问题统计**:
- 问题文件数：165
- 问题总数：778
- 主要问题字段：`whNo`→`warehouseCode` (778次) 

**问题文件清单**:

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsGenerateTaskUtil.java`

问题数：90

- **第 184 行**: `whNo` → `warehouseCode`
  ```
  * @param whNo     仓库编号
  ```

- **第 189 行**: `whNo` → `warehouseCode`
  ```
  public String getBinNo(String whNo, String storType) {
  ```

- **第 205 行**: `whNo` → `warehouseCode`
  ```
  bins = binMapper.selectBlankBinList(whNo, storType, null);
  ```

- **第 208 行**: `whNo` → `warehouseCode`
  ```
  bins = binMapper.selectBlankBinListmysql(whNo, storType);
  ```

- **第 212 行**: `whNo` → `warehouseCode`
  ```
  TreeMap<Integer, Integer> orderMap = getBinStrategy(whNo, storType);
  ```

- **第 246 行**: `whNo` → `warehouseCode`
  ```
  public String getWhStrategy(String whNo, String operType, String goodsType, Stri
  ```

- **第 247 行**: `whNo` → `warehouseCode`
  ```
  ConfStrategyWh strategyWh = (ConfStrategyWh) wmsRedisUtil.queryConfTableType("co
  ```

- **第 295 行**: `whNo` → `warehouseCode`
  ```
  String whNo = entry.getKey();
  ```

- **第 296 行**: `whNo` → `warehouseCode`
  ```
  ConfWh wh = whService.getByWhNo(whNo);
  ```

- **第 298 行**: `whNo` → `warehouseCode`
  ```
  log.info(String.format("仓库:%s不存在", whNo));
  ```

- **第 482 行**: `whNo` → `warehouseCode`
  ```
  oneMaprun = merge(list, confWave, BUSI_OM_TYPE_WAVE_CK, whNo);
  ```

- **第 485 行**: `whNo` → `warehouseCode`
  ```
  oneMaprun = merge(list, confWave, BUSI_OM_TYPE_WAVEO, whNo);
  ```

- **第 496 行**: `whNo` → `warehouseCode`
  ```
  oneMaprun = merge(list, confWave, BUSI_OM_TYPE_WAVE_CK, whNo);
  ```

- **第 499 行**: `whNo` → `warehouseCode`
  ```
  oneMaprun = merge(list, confWave, BUSI_OM_TYPE_WAVEO, whNo);
  ```

- **第 512 行**: `whNo` → `warehouseCode`
  ```
  multiMaprun = merge(list1, confWave, BUSI_OM_TYPE_WAVE_CK, whNo);
  ```

- **第 515 行**: `whNo` → `warehouseCode`
  ```
  multiMaprun = merge(list1, confWave, BUSI_OM_TYPE_WAVEM, whNo);
  ```

- **第 528 行**: `whNo` → `warehouseCode`
  ```
  multiMaprun = merge(list1, confWave, BUSI_OM_TYPE_WAVE_CK, whNo);
  ```

- **第 531 行**: `whNo` → `warehouseCode`
  ```
  multiMaprun = merge(list1, confWave, BUSI_OM_TYPE_WAVEM, whNo);
  ```

- **第 546 行**: `whNo` → `warehouseCode`
  ```
  hbMap = merge(list, confWave, BUSI_OM_TYPE_WAVE_CK, whNo);
  ```

- **第 549 行**: `whNo` → `warehouseCode`
  ```
  hbMap = merge(list, confWave, BUSI_OM_TYPE_WAVEM, whNo);
  ```

- **第 561 行**: `whNo` → `warehouseCode`
  ```
  hbMap = merge(list, confWave, BUSI_OM_TYPE_WAVE_CK, whNo);
  ```

- **第 564 行**: `whNo` → `warehouseCode`
  ```
  hbMap = merge(list, confWave, BUSI_OM_TYPE_WAVEM, whNo);
  ```

- **第 906 行**: `whNo` → `warehouseCode`
  ```
  String whNo = om.getWhNo();
  ```

- **第 986 行**: `whNo` → `warehouseCode`
  ```
  busiTaskIm.setWhNo(whNo);
  ```

- **第 999 行**: `whNo` → `warehouseCode`
  ```
  tarStorType = getWhStrategy(whNo, TASK_TYPE_FALIAO, goodsType, busiStock.getStor
  ```

- **第 1001 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf
  ```

- **第 1003 行**: `whNo` → `warehouseCode`
  ```
  throw new JeecgBootException(String.format("T005(31):%s:%s:%s:%s:%s:%s:未找到当前任务存储
  ```

- **第 1007 行**: `whNo` → `warehouseCode`
  ```
  String binNo = wmsGoodsUtil.getFixedBinNogiSup(whNo, tarStorType, materialCode, 
  ```

- **第 1010 行**: `whNo` → `warehouseCode`
  ```
  binNo = getBinNo(whNo, tarStorType);
  ```

- **第 1189 行**: `whNo` → `warehouseCode`
  ```
  String whNo = om.getWhNo();
  ```

- **第 1282 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStock2(whNo, materialCode, busiPlan.getBatch
  ```

- **第 1284 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStock2(whNo, materialCode, busiPlan.getBatch
  ```

- **第 1287 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStock1(whNo, materialCode, busiPlan.getBatch
  ```

- **第 1289 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStock2(whNo, materialCode, busiPlan.getBatch
  ```

- **第 1294 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStock1(whNo, materialCode, busiPlan.getBatch
  ```

- **第 1296 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStock2(whNo, materialCode, busiPlan.getBatch
  ```

- **第 1383 行**: `whNo` → `warehouseCode`
  ```
  BaseGoodsTransportStor goodsTrans = wmsGoodsUtil.getGoodsTrans(whNo, materialCod
  ```

- **第 1386 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType confStockTye1 = wmsRedisUtil.queryStorType(busiStock.getStorTypeNo(
  ```

- **第 1493 行**: `whNo` → `warehouseCode`
  ```
  busiTaskIm.setWhNo(whNo);
  ```

- **第 1555 行**: `whNo` → `warehouseCode`
  ```
  tarStorType = getWhStrategy(whNo, TASK_TYPE_FALIAO, goodsType, STOCK_STATUS_TH, 
  ```

- **第 1557 行**: `whNo` → `warehouseCode`
  ```
  tarStorType = getWhStrategy(whNo, taskType, goodsType, busiStock.getStorageType(
  ```

- **第 1559 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf
  ```

- **第 1561 行**: `whNo` → `warehouseCode`
  ```
  throw new JeecgBootException(String.format("T005(09):%s:%s:%s:%s:%s:%s:未找到当前任务存储
  ```

- **第 1571 行**: `whNo` → `warehouseCode`
  ```
  binNo = wmsGoodsUtil.getFixedBinNogiSup(whNo, tarStorType, materialCode, busiTas
  ```

- **第 1573 行**: `whNo` → `warehouseCode`
  ```
  binNo = wmsGoodsUtil.getFixedBinNogiSup(whNo, tarStorType, materialCode, busiTas
  ```

- **第 1577 行**: `whNo` → `warehouseCode`
  ```
  binNo = imService.getOmBinNo(whNo, tarStorType);
  ```

- **第 1717 行**: `whNo` → `warehouseCode`
  ```
  busiTaskIm.setWhNo(whNo);
  ```

- **第 1819 行**: `whNo` → `warehouseCode`
  ```
  String whNo = om.getWhNo();
  ```

- **第 1832 行**: `whNo` → `warehouseCode`
  ```
  String rediskey2 = CommonConstant.REDIS_WMS_GENFALIAO + whNo + busiPlan.getGoods
  ```

- **第 1863 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStockSX(whNo, materialCode, busiPlan.getBatc
  ```

- **第 1865 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStockLw(whNo, materialCode, busiPlan.getBatc
  ```

- **第 1870 行**: `whNo` → `warehouseCode`
  ```
  log.info("单号:" + omNo + " 行项目:" + busiPlan.getLineItemNo() + " 未找到库存:" + whNo + 
  ```

- **第 1985 行**: `whNo` → `warehouseCode`
  ```
  busiTaskIm.setWhNo(whNo);
  ```

- **第 2002 行**: `whNo` → `warehouseCode`
  ```
  String tarStorType = getWhStrategy(whNo, taskType, goodsType, busiStock.getStora
  ```

- **第 2004 行**: `whNo` → `warehouseCode`
  ```
  throw new JeecgBootException(String.format("T005(16):%s:%s:%s:%s:%s:%s:未找到当前任务存储
  ```

- **第 2141 行**: `whNo` → `warehouseCode`
  ```
  String whNo = om.getWhNo();
  ```

- **第 2240 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStock2(whNo, materialCode, busiPlan.getBatch
  ```

- **第 2242 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStock2(whNo, materialCode, busiPlan.getBatch
  ```

- **第 2245 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStock1(whNo, materialCode, busiPlan.getBatch
  ```

- **第 2247 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStock2(whNo, materialCode, busiPlan.getBatch
  ```

- **第 2252 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStock1(whNo, materialCode, busiPlan.getBatch
  ```

- **第 2254 行**: `whNo` → `warehouseCode`
  ```
  listtemp = busiStockService.getMergeStock2(whNo, materialCode, busiPlan.getBatch
  ```

- **第 2324 行**: `whNo` → `warehouseCode`
  ```
  list = busiStockService.getMergeStock1(whNo, materialCode, busiPlan.getBatchNo()
  ```

- **第 2326 行**: `whNo` → `warehouseCode`
  ```
  list = busiStockService.getMergeStock2(whNo, materialCode, busiPlan.getBatchNo()
  ```

- **第 2350 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType confStockTye1 = wmsRedisUtil.queryStorType(s, whNo);
  ```

- **第 2353 行**: `whNo` → `warehouseCode`
  ```
  BaseGoodsTransportStor goodsTrans = wmsGoodsUtil.getGoodsTrans(whNo, materialCod
  ```

- **第 2590 行**: `whNo` → `warehouseCode`
  ```
  busiTaskIm.setWhNo(whNo);
  ```

- **第 2611 行**: `whNo` → `warehouseCode`
  ```
  tarStorType = getWhStrategy(whNo, taskType, goodsType, busiStock.getStorageType(
  ```

- **第 2612 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf
  ```

- **第 2614 行**: `whNo` → `warehouseCode`
  ```
  throw new JeecgBootException(String.format("T005(23):%s:%s:%s:%s:%s:%s:未找到当前任务存储
  ```

- **第 2624 行**: `whNo` → `warehouseCode`
  ```
  binNo = wmsGoodsUtil.getFixedBinNogiSup(whNo, tarStorType, materialCode, busiTas
  ```

- **第 2626 行**: `whNo` → `warehouseCode`
  ```
  binNo = wmsGoodsUtil.getFixedBinNogiSup(whNo, tarStorType, materialCode, busiTas
  ```

- **第 2630 行**: `whNo` → `warehouseCode`
  ```
  binNo = imService.getOmBinNo(whNo, tarStorType);
  ```

- **第 2907 行**: `whNo` → `warehouseCode`
  ```
  String whNo = taskIm.getWhNo();
  ```

- **第 2908 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType storType = wmsRedisUtil.queryStorType(tarType, whNo);
  ```

- **第 3060 行**: `whNo` → `warehouseCode`
  ```
  String whNo = om.getWhNo();
  ```

- **第 3085 行**: `whNo` → `warehouseCode`
  ```
  list = busiStockService.getMergeStock1(whNo, materialCode, null, busiPlan.getImG
  ```

- **第 3087 行**: `whNo` → `warehouseCode`
  ```
  list = busiStockService.getMergeStock3(whNo, null, null, null, uniqueNo);
  ```

- **第 3115 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType confStockTye1 = wmsRedisUtil.queryStorType(s, whNo);
  ```

- **第 3119 行**: `whNo` → `warehouseCode`
  ```
  BaseGoodsTransportStor goodsTrans = wmsGoodsUtil.getGoodsTrans(whNo, materialCod
  ```

- **第 3190 行**: `whNo` → `warehouseCode`
  ```
  busiTaskIm.setWhNo(whNo);
  ```

- **第 3263 行**: `whNo` → `warehouseCode`
  ```
  tarStorType = getWhStrategy(whNo, TASK_TYPE_FALIAO, goodsType, STOCK_STATUS_TH, 
  ```

- **第 3265 行**: `whNo` → `warehouseCode`
  ```
  tarStorType = getWhStrategy(whNo, taskType, goodsType, STOCK_STATUS_LP, om.getPr
  ```

- **第 3267 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf
  ```

- **第 3269 行**: `whNo` → `warehouseCode`
  ```
  throw new JeecgBootException(String.format("T005(17):%s:%s:%s:%s:%s:%s:未找到当前任务存储
  ```

- **第 3276 行**: `whNo` → `warehouseCode`
  ```
  String binNo = wmsGoodsUtil.getFixedBinNogiSup(whNo, tarStorType, materialCode, 
  ```

- **第 3279 行**: `whNo` → `warehouseCode`
  ```
  binNo = imService.getOmBinNo(whNo, tarStorType);
  ```

- **第 3459 行**: `whNo` → `warehouseCode`
  ```
  busiTaskIm.setWhNo(whNo);
  ```

- **第 3648 行**: `whNo` → `warehouseCode`
  ```
  public Map<String, List<BusiDayPlan>> merge(List<BusiDayPlan> plans, ConfWave co
  ```

- **第 3670 行**: `whNo` → `warehouseCode`
  ```
  BaseGoodsTransportStor tran = wmsGoodsUtil.getGoodsTrans(whNo, item.getPartCode(
  ```

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\WmsGoodsUtil.java`

问题数：77

- **第 151 行**: `whNo` → `warehouseCode`
  ```
  * @param whNo
  ```

- **第 157 行**: `whNo` → `warehouseCode`
  ```
  public BaseGoodsTransportStor getGoodsTrans(String whNo, String materialCode, St
  ```

- **第 159 行**: `whNo` → `warehouseCode`
  ```
  if (StringUtil.isNotEmpty(whNo)) {
  ```

- **第 160 行**: `whNo` → `warehouseCode`
  ```
  qwTra.eq(BaseGoodsTransportStor::getWhNo, whNo);
  ```

- **第 173 行**: `whNo` → `warehouseCode`
  ```
  transportStor = generateTransportStor(whNo, storageType, supplierCode, materialC
  ```

- **第 179 行**: `whNo` → `warehouseCode`
  ```
  private BaseGoodsTransportStor generateTransportStor(String whNo, String storage
  ```

- **第 187 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType sourceConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType
  ```

- **第 208 行**: `whNo` → `warehouseCode`
  ```
  supBinItems = baseSupBinItemService.selectBinBySuplyCode(whNo, supplierCode, sto
  ```

- **第 210 行**: `whNo` → `warehouseCode`
  ```
  supBinItems = baseSupBinItemService.selectBinBySuplyCode2(whNo, supplierCode, st
  ```

- **第 213 行**: `whNo` → `warehouseCode`
  ```
  //List<BaseSupBinItem> supBinItems = baseSupBinItemService.selectBinBySuplyCode(
  ```

- **第 218 行**: `whNo` → `warehouseCode`
  ```
  supBinItems = baseSupBinItemService.selectBinBySuplyCode(whNo, zjcNo, storageTyp
  ```

- **第 220 行**: `whNo` → `warehouseCode`
  ```
  supBinItems = baseSupBinItemService.selectBinBySuplyCode2(whNo, zjcNo, storageTy
  ```

- **第 222 行**: `whNo` → `warehouseCode`
  ```
  //supBinItems = baseSupBinItemService.selectBinBySuplyCode(whNo,zjcNo,storageTyp
  ```

- **第 232 行**: `whNo` → `warehouseCode`
  ```
  qwBin.eq(BaseSupBinItem::getWhNo, whNo);
  ```

- **第 242 行**: `whNo` → `warehouseCode`
  ```
  BaseGoodsSupply goodsSupply = baseGoodsSupplyService.getUniqueGoodsSupply(whNo, 
  ```

- **第 259 行**: `whNo` → `warehouseCode`
  ```
  transportStor.setWhNo(whNo);
  ```

- **第 269 行**: `whNo` → `warehouseCode`
  ```
  * @param whNo
  ```

- **第 276 行**: `whNo` → `warehouseCode`
  ```
  public BaseGoodsTransportStor getGoodsTrans(String whNo, String materialCode, St
  ```

- **第 278 行**: `whNo` → `warehouseCode`
  ```
  if (StringUtil.isNotEmpty(whNo)) {
  ```

- **第 279 行**: `whNo` → `warehouseCode`
  ```
  qwTra.eq(BaseGoodsTransportStor::getWhNo, whNo);
  ```

- **第 301 行**: `whNo` → `warehouseCode`
  ```
  * @param whNo
  ```

- **第 306 行**: `whNo` → `warehouseCode`
  ```
  public BaseGoodsTransportStor getGoodsTransLast(String whNo, String materialCode
  ```

- **第 309 行**: `whNo` → `warehouseCode`
  ```
  if (StringUtil.isNotEmpty(whNo)) {
  ```

- **第 310 行**: `whNo` → `warehouseCode`
  ```
  qwTra.eq(BaseGoodsTransportStor::getWhNo, whNo);
  ```

- **第 363 行**: `whNo` → `warehouseCode`
  ```
  public BaseGoodsSupply getGoodsSup(String whNo, String materialCode, String supp
  ```

- **第 369 行**: `whNo` → `warehouseCode`
  ```
  if (StringUtil.isNotEmpty(whNo)) {
  ```

- **第 371 行**: `whNo` → `warehouseCode`
  ```
  qwTra.eq(BaseGoodsSupply::getWhNo, whNo);
  ```

- **第 558 行**: `whNo` → `warehouseCode`
  ```
  * @param whNo        仓库
  ```

- **第 567 行**: `whNo` → `warehouseCode`
  ```
  public String getFixedBinNoSup(String whNo, String storeType, String materialCod
  ```

- **第 569 行**: `whNo` → `warehouseCode`
  ```
  BaseGoodsTransportStor transportStor = this.getGoodsTrans(whNo, materialCode, su
  ```

- **第 585 行**: `whNo` → `warehouseCode`
  ```
  TreeMap<Integer, Integer> orderMap = WmsUtil.getBinStrategy(whNo, storeType);
  ```

- **第 588 行**: `whNo` → `warehouseCode`
  ```
  if (getIsFull(whNo, storeType, entry.getValue())) {
  ```

- **第 600 行**: `whNo` → `warehouseCode`
  ```
  binNo = getFixedBinNoHl(whNo, storeType, supplierCode, sbinNo, excBinNos, binTyp
  ```

- **第 602 行**: `whNo` → `warehouseCode`
  ```
  binNo = getFixedBinNo(whNo, storeType, supplierCode, sbinNo, excBinNos, binType,
  ```

- **第 612 行**: `whNo` → `warehouseCode`
  ```
  public String getFixedBinNoHl(String whNo, String storeType, String supplierCode
  ```

- **第 711 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binMapper.selectBlankBinList(whNo, storeType, excBinNos);
  ```

- **第 713 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binMapper.selectBlankBinListmysql(whNo, storeType);
  ```

- **第 764 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binMapper.selectBlankBinListOracle(whNo, storeType, collect, binType, Ar
  ```

- **第 793 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binService.getBlankBinListXYZOrderBy(whNo, storeType, collect, roadWay, 
  ```

- **第 804 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binService.getBlankBinListXYZOrderBy(whNo, storeType, collect, roadWay, 
  ```

- **第 822 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binService.getBlankBinListXYZOrderBy(whNo, storeType, collect, roadWay, 
  ```

- **第 832 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binService.getBlankBinListXYZOrderBy(whNo, storeType, collect, roadWay, 
  ```

- **第 837 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binMapper.selectBlankBinListOracle(whNo, storeType, excBinNos, binType, 
  ```

- **第 843 行**: `whNo` → `warehouseCode`
  ```
  TreeMap<Integer, Integer> orderMap = WmsUtil.getBinStrategy(whNo, storeType);
  ```

- **第 855 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binMapper.selectBlankBinListOracle(whNo, storeType, collect, binType, Ar
  ```

- **第 859 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binMapper.selectBlankBinListOracle(whNo, storeType, collect, binType, Ar
  ```

- **第 861 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binMapper.selectBlankBinListOracle(whNo, storeType, collect, binType, ax
  ```

- **第 939 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binMapper.selectBlankBinListOracle(whNo, storeType, excBinNos, binType, 
  ```

- **第 1008 行**: `whNo` → `warehouseCode`
  ```
  public String getFixedBinNo(String whNo, String storeType, String supplierCode, 
  ```

- **第 1016 行**: `whNo` → `warehouseCode`
  ```
  supBinItems = supBinItemService.selectBinBySuplyCode(whNo, supplierCode, storeTy
  ```

- **第 1018 行**: `whNo` → `warehouseCode`
  ```
  supBinItems = supBinItemService.selectBinBySuplyCode2(whNo, supplierCode, storeT
  ```

- **第 1020 行**: `whNo` → `warehouseCode`
  ```
  supBinItems = supBinItemService.selectBinBySuplyCode2(whNo, supplierCode, storeT
  ```

- **第 1022 行**: `whNo` → `warehouseCode`
  ```
  TreeMap<Integer, Integer> orderMap = WmsUtil.getBinStrategy(whNo, storeType);
  ```

- **第 1031 行**: `whNo` → `warehouseCode`
  ```
  zjcBinItems = supBinItemService.selectBinBySuplyCode(whNo, supply.getZjcNo(), st
  ```

- **第 1033 行**: `whNo` → `warehouseCode`
  ```
  zjcBinItems = supBinItemService.selectBinBySuplyCode2(whNo, supply.getZjcNo(), s
  ```

- **第 1035 行**: `whNo` → `warehouseCode`
  ```
  zjcBinItems = supBinItemService.selectBinBySuplyCode2(whNo, supply.getZjcNo(), s
  ```

- **第 1046 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binMapper.selectBlankBinList(whNo, storeType, excBinNos);
  ```

- **第 1048 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binMapper.selectBlankBinListmysql(whNo, storeType);
  ```

- **第 1099 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binMapper.selectBlankBinListOracle(whNo, storeType, excBinNos, binType, 
  ```

- **第 1128 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binService.getBlankBinListXYZOrderBy(whNo, storeType, excBinNos, roadWay
  ```

- **第 1139 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binService.getBlankBinListXYZOrderBy(whNo, storeType, excBinNos, roadWay
  ```

- **第 1157 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binService.getBlankBinListXYZOrderBy(whNo, storeType, excBinNos, roadWay
  ```

- **第 1165 行**: `whNo` → `warehouseCode`
  ```
  bins1 = binMapper.selectBlankBinListOracle(whNo, storeType, excBinNos, binType, 
  ```

- **第 1171 行**: `whNo` → `warehouseCode`
  ```
  TreeMap<Integer, Integer> orderMap = WmsUtil.getBinStrategy(whNo, storeType);
  ```

- **第 1180 行**: `whNo` → `warehouseCode`
  ```
  public String getFixedBinNogiSup(String whNo, String storeType, String materialC
  ```

- **第 1182 行**: `whNo` → `warehouseCode`
  ```
  BaseGoodsTransportStor transportStor = this.getGoodsTrans(whNo, materialCode, su
  ```

- **第 1200 行**: `whNo` → `warehouseCode`
  ```
  TreeMap<Integer, Integer> orderMap = WmsUtil.getOmBinStrategy(whNo, storeType);
  ```

- **第 1204 行**: `whNo` → `warehouseCode`
  ```
  if (getIsFull(whNo, storeType, entry.getValue())) {
  ```

- **第 1213 行**: `whNo` → `warehouseCode`
  ```
  binNo = getFixedBinNoHl(whNo, storeType, supplierCode, strings[0], null, binType
  ```

- **第 1215 行**: `whNo` → `warehouseCode`
  ```
  binNo = getFixedBinNo(whNo, storeType, supplierCode, strings[0], null, binType, 
  ```

- **第 1227 行**: `whNo` → `warehouseCode`
  ```
  public List<BusiStock> getBinNoGi(String whNo, String storeType, List<BusiStock>
  ```

- **第 1230 行**: `whNo` → `warehouseCode`
  ```
  TreeMap<Integer, Integer> orderMap = WmsUtil.getOmBinStrategy(whNo, storeType);
  ```

- **第 1272 行**: `whNo` → `warehouseCode`
  ```
  public boolean getIsFull(String whNo, String storType, String binNo) {
  ```

- **第 1276 行**: `whNo` → `warehouseCode`
  ```
  qw.eq("warehouseCode", whNo);
  ```

- **第 1303 行**: `whNo` → `warehouseCode`
  ```
  public void savebin(String whNo, String binNo, String goodsStorTypeNo, int statu
  ```

- **第 1307 行**: `whNo` → `warehouseCode`
  ```
  queryWrapper.eq(BaseBin::getWhNo, whNo);
  ```

- **第 1311 行**: `whNo` → `warehouseCode`
  ```
  save.setWhNo(whNo);
  ```

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskImServiceImpl.java`

问题数：48

- **第 168 行**: `whNo` → `warehouseCode`
  ```
  String whNo = taskIm.getWhNo();
  ```

- **第 174 行**: `whNo` → `warehouseCode`
  ```
  storeType = imService.getWhStrategy(whNo, taskIm.getTaskType(), goodsType,stockT
  ```

- **第 176 行**: `whNo` → `warehouseCode`
  ```
  log.info(whNo+":"+taskIm.getTaskType()+":"+goodsType+":"+stockType+":"+taskIm.ge
  ```

- **第 179 行**: `whNo` → `warehouseCode`
  ```
  storeType = imService.getWhStrategy(whNo, taskIm.getTaskType(), goodsType,stockT
  ```

- **第 181 行**: `whNo` → `warehouseCode`
  ```
  log.info(whNo+":"+taskIm.getTaskType()+":"+goodsType+":"+stockType+":"+taskIm.ge
  ```

- **第 185 行**: `whNo` → `warehouseCode`
  ```
  storeType = imService.getWhStrategy(whNo, taskIm.getTaskType(), goodsType,stockT
  ```

- **第 187 行**: `whNo` → `warehouseCode`
  ```
  log.info(whNo+":"+taskIm.getTaskType()+":"+goodsType+":"+stockType+":"+taskIm.ge
  ```

- **第 194 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType confStorType = wmsRedisUtil.queryStorType(storeType,whNo);
  ```

- **第 260 行**: `whNo` → `warehouseCode`
  ```
  binNo = wmsGoodsUtil.getFixedBinNoSup(whNo, storeType,materialCode,taskIm.getSup
  ```

- **第 302 行**: `whNo` → `warehouseCode`
  ```
  binNo = wmsGoodsUtil.getFixedBinNoSup(whNo, storeType,materialCode,taskIm.getSup
  ```

- **第 367 行**: `whNo` → `warehouseCode`
  ```
  String whNo = taskIm.getWhNo();
  ```

- **第 373 行**: `whNo` → `warehouseCode`
  ```
  storeType = imService.getWhStrategy(whNo, taskIm.getTaskType(), goodsType,stockT
  ```

- **第 375 行**: `whNo` → `warehouseCode`
  ```
  log.info(whNo+":"+taskIm.getTaskType()+":"+goodsType+":"+stockType+":"+taskIm.ge
  ```

- **第 378 行**: `whNo` → `warehouseCode`
  ```
  storeType = imService.getWhStrategy(whNo, taskIm.getTaskType(), goodsType,stockT
  ```

- **第 380 行**: `whNo` → `warehouseCode`
  ```
  log.info(whNo+":"+taskIm.getTaskType()+":"+goodsType+":"+stockType+":"+taskIm.ge
  ```

- **第 384 行**: `whNo` → `warehouseCode`
  ```
  storeType = imService.getWhStrategy(whNo, taskIm.getTaskType(), goodsType,stockT
  ```

- **第 386 行**: `whNo` → `warehouseCode`
  ```
  log.info(whNo+":"+taskIm.getTaskType()+":"+goodsType+":"+stockType+":"+taskIm.ge
  ```

- **第 393 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType confStorType = wmsRedisUtil.queryStorType(storeType,whNo);
  ```

- **第 446 行**: `whNo` → `warehouseCode`
  ```
  binNo = wmsGoodsUtil.getFixedBinNoSup(whNo, storeType,materialCode,taskIm.getSup
  ```

- **第 486 行**: `whNo` → `warehouseCode`
  ```
  binNo = wmsGoodsUtil.getFixedBinNoSup(whNo, storeType,materialCode,taskIm.getSup
  ```

- **第 609 行**: `whNo` → `warehouseCode`
  ```
  String whNo = om.getWhNo();
  ```

- **第 618 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType sourceConfStockTye = wmsRedisUtil.queryStorType(taskIm.getTarType()
  ```

- **第 635 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType tarConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("c
  ```

- **第 650 行**: `whNo` → `warehouseCode`
  ```
  BigDecimal workTime = imService.getWorkTime(taskIm.getTaskNum(), materialCode, w
  ```

- **第 653 行**: `whNo` → `warehouseCode`
  ```
  String binNo = wmsGoodsUtil.getFixedBinNogiSup(whNo, tarStorType,materialCode,ta
  ```

- **第 656 行**: `whNo` → `warehouseCode`
  ```
  binNo = imService.getOmBinNo(whNo, tarStorType);
  ```

- **第 716 行**: `whNo` → `warehouseCode`
  ```
  String whNo = om.getWhNo();
  ```

- **第 743 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType sourceConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType
  ```

- **第 748 行**: `whNo` → `warehouseCode`
  ```
  String tarStorType = imService.getWhStrategy(whNo, omTaskType1, goods.getGoodsTy
  ```

- **第 750 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType tarConfStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("c
  ```

- **第 752 行**: `whNo` → `warehouseCode`
  ```
  throw new JeecgBootException(String.format("S017(01):%s:%s:%s:%s:%s:%s:未找到标识点存储类
  ```

- **第 758 行**: `whNo` → `warehouseCode`
  ```
  BigDecimal workTime = imService.getWorkTime(stock.getStockNum(), materialCode, w
  ```

- **第 761 行**: `whNo` → `warehouseCode`
  ```
  String binNo = wmsGoodsUtil.getFixedBinNogiSup(whNo, tarStorType,materialCode,st
  ```

- **第 764 行**: `whNo` → `warehouseCode`
  ```
  binNo = imService.getOmBinNo(whNo, tarStorType);
  ```

- **第 830 行**: `whNo` → `warehouseCode`
  ```
  String whNo = taskIm1.getWhNo();
  ```

- **第 833 行**: `whNo` → `warehouseCode`
  ```
  resourseUseService.generateResourse(whNo,taskIm1.getTaskNo(),taskIm1.getOperUser
  ```

- **第 839 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType currentConfStockTye = wmsRedisUtil.queryStorType(currentType, whNo)
  ```

- **第 943 行**: `whNo` → `warehouseCode`
  ```
  public ConfStorType getNextStoreType(String whNo, String storeType){
  ```

- **第 945 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType confStockTye = (ConfStorType) wmsRedisUtil.queryConfTableType("conf
  ```

- **第 1481 行**: `whNo` → `warehouseCode`
  ```
  String whNo = stockWv.getWhNo();
  ```

- **第 1501 行**: `whNo` → `warehouseCode`
  ```
  BigDecimal workTime = imService.getWorkTime(stockWv.getStockNum(), stockWv.getGo
  ```

- **第 1517 行**: `whNo` → `warehouseCode`
  ```
  String binNo = wmsGoodsUtil.getFixedBinNoSup(whNo, stockWv.getStorTypeNo(),stock
  ```

- **第 1520 行**: `whNo` → `warehouseCode`
  ```
  //            binNo = imService.getFixedBinNo(whNo, stockWv.getStorTypeNo(),stoc
  ```

- **第 1536 行**: `whNo` → `warehouseCode`
  ```
  yiku.setWhNo(whNo);
  ```

- **第 2000 行**: `whNo` → `warehouseCode`
  ```
  public List<BusiTaskIm> getYuekuListByGoodsNo(String materialCode,String supplie
  ```

- **第 2001 行**: `whNo` → `warehouseCode`
  ```
  List<BusiTaskIm> yuekus = getYuekuListByGoodsNo(materialCode,supplierCode,whNo, 
  ```

- **第 2005 行**: `whNo` → `warehouseCode`
  ```
  public List<BusiTaskIm> getYuekuListByGoodsNo(String materialCode,String supplie
  ```

- **第 2014 行**: `whNo` → `warehouseCode`
  ```
  qw1.eq("warehouseCode",whNo);
  ```

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiImServiceImpl.java`

问题数：40

- **第 269 行**: `whNo` → `warehouseCode`
  ```
  String whNo = busiIm.getWhNo();
  ```

- **第 271 行**: `whNo` → `warehouseCode`
  ```
  ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(whNo);
  ```

- **第 279 行**: `whNo` → `warehouseCode`
  ```
  qwBin.eq("warehouseCode",whNo);
  ```

- **第 288 行**: `whNo` → `warehouseCode`
  ```
  qwStorType.eq("warehouseCode",whNo);
  ```

- **第 316 行**: `whNo` → `warehouseCode`
  ```
  stock.setWhNo(whNo);
  ```

- **第 504 行**: `whNo` → `warehouseCode`
  ```
  String whNo = im.getWhNo();
  ```

- **第 506 行**: `whNo` → `warehouseCode`
  ```
  if (StringUtils.isNotEmpty(whNo)){
  ```

- **第 507 行**: `whNo` → `warehouseCode`
  ```
  ConfWh confWh = confWhService.lambdaQuery().eq(ConfWh::getWhName, whNo).one();
  ```

- **第 508 行**: `whNo` → `warehouseCode`
  ```
  whNo = confWh != null ? confWh.getWhNo() : "A0000001";
  ```

- **第 510 行**: `whNo` → `warehouseCode`
  ```
  whNo = "A0000001";
  ```

- **第 537 行**: `whNo` → `warehouseCode`
  ```
  String storeType = getWhStrategy(whNo, taskType, goodsType,stockType,taskIm.getP
  ```

- **第 539 行**: `whNo` → `warehouseCode`
  ```
  throw new JeecgBootException(String.format("S013(04):%s:%s:%s:%s:%s:%s:未找到目标存储类型
  ```

- **第 541 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType confStockTye1 = (ConfStorType) wmsRedisUtil.queryConfTableType("con
  ```

- **第 601 行**: `whNo` → `warehouseCode`
  ```
  String whNo = busiIm.getWhNo();
  ```

- **第 632 行**: `whNo` → `warehouseCode`
  ```
  taskHis.setWhNo(whNo);
  ```

- **第 717 行**: `whNo` → `warehouseCode`
  ```
  public String getOperUser(Date expectTime,String bc,String operType,String imNo,
  ```

- **第 738 行**: `whNo` → `warehouseCode`
  ```
  List<Object> useUserConfs = wmsRedisUtil.queryRedisList("get_oper_user",bc,operT
  ```

- **第 763 行**: `whNo` → `warehouseCode`
  ```
  public String getWhStrategy(String whNo,String operType,String goodsType,String 
  ```

- **第 764 行**: `whNo` → `warehouseCode`
  ```
  ConfStrategyWh strategyWh = (ConfStrategyWh) wmsRedisUtil.queryConfTableType("co
  ```

- **第 769 行**: `whNo` → `warehouseCode`
  ```
  public ConfStrategyWh getWhStrategy1(String whNo,String operType,String goodsTyp
  ```

- **第 770 行**: `whNo` → `warehouseCode`
  ```
  ConfStrategyWh strategyWh = (ConfStrategyWh) wmsRedisUtil.queryConfTableType("co
  ```

- **第 777 行**: `whNo` → `warehouseCode`
  ```
  * @param whNo 仓库编号
  ```

- **第 782 行**: `whNo` → `warehouseCode`
  ```
  public String getBinNo(String whNo,String storType){
  ```

- **第 797 行**: `whNo` → `warehouseCode`
  ```
  bins = binMapper.selectBlankBinList(whNo,storType,null);
  ```

- **第 800 行**: `whNo` → `warehouseCode`
  ```
  bins = binMapper.selectBlankBinListmysql(whNo,storType);
  ```

- **第 808 行**: `whNo` → `warehouseCode`
  ```
  TreeMap<Integer, Integer> orderMap = WmsUtil.getBinStrategy(whNo, storType);
  ```

- **第 822 行**: `whNo` → `warehouseCode`
  ```
  * @param whNo 仓库编号
  ```

- **第 827 行**: `whNo` → `warehouseCode`
  ```
  public String getOmBinNo(String whNo,String storType){
  ```

- **第 842 行**: `whNo` → `warehouseCode`
  ```
  bins = binMapper.selectBlankBinList(whNo,storType,null);
  ```

- **第 845 行**: `whNo` → `warehouseCode`
  ```
  bins = binMapper.selectBlankBinListmysql(whNo,storType);
  ```

- **第 853 行**: `whNo` → `warehouseCode`
  ```
  TreeMap<Integer, Integer> orderMap = WmsUtil.getOmBinStrategy(whNo, storType);
  ```

- **第 941 行**: `whNo` → `warehouseCode`
  ```
  map.put("whNo",one.getWhNo());
  ```

- **第 950 行**: `whNo` → `warehouseCode`
  ```
  String whNo = map.get("whNo");
  ```

- **第 976 行**: `whNo` → `warehouseCode`
  ```
  busiImPage.setWhNo(whNo);
  ```

- **第 1360 行**: `whNo` → `warehouseCode`
  ```
  public BigDecimal getWorkTimeSj(String stackNo, String whNo, String taskType) {
  ```

- **第 1374 行**: `whNo` → `warehouseCode`
  ```
  ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(whNo);
  ```

- **第 1382 行**: `whNo` → `warehouseCode`
  ```
  public List<String> getUserName(String whNo) {
  ```

- **第 1383 行**: `whNo` → `warehouseCode`
  ```
  return busiImMapper.getUserName(whNo);
  ```

- **第 1398 行**: `whNo` → `warehouseCode`
  ```
  public BigDecimal getWorkTime(BigDecimal planNum,String materialCode,String whNo
  ```

- **第 1413 行**: `whNo` → `warehouseCode`
  ```
  ConfWhControl whControl = wmsRedisUtil.queryConfWhControl(whNo);
  ```

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiStockServiceImpl.java`

问题数：38

- **第 362 行**: `whNo` → `warehouseCode`
  ```
  public Integer getBinIsFull(String whNo, String supplierCode) {
  ```

- **第 363 行**: `whNo` → `warehouseCode`
  ```
  return stockMapper.getBinIsFull(whNo, supplierCode);
  ```

- **第 884 行**: `whNo` → `warehouseCode`
  ```
  String whNo = plan.getWhNo();
  ```

- **第 918 行**: `whNo` → `warehouseCode`
  ```
  updateStock2(whNo, sonNo1, big3, StringUtil.replaceLR(bomChildren.getVspvb()), B
  ```

- **第 925 行**: `whNo` → `warehouseCode`
  ```
  public String updateStock2(String whNo, String materialCode, BigDecimal big3, St
  ```

- **第 931 行**: `whNo` → `warehouseCode`
  ```
  qwStockWv2.eq(BusiStockWv::getWhNo, whNo);
  ```

- **第 1001 行**: `whNo` → `warehouseCode`
  ```
  qwStockWv3.eq(BusiStockWv::getWhNo, whNo);
  ```

- **第 1021 行**: `whNo` → `warehouseCode`
  ```
  qwStockWv.eq(BusiStockWv::getWhNo, whNo);
  ```

- **第 1032 行**: `whNo` → `warehouseCode`
  ```
  qwStockWv1.eq(BusiStockWv::getWhNo, whNo);
  ```

- **第 1054 行**: `whNo` → `warehouseCode`
  ```
  stock.setWhNo(whNo);
  ```

- **第 1068 行**: `whNo` → `warehouseCode`
  ```
  stock.setWhNo(whNo);
  ```

- **第 1090 行**: `whNo` → `warehouseCode`
  ```
  dayPlan.setWhNo(whNo);
  ```

- **第 1171 行**: `whNo` → `warehouseCode`
  ```
  public BusiStock getStockCountByBinNo(String whNo, String binNo, String stackNo)
  ```

- **第 1173 行**: `whNo` → `warehouseCode`
  ```
  return stockMapper.getStockCountByBinNo(whNo, binNo, stackNo);
  ```

- **第 1226 行**: `whNo` → `warehouseCode`
  ```
  public int getBinIsFull1(String whNo, String supplierCode) {
  ```

- **第 1227 行**: `whNo` → `warehouseCode`
  ```
  return stockMapper.getBinIsFull1(whNo, supplierCode);
  ```

- **第 1572 行**: `whNo` → `warehouseCode`
  ```
  public void startShangxian(String whNo, String materialCode, String supplyNo) {
  ```

- **第 1575 行**: `whNo` → `warehouseCode`
  ```
  BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTransLast(whNo, mate
  ```

- **第 1639 行**: `whNo` → `warehouseCode`
  ```
  public String updateStock1(String whNo, String materialCode, BigDecimal big3, St
  ```

- **第 1643 行**: `whNo` → `warehouseCode`
  ```
  BaseGoodsTransportStor transportStor = wmsGoodsUtil.getGoodsTrans(whNo, material
  ```

- **第 1720 行**: `whNo` → `warehouseCode`
  ```
  stock.setWhNo(whNo);
  ```

- **第 1732 行**: `whNo` → `warehouseCode`
  ```
  stock.setWhNo(whNo);
  ```

- **第 2060 行**: `whNo` → `warehouseCode`
  ```
  public String stockYD(String stackNo, String linkNo, String binNo,String whNo) {
  ```

- **第 2072 行**: `whNo` → `warehouseCode`
  ```
  if (StringUtil.isNotEmpty(whNo)){
  ```

- **第 2073 行**: `whNo` → `warehouseCode`
  ```
  bin = binService.getByBinNoOrRfid(binNo,whNo);
  ```

- **第 2266 行**: `whNo` → `warehouseCode`
  ```
  public List<BusiStock> getMergeStock1(String whNo, String materialCode, String b
  ```

- **第 2269 行**: `whNo` → `warehouseCode`
  ```
  mergeStock1 = stockMapper.getMergeStock1(whNo, materialCode, batchNo, useType, s
  ```

- **第 2272 行**: `whNo` → `warehouseCode`
  ```
  mergeStock1 = stockMapper.getMergeStockLwOracle(whNo, materialCode, batchNo, use
  ```

- **第 2277 行**: `whNo` → `warehouseCode`
  ```
  mergeStock1 = stockMapper.getMergeStockSX(whNo, materialCode, batchNo, useType, 
  ```

- **第 2279 行**: `whNo` → `warehouseCode`
  ```
  mergeStock1 = stockMapper.getMergeStockLw(whNo, materialCode, batchNo, useType, 
  ```

- **第 2286 行**: `whNo` → `warehouseCode`
  ```
  public List<BusiStock> getMergeStockLw(String whNo, String materialCode, String 
  ```

- **第 2287 行**: `whNo` → `warehouseCode`
  ```
  return stockMapper.getMergeStockLw(whNo, materialCode, batchNo, useType, storTyp
  ```

- **第 2290 行**: `whNo` → `warehouseCode`
  ```
  public List<BusiStock> getMergeStockSX(String whNo, String materialCode, String 
  ```

- **第 2291 行**: `whNo` → `warehouseCode`
  ```
  return stockMapper.getMergeStockSX(whNo, materialCode, batchNo, useType, storTyp
  ```

- **第 2295 行**: `whNo` → `warehouseCode`
  ```
  public List<BusiStock> getMergeStock3(String whNo, String materialCode, String b
  ```

- **第 2296 行**: `whNo` → `warehouseCode`
  ```
  return stockMapper.getMergeStock3(whNo, materialCode, batchNo, useType, uniqueNo
  ```

- **第 2300 行**: `whNo` → `warehouseCode`
  ```
  public List<BusiStock> getMergeStock2(String whNo, String materialCode, String b
  ```

- **第 2301 行**: `whNo` → `warehouseCode`
  ```
  return stockMapper.getMergeStock2(whNo, materialCode, batchNo, useType, storageT
  ```

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\service\impl\BusiTaskYikuServiceImpl.java`

问题数：31

- **第 120 行**: `whNo` → `warehouseCode`
  ```
  String whNo = goods.getWhNo();
  ```

- **第 147 行**: `whNo` → `warehouseCode`
  ```
  BigDecimal workTime = imService.getWorkTime(ly.getNgNum(), ly.getGoodsNo(), whNo
  ```

- **第 165 行**: `whNo` → `warehouseCode`
  ```
  yiku.setWhNo(whNo);
  ```

- **第 308 行**: `whNo` → `warehouseCode`
  ```
  String whNo = stockWv.getWhNo();
  ```

- **第 320 行**: `whNo` → `warehouseCode`
  ```
  BigDecimal workTime = imService.getWorkTime(stockWv.getStockNum(), stockWv.getGo
  ```

- **第 336 行**: `whNo` → `warehouseCode`
  ```
  yiku.setWhNo(whNo);
  ```

- **第 410 行**: `whNo` → `warehouseCode`
  ```
  String whNo = goods.getWhNo();
  ```

- **第 412 行**: `whNo` → `warehouseCode`
  ```
  busiTaskYiku.setWhNo(whNo);
  ```

- **第 424 行**: `whNo` → `warehouseCode`
  ```
  public void generateTaskImByStock(String whNo,String storTypeNo,String linkNo,St
  ```

- **第 426 行**: `whNo` → `warehouseCode`
  ```
  ConfStorType confStorType = wmsRedisUtil.queryStorType(storTypeNo, whNo);
  ```

- **第 532 行**: `whNo` → `warehouseCode`
  ```
  String whNo = goods.getWhNo();
  ```

- **第 534 行**: `whNo` → `warehouseCode`
  ```
  busiTaskYiku.setWhNo(whNo);
  ```

- **第 627 行**: `whNo` → `warehouseCode`
  ```
  public void addZTyiku3(String stackNo, String binNo,String type,String useType,S
  ```

- **第 654 行**: `whNo` → `warehouseCode`
  ```
  BaseBin bintemp = binService.getByBinNoOrRfid(binNo,whNo);
  ```

- **第 917 行**: `whNo` → `warehouseCode`
  ```
  String whNo = "";
  ```

- **第 934 行**: `whNo` → `warehouseCode`
  ```
  whNo = bintemp.getWhNo();
  ```

- **第 978 行**: `whNo` → `warehouseCode`
  ```
  whNo = busiStock.getWhNo();
  ```

- **第 1012 行**: `whNo` → `warehouseCode`
  ```
  busiTaskYiku.setTarWhNo(whNo);
  ```

- **第 1046 行**: `whNo` → `warehouseCode`
  ```
  newStock1.setWhNo(whNo);
  ```

- **第 1075 行**: `whNo` → `warehouseCode`
  ```
  yikuHis.setWhNo(whNo);
  ```

- **第 1118 行**: `whNo` → `warehouseCode`
  ```
  newStock1.setWhNo(whNo);
  ```

- **第 1153 行**: `whNo` → `warehouseCode`
  ```
  yikuHis.setWhNo(whNo);
  ```

- **第 1177 行**: `whNo` → `warehouseCode`
  ```
  String whNo = "";
  ```

- **第 1185 行**: `whNo` → `warehouseCode`
  ```
  whNo = bin.getWhNo();
  ```

- **第 1187 行**: `whNo` → `warehouseCode`
  ```
  ConfWhPick one = confWhPickService.lambdaQuery().eq(ConfWhPick::getWhNo, whNo).o
  ```

- **第 1255 行**: `whNo` → `warehouseCode`
  ```
  yikuHis.setWhNo(whNo);
  ```

- **第 1626 行**: `whNo` → `warehouseCode`
  ```
  String whNo = "";
  ```

- **第 1631 行**: `whNo` → `warehouseCode`
  ```
  whNo = bintemp.getWhNo();
  ```

- **第 1668 行**: `whNo` → `warehouseCode`
  ```
  busiTaskYiku.setTarWhNo(whNo);
  ```

- **第 1701 行**: `whNo` → `warehouseCode`
  ```
  newStock1.setWhNo(whNo);
  ```

- **第 1713 行**: `whNo` → `warehouseCode`
  ```
  yikuHis.setWhNo(whNo);
  ```

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\mapper\xml\BusiStockMapper.xml`

问题数：30

- **第 189 行**: `whNo` → `warehouseCode`
  ```
  <if test="whNo != null and whNo != ''">
  ```

- **第 190 行**: `whNo` → `warehouseCode`
  ```
  AND warehouseCode = #{ whNo }
  ```

- **第 418 行**: `whNo` → `warehouseCode`
  ```
  <if test="stock.whNo != null and stock.whNo != ''">
  ```

- **第 419 行**: `whNo` → `warehouseCode`
  ```
  and gms.warehouseCode = #{stock.whNo}
  ```

- **第 483 行**: `whNo` → `warehouseCode`
  ```
  <if test="stock.whNo != null and stock.whNo != ''">
  ```

- **第 484 行**: `whNo` → `warehouseCode`
  ```
  and gms.warehouseCode = #{stock.whNo}
  ```

- **第 635 行**: `whNo` → `warehouseCode`
  ```
  <if test="stock.whNo != null and stock.whNo != ''">
  ```

- **第 636 行**: `whNo` → `warehouseCode`
  ```
  and warehouseCode = #{stock.whNo}
  ```

- **第 688 行**: `whNo` → `warehouseCode`
  ```
  <if test="stock.whNo != null and stock.whNo != ''">
  ```

- **第 689 行**: `whNo` → `warehouseCode`
  ```
  and gms.warehouseCode = #{stock.whNo}
  ```

- **第 725 行**: `whNo` → `warehouseCode`
  ```
  <if test="whNo != null and whNo != ''">
  ```

- **第 726 行**: `whNo` → `warehouseCode`
  ```
  and warehouseCode = #{whNo}
  ```

- **第 763 行**: `whNo` → `warehouseCode`
  ```
  <if test="whNo != null and whNo != ''">
  ```

- **第 764 行**: `whNo` → `warehouseCode`
  ```
  and warehouseCode = #{whNo}
  ```

- **第 796 行**: `whNo` → `warehouseCode`
  ```
  <if test="whNo != null and whNo != ''">
  ```

- **第 797 行**: `whNo` → `warehouseCode`
  ```
  and warehouseCode = #{whNo}
  ```

- **第 950 行**: `whNo` → `warehouseCode`
  ```
  <if test="whNo != null and whNo != ''">
  ```

- **第 951 行**: `whNo` → `warehouseCode`
  ```
  and WH_NO = #{whNo}
  ```

- **第 1019 行**: `whNo` → `warehouseCode`
  ```
  <if test="whNo != null and whNo != ''">
  ```

- **第 1020 行**: `whNo` → `warehouseCode`
  ```
  AND warehouseCode = #{ whNo }
  ```

- **第 1042 行**: `whNo` → `warehouseCode`
  ```
  <if test="whNo != null and whNo != ''">
  ```

- **第 1043 行**: `whNo` → `warehouseCode`
  ```
  and warehouseCode = #{whNo}
  ```

- **第 1089 行**: `whNo` → `warehouseCode`
  ```
  <if test="whNo != null and whNo != ''">
  ```

- **第 1090 行**: `whNo` → `warehouseCode`
  ```
  and warehouseCode = #{whNo}
  ```

- **第 1133 行**: `whNo` → `warehouseCode`
  ```
  <if test="whNo != null and whNo != ''">
  ```

- **第 1134 行**: `whNo` → `warehouseCode`
  ```
  and warehouseCode = #{whNo}
  ```

- **第 1217 行**: `whNo` → `warehouseCode`
  ```
  <if test="param.whNo != null and param.whNo != ''">
  ```

- **第 1218 行**: `whNo` → `warehouseCode`
  ```
  and a.warehouseCode LIKE #{param.whNo}
  ```

- **第 1345 行**: `whNo` → `warehouseCode`
  ```
  <if test="stock.whNo != null and stock.whNo != ''">
  ```

- **第 1346 行**: `whNo` → `warehouseCode`
  ```
  and a.warehouseCode = #{stock.whNo}
  ```

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\webapi\service\impl\LlwWebServiceImpl.java`

问题数：21

- **第 121 行**: `whNo` → `warehouseCode`
  ```
  String whNo = "";
  ```

- **第 127 行**: `whNo` → `warehouseCode`
  ```
  whNo = one.getWhNo();
  ```

- **第 130 行**: `whNo` → `warehouseCode`
  ```
  if (StringUtils.isEmpty(whNo)) {
  ```

- **第 133 行**: `whNo` → `warehouseCode`
  ```
  busiImPage.setWhNo(whNo);
  ```

- **第 213 行**: `whNo` → `warehouseCode`
  ```
  BaseGoodsSupply goodsSupply = goodsSupplyService.getUniqueGoodsSupply(whNo, lifn
  ```

- **第 302 行**: `whNo` → `warehouseCode`
  ```
  String whNo = "";
  ```

- **第 308 行**: `whNo` → `warehouseCode`
  ```
  whNo = one.getWhNo();
  ```

- **第 312 行**: `whNo` → `warehouseCode`
  ```
  if (StringUtils.isBlank(whNo)) {
  ```

- **第 325 行**: `whNo` → `warehouseCode`
  ```
  busiOmPage.setWhNo(whNo);
  ```

- **第 472 行**: `whNo` → `warehouseCode`
  ```
  private void genSupGoods(String lifnr, String lifnrname, String whNo, String mat
  ```

- **第 483 行**: `whNo` → `warehouseCode`
  ```
  BaseGoodsSupply goodsSupply = goodsSupplyService.getUniqueGoodsSupply(whNo, lifn
  ```

- **第 488 行**: `whNo` → `warehouseCode`
  ```
  goodsSupply.setWhNo(whNo);
  ```

- **第 603 行**: `whNo` → `warehouseCode`
  ```
  String whNo = "";
  ```

- **第 609 行**: `whNo` → `warehouseCode`
  ```
  whNo = one.getWhNo();
  ```

- **第 612 行**: `whNo` → `warehouseCode`
  ```
  if (StringUtils.isNotBlank(whNo)) {
  ```

- **第 613 行**: `whNo` → `warehouseCode`
  ```
  busiImPage.setWhNo(whNo);
  ```

- **第 777 行**: `whNo` → `warehouseCode`
  ```
  String whNo = null;
  ```

- **第 779 行**: `whNo` → `warehouseCode`
  ```
  whNo = one.getWhNo();
  ```

- **第 804 行**: `whNo` → `warehouseCode`
  ```
  if (StringUtils.isNotBlank(whNo)) {
  ```

- **第 805 行**: `whNo` → `warehouseCode`
  ```
  busiImPage.setWhNo(whNo);
  ```

- **第 864 行**: `whNo` → `warehouseCode`
  ```
  this.genSupGoods(lifnr, lifnrname, whNo, busiImInfo.getGoodsNo(), busiImInfo.get
  ```

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\busi\webapi\webApiPostControler.java`

问题数：20

- **第 175 行**: `whNo` → `warehouseCode`
  ```
  String whNo = "";
  ```

- **第 180 行**: `whNo` → `warehouseCode`
  ```
  whNo = byId.getWhNo();
  ```

- **第 181 行**: `whNo` → `warehouseCode`
  ```
  BaseGoodsSupply one = wmsGoodsUtil.getGoodsSup(whNo, byId.getWorkGoodsNo(), byId
  ```

- **第 198 行**: `whNo` → `warehouseCode`
  ```
  busiImPage.setWhNo(whNo);
  ```

- **第 253 行**: `whNo` → `warehouseCode`
  ```
  map.put("whNo", one.getWhNo());
  ```

- **第 265 行**: `whNo` → `warehouseCode`
  ```
  String whNo = map.get("whNo");
  ```

- **第 283 行**: `whNo` → `warehouseCode`
  ```
  busiOmPage.setWhNo(whNo);
  ```

- **第 593 行**: `whNo` → `warehouseCode`
  ```
  map.put("whNo", one.getWhNo());
  ```

- **第 600 行**: `whNo` → `warehouseCode`
  ```
  String whNo = map.get("whNo");
  ```

- **第 628 行**: `whNo` → `warehouseCode`
  ```
  busiImPage.setWhNo(whNo);
  ```

- **第 696 行**: `whNo` → `warehouseCode`
  ```
  @RequestParam(name="whNo",required=true) String whNo,
  ```

- **第 698 行**: `whNo` → `warehouseCode`
  ```
  busiTaskYikuService.addZTyiku3(stackNo, binNo, type, useType,whNo);
  ```

- **第 740 行**: `whNo` → `warehouseCode`
  ```
  String whNo = apiPDPostPage.getQuery04();
  ```

- **第 748 行**: `whNo` → `warehouseCode`
  ```
  busiStock.setWhNo(whNo);
  ```

- **第 1132 行**: `whNo` → `warehouseCode`
  ```
  String whNo = item.getWhNo();
  ```

- **第 1135 行**: `whNo` → `warehouseCode`
  ```
  String key = whNo;
  ```

- **第 1153 行**: `whNo` → `warehouseCode`
  ```
  String whNo = item.getWhNo();
  ```

- **第 1156 行**: `whNo` → `warehouseCode`
  ```
  String key = whNo;
  ```

- **第 1208 行**: `whNo` → `warehouseCode`
  ```
  String whNo = apiPDPostPage.getQuery04();
  ```

- **第 1216 行**: `whNo` → `warehouseCode`
  ```
  busiStock.setWhNo(whNo);
  ```

#### `java\base-boot-module-system\src\main\java\com\base\modules\wms\util\ListUtils.java`

问题数：18

- **第 252 行**: `whNo` → `warehouseCode`
  ```
  String whNo = ListUtils.forceGetFieldValue(a, "whNo").toString(); // 仓库编号
  ```

- **第 255 行**: `whNo` → `warehouseCode`
  ```
  str1 = WmsUtil.strOrder(whNo, str3,str1,true);
  ```

- **第 256 行**: `whNo` → `warehouseCode`
  ```
  str2 = WmsUtil.strOrder(whNo, str4,str2,true);
  ```

- **第 259 行**: `whNo` → `warehouseCode`
  ```
  String whNo = ListUtils.forceGetFieldValue(a, "whNo").toString(); // 仓库编号
  ```

- **第 262 行**: `whNo` → `warehouseCode`
  ```
  str1 = WmsUtil.strOrder(whNo, str3,str1,true);
  ```

- **第 263 行**: `whNo` → `warehouseCode`
  ```
  str2 = WmsUtil.strOrder(whNo, str4,str2,true);
  ```

- **第 266 行**: `whNo` → `warehouseCode`
  ```
  String whNo = ListUtils.forceGetFieldValue(a, "whNo").toString(); // 仓库编号
  ```

- **第 269 行**: `whNo` → `warehouseCode`
  ```
  str1 = WmsUtil.strOrder(whNo, str3,str1,true);
  ```

- **第 270 行**: `whNo` → `warehouseCode`
  ```
  str2 = WmsUtil.strOrder(whNo, str4,str2,true);
  ```

- **第 434 行**: `whNo` → `warehouseCode`
  ```
  String whNo = ListUtils.forceGetFieldValue(a, "query30").toString(); // 仓库编号
  ```

- **第 437 行**: `whNo` → `warehouseCode`
  ```
  str1 = WmsUtil.strOrder(whNo, str3,str1,true);
  ```

- **第 438 行**: `whNo` → `warehouseCode`
  ```
  str2 = WmsUtil.strOrder(whNo, str4,str2,true);
  ```

- **第 440 行**: `whNo` → `warehouseCode`
  ```
  String whNo = ListUtils.forceGetFieldValue(a, "query30").toString(); // 仓库编号
  ```

- **第 443 行**: `whNo` → `warehouseCode`
  ```
  str1 = WmsUtil.strOrder(whNo, str3,str1,false);
  ```

- **第 444 行**: `whNo` → `warehouseCode`
  ```
  str2 = WmsUtil.strOrder(whNo, str4,str2,false);
  ```

- **第 532 行**: `whNo` → `warehouseCode`
  ```
  private static int compareObjectStr(String a,String b,String whNo,String storTyp
  ```

- **第 537 行**: `whNo` → `warehouseCode`
  ```
  str1 = WmsUtil.strOrder(whNo, storTypeNo,str1,true);
  ```

- **第 538 行**: `whNo` → `warehouseCode`
  ```
  str2 = WmsUtil.strOrder(whNo, storTypeNo,str2,true);
  ```

... 还有 155 个文件，请查看完整扫描结果

### wms 模块 ⚠️

**问题统计**:
- 问题文件数：190
- 问题总数：469
- 主要问题字段：`whNo`→`warehouseCode` (469次) 

**问题文件清单**:

#### `rbWeb\src\views\wms\config\ConfStrategyWhList.vue`

问题数：5

- **第 9 行**: `whNo` → `warehouseCode`
  ```
  <!-- <j-search-select-tag :placeholder="$t('请选择仓库代码')" v-model="queryParam.whNo"
  ```

- **第 10 行**: `whNo` → `warehouseCode`
  ```
  <a-input v-model="queryParam.whNo" :placeholder="$t('请输入仓库代码')"></a-input>
  ```

- **第 218 行**: `whNo` → `warehouseCode`
  ```
  dataIndex: 'whNo'
  ```

- **第 228 行**: `whNo` → `warehouseCode`
  ```
  //   dataIndex: 'whNo'
  ```

- **第 359 行**: `whNo` → `warehouseCode`
  ```
  value: 'whNo',
  ```

#### `rbWeb\src\views\wms\base\modules\BaseGoodsForm.vue`

问题数：5

- **第 9 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 11 行**: `whNo` → `warehouseCode`
  ```
  v-model="model.whNo"
  ```

- **第 494 行**: `whNo` → `warehouseCode`
  ```
  whNo: [{ required: true, message: '请选择仓库!' }],
  ```

- **第 532 行**: `whNo` → `warehouseCode`
  ```
  key: 'whNo',
  ```

- **第 712 行**: `whNo` → `warehouseCode`
  ```
  key: 'whNo',
  ```

#### `rbWeb-vue3\src\views\wms\config\ConfStrategyWhList.vue`

问题数：5

- **第 9 行**: `whNo` → `warehouseCode`
  ```
  <!-- <j-search-select-tag :placeholder="$t('请选择仓库代码')" v-model="queryParam.whNo"
  ```

- **第 10 行**: `whNo` → `warehouseCode`
  ```
  <a-input v-model="queryParam.whNo" :placeholder="$t('请输入仓库代码')"></a-input>
  ```

- **第 218 行**: `whNo` → `warehouseCode`
  ```
  dataIndex: 'whNo'
  ```

- **第 228 行**: `whNo` → `warehouseCode`
  ```
  //   dataIndex: 'whNo'
  ```

- **第 350 行**: `whNo` → `warehouseCode`
  ```
  value: 'whNo',
  ```

#### `rbWeb-vue3\src\views\wms\base\modules\BaseGoodsForm.vue`

问题数：5

- **第 10 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 12 行**: `whNo` → `warehouseCode`
  ```
  v-model="model.whNo"
  ```

- **第 491 行**: `whNo` → `warehouseCode`
  ```
  whNo: [{ required: true, message: '请选择仓库!' }],
  ```

- **第 529 行**: `whNo` → `warehouseCode`
  ```
  key: 'whNo',
  ```

- **第 709 行**: `whNo` → `warehouseCode`
  ```
  key: 'whNo',
  ```

#### `rbWeb\src\views\wms\config\ConfMatStorTypeMarkedList.vue`

问题数：4

- **第 9 行**: `whNo` → `warehouseCode`
  ```
  <!-- <j-search-select-tag :placeholder="$t('请选择仓库代码')" v-model="queryParam.whNo"
  ```

- **第 10 行**: `whNo` → `warehouseCode`
  ```
  <a-input v-model="queryParam.whNo" :placeholder="$t('请输入仓库代码')"></a-input>
  ```

- **第 194 行**: `whNo` → `warehouseCode`
  ```
  dataIndex: 'whNo'
  ```

- **第 246 行**: `whNo` → `warehouseCode`
  ```
  value: 'whNo',
  ```

#### `rbWeb\src\views\wms\config\ConfStorTypeList.vue`

问题数：4

- **第 9 行**: `whNo` → `warehouseCode`
  ```
  <!-- <j-search-select-tag placeholder="请选择仓库代码" v-model="queryParam.whNo" dict="
  ```

- **第 10 行**: `whNo` → `warehouseCode`
  ```
  <a-input v-model="queryParam.whNo" :placeholder="$t('请输入仓库代码')"></a-input>
  ```

- **第 216 行**: `whNo` → `warehouseCode`
  ```
  dataIndex: 'whNo'
  ```

- **第 448 行**: `whNo` → `warehouseCode`
  ```
  value: 'whNo',
  ```

#### `rbWeb\src\views\wms\config\ConfStrategyGiOrderByList.vue`

问题数：4

- **第 9 行**: `whNo` → `warehouseCode`
  ```
  <!-- <j-search-select-tag :placeholder="$t('请选择仓库代码')" v-model="queryParam.whNo"
  ```

- **第 10 行**: `whNo` → `warehouseCode`
  ```
  <a-input v-model="queryParam.whNo" :placeholder="$t('请输入仓库代码')"></a-input>
  ```

- **第 187 行**: `whNo` → `warehouseCode`
  ```
  dataIndex: 'whNo'
  ```

- **第 291 行**: `whNo` → `warehouseCode`
  ```
  value: 'whNo',
  ```

#### `rbWeb\src\views\wms\config\ConfStrategyGrOrderByList.vue`

问题数：4

- **第 9 行**: `whNo` → `warehouseCode`
  ```
  <!-- <j-search-select-tag :placeholder="$t('请选择仓库代码')" v-model="queryParam.whNo"
  ```

- **第 10 行**: `whNo` → `warehouseCode`
  ```
  <a-input v-model="queryParam.whNo" :placeholder="$t('请输入仓库代码')"></a-input>
  ```

- **第 186 行**: `whNo` → `warehouseCode`
  ```
  dataIndex: 'whNo'
  ```

- **第 290 行**: `whNo` → `warehouseCode`
  ```
  value: 'whNo',
  ```

#### `rbWeb\src\views\wms\config\ConfWaveList.vue`

问题数：4

- **第 11 行**: `whNo` → `warehouseCode`
  ```
  v-model="queryParam.whNo"
  ```

- **第 14 行**: `whNo` → `warehouseCode`
  ```
  <a-input v-model="queryParam.whNo" :placeholder="$t('请输入仓库代码')"></a-input>
  ```

- **第 189 行**: `whNo` → `warehouseCode`
  ```
  dataIndex: 'whNo'
  ```

- **第 335 行**: `whNo` → `warehouseCode`
  ```
  fieldList.push({ type: 'string', value: 'whNo', text: '仓库代码', dictCode: 'conf_wh
  ```

#### `rbWeb\src\views\wms\config\ConfWhControlList.vue`

问题数：4

- **第 9 行**: `whNo` → `warehouseCode`
  ```
  <!-- <j-search-select-tag placeholder="请选择仓库代码" v-model="queryParam.whNo" dict="
  ```

- **第 10 行**: `whNo` → `warehouseCode`
  ```
  <a-input v-model="queryParam.whNo" :placeholder="$t('请输入仓库代码')"></a-input>
  ```

- **第 181 行**: `whNo` → `warehouseCode`
  ```
  dataIndex: 'whNo'
  ```

- **第 321 行**: `whNo` → `warehouseCode`
  ```
  value: 'whNo',
  ```

... 还有 180 个文件，请查看完整扫描结果

### lwwms 模块 ⚠️

**问题统计**:
- 问题文件数：62
- 问题总数：146
- 主要问题字段：`whNo`→`warehouseCode` (146次) 

**问题文件清单**:

#### `rbWeb\src\views\lwwms\busi\modules\BusiOmFormGM.vue`

问题数：7

- **第 137 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 138 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :
  ```

- **第 265 行**: `whNo` → `warehouseCode`
  ```
  whNo:'',
  ```

- **第 303 行**: `whNo` → `warehouseCode`
  ```
  whNo: [{ required: true, message: '请选择仓库!' }],
  ```

- **第 685 行**: `whNo` → `warehouseCode`
  ```
  that.param.whNo = '';
  ```

- **第 693 行**: `whNo` → `warehouseCode`
  ```
  if(res.result.whNo != '' && res.result.whNo != null){
  ```

- **第 694 行**: `whNo` → `warehouseCode`
  ```
  that.param.wh_no1 = " and vbs.warehouseCode = '" + res.result.whNo + "'";
  ```

#### `rbWeb-vue3\src\views\lwwms\busi\modules\BusiOmFormGM.vue`

问题数：7

- **第 139 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 140 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :
  ```

- **第 263 行**: `whNo` → `warehouseCode`
  ```
  whNo:'',
  ```

- **第 301 行**: `whNo` → `warehouseCode`
  ```
  whNo: [{ required: true, message: '请选择仓库!' }],
  ```

- **第 674 行**: `whNo` → `warehouseCode`
  ```
  that.param.whNo = '';
  ```

- **第 682 行**: `whNo` → `warehouseCode`
  ```
  if(res.result.whNo != '' && res.result.whNo != null) {
  ```

- **第 683 行**: `whNo` → `warehouseCode`
  ```
  that.param.wh_no1 = " and vbs.warehouseCode = '" + res.result.whNo + "'";
  ```

#### `rbWeb\src\views\lwwms\busi\modules\BusiImGysForm1.vue`

问题数：5

- **第 20 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 21 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag :disabled="true"  v-model="model.whNo" dict="conf_wh,wh_nam
  ```

- **第 189 行**: `whNo` → `warehouseCode`
  ```
  whNo:''
  ```

- **第 199 行**: `whNo` → `warehouseCode`
  ```
  whNo: [
  ```

- **第 485 行**: `whNo` → `warehouseCode`
  ```
  whNo:'A002',
  ```

#### `rbWeb\src\views\lwwms\busi\modules\HlBusiOmForm.vue`

问题数：5

- **第 110 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 112 行**: `whNo` → `warehouseCode`
  ```
  v-model="model.whNo"
  ```

- **第 197 行**: `whNo` → `warehouseCode`
  ```
  whNo: '',
  ```

- **第 212 行**: `whNo` → `warehouseCode`
  ```
  whNo : 'A0000001'
  ```

- **第 230 行**: `whNo` → `warehouseCode`
  ```
  whNo: [{ required: true, message: '请选择仓库!' }],
  ```

#### `rbWeb-vue3\src\views\lwwms\busi\modules\BusiImGysForm1.vue`

问题数：5

- **第 21 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 22 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag :disabled="true"  v-model="model.whNo" dict="conf_wh,wh_nam
  ```

- **第 186 行**: `whNo` → `warehouseCode`
  ```
  whNo:''
  ```

- **第 196 行**: `whNo` → `warehouseCode`
  ```
  whNo: [
  ```

- **第 473 行**: `whNo` → `warehouseCode`
  ```
  whNo:'A002',
  ```

#### `rbWeb-vue3\src\views\lwwms\busi\modules\HlBusiOmForm.vue`

问题数：5

- **第 111 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 113 行**: `whNo` → `warehouseCode`
  ```
  v-model="model.whNo"
  ```

- **第 194 行**: `whNo` → `warehouseCode`
  ```
  whNo: '',
  ```

- **第 209 行**: `whNo` → `warehouseCode`
  ```
  whNo : 'A0000001'
  ```

- **第 227 行**: `whNo` → `warehouseCode`
  ```
  whNo: [{ required: true, message: '请选择仓库!' }],
  ```

#### `rbWeb\src\views\lwwms\busi\modules\BusiOmForm.vue`

问题数：4

- **第 137 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 139 行**: `whNo` → `warehouseCode`
  ```
  v-model="model.whNo"
  ```

- **第 302 行**: `whNo` → `warehouseCode`
  ```
  whNo: '',
  ```

- **第 340 行**: `whNo` → `warehouseCode`
  ```
  whNo: [{ required: true, message: '请选择仓库!' }],
  ```

#### `rbWeb\src\views\lwwms\base\modules\BaseGoodsForm.vue`

问题数：4

- **第 11 行**: `whNo` → `warehouseCode`
  ```
  v-model="model.whNo"
  ```

- **第 544 行**: `whNo` → `warehouseCode`
  ```
  whNo: [{ required: false, message: '请选择仓库!' }],
  ```

- **第 661 行**: `whNo` → `warehouseCode`
  ```
  key: 'whNo',
  ```

- **第 922 行**: `whNo` → `warehouseCode`
  ```
  key: 'whNo',
  ```

#### `rbWeb\src\views\lwwms\base\modules\HlBaseGoodsForm.vue`

问题数：4

- **第 11 行**: `whNo` → `warehouseCode`
  ```
  v-model='model.whNo'
  ```

- **第 581 行**: `whNo` → `warehouseCode`
  ```
  whNo: [{ required: false, message: '请选择仓库!' }],
  ```

- **第 698 行**: `whNo` → `warehouseCode`
  ```
  key: 'whNo',
  ```

- **第 959 行**: `whNo` → `warehouseCode`
  ```
  key: 'whNo',
  ```

#### `rbWeb-vue3\src\views\lwwms\busi\modules\BusiOmForm.vue`

问题数：4

- **第 138 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 140 行**: `whNo` → `warehouseCode`
  ```
  v-model="model.whNo"
  ```

- **第 299 行**: `whNo` → `warehouseCode`
  ```
  whNo: '',
  ```

- **第 337 行**: `whNo` → `warehouseCode`
  ```
  whNo: [{ required: true, message: '请选择仓库!' }],
  ```

... 还有 52 个文件，请查看完整扫描结果

### oms 模块 ⚠️

**问题统计**:
- 问题文件数：16
- 问题总数：36
- 主要问题字段：`whNo`→`warehouseCode` (36次) 

**问题文件清单**:

#### `rbWeb\src\views\oms\putIn\modules\OmsPutInListForm.vue`

问题数：3

- **第 8 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 9 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :
  ```

- **第 188 行**: `whNo` → `warehouseCode`
  ```
  whNo: [{ required: true, message: '请选择仓库!' }],
  ```

#### `rbWeb\src\views\oms\outPut\modules\OmsAfterSaleForm.vue`

问题数：3

- **第 13 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 14 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :
  ```

- **第 410 行**: `whNo` → `warehouseCode`
  ```
  whNo:[ { required: true, message: '请选择仓库'}, ],
  ```

#### `rbWeb\src\views\oms\outPut\modules\OmsSaleOrdersForm.vue`

问题数：3

- **第 13 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 14 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :
  ```

- **第 469 行**: `whNo` → `warehouseCode`
  ```
  whNo:[ { required: true, message: '请选择仓库'}, ],
  ```

#### `rbWeb\src\views\oms\initialValue\modules\OmsGoodsForm.vue`

问题数：3

- **第 8 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 9 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :
  ```

- **第 216 行**: `whNo` → `warehouseCode`
  ```
  whNo: [ { required: true, message: '请选择仓库'}, ],
  ```

#### `rbWeb-vue3\src\views\oms\putIn\modules\OmsPutInListForm.vue`

问题数：3

- **第 9 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 10 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :
  ```

- **第 187 行**: `whNo` → `warehouseCode`
  ```
  whNo: [{ required: true, message: '请选择仓库!' }],
  ```

#### `rbWeb-vue3\src\views\oms\outPut\modules\OmsAfterSaleForm.vue`

问题数：3

- **第 14 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 15 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :
  ```

- **第 407 行**: `whNo` → `warehouseCode`
  ```
  whNo:[ { required: true, message: '请选择仓库'}, ],
  ```

#### `rbWeb-vue3\src\views\oms\outPut\modules\OmsSaleOrdersForm.vue`

问题数：3

- **第 14 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 15 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :
  ```

- **第 466 行**: `whNo` → `warehouseCode`
  ```
  whNo:[ { required: true, message: '请选择仓库'}, ],
  ```

#### `rbWeb-vue3\src\views\oms\initialValue\modules\OmsGoodsForm.vue`

问题数：3

- **第 9 行**: `whNo` → `warehouseCode`
  ```
  <a-form-model-item :label="$t('仓库')" :labelCol="labelCol" :wrapperCol="wrapperCo
  ```

- **第 10 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :
  ```

- **第 204 行**: `whNo` → `warehouseCode`
  ```
  whNo: [ { required: true, message: '请选择仓库'}, ],
  ```

#### `rbWeb\src\views\oms\putIn\OmsPutInList.vue`

问题数：2

- **第 84 行**: `whNo` → `warehouseCode`
  ```
  <a-input placeholder="请输入仓库代码" v-model="queryParam.whNo"></a-input>
  ```

- **第 481 行**: `whNo` → `warehouseCode`
  ```
  fieldList.push({type:'string',value:'whNo',text:'仓库代码',dictCode:''})
  ```

#### `rbWeb\src\views\oms\outPut\modules\OmsOrderDealForm.vue`

问题数：2

- **第 22 行**: `whNo` → `warehouseCode`
  ```
  prop="whNo"
  ```

- **第 24 行**: `whNo` → `warehouseCode`
  ```
  <j-search-select-tag v-model="model.whNo" dict="conf_wh,wh_name,warehouseCode" :
  ```

... 还有 6 个文件，请查看完整扫描结果

### activiti 模块 ⚠️

**问题统计**:
- 问题文件数：4
- 问题总数：8
- 主要问题字段：`whNo`→`warehouseCode` (8次) 

**问题文件清单**:

#### `rbWeb\src\views\activiti\form\busipandianForm.vue`

问题数：2

- **第 230 行**: `whNo` → `warehouseCode`
  ```
  <a-input :disabled="disabled" v-decorator="['whNo']" name="whNo" />
  ```

- **第 342 行**: `whNo` → `warehouseCode`
  ```
  'materialName','whNo','supplierCode','supplierName','confirmNum'))
  ```

#### `rbWeb\src\views\activiti\form\imForm.vue`

问题数：2

- **第 101 行**: `whNo` → `warehouseCode`
  ```
  <a-input :disabled="disabled" v-decorator="['whNo']" name="whNo" />
  ```

- **第 363 行**: `whNo` → `warehouseCode`
  ```
  'isEmptyContainer','priority','whNo','needTime','fileId'
  ```

#### `rbWeb-vue3\src\views\activiti\form\busipandianForm.vue`

问题数：2

- **第 304 行**: `whNo` → `warehouseCode`
  ```
  <a-input :disabled="disabled" v-decorator="['whNo']" name="whNo" />
  ```

- **第 422 行**: `whNo` → `warehouseCode`
  ```
  'materialName','whNo','supplierCode','supplierName','confirmNum'))
  ```

#### `rbWeb-vue3\src\views\activiti\form\imForm.vue`

问题数：2

- **第 133 行**: `whNo` → `warehouseCode`
  ```
  <a-input :disabled="disabled" v-decorator="['whNo']" name="whNo" />
  ```

- **第 395 行**: `whNo` → `warehouseCode`
  ```
  'isEmptyContainer','priority','whNo','needTime','fileId'
  ```

### report 模块 ⚠️

**问题统计**:
- 问题文件数：1
- 问题总数：6
- 主要问题字段：`whNo`→`warehouseCode` (6次) 

**问题文件清单**:

#### `rbWeb\src\views\report\MaterialShortageReport.vue`

问题数：6

- **第 10 行**: `whNo` → `warehouseCode`
  ```
  v-model="searchForm.whNo"
  ```

- **第 160 行**: `whNo` → `warehouseCode`
  ```
  whNo: '',
  ```

- **第 189 行**: `whNo` → `warehouseCode`
  ```
  dataIndex: 'whNo',
  ```

- **第 190 行**: `whNo` → `warehouseCode`
  ```
  key: 'whNo',
  ```

- **第 315 行**: `whNo` → `warehouseCode`
  ```
  whNo: this.searchForm.whNo
  ```

- **第 420 行**: `whNo` → `warehouseCode`
  ```
  this.searchForm = { whNo: '', shortageLevel: '', statsDate: '' }
  ```

## 🔧 修复建议

### 高优先级模块 (立即修复) ⭐⭐⭐⭐⭐

以下模块问题最严重，建议优先修复:

1. **modules** - 778 处问题
   - 问题文件：165 个
   - 主要问题：`whNo`(778次) 

1. **wms** - 469 处问题
   - 问题文件：190 个
   - 主要问题：`whNo`(469次) 

1. **lwwms** - 146 处问题
   - 问题文件：62 个
   - 主要问题：`whNo`(146次) 

### 中优先级模块 (本周修复) ⭐⭐⭐⭐

以下模块问题较多，建议本周内修复:

- **oms** - 36 处问题
### 低优先级模块 (后续优化) ⭐⭐⭐

以下模块问题较少，可以在后续迭代中优化:

activiti, report

## 🛠️ 自动化修复工具

可以使用以下脚本批量修复:

```bash
# 前端代码修复
cd d:/项目代码/jixiwmes
python java/batch_rename_fields.py

# 后端 Java 代码修复
python java/batch_rename_java_fields.py

# 命名风格统一化
python java/unify_field_naming_style.py
```

## ✅ 下一步行动

### 今天执行 ⭐⭐⭐⭐⭐

1. **修复高优先级模块**
   - 选择问题最严重的 3-5 个模块
   - 使用自动化脚本批量替换
   - 手动检查关键文件

2. **编译验证**
   ```bash
   cd d:/项目代码/jixiwmes\java
   mvn clean compile -DskipTests
   ```

3. **前端构建**
   ```bash
   cd d:/项目代码/jixiwmes\rbWeb
   npm run build
   ```

### 明天执行 ⭐⭐⭐⭐

4. **功能测试**
   - 测试修复过的模块
   - 验证数据展示正常
   - 检查 API 调用成功

### 本周内执行 ⭐⭐⭐

5. **修复剩余模块**
   - 按优先级逐步修复
   - 每个模块修复后测试
   - 确保不影响现有功能

---
**未修正模块检查报告生成完成**
