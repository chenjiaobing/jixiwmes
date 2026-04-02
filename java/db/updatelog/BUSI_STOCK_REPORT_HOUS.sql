/*
 Navicat Premium Data Transfer

 Source Server         : 柳州wms40
 Source Server Type    : SQL Server
 Source Server Version : 15002000
 Source Host           : 172.20.100.40:1433
 Source Catalog        : lwwms
 Source Schema         : dbo

 Target Server Type    : SQL Server
 Target Server Version : 15002000
 File Encoding         : 65001

 Date: 07/03/2024 15:14:07
*/


-- ----------------------------
-- Table structure for BUSI_STOCK_REPORT_HOUS
-- ----------------------------
IF EXISTS (SELECT * FROM sys.all_objects WHERE object_id = OBJECT_ID(N'[dbo].[BUSI_STOCK_REPORT_HOUS]') AND type IN ('U'))
	DROP TABLE [dbo].[BUSI_STOCK_REPORT_HOUS]
GO

CREATE TABLE [dbo].[BUSI_STOCK_REPORT_HOUS] (
  [ID] nvarchar(36) COLLATE Chinese_PRC_CI_AS  NOT NULL,
  [CREATE_BY] nvarchar(50) COLLATE Chinese_PRC_CI_AS  NULL,
  [CREATE_TIME] datetime2(7)  NULL,
  [UPDATE_BY] nvarchar(50) COLLATE Chinese_PRC_CI_AS  NULL,
  [UPDATE_TIME] datetime2(7)  NULL,
  [SYS_ORG_CODE] nvarchar(64) COLLATE Chinese_PRC_CI_AS  NULL,
  [IS_DEL] int DEFAULT 0 NOT NULL,
  [ATTR1] nvarchar(255) COLLATE Chinese_PRC_CI_AS  NULL,
  [ATTR2] nvarchar(255) COLLATE Chinese_PRC_CI_AS  NULL,
  [ATTR3] nvarchar(255) COLLATE Chinese_PRC_CI_AS  NULL,
  [ATTR4] nvarchar(255) COLLATE Chinese_PRC_CI_AS  NULL,
  [ATTR5] nvarchar(255) COLLATE Chinese_PRC_CI_AS  NULL,
  [TENANT_ID] nvarchar(255) COLLATE Chinese_PRC_CI_AS DEFAULT 0 NULL,
  [HIS_DATE] varchar(10) COLLATE Chinese_PRC_CI_AS  NULL,
  [supplier_code] varchar(255) COLLATE Chinese_PRC_CI_AS  NULL,
  [supplier_name] varchar(255) COLLATE Chinese_PRC_CI_AS  NULL,
  [material_code] varchar(255) COLLATE Chinese_PRC_CI_AS  NULL,
  [material_name] varchar(255) COLLATE Chinese_PRC_CI_AS  NULL,
  [LPKC] numeric(20,3)  NULL,
  [ZYKC] numeric(20,3)  NULL,
  [ZTKC] numeric(20,3)  NULL,
  [BLPKC] numeric(20,3)  NULL,
  [JYKC] numeric(20,3)  NULL,
  [XXKC] numeric(20,3)  NULL,
  [DFJKC] numeric(20,3)  NULL,
  [warehouse_code] varchar(64) COLLATE Chinese_PRC_CI_AS  NULL,
  [CKS] numeric(20,3)  NULL,
  [RKS] numeric(20,3)  NULL,
  [KYKC] numeric(20,3)  NULL,
  [QCKC] numeric(20,3)  NULL,
  [QMKC] numeric(20,3)  NULL
)
GO

ALTER TABLE [dbo].[BUSI_STOCK_REPORT_HOUS] SET (LOCK_ESCALATION = TABLE)
GO

EXEC sp_addextendedproperty
'MS_Description', N'主键',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'ID'
GO

EXEC sp_addextendedproperty
'MS_Description', N'创建人',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'CREATE_BY'
GO

