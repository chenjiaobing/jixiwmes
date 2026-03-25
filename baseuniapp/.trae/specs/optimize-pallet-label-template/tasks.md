# Tasks

- [x] Task 1: 分析收货完成页面的字段结构
  - [x] SubTask 1.1: 分析 secstep.vue 中的 taskItem 数据结构
  - [x] SubTask 1.2: 确定所有可用的字段（供应商、物料、批次、日期、人员等）
  - [x] SubTask 1.3: 确定标签必需的字段列表

- [x] Task 2: 优化打印命令生成函数
  - [x] SubTask 2.1: 修改 generatePalletLabelPrintCommand 函数
  - [x] SubTask 2.2: 增加供应商编码和供应商名称字段
  - [x] SubTask 2.3: 增加收货日期字段（当前日期）
  - [x] SubTask 2.4: 优化标签布局，符合 60*40mm 尺寸
  - [x] SubTask 2.5: 确保托盘码作为唯一标识（二维码）

- [x] Task 3: 优化标签数据查询
  - [x] SubTask 3.1: 修改 getLabelData API 接口
  - [x] SubTask 3.2: 确保返回所有标签所需字段
  - [x] SubTask 3.3: 添加供应商信息查询
  - [x] SubTask 3.4: 添加收货日期生成逻辑

- [x] Task 4: 更新打印功能调用
  - [x] SubTask 4.1: 修改 secstep.vue 中的 printPalletLabel 方法
  - [x] SubTask 4.2: 传递所有必需字段给打印命令生成函数
  - [x] SubTask 4.3: 确保收货日期正确传递
  - [x] SubTask 4.4: 验证打印结果

- [ ] Task 5: 测试和验证
  - [ ] SubTask 5.1: 测试标签包含所有必需字段
  - [ ] SubTask 5.2: 测试标签尺寸为 60*40mm
  - [ ] SubTask 5.3: 测试标签布局合理性
  - [ ] SubTask 5.4: 测试托盘码二维码显示
  - [ ] SubTask 5.5: 验证信息清晰可辨

# Task Dependencies
- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 1]
- [Task 4] depends on [Task 2], [Task 3]
- [Task 5] depends on [Task 4]
