# Tasks

- [x] Task 1: 分析现有代码结构和托盘码处理逻辑
  - [x] SubTask 1.1: 分析 firstep.vue 中的 stackno 输入框相关代码
  - [x] SubTask 1.2: 分析现有的托盘码验证逻辑（checkByStackNo 方法）
  - [x] SubTask 1.3: 分析物料选择流程和触发时机
  - [x] SubTask 1.4: 确定需要调用的后端 API 接口

- [x] Task 2: 创建托盘码生成工具函数
  - [x] SubTask 2.1: 创建日期时间格式化函数（年月日时分秒）
  - [x] SubTask 2.2: 创建流水号管理函数（当日递增，次日重置）
  - [x] SubTask 2.3: 创建托盘码组合函数（日期时间+流水号）
  - [x] SubTask 2.4: 将工具函数添加到 common/util/tools.js 或新建文件

- [x] Task 3: 实现供应商托盘码检查功能
  - [x] SubTask 3.1: 确定供应商托盘码检查的 API 接口
  - [x] SubTask 3.2: 在物料选择后调用检查接口
  - [x] SubTask 3.3: 根据检查结果决定是否生成托盘码
  - [x] SubTask 3.4: 添加相应的用户提示信息

- [x] Task 4: 实现托盘码自动生成逻辑
  - [x] SubTask 4.1: 在物料选择后触发托盘码生成逻辑
  - [x] SubTask 4.2: 调用托盘码生成工具函数
  - [x] SubTask 4.3: 将生成的托盘码填充到 stackno 输入框
  - [x] SubTask 4.4: 保持输入框可编辑状态

- [x] Task 5: 实现托盘码唯一性检查机制
  - [x] SubTask 5.1: 创建托盘码唯一性检查 API 调用
  - [x] SubTask 5.2: 在生成托盘码后进行唯一性验证
  - [x] SubTask 5.3: 实现重复时的自动重试逻辑（最多10次）
  - [x] SubTask 5.4: 添加错误处理和用户提示

- [x] Task 6: 修改现有托盘码验证逻辑
  - [x] SubTask 6.1: 修改 checkByStackNo 方法，支持自动生成的托盘码
  - [x] SubTask 6.2: 确保手动输入的托盘码也能正常验证
  - [x] SubTask 6.3: 优化验证反馈信息

- [x] Task 7: 更新用户界面和交互流程
  - [x] SubTask 7.1: 修改输入框 placeholder，根据场景动态显示
  - [x] SubTask 7.2: 添加托盘码生成状态提示
  - [x] SubTask 7.3: 优化物料选择后的自动聚焦逻辑
  - [x] SubTask 7.4: 添加托盘码生成失败的错误提示

- [x] Task 8: 测试和验证
  - [x] SubTask 8.1: 测试存在供应商托盘码的场景
  - [x] SubTask 8.2: 测试不存在供应商托盘码的场景
  - [x] SubTask 8.3: 测试托盘码唯一性检查
  - [x] SubTask 8.4: 测试托盘码重复重试逻辑
  - [x] SubTask 8.5: 测试手动修改自动生成的托盘码
  - [x] SubTask 8.6: 测试跨日期的流水号重置

# Task Dependencies
- [Task 2] depends on [Task 1]
- [Task 3] depends on [Task 1]
- [Task 4] depends on [Task 2], [Task 3]
- [Task 5] depends on [Task 4]
- [Task 6] depends on [Task 5]
- [Task 7] depends on [Task 4], [Task 5], [Task 6]
- [Task 8] depends on [Task 7]
