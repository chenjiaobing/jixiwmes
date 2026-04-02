-- ----------------------------
-- 报表分析模块 SQL 脚本
-- Date: 2026-03-29
-- Author: yinjinlu
-- ----------------------------

-- 生产统计报表表
CREATE TABLE rpt_production (
    statId BIGINT NOT NULL IDENTITY(1,1),
    statDate DATETIME NOT NULL,
    period NVARCHAR(20) NOT NULL,
    periodType NVARCHAR(20),
    deptId BIGINT,
    deptName NVARCHAR(200),
    workcenterId BIGINT,
    workcenterName NVARCHAR(200),
    workorderCount INT DEFAULT 0,
    planQty DECIMAL(18,4) DEFAULT 0,
    completedQty DECIMAL(18,4) DEFAULT 0,
    rejectQty DECIMAL(18,4) DEFAULT 0,
    passRate DECIMAL(5,2) DEFAULT 0,
    planTime DECIMAL(18,2) DEFAULT 0,
    actualTime DECIMAL(18,2) DEFAULT 0,
    efficiency DECIMAL(5,2) DEFAULT 0,
    machineHours DECIMAL(18,2) DEFAULT 0,
    laborHours DECIMAL(18,2) DEFAULT 0,
    completionRate DECIMAL(5,2) DEFAULT 0,
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_rpt_production PRIMARY KEY (statId)
);

-- 质量统计报表表
CREATE TABLE rpt_quality (
    statId BIGINT NOT NULL IDENTITY(1,1),
    statDate DATETIME NOT NULL,
    period NVARCHAR(20) NOT NULL,
    periodType NVARCHAR(20),
    deptId BIGINT,
    deptName NVARCHAR(200),
    inspectionCount INT DEFAULT 0,
    qualifiedQty DECIMAL(18,4) DEFAULT 0,
    unqualifiedQty DECIMAL(18,4) DEFAULT 0,
    passRate DECIMAL(5,2) DEFAULT 0,
    defectCount INT DEFAULT 0,
    scrapQty DECIMAL(18,4) DEFAULT 0,
    reworkQty DECIMAL(18,4) DEFAULT 0,
    qualityLoss DECIMAL(18,2) DEFAULT 0,
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_rpt_quality PRIMARY KEY (statId)
);

-- 设备统计报表表
CREATE TABLE rpt_equipment (
    statId BIGINT NOT NULL IDENTITY(1,1),
    statDate DATETIME NOT NULL,
    period NVARCHAR(20) NOT NULL,
    periodType NVARCHAR(20),
    workcenterId BIGINT,
    workcenterName NVARCHAR(200),
    machineCount INT DEFAULT 0,
    runTime DECIMAL(18,2) DEFAULT 0,
    downTime DECIMAL(18,2) DEFAULT 0,
    availability DECIMAL(5,2) DEFAULT 0,
    performance DECIMAL(5,2) DEFAULT 0,
    qualityRate DECIMAL(5,2) DEFAULT 0,
    oee DECIMAL(5,2) DEFAULT 0,
    mtbf DECIMAL(18,2) DEFAULT 0,
    mttr DECIMAL(18,2) DEFAULT 0,
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_rpt_equipment PRIMARY KEY (statId)
);

-- 索引创建
CREATE INDEX idx_rpt_production_date ON rpt_production(statDate);
CREATE INDEX idx_rpt_production_period ON rpt_production(period);
CREATE INDEX idx_rpt_production_dept ON rpt_production(deptId);
CREATE INDEX idx_rpt_quality_date ON rpt_quality(statDate);
CREATE INDEX idx_rpt_quality_period ON rpt_quality(period);
CREATE INDEX idx_rpt_equipment_date ON rpt_equipment(statDate);
CREATE INDEX idx_rpt_equipment_period ON rpt_equipment(period);

-- 注释添加
EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'生产统计报表表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'rpt_production';

EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'质量统计报表表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'rpt_quality';

EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'设备统计报表表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'rpt_equipment';
