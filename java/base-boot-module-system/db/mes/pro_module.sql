-- ----------------------------
-- 生产工单管理模块 SQL 脚本
-- Date: 2026-03-29
-- Author: yinjinlu
-- ----------------------------

-- 生产工单表
CREATE TABLE pro_workorder (
    workorderId BIGINT NOT NULL IDENTITY(1,1),
    workorderCode NVARCHAR(50) NOT NULL,
    workorderName NVARCHAR(200) NOT NULL,
    productId BIGINT,
    productCode NVARCHAR(50),
    productName NVARCHAR(200),
    specModel NVARCHAR(100),
    planQty DECIMAL(18,4) DEFAULT 0,
    completedQty DECIMAL(18,4) DEFAULT 0,
    rejectQty DECIMAL(18,4) DEFAULT 0,
    unit NVARCHAR(20),
    bomId BIGINT,
    bomCode NVARCHAR(50),
    routeId BIGINT,
    routeCode NVARCHAR(50),
    workcenterId BIGINT,
    workcenterName NVARCHAR(200),
    planStartDate DATETIME,
    planEndDate DATETIME,
    actualStartDate DATETIME,
    actualEndDate DATETIME,
    status NVARCHAR(20) DEFAULT 'CREATED',
    priority NVARCHAR(20) DEFAULT 'NORMAL',
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_pro_workorder PRIMARY KEY (workorderId)
);

-- 生产工单工序任务表
CREATE TABLE pro_task (
    taskId BIGINT NOT NULL IDENTITY(1,1),
    workorderId BIGINT NOT NULL,
    workorderCode NVARCHAR(50),
    routeProcessId BIGINT,
    processSeq INT,
    processName NVARCHAR(200),
    workcenterId BIGINT,
    workcenterName NVARCHAR(200),
    planQty DECIMAL(18,4) DEFAULT 0,
    completedQty DECIMAL(18,4) DEFAULT 0,
    rejectQty DECIMAL(18,4) DEFAULT 0,
    stdTime DECIMAL(18,2),
    actualTime DECIMAL(18,2),
    startDate DATETIME,
    endDate DATETIME,
    status NVARCHAR(20) DEFAULT 'PENDING',
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_pro_task PRIMARY KEY (taskId)
);

-- 生产报工记录表
CREATE TABLE pro_report (
    reportId BIGINT NOT NULL IDENTITY(1,1),
    workorderId BIGINT NOT NULL,
    workorderCode NVARCHAR(50),
    taskId BIGINT,
    routeProcessId BIGINT,
    processSeq INT,
    processName NVARCHAR(200),
    workcenterId BIGINT,
    machineId BIGINT,
    machineCode NVARCHAR(50),
    employeeId BIGINT,
    employeeName NVARCHAR(100),
    reportType NVARCHAR(20),
    goodQty DECIMAL(18,4) DEFAULT 0,
    rejectQty DECIMAL(18,4) DEFAULT 0,
    scrapQty DECIMAL(18,4) DEFAULT 0,
    actualTime DECIMAL(18,2),
    reportDate DATETIME,
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_pro_report PRIMARY KEY (reportId)
);

-- 索引创建
CREATE INDEX idx_workorder_code ON pro_workorder(workorderCode);
CREATE INDEX idx_workorder_status ON pro_workorder(status);
CREATE INDEX idx_workorder_product ON pro_workorder(productId);
CREATE INDEX idx_task_workorder ON pro_task(workorderId);
CREATE INDEX idx_task_process ON pro_task(processSeq);
CREATE INDEX idx_report_workorder ON pro_report(workorderId);
CREATE INDEX idx_report_task ON pro_report(taskId);
CREATE INDEX idx_report_date ON pro_report(reportDate);

-- 注释添加
EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'生产工单表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'pro_workorder';

EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'生产工单工序任务表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'pro_task';

EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'生产报工记录表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'pro_report';
