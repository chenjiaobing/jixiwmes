-- ----------------------------
-- 仓库管理模块 SQL 脚本
-- Date: 2026-03-29
-- Author: yinjinlu
-- ----------------------------

-- 库存台账表
CREATE TABLE wms_inventory (
    inventoryId BIGINT NOT NULL IDENTITY(1,1),
    itemId BIGINT NOT NULL,
    itemCode NVARCHAR(50) NOT NULL,
    itemName NVARCHAR(200) NOT NULL,
    specModel NVARCHAR(100),
    warehouseId BIGINT NOT NULL,
    warehouseCode NVARCHAR(50),
    warehouseName NVARCHAR(200),
    areaId BIGINT,
    areaCode NVARCHAR(50),
    locationId BIGINT,
    locationCode NVARCHAR(50),
    batchNo NVARCHAR(50),
    qty DECIMAL(18,4) DEFAULT 0,
    availableQty DECIMAL(18,4) DEFAULT 0,
    lockedQty DECIMAL(18,4) DEFAULT 0,
    unqualifiedQty DECIMAL(18,4) DEFAULT 0,
    unit NVARCHAR(20),
    status NVARCHAR(20) DEFAULT 'AVAILABLE',
    supplierId BIGINT,
    supplierName NVARCHAR(200),
    inDate DATETIME,
    shelfLife INT,
    expiryDate DATETIME,
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_wms_inventory PRIMARY KEY (inventoryId)
);

-- 入库单表
CREATE TABLE wms_inbound (
    inboundId BIGINT NOT NULL IDENTITY(1,1),
    inboundCode NVARCHAR(50) NOT NULL,
    inboundType NVARCHAR(20) NOT NULL,
    supplierId BIGINT,
    supplierName NVARCHAR(200),
    sourceType NVARCHAR(20),
    sourceCode NVARCHAR(50),
    warehouseId BIGINT NOT NULL,
    warehouseCode NVARCHAR(50),
    warehouseName NVARCHAR(200),
    itemId BIGINT NOT NULL,
    itemCode NVARCHAR(50) NOT NULL,
    itemName NVARCHAR(200) NOT NULL,
    specModel NVARCHAR(100),
    planQty DECIMAL(18,4) DEFAULT 0,
    actualQty DECIMAL(18,4) DEFAULT 0,
    rejectQty DECIMAL(18,4) DEFAULT 0,
    unit NVARCHAR(20),
    batchNo NVARCHAR(50),
    inDate DATETIME,
    status NVARCHAR(20) DEFAULT 'PENDING',
    inspectorId BIGINT,
    inspectorName NVARCHAR(100),
    keeperId BIGINT,
    keeperName NVARCHAR(100),
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_wms_inbound PRIMARY KEY (inboundId)
);

-- 出库单表
CREATE TABLE wms_outbound (
    outboundId BIGINT NOT NULL IDENTITY(1,1),
    outboundCode NVARCHAR(50) NOT NULL,
    outboundType NVARCHAR(20) NOT NULL,
    deptId BIGINT,
    deptName NVARCHAR(200),
    receiverId BIGINT,
    receiverName NVARCHAR(100),
    sourceType NVARCHAR(20),
    sourceCode NVARCHAR(50),
    warehouseId BIGINT NOT NULL,
    warehouseCode NVARCHAR(50),
    warehouseName NVARCHAR(200),
    itemId BIGINT NOT NULL,
    itemCode NVARCHAR(50) NOT NULL,
    itemName NVARCHAR(200) NOT NULL,
    specModel NVARCHAR(100),
    planQty DECIMAL(18,4) DEFAULT 0,
    actualQty DECIMAL(18,4) DEFAULT 0,
    unit NVARCHAR(20),
    batchNo NVARCHAR(50),
    outDate DATETIME,
    status NVARCHAR(20) DEFAULT 'PENDING',
    keeperId BIGINT,
    keeperName NVARCHAR(100),
    remark NVARCHAR(500),
    enableFlag CHAR(1) DEFAULT 'Y',
    createBy NVARCHAR(64),
    createTime DATETIME,
    updateBy NVARCHAR(64),
    updateTime DATETIME,
    CONSTRAINT pk_wms_outbound PRIMARY KEY (outboundId)
);

-- 索引创建
CREATE INDEX idx_inventory_item ON wms_inventory(itemId);
CREATE INDEX idx_inventory_warehouse ON wms_inventory(warehouseId);
CREATE INDEX idx_inventory_location ON wms_inventory(locationId);
CREATE INDEX idx_inventory_batch ON wms_inventory(batchNo);
CREATE INDEX idx_inbound_code ON wms_inbound(inboundCode);
CREATE INDEX idx_inbound_type ON wms_inbound(inboundType);
CREATE INDEX idx_inbound_status ON wms_inbound(status);
CREATE INDEX idx_outbound_code ON wms_outbound(outboundCode);
CREATE INDEX idx_outbound_type ON wms_outbound(outboundType);
CREATE INDEX idx_outbound_status ON wms_outbound(status);

-- 注释添加
EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'库存台账表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'wms_inventory';

EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'入库单表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'wms_inbound';

EXEC sp_addextendedproperty 
    @name = N'MS_Description', 
    @value = N'出库单表',
    @level0type = N'SCHEMA', @level0name = N'dbo',
    @level1type = N'TABLE', @level1name = N'wms_outbound';
