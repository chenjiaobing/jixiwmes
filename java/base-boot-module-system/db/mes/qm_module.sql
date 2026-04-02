-- ----------------------------
-- 质量管理模块 SQL 脚本
-- Date: 2026-03-29
-- Author: yinjinlu
-- ----------------------------

-- 质量检验记录表
CREATE TABLE qm_inspection (
    inspectionId BIGINT NOT NULL IDENTITY(1,1),
    workorderId BIGINT NOT NULL,
    workorderCode NVARCHAR(50),
    taskId BIGINT,
    routeProcessId BIGINT,
    processSeq INT,
    processName NVARCHAR(200),
    reportId BIGINT,
    inspectionType NVARCHAR(20) NOT NULL,
    inspectionItem NVARCHAR(200),
    inspectionStandard NVARCHAR(500),
    inspectionQty DECIMAL(18,4) DEFAULT 0,
    qualifiedQty DECIMAL(18,4) DEFAULT 0,
    unqualifiedQty DECIMAL(18,4) DEFAULT 0,
    inspectionResult NVARCHAR(20) DEFAULT 'PASS',
    defectCode NVARCHAR(50),
    defectDesc NVARCHAR(500),
    inspectorId BIGINT,
    inspectorName NVARCHAR(100),
    inspectionDate DATETIME,
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_qm_inspection PRIMARY KEY (inspectionId)
);

-- 缺陷代码表
CREATE TABLE qm_defect_code (
    defectCodeId BIGINT NOT NULL IDENTITY(1,1),
    defectCode NVARCHAR(50) NOT NULL,
    defectName NVARCHAR(200) NOT NULL,
    defectCategory NVARCHAR(50),
    severityLevel NVARCHAR(20),
    description NVARCHAR(500),
    isActive CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_qm_defect_code PRIMARY KEY (defectCodeId)
);

-- 检验项目配置表
CREATE TABLE qm_inspection_item (
    itemId BIGINT NOT NULL IDENTITY(1,1),
    itemCode NVARCHAR(50) NOT NULL,
    itemName NVARCHAR(200) NOT NULL,
    itemType NVARCHAR(20),
    productId BIGINT,
   工序类型 NVARCHAR(50),
    inspectionMethod NVARCHAR(200),
    inspectionTool NVARCHAR(200),
    standardValue NVARCHAR(200),
    upperLimit NVARCHAR(200),
    lowerLimit NVARCHAR(200),
    samplingPlan NVARCHAR(100),
    isActive CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_qm_inspection_item PRIMARY KEY (itemId)
);

-- 索引创建
CREATE INDEX idx_inspection_workorder ON qm_inspection(workorderId);
CREATE INDEX idx_inspection_task ON qm_inspection(taskId);
CREATE INDEX idx_inspection_report ON qm_inspection(reportId);
CREATE INDEX idx_inspection_date ON qm_inspection(inspectionDate);
CREATE INDEX idx_inspection_result ON qm_inspection(inspectionResult);
CREATE INDEX idx_defect_code ON qm_defect_code(defectCode);
CREATE INDEX idx_item_product ON qm_inspection_item(productId);

-- 注释添加
EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'质量检验记录表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'qm_inspection';

EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'缺陷代码表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'qm_defect_code';

EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'检验项目配置表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'qm_inspection_item';
