-- ----------------------------
-- Table structure for cal_plan
-- ----------------------------
DROP TABLE IF EXISTS `cal_plan`;
CREATE TABLE `cal_plan` (
  `plan_id` bigint(20) NOT NULL COMMENT '排班计划主键',
  `plan_code` varchar(64) DEFAULT '' COMMENT '计划编号',
  `plan_name` varchar(128) DEFAULT '' COMMENT '计划名称',
  `start_date` datetime DEFAULT NULL COMMENT '开始日期',
  `end_date` datetime DEFAULT NULL COMMENT '结束日期',
  `shift_type` varchar(32) DEFAULT '' COMMENT '轮班方式（TWO 两班倒，THREE 三班倒）',
  `shift_method` varchar(32) DEFAULT '' COMMENT '轮班方法',
  `shift_count` int(11) DEFAULT 0 COMMENT '班次数量',
  `status` varchar(32) DEFAULT '' COMMENT '状态（0 草稿 1 已确认 2 已取消）',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0 代表存在 1 代表删除）',
  PRIMARY KEY (`plan_id`),
  UNIQUE KEY `uk_plan_code` (`plan_code`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='排班计划表';

-- ----------------------------
-- Table structure for cal_plan_team
-- ----------------------------
DROP TABLE IF EXISTS `cal_plan_team`;
CREATE TABLE `cal_plan_team` (
  `record_id` bigint(20) NOT NULL COMMENT '流水号',
  `plan_id` bigint(20) DEFAULT NULL COMMENT '排班计划主键',
  `team_id` bigint(20) DEFAULT NULL COMMENT '班组 ID',
  `team_code` varchar(64) DEFAULT '' COMMENT '班组编码',
  `team_name` varchar(128) DEFAULT '' COMMENT '班组名称',
  `order_num` int(11) DEFAULT 0 COMMENT '排序',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0 代表存在 1 代表删除）',
  PRIMARY KEY (`record_id`),
  KEY `idx_plan_id` (`plan_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计划班组表';

-- ----------------------------
-- Table structure for cal_shift
-- ----------------------------
DROP TABLE IF EXISTS `cal_shift`;
CREATE TABLE `cal_shift` (
  `shift_id` bigint(20) NOT NULL COMMENT '班次 ID',
  `plan_id` bigint(20) DEFAULT NULL COMMENT '排班计划主键',
  `order_num` int(11) DEFAULT 0 COMMENT '排序',
  `shift_name` varchar(128) DEFAULT '' COMMENT '班次名称',
  `start_time` varchar(32) DEFAULT '' COMMENT '开始时间',
  `end_time` varchar(32) DEFAULT '' COMMENT '结束时间',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0 代表存在 1 代表删除）',
  PRIMARY KEY (`shift_id`),
  KEY `idx_plan_id` (`plan_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计划班次表';

-- ----------------------------
-- Table structure for cal_teamshift
-- ----------------------------
DROP TABLE IF EXISTS `cal_teamshift`;
CREATE TABLE `cal_teamshift` (
  `record_id` bigint(20) NOT NULL COMMENT '流水号',
  `plan_id` bigint(20) DEFAULT NULL COMMENT '排班计划主键',
  `the_day` varchar(32) DEFAULT '' COMMENT '日期',
  `team_id` bigint(20) DEFAULT NULL COMMENT '班组 ID',
  `team_code` varchar(64) DEFAULT '' COMMENT '班组编码',
  `team_name` varchar(128) DEFAULT '' COMMENT '班组名称',
  `shift_id` bigint(20) DEFAULT NULL COMMENT '班次 ID',
  `shift_name` varchar(128) DEFAULT '' COMMENT '班次名称',
  `order_num` bigint(20) DEFAULT 0 COMMENT '排序',
  `calendar_type` varchar(32) DEFAULT '' COMMENT '日历类型',
  `shift_type` varchar(32) DEFAULT '' COMMENT '轮班方式',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0 代表存在 1 代表删除）',
  PRIMARY KEY (`record_id`),
  KEY `idx_plan_id` (`plan_id`) USING BTREE,
  KEY `idx_the_day` (`the_day`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班组排班表';

-- ----------------------------
-- Table structure for cal_calendar
-- ----------------------------
DROP TABLE IF EXISTS `cal_calendar`;
CREATE TABLE `cal_calendar` (
  `calendar_id` bigint(20) NOT NULL COMMENT '日历 ID',
  `calendar_name` varchar(128) DEFAULT '' COMMENT '日历名称',
  `calendar_type` varchar(32) DEFAULT '' COMMENT '日历类型',
  `year` int(11) DEFAULT 0 COMMENT '年份',
  `month` int(11) DEFAULT 0 COMMENT '月份',
  `day` int(11) DEFAULT 0 COMMENT '日期',
  `week_day` varchar(32) DEFAULT '' COMMENT '星期',
  `is_workday` char(1) DEFAULT '1' COMMENT '是否工作日（1 是 0 否）',
  `work_type` varchar(32) DEFAULT '' COMMENT '工作类型',
  `remark` varchar(500) DEFAULT '' COMMENT '备注',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `del_flag` char(1) DEFAULT '0' COMMENT '删除标志（0 代表存在 1 代表删除）',
  PRIMARY KEY (`calendar_id`),
  KEY `idx_year_month` (`year`, `month`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日历表';
