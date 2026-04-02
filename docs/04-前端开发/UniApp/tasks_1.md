# Tasks

- [x] Task 1: 分析现有收货完成流程和打印相关代码
  - [x] SubTask 1.1: 分析 secstep.vue 中的收货完成按钮逻辑
  - [x] SubTask 1.2: 分析现有的打印功能实现
  - [x] SubTask 1.3: 确定需要调用的后端 API 接口
  - [x] SubTask 1.4: 确定打印命令格式和参数

- [x] Task 2: 创建标签数据查询 API 接口
  - [x] SubTask 2.1: 在 api.js 中添加标签数据查询接口
  - [x] SubTask 2.2: 实现后端 SQL 查询逻辑
  - [x] SubTask 2.3: 测试查询接口返回数据格式

- [x] Task 3: 创建打印命令生成函数
  - [x] SubTask 3.1: 创建打印命令模板函数
  - [x] SubTask 3.2: 实现数据字段映射
  - [x] SubTask 3.3: 实现条码（QR码）生成
  - [x] SubTask 3.4: 集成 stackno 到打印命令

- [x] Task 4: 实现标签打印功能
  - [x] SubTask 4.1: 在收货成功后调用标签数据查询
  - [x] SubTask 4.2: 生成打印命令
  - [x] SubTask 4.3: 调用打印接口
  - [x] SubTask 4.4: 添加打印成功/失败提示

- [x] Task 5: 集成到收货完成流程
  - [x] SubTask 5.1: 修改 goback 方法，增加打印逻辑
  - [x] SubTask 5.2: 确保打印失败不影响收货流程
  - [x] SubTask 5.3: 优化用户交互体验

- [x] Task 6: 测试和验证
  - [x] SubTask 6.1: 测试标签数据查询功能
  - [x] SubTask 6.2: 测试打印命令生成
  - [x] SubTask 6.3: 测试收货完成触发打印
  - [x] SubTask 6.4: 测试打印失败场景
  - [x] SubTask 6.5: 验证标签格式和内容

# Task Dependencies
- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 1]
- [Task 4] depends on [Task 2], [Task 3]
- [Task 5] depends on [Task 4]
- [Task 6] depends on [Task 5]
