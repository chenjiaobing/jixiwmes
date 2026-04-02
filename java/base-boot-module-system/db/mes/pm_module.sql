-- ----------------------------
-- 绩效管理模块 SQL 脚本
-- Date: 2026-03-29
-- Author: yinjinlu
-- ----------------------------

-- 员工档案表
CREATE TABLE pm_employee (
    employeeId BIGINT NOT NULL IDENTITY(1,1),
    employeeCode NVARCHAR(50) NOT NULL,
    employeeName NVARCHAR(100) NOT NULL,
    deptId BIGINT,
    deptName NVARCHAR(200),
    position NVARCHAR(100),
    jobType NVARCHAR(50),
    hireDate DATETIME,
    regularDate DATETIME,
    leaveDate DATETIME,
    status NVARCHAR(20) DEFAULT 'ACTIVE',
    skillLevel NVARCHAR(20),
    phone NVARCHAR(50),
    email NVARCHAR(100),
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_pm_employee PRIMARY KEY (employeeId)
);

-- 员工绩效统计表
CREATE TABLE pm_performance (
    performanceId BIGINT NOT NULL IDENTITY(1,1),
    employeeId BIGINT NOT NULL,
    employeeName NVARCHAR(100),
    deptId BIGINT,
    deptName NVARCHAR(200),
    period NVARCHAR(20) NOT NULL,
    periodType NVARCHAR(20),
    workorderCount INT DEFAULT 0,
    taskCount INT DEFAULT 0,
    reportCount INT DEFAULT 0,
    goodQty DECIMAL(18,4) DEFAULT 0,
    rejectQty DECIMAL(18,4) DEFAULT 0,
    passRate DECIMAL(5,2) DEFAULT 0,
    actualTime DECIMAL(18,2) DEFAULT 0,
    stdTime DECIMAL(18,2) DEFAULT 0,
    efficiency DECIMAL(5,2) DEFAULT 0,
    score DECIMAL(5,2) DEFAULT 0,
    grade NVARCHAR(10),
    bonus DECIMAL(18,2) DEFAULT 0,
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_pm_performance PRIMARY KEY (performanceId)
);

-- 索引创建
CREATE INDEX idx_employee_code ON pm_employee(employeeCode);
CREATE INDEX idx_employee_dept ON pm_employee(deptId);
CREATE INDEX idx_employee_status ON pm_employee(status);
CREATE INDEX idx_performance_employee ON pm_performance(employeeId);
CREATE INDEX idx_performance_period ON pm_performance(period);
CREATE INDEX idx_performance_grade ON pm_performance(grade);

-- 注释添加
EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'员工档案表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'pm_employee';

EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'员工绩效统计表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'pm_performance';
