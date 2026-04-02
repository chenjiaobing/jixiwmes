-- ----------------------------
-- 设备管理模块 SQL 脚本
-- Date: 2026-03-29
-- Author: yinjinlu
-- ----------------------------

-- 设备档案表
CREATE TABLE eam_machine (
    machineId BIGINT NOT NULL IDENTITY(1,1),
    machineCode NVARCHAR(50) NOT NULL,
    machineName NVARCHAR(200) NOT NULL,
    machineModel NVARCHAR(100),
    machineType NVARCHAR(50),
    workcenterId BIGINT,
    workcenterName NVARCHAR(200),
    status NVARCHAR(20) DEFAULT 'AVAILABLE',
    supplier NVARCHAR(200),
    purchaseDate DATETIME,
    installDate DATETIME,
    originalValue DECIMAL(18,2),
    depreciationYears INT,
    location NVARCHAR(200),
    ownerId BIGINT,
    ownerName NVARCHAR(100),
    contactPhone NVARCHAR(50),
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_eam_machine PRIMARY KEY (machineId)
);

-- 设备运行记录表
CREATE TABLE eam_machine_run (
    runId BIGINT NOT NULL IDENTITY(1,1),
    machineId BIGINT NOT NULL,
    machineCode NVARCHAR(50),
    machineName NVARCHAR(200),
    workorderId BIGINT,
    workorderCode NVARCHAR(50),
    taskId BIGINT,
    routeProcessId BIGINT,
    processSeq INT,
    startTime DATETIME,
    endTime DATETIME,
    runTime DECIMAL(18,2),
    downTime DECIMAL(18,2),
    downReason NVARCHAR(500),
    runStatus NVARCHAR(20) DEFAULT 'RUNNING',
    operatorId BIGINT,
    operatorName NVARCHAR(100),
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_eam_machine_run PRIMARY KEY (runId)
);

-- 索引创建
CREATE INDEX idx_machine_code ON eam_machine(machineCode);
CREATE INDEX idx_machine_status ON eam_machine(status);
CREATE INDEX idx_machine_workcenter ON eam_machine(workcenterId);
CREATE INDEX idx_machine_run_machine ON eam_machine_run(machineId);
CREATE INDEX idx_machine_run_workorder ON eam_machine_run(workorderId);
CREATE INDEX idx_machine_run_time ON eam_machine_run(startTime, endTime);

-- 注释添加
EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'设备档案表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'eam_machine';

EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'设备运行记录表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'eam_machine_run';
