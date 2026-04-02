-- ----------------------------
-- 系统管理模块 SQL 脚本
-- Date: 2026-03-29
-- Author: yinjinlu
-- ----------------------------

-- 系统操作日志表
CREATE TABLE sys_operation_log (
    operationId BIGINT NOT NULL IDENTITY(1,1),
    title NVARCHAR(100),
    businessType NVARCHAR(20),
    method NVARCHAR(200),
    requestMethod NVARCHAR(20),
    operatorType NVARCHAR(20),
    operId BIGINT,
    operName NVARCHAR(100),
    deptName NVARCHAR(200),
    operUrl NVARCHAR(500),
    operIp NVARCHAR(50),
    operLocation NVARCHAR(200),
    browser NVARCHAR(100),
    os NVARCHAR(100),
    operParam NVARCHAR(MAX),
    jsonResult NVARCHAR(MAX),
    status INT DEFAULT 0,
    errorMsg NVARCHAR(2000),
    startTime BIGINT,
    endTime BIGINT,
    costTime BIGINT,
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_sys_operation_log PRIMARY KEY (operationId)
);

-- 索引创建
CREATE INDEX idx_sys_oper_log_opername ON sys_operation_log(operName);
CREATE INDEX idx_sys_oper_log_status ON sys_operation_log(status);
CREATE INDEX idx_sys_oper_log_time ON sys_operation_log(createTime);

-- 注释添加
EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'系统操作日志表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'sys_operation_log';