EXEC sp_addextendedproperty
'MS_Description', N'创建日期',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'CREATE_TIME'
GO

EXEC sp_addextendedproperty
'MS_Description', N'更新人',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'UPDATE_BY'
GO

EXEC sp_addextendedproperty
'MS_Description', N'更新日期',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'UPDATE_TIME'
GO

EXEC sp_addextendedproperty
'MS_Description', N'所属部门',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'SYS_ORG_CODE'
GO

EXEC sp_addextendedproperty
'MS_Description', N'逻辑删除',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'IS_DEL'
GO

EXEC sp_addextendedproperty
'MS_Description', N'备用1',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'ATTR1'
GO

EXEC sp_addextendedproperty
'MS_Description', N'备用2',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'ATTR2'
GO

EXEC sp_addextendedproperty
'MS_Description', N'备用3',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'ATTR3'
GO

EXEC sp_addextendedproperty
'MS_Description', N'备用4',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'ATTR4'
GO

EXEC sp_addextendedproperty
'MS_Description', N'备用5',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'ATTR5'
GO

EXEC sp_addextendedproperty
'MS_Description', N'租户字段',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'TENANT_ID'
GO

EXEC sp_addextendedproperty
'MS_Description', N'日期',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'HIS_DATE'
GO

EXEC sp_addextendedproperty
'MS_Description', N'供应商编号',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'supplier_code'
GO

EXEC sp_addextendedproperty
'MS_Description', N'供应商名称',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'supplier_name'
GO

EXEC sp_addextendedproperty
'MS_Description', N'商品编号',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'material_code'
GO

EXEC sp_addextendedproperty
'MS_Description', N'商品名称',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'material_name'
GO

EXEC sp_addextendedproperty
'MS_Description', N'良品库存',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'LPKC'
GO

EXEC sp_addextendedproperty
'MS_Description', N'良品库存',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'ZYKC'
GO

EXEC sp_addextendedproperty
'MS_Description', N'良品库存',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'ZTKC'
GO

EXEC sp_addextendedproperty
'MS_Description', N'良品库存',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'BLPKC'
GO

EXEC sp_addextendedproperty
'MS_Description', N'良品库存',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'JYKC'
GO

EXEC sp_addextendedproperty
'MS_Description', N'良品库存',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'XXKC'
GO

EXEC sp_addextendedproperty
'MS_Description', N'良品库存',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'DFJKC'
GO

EXEC sp_addextendedproperty
'MS_Description', N'仓库',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'warehouse_code'
GO

EXEC sp_addextendedproperty
'MS_Description', N'出库数',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'CKS'
GO

EXEC sp_addextendedproperty
'MS_Description', N'入库数',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'RKS'
GO

EXEC sp_addextendedproperty
'MS_Description', N'可用库存',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'KYKC'
GO

EXEC sp_addextendedproperty
'MS_Description', N'期初库存',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'QCKC'
GO

EXEC sp_addextendedproperty
'MS_Description', N'期末库存',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS',
'COLUMN', N'QMKC'
GO

EXEC sp_addextendedproperty
'MS_Description', N'历史库存统计表',
'SCHEMA', N'dbo',
'TABLE', N'BUSI_STOCK_REPORT_HOUS'
GO


-- ----------------------------
-- Indexes structure for table BUSI_STOCK_REPORT_HOUS
-- ----------------------------
CREATE NONCLUSTERED INDEX [zh_index_copy1]
ON [dbo].[BUSI_STOCK_REPORT_HOUS] (
  [warehouse_code] ASC,
  [material_code] ASC,
  [supplier_code] ASC
)
GO


-- ----------------------------
-- Primary Key structure for table BUSI_STOCK_REPORT_HOUS
-- ----------------------------
ALTER TABLE [dbo].[BUSI_STOCK_REPORT_HOUS] ADD CONSTRAINT [PK__BUSI_STO__3214EC27C0AC3C07] PRIMARY KEY CLUSTERED ([ID])
WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON)  
ON [PRIMARY]
GO

