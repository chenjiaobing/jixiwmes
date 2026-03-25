# BusiIm 箱标生成业务逻辑分析 - 实现计划

## [/] Task 1: 分析箱标生成的核心业务逻辑
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 分析 `BusiImBoxServiceImpl.generateBoxBiao1` 方法的实现逻辑
  - 理解箱标和托盘标的生成规则
  - 分析数据来源和依赖关系
- **Acceptance Criteria Addressed**: AC-1, AC-2
- **Test Requirements**:
  - `programmatic` TR-1.1: 分析箱标生成方法的参数和返回值
  - `human-judgement` TR-1.2: 理解箱标生成的业务规则和逻辑流程
- **Notes**: 重点关注 `boxNumUnit` 参数的使用

## [ ] Task 2: 分析手动创建任务场景的箱标生成流程
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 分析 `BusiImServiceImpl.saveMain1` 方法的实现
  - 理解手动创建任务时箱标生成的触发条件
  - 分析数据传递和参数设置
- **Acceptance Criteria Addressed**: AC-1
- **Test Requirements**:
  - `programmatic` TR-2.1: 分析 `saveMain1` 方法中箱标生成的调用
  - `human-judgement` TR-2.2: 理解手动创建任务时的数据完整性验证
- **Notes**: 关注 `isgenbox` 参数的传递

## [ ] Task 3: 分析采购订单导入场景的处理流程
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 分析 `BusiImServiceImpl.generateImByPo` 方法的实现
  - 理解采购订单导入时的处理逻辑
  - 分析为什么没有生成箱标
- **Acceptance Criteria Addressed**: AC-2
- **Test Requirements**:
  - `programmatic` TR-3.1: 分析 `generateImByPo` 方法的实现
  - `human-judgement` TR-3.2: 理解采购订单导入时的数据设置
- **Notes**: 重点关注 `boxNumUnit` 的设置和箱标生成方法的调用

## [x] Task 4: 对比两种场景的差异
- **Priority**: P0
- **Depends On**: Task 2, Task 3
- **Description**: 
  - 对比手动创建和采购订单导入两种场景的处理流程
  - 分析数据完整性、参数传递、前置条件验证等方面的差异
  - 定位导致导入场景下箱标未生成的具体原因
- **Acceptance Criteria Addressed**: AC-1, AC-2
- **Test Requirements**:
  - `human-judgement` TR-4.1: 对比两种场景的处理流程差异
  - `human-judgement` TR-4.2: 分析导致箱标未生成的具体原因
- **Notes**: 重点关注 `boxNumUnit` 的值和箱标生成方法的调用

## [x] Task 5: 提供解决方案建议
- **Priority**: P1
- **Depends On**: Task 4
- **Description**: 
  - 基于分析结果，提供解决方案建议
  - 确保两种场景下都能正确生成箱标
  - 考虑数据完整性和参数验证
- **Acceptance Criteria Addressed**: AC-1, AC-2
- **Test Requirements**:
  - `human-judgement` TR-5.1: 评估解决方案的可行性
  - `human-judgement` TR-5.2: 确保解决方案不影响现有功能
- **Notes**: 考虑最小化修改原则