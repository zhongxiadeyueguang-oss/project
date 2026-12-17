/*
 Navicat Premium Dump SQL

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80012 (8.0.12)
 Source Host           : localhost:3306
 Source Schema         : wms

 Target Server Type    : MySQL
 Target Server Version : 80012 (8.0.12)
 File Encoding         : 65001

 Date: 17/12/2026 17:45:25
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for wms_inbound_item
-- ----------------------------
DROP TABLE IF EXISTS `wms_inbound_item`;
CREATE TABLE `wms_inbound_item`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_id` bigint(20) NOT NULL,
  `sku_id` bigint(20) NOT NULL,
  `location_id` bigint(20) NOT NULL,
  `qty` int(11) NOT NULL DEFAULT 0,
  `batch_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `production_date` date NULL DEFAULT NULL COMMENT '生产日期',
  `expire_date` date NULL DEFAULT NULL COMMENT '到期日期',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order`(`order_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '入库单明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_inbound_item
-- ----------------------------
INSERT INTO `wms_inbound_item` VALUES (1, 1, 1, 1, 200, 'B20251001', NULL, NULL);
INSERT INTO `wms_inbound_item` VALUES (2, 1, 3, 3, 100, 'B20251020', NULL, NULL);
INSERT INTO `wms_inbound_item` VALUES (3, 2, 4, 5, 120, 'B20251110', NULL, NULL);
INSERT INTO `wms_inbound_item` VALUES (4, 2, 5, 6, 120, 'B20251112', NULL, NULL);
INSERT INTO `wms_inbound_item` VALUES (5, 3, 6, 7, 300, 'B20251120', NULL, NULL);
INSERT INTO `wms_inbound_item` VALUES (6, 3, 7, 8, 200, 'B20251110', NULL, NULL);
INSERT INTO `wms_inbound_item` VALUES (7, 4, 1, 1, 40, 'B20251115', NULL, NULL);
INSERT INTO `wms_inbound_item` VALUES (8, 5, 2, 2, 80, 'B20251128', NULL, NULL);
INSERT INTO `wms_inbound_item` VALUES (9, 5, 4, 5, 120, 'B20251128', NULL, NULL);
INSERT INTO `wms_inbound_item` VALUES (10, 6, 7, 8, 200, 'B20251129', NULL, NULL);
INSERT INTO `wms_inbound_item` VALUES (11, 6, 9, 4, 120, 'B20251129', NULL, NULL);
INSERT INTO `wms_inbound_item` VALUES (12, 100, 7, 16, 150, 'B20251129', NULL, NULL);
INSERT INTO `wms_inbound_item` VALUES (13, 101, 7, 16, 200, 'B20251130', NULL, NULL);

-- ----------------------------
-- Table structure for wms_inbound_order
-- ----------------------------
DROP TABLE IF EXISTS `wms_inbound_order`;
CREATE TABLE `wms_inbound_order`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `warehouse_id` bigint(20) NOT NULL DEFAULT 1 COMMENT '所属仓库',
  `supplier_id` bigint(20) NOT NULL,
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '采购入库' COMMENT '采购入库/退货入库',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '待入库' COMMENT '待入库/已入库/已取消',
  `total_qty` int(11) NOT NULL DEFAULT 0,
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `finished_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_inbound_no`(`order_no` ASC) USING BTREE,
  INDEX `idx_status_created`(`status` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_wh_created`(`warehouse_id` ASC, `created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 102 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '入库单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_inbound_order
-- ----------------------------
INSERT INTO `wms_inbound_order` VALUES (1, 'RK20251124001', 1, 1, '采购入库', '已入库', 300, '双十一补货', '2026-11-24 20:20:25', '2026-11-24 20:20:25');
INSERT INTO `wms_inbound_order` VALUES (2, 'RK20251126001', 1, 2, '采购入库', '已入库', 240, '服饰季度上新', '2026-11-26 20:20:25', '2026-11-26 20:20:25');
INSERT INTO `wms_inbound_order` VALUES (3, 'RK20251128001', 1, 3, '采购入库', '已入库', 500, '日用百货常规补货', '2026-11-28 20:20:25', '2026-11-28 20:20:25');
INSERT INTO `wms_inbound_order` VALUES (4, 'RK20251129001', 1, 1, '退货入库', '已入库', 40, '电商退货二次质检', '2026-11-29 20:20:25', '2026-11-29 20:20:25');
INSERT INTO `wms_inbound_order` VALUES (5, 'RK20251130001', 1, 2, '采购入库', '已取消', 200, '冬季新品到仓待验', '2026-11-30 20:20:25', NULL);
INSERT INTO `wms_inbound_order` VALUES (6, 'RK20251130002', 1, 3, '采购入库', '已入库', 320, '食品类补货待入库', '2026-11-30 20:20:25', '2026-11-30 22:03:10');
INSERT INTO `wms_inbound_order` VALUES (100, 'RK20251129002', 2, 2, '采购入库', '已入库', 150, '华南仓补货', '2026-11-29 20:20:25', '2026-11-29 20:20:25');
INSERT INTO `wms_inbound_order` VALUES (101, 'RK20251130003', 2, 3, '采购入库', '待入库', 200, '华南仓待验收', '2026-11-30 20:20:25', NULL);

-- ----------------------------
-- Table structure for wms_inventory
-- ----------------------------
DROP TABLE IF EXISTS `wms_inventory`;
CREATE TABLE `wms_inventory`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sku_id` bigint(20) NOT NULL,
  `location_id` bigint(20) NOT NULL,
  `qty` int(11) NOT NULL DEFAULT 0 COMMENT '实物库存',
  `locked_qty` int(11) NOT NULL DEFAULT 0 COMMENT '出库锁定',
  `version` int(11) NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sku_location`(`sku_id` ASC, `location_id` ASC) USING BTREE,
  INDEX `idx_location`(`location_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '实时库存' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_inventory
-- ----------------------------
INSERT INTO `wms_inventory` VALUES (1, 1, 1, 309, 2, 5, '2026-11-30 23:09:20');
INSERT INTO `wms_inventory` VALUES (2, 1, 9, 181, 0, 1, '2026-11-30 23:34:08');
INSERT INTO `wms_inventory` VALUES (3, 2, 2, 96, 7, 1, '2026-11-30 22:28:45');
INSERT INTO `wms_inventory` VALUES (4, 2, 10, 40, 0, 0, '2026-11-30 20:20:24');
INSERT INTO `wms_inventory` VALUES (5, 3, 3, 260, 20, 0, '2026-11-30 20:20:24');
INSERT INTO `wms_inventory` VALUES (6, 4, 5, 464, 14, 1, '2026-11-30 22:03:16');
INSERT INTO `wms_inventory` VALUES (7, 5, 6, 150, 10, 0, '2026-11-30 20:20:24');
INSERT INTO `wms_inventory` VALUES (8, 6, 7, 620, 0, 0, '2026-11-30 20:20:24');
INSERT INTO `wms_inventory` VALUES (9, 7, 8, 1100, 40, 1, '2026-11-30 22:03:09');
INSERT INTO `wms_inventory` VALUES (10, 8, 11, 210, 0, 0, '2026-11-30 20:20:24');
INSERT INTO `wms_inventory` VALUES (11, 9, 4, 140, 0, 1, '2026-11-30 22:03:09');
INSERT INTO `wms_inventory` VALUES (12, 9, 12, 18, 0, 0, '2026-11-30 20:20:24');
INSERT INTO `wms_inventory` VALUES (13, 10, 13, 12, 2, 0, '2026-11-30 20:20:24');
INSERT INTO `wms_inventory` VALUES (14, 10, 14, 10, 0, 0, '2026-11-30 20:20:24');
INSERT INTO `wms_inventory` VALUES (15, 1, 15, 90, 8, 0, '2026-11-30 20:20:24');
INSERT INTO `wms_inventory` VALUES (16, 4, 17, 120, 0, 0, '2026-11-30 20:20:24');
INSERT INTO `wms_inventory` VALUES (17, 7, 16, 150, 12, 0, '2026-11-30 20:20:24');
INSERT INTO `wms_inventory` VALUES (18, 2, 18, 40, 0, 0, '2026-11-30 20:20:24');

-- ----------------------------
-- Table structure for wms_inventory_batch
-- ----------------------------
DROP TABLE IF EXISTS `wms_inventory_batch`;
CREATE TABLE `wms_inventory_batch`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sku_id` bigint(20) NOT NULL,
  `location_id` bigint(20) NOT NULL,
  `batch_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `production_date` date NULL DEFAULT NULL,
  `expire_date` date NULL DEFAULT NULL,
  `qty` int(11) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sku_location_batch`(`sku_id` ASC, `location_id` ASC, `batch_no` ASC) USING BTREE,
  INDEX `idx_sku_expire`(`sku_id` ASC, `expire_date` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '批次库存' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_inventory_batch
-- ----------------------------
INSERT INTO `wms_inventory_batch` VALUES (1, 1, 1, 'B20251001', '2025-10-01', '2027-10-01', 199, '2026-11-30 20:20:25');
INSERT INTO `wms_inventory_batch` VALUES (2, 1, 1, 'B20251115', '2025-11-15', '2027-11-15', 120, '2026-11-30 20:20:25');
INSERT INTO `wms_inventory_batch` VALUES (3, 7, 8, 'B20250920', '2025-09-20', '2027-09-20', 500, '2026-11-30 20:20:25');
INSERT INTO `wms_inventory_batch` VALUES (4, 7, 8, 'B20251110', '2025-11-10', '2027-11-10', 400, '2026-11-30 20:20:25');
INSERT INTO `wms_inventory_batch` VALUES (5, 9, 4, 'B20251101', '2025-11-01', '2026-11-01', 20, '2026-11-30 20:20:25');
INSERT INTO `wms_inventory_batch` VALUES (6, 9, 12, 'B20251105', '2025-11-05', '2026-11-05', 18, '2026-11-30 20:20:25');
INSERT INTO `wms_inventory_batch` VALUES (7, 7, 8, 'B20251129', NULL, NULL, 200, '2026-11-30 22:03:09');
INSERT INTO `wms_inventory_batch` VALUES (8, 9, 4, 'B20251129', NULL, NULL, 120, '2026-11-30 22:03:09');

-- ----------------------------
-- Table structure for wms_inventory_flow
-- ----------------------------
DROP TABLE IF EXISTS `wms_inventory_flow`;
CREATE TABLE `wms_inventory_flow`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `warehouse_id` bigint(20) NOT NULL,
  `sku_id` bigint(20) NOT NULL,
  `location_id` bigint(20) NOT NULL,
  `biz_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '入库/出库/盘点调整',
  `biz_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '关联业务单号',
  `change_qty` int(11) NOT NULL COMMENT '变动数量，正数增加负数减少',
  `before_qty` int(11) NOT NULL COMMENT '变动前库存',
  `after_qty` int(11) NOT NULL COMMENT '变动后库存',
  `batch_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_wh_created`(`warehouse_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_sku_created`(`sku_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_location`(`location_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '库存流水' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_inventory_flow
-- ----------------------------
INSERT INTO `wms_inventory_flow` VALUES (1, 1, 1, 9, '盘点调整', 'PD2026113023340883683', 1, 180, 181, NULL, '盘点差异调整', '2026-11-30 23:34:09');

-- ----------------------------
-- Table structure for wms_location
-- ----------------------------
DROP TABLE IF EXISTS `wms_location`;
CREATE TABLE `wms_location`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `warehouse_id` bigint(20) NOT NULL,
  `code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '库位编码',
  `zone` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '库区 A/B/C',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '存储区' COMMENT '存储区/拣货区/暂存区',
  `capacity` int(11) NOT NULL DEFAULT 500 COMMENT '容量',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1可用 0停用',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_wh_code`(`warehouse_id` ASC, `code` ASC) USING BTREE,
  INDEX `idx_warehouse`(`warehouse_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 19 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '库位' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_location
-- ----------------------------
INSERT INTO `wms_location` VALUES (1, 1, 'A-01-01', 'A', '存储区', 500, 1);
INSERT INTO `wms_location` VALUES (2, 1, 'A-01-02', 'A', '存储区', 500, 1);
INSERT INTO `wms_location` VALUES (3, 1, 'A-02-01', 'A', '存储区', 500, 1);
INSERT INTO `wms_location` VALUES (4, 1, 'A-02-02', 'A', '存储区', 500, 1);
INSERT INTO `wms_location` VALUES (5, 1, 'B-01-01', 'B', '存储区', 600, 1);
INSERT INTO `wms_location` VALUES (6, 1, 'B-01-02', 'B', '存储区', 600, 1);
INSERT INTO `wms_location` VALUES (7, 1, 'B-02-01', 'B', '存储区', 600, 1);
INSERT INTO `wms_location` VALUES (8, 1, 'B-02-02', 'B', '存储区', 600, 1);
INSERT INTO `wms_location` VALUES (9, 1, 'C-01-01', 'C', '拣货区', 800, 1);
INSERT INTO `wms_location` VALUES (10, 1, 'C-01-02', 'C', '拣货区', 800, 1);
INSERT INTO `wms_location` VALUES (11, 1, 'C-02-01', 'C', '拣货区', 800, 1);
INSERT INTO `wms_location` VALUES (12, 1, 'C-02-02', 'C', '拣货区', 800, 1);
INSERT INTO `wms_location` VALUES (13, 1, 'D-01-01', 'D', '暂存区', 300, 1);
INSERT INTO `wms_location` VALUES (14, 1, 'D-01-02', 'D', '暂存区', 300, 1);
INSERT INTO `wms_location` VALUES (15, 2, 'A-01-01', 'A', '存储区', 400, 1);
INSERT INTO `wms_location` VALUES (16, 2, 'A-01-02', 'A', '存储区', 400, 1);
INSERT INTO `wms_location` VALUES (17, 2, 'B-01-01', 'B', '拣货区', 400, 1);
INSERT INTO `wms_location` VALUES (18, 2, 'B-01-02', 'B', '拣货区', 400, 1);

-- ----------------------------
-- Table structure for wms_operation_log
-- ----------------------------
DROP TABLE IF EXISTS `wms_operation_log`;
CREATE TABLE `wms_operation_log`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人 ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作账号',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人角色',
  `warehouse_id` bigint(20) NULL DEFAULT NULL COMMENT '归属仓库',
  `module` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '模块：登录/入库/出库/波次/盘点/结算/系统',
  `action` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '动作',
  `detail` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作摘要',
  `ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '来源 IP',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_module`(`module` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 144 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '操作日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_operation_log
-- ----------------------------
INSERT INTO `wms_operation_log` VALUES (1, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:08:20');
INSERT INTO `wms_operation_log` VALUES (2, 5, 'buyer', '赵采购', 'BUYER', 1, '登录', '登录成功', '账号 buyer 登录系统', '127.0.0.1', '2026-11-30 21:08:28');
INSERT INTO `wms_operation_log` VALUES (3, 2, 'operator', '李拣货', 'WAREHOUSE', 1, '登录', '登录成功', '账号 operator 登录系统', '127.0.0.1', '2026-11-30 21:08:28');
INSERT INTO `wms_operation_log` VALUES (4, 5, 'buyer', '赵采购', 'BUYER', 1, '登录', '登录成功', '账号 buyer 登录系统', '127.0.0.1', '2026-11-30 21:08:37');
INSERT INTO `wms_operation_log` VALUES (5, 7, 'viewer', '孙财务', 'VIEWER', 1, '登录', '登录成功', '账号 viewer 登录系统', '127.0.0.1', '2026-11-30 21:08:38');
INSERT INTO `wms_operation_log` VALUES (6, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:08:38');
INSERT INTO `wms_operation_log` VALUES (7, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:08:45');
INSERT INTO `wms_operation_log` VALUES (8, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:10:56');
INSERT INTO `wms_operation_log` VALUES (9, 1, 'admin', '张仓管', 'ADMIN', 1, '系统', '编辑用户', '账号 operator2，角色 BUYER', '127.0.0.1', '2026-11-30 21:10:56');
INSERT INTO `wms_operation_log` VALUES (10, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:11:02');
INSERT INTO `wms_operation_log` VALUES (11, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:11:09');
INSERT INTO `wms_operation_log` VALUES (12, 1, 'admin', '张仓管', 'ADMIN', 2, '系统', '编辑用户', '账号 operator2，角色 WAREHOUSE', '127.0.0.1', '2026-11-30 21:11:09');
INSERT INTO `wms_operation_log` VALUES (13, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:13:11');
INSERT INTO `wms_operation_log` VALUES (14, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:18:46');
INSERT INTO `wms_operation_log` VALUES (15, 5, 'buyer', '赵采购', 'BUYER', 1, '登录', '登录成功', '账号 buyer 登录系统', '127.0.0.1', '2026-11-30 21:18:46');
INSERT INTO `wms_operation_log` VALUES (16, 6, 'sales', '钱销售', 'SALES', 1, '登录', '登录成功', '账号 sales 登录系统', '127.0.0.1', '2026-11-30 21:18:46');
INSERT INTO `wms_operation_log` VALUES (17, 2, 'operator', '李拣货', 'WAREHOUSE', 1, '登录', '登录成功', '账号 operator 登录系统', '127.0.0.1', '2026-11-30 21:19:32');
INSERT INTO `wms_operation_log` VALUES (18, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:21:04');
INSERT INTO `wms_operation_log` VALUES (19, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:21:24');
INSERT INTO `wms_operation_log` VALUES (20, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:23:50');
INSERT INTO `wms_operation_log` VALUES (21, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:25:44');
INSERT INTO `wms_operation_log` VALUES (22, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:30:09');
INSERT INTO `wms_operation_log` VALUES (23, 3, 'operator2', '陈仓管', 'WAREHOUSE', 2, '登录', '登录成功', '账号 operator2 登录系统', '127.0.0.1', '2026-11-30 21:30:09');
INSERT INTO `wms_operation_log` VALUES (24, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:44:18');
INSERT INTO `wms_operation_log` VALUES (25, 1, 'admin', '张仓管', 'ADMIN', 2, '系统', '新增用户', '账号 finance1，角色 FINANCE', '127.0.0.1', '2026-11-30 21:44:19');
INSERT INTO `wms_operation_log` VALUES (26, 14, 'finance1', '????', 'FINANCE', 2, '登录', '登录成功', '账号 finance1 登录系统', '127.0.0.1', '2026-11-30 21:44:29');
INSERT INTO `wms_operation_log` VALUES (27, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:44:29');
INSERT INTO `wms_operation_log` VALUES (28, 1, 'admin', '张仓管', 'ADMIN', 2, '系统', '删除用户', '账号 finance1', '127.0.0.1', '2026-11-30 21:44:29');
INSERT INTO `wms_operation_log` VALUES (29, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:45:01');
INSERT INTO `wms_operation_log` VALUES (30, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:46:47');
INSERT INTO `wms_operation_log` VALUES (31, 7, 'viewer', '孙财务', 'VIEWER', 1, '登录', '登录成功', '账号 viewer 登录系统', '127.0.0.1', '2026-11-30 21:46:47');
INSERT INTO `wms_operation_log` VALUES (32, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:47:52');
INSERT INTO `wms_operation_log` VALUES (33, 7, 'viewer', '孙财务', 'VIEWER', 1, '登录', '登录成功', '账号 viewer 登录系统', '127.0.0.1', '2026-11-30 21:48:07');
INSERT INTO `wms_operation_log` VALUES (34, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:48:41');
INSERT INTO `wms_operation_log` VALUES (35, 7, 'viewer', '孙财务', 'VIEWER', 1, '登录', '登录成功', '账号 viewer 登录系统', '127.0.0.1', '2026-11-30 21:54:02');
INSERT INTO `wms_operation_log` VALUES (36, 7, 'viewer', '孙财务', 'VIEWER', 1, '登录', '登录成功', '账号 viewer 登录系统', '127.0.0.1', '2026-11-30 21:54:25');
INSERT INTO `wms_operation_log` VALUES (37, 7, 'viewer', '孙财务', 'VIEWER', 1, '登录', '登录成功', '账号 viewer 登录系统', '127.0.0.1', '2026-11-30 21:54:59');
INSERT INTO `wms_operation_log` VALUES (38, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 21:55:15');
INSERT INTO `wms_operation_log` VALUES (39, 1, 'admin', '张仓管', 'ADMIN', 2, '波次', '分配波次', '波次 BC20261130220058118，合并 1 张出库单，拣货员 123', '127.0.0.1', '2026-11-30 22:00:59');
INSERT INTO `wms_operation_log` VALUES (40, 2, 'operator', '李拣货', 'WAREHOUSE', 1, '登录', '登录成功', '账号 operator 登录系统', '127.0.0.1', '2026-11-30 22:01:35');
INSERT INTO `wms_operation_log` VALUES (41, 2, 'operator', '李拣货', 'WAREHOUSE', 1, '入库', '取消入库单', '单号 RK20251130001', '127.0.0.1', '2026-11-30 22:03:08');
INSERT INTO `wms_operation_log` VALUES (42, 2, 'operator', '李拣货', 'WAREHOUSE', 1, '入库', '确认入库', '单号 RK20251130002，共 320 件', '127.0.0.1', '2026-11-30 22:03:10');
INSERT INTO `wms_operation_log` VALUES (43, 2, 'operator', '李拣货', 'WAREHOUSE', 1, '出库', '出库确认', '单号 CK20251130004，结算金额 ¥3254.00', '127.0.0.1', '2026-11-30 22:03:17');
INSERT INTO `wms_operation_log` VALUES (44, 2, 'operator', '李拣货', 'WAREHOUSE', 1, '盘点', '提交盘点', '计划 PD20251130001，写入 1 条实盘，修正 0 条差异', '127.0.0.1', '2026-11-30 22:03:56');
INSERT INTO `wms_operation_log` VALUES (45, 2, 'operator', '李拣货', 'WAREHOUSE', 1, '盘点', '提交盘点', '计划 PD20251130002，写入 1 条实盘，修正 0 条差异', '127.0.0.1', '2026-11-30 22:03:57');
INSERT INTO `wms_operation_log` VALUES (46, 2, 'operator', '李拣货', 'WAREHOUSE', 1, '波次', '分配波次', '波次 BC20261130220425218，合并 2 张出库单，拣货员 123', '127.0.0.1', '2026-11-30 22:04:26');
INSERT INTO `wms_operation_log` VALUES (47, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:05:47');
INSERT INTO `wms_operation_log` VALUES (48, 2, 'operator', '李拣货', 'WAREHOUSE', 1, '波次', '提交拣货', '波次 BC20251130001 拣货完成', '127.0.0.1', '2026-11-30 22:06:33');
INSERT INTO `wms_operation_log` VALUES (49, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:10:17');
INSERT INTO `wms_operation_log` VALUES (50, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:10:26');
INSERT INTO `wms_operation_log` VALUES (51, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:10:33');
INSERT INTO `wms_operation_log` VALUES (52, 1, 'admin', '张仓管', 'ADMIN', 1, '出库', '创建出库单', '单号 CK20261130221033965，客户 ??????，共 1 件', '127.0.0.1', '2026-11-30 22:10:34');
INSERT INTO `wms_operation_log` VALUES (53, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:12:05');
INSERT INTO `wms_operation_log` VALUES (54, 1, 'admin', '张仓管', 'ADMIN', 1, '出库', '取消出库单', '单号 CK20261130221033965，已释放锁定库存', '127.0.0.1', '2026-11-30 22:12:05');
INSERT INTO `wms_operation_log` VALUES (55, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:12:25');
INSERT INTO `wms_operation_log` VALUES (56, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:12:32');
INSERT INTO `wms_operation_log` VALUES (57, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:13:45');
INSERT INTO `wms_operation_log` VALUES (58, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:15:45');
INSERT INTO `wms_operation_log` VALUES (59, 1, 'admin', '张仓管', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:17:41');
INSERT INTO `wms_operation_log` VALUES (60, 1, 'admin', '张总', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:21:18');
INSERT INTO `wms_operation_log` VALUES (61, 1, 'admin', '张总', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:21:26');
INSERT INTO `wms_operation_log` VALUES (62, 1, 'admin', '张总', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:23:28');
INSERT INTO `wms_operation_log` VALUES (63, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:24:24');
INSERT INTO `wms_operation_log` VALUES (64, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:25:02');
INSERT INTO `wms_operation_log` VALUES (65, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:25:07');
INSERT INTO `wms_operation_log` VALUES (66, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:27:03');
INSERT INTO `wms_operation_log` VALUES (67, 1, 'admin', '张伟', 'ADMIN', 1, '波次', '提交拣货', '波次 BC20261130220425218 拣货完成', '127.0.0.1', '2026-11-30 22:28:27');
INSERT INTO `wms_operation_log` VALUES (68, 1, 'admin', '张伟', 'ADMIN', 2, '波次', '提交拣货', '波次 BC20261130220058118 拣货完成', '127.0.0.1', '2026-11-30 22:28:29');
INSERT INTO `wms_operation_log` VALUES (69, 1, 'admin', '张伟', 'ADMIN', 2, '波次', '提交拣货', '波次 BC20251130003 拣货完成', '127.0.0.1', '2026-11-30 22:28:31');
INSERT INTO `wms_operation_log` VALUES (70, 1, 'admin', '张伟', 'ADMIN', 1, '出库', '创建出库单', '单号 CK20261130222845333，客户 天猫超市华东仓，共 1 件', '127.0.0.1', '2026-11-30 22:28:46');
INSERT INTO `wms_operation_log` VALUES (71, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:31:58');
INSERT INTO `wms_operation_log` VALUES (72, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:37:04');
INSERT INTO `wms_operation_log` VALUES (73, 1, 'admin', '张仓管', 'ADMIN', 2, '系统', '保存仓库', 'WH002（华南二号仓）', '127.0.0.1', '2026-11-30 22:41:22');
INSERT INTO `wms_operation_log` VALUES (74, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 22:48:41');
INSERT INTO `wms_operation_log` VALUES (75, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:07:23');
INSERT INTO `wms_operation_log` VALUES (76, 15, 'picker1', '刘洋', 'PICKER', 1, '登录', '登录成功', '账号 picker1 登录系统', '127.0.0.1', '2026-11-30 23:07:30');
INSERT INTO `wms_operation_log` VALUES (77, 2, 'operator', '李强', 'WAREHOUSE', 1, '登录', '登录成功', '账号 operator 登录系统', '127.0.0.1', '2026-11-30 23:07:30');
INSERT INTO `wms_operation_log` VALUES (78, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:07:39');
INSERT INTO `wms_operation_log` VALUES (79, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:07:46');
INSERT INTO `wms_operation_log` VALUES (80, 16, 'picker2', '周涛', 'PICKER', 2, '登录', '登录成功', '账号 picker2 登录系统', '127.0.0.1', '2026-11-30 23:07:47');
INSERT INTO `wms_operation_log` VALUES (81, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:07:53');
INSERT INTO `wms_operation_log` VALUES (82, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:08:10');
INSERT INTO `wms_operation_log` VALUES (83, 1, 'admin', '张伟', 'ADMIN', 1, '出库', '创建出库单', '单号 CK20261130230810612，客户 ????????，共 1 件', '127.0.0.1', '2026-11-30 23:08:11');
INSERT INTO `wms_operation_log` VALUES (84, 1, 'admin', '张伟', 'ADMIN', 1, '波次', '分配波次', '波次 BC20261130230810803，合并 1 张出库单，拣货员 刘洋', '127.0.0.1', '2026-11-30 23:08:11');
INSERT INTO `wms_operation_log` VALUES (85, 15, 'picker1', '刘洋', 'PICKER', 1, '登录', '登录成功', '账号 picker1 登录系统', '127.0.0.1', '2026-11-30 23:08:11');
INSERT INTO `wms_operation_log` VALUES (86, 15, 'picker1', '刘洋', 'PICKER', 1, '登录', '登录成功', '账号 picker1 登录系统', '127.0.0.1', '2026-11-30 23:09:07');
INSERT INTO `wms_operation_log` VALUES (87, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:09:07');
INSERT INTO `wms_operation_log` VALUES (88, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:09:20');
INSERT INTO `wms_operation_log` VALUES (89, 15, 'picker1', '刘洋', 'PICKER', 1, '登录', '登录成功', '账号 picker1 登录系统', '127.0.0.1', '2026-11-30 23:09:21');
INSERT INTO `wms_operation_log` VALUES (90, 15, 'picker1', '刘洋', 'PICKER', 1, '波次', '提交拣货', '波次 BC20261130230810803 拣货完成', '127.0.0.1', '2026-11-30 23:09:21');
INSERT INTO `wms_operation_log` VALUES (91, 1, 'admin', '张伟', 'ADMIN', 1, '出库', '出库确认', '单号 CK20261130230810612，结算金额 ¥199.00', '127.0.0.1', '2026-11-30 23:09:21');
INSERT INTO `wms_operation_log` VALUES (92, 15, 'picker1', '刘洋', 'PICKER', 1, '登录', '登录成功', '账号 picker1 登录系统', '127.0.0.1', '2026-11-30 23:11:23');
INSERT INTO `wms_operation_log` VALUES (93, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:14:03');
INSERT INTO `wms_operation_log` VALUES (94, 1, 'admin', '张伟', 'ADMIN', 1, '盘点', '生成盘点计划', '计划 PD20261130232443922，库位 A-01-01，共 1 条明细', '127.0.0.1', '2026-11-30 23:24:44');
INSERT INTO `wms_operation_log` VALUES (95, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:33:08');
INSERT INTO `wms_operation_log` VALUES (96, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:33:19');
INSERT INTO `wms_operation_log` VALUES (97, 1, 'admin', '张伟', 'ADMIN', 1, '系统', '新增用户', '账号 smoke_test，角色 VIEWER', '127.0.0.1', '2026-11-30 23:33:19');
INSERT INTO `wms_operation_log` VALUES (98, 17, 'smoke_test', '????', 'VIEWER', 1, '登录', '登录成功', '账号 smoke_test 登录系统', '127.0.0.1', '2026-11-30 23:33:19');
INSERT INTO `wms_operation_log` VALUES (99, 17, 'smoke_test', '????', 'VIEWER', 1, '系统', '修改密码', '账号 smoke_test 自助修改密码', '127.0.0.1', '2026-11-30 23:33:20');
INSERT INTO `wms_operation_log` VALUES (100, 17, 'smoke_test', '????', 'VIEWER', 1, '登录', '登录成功', '账号 smoke_test 登录系统', '127.0.0.1', '2026-11-30 23:33:20');
INSERT INTO `wms_operation_log` VALUES (101, 1, 'admin', '张伟', 'ADMIN', 1, '系统', '删除用户', '账号 smoke_test', '127.0.0.1', '2026-11-30 23:33:20');
INSERT INTO `wms_operation_log` VALUES (102, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:33:31');
INSERT INTO `wms_operation_log` VALUES (103, 1, 'admin', '张伟', 'ADMIN', 1, '系统', '编辑库位', 'D-01-02（D 区）', '127.0.0.1', '2026-11-30 23:33:31');
INSERT INTO `wms_operation_log` VALUES (104, 1, 'admin', '张伟', 'ADMIN', 1, '系统', '编辑库位', 'D-01-02（D 区）', '127.0.0.1', '2026-11-30 23:33:31');
INSERT INTO `wms_operation_log` VALUES (105, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:33:46');
INSERT INTO `wms_operation_log` VALUES (106, 1, 'admin', '张伟', 'ADMIN', 1, '盘点', '提交盘点', '计划 PD20261130232443922，整单提交 1 条实盘，修正 0 条差异', '127.0.0.1', '2026-11-30 23:33:47');
INSERT INTO `wms_operation_log` VALUES (107, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:33:59');
INSERT INTO `wms_operation_log` VALUES (108, 1, 'admin', '张伟', 'ADMIN', 1, '盘点', '生成盘点计划', '计划 PD2026113023335982653，库位 A-01-01，共 1 条明细', '127.0.0.1', '2026-11-30 23:33:59');
INSERT INTO `wms_operation_log` VALUES (109, 1, 'admin', '张伟', 'ADMIN', 1, '盘点', '提交盘点', '计划 PD2026113023335982653，整单提交 1 条实盘，修正 0 条差异', '127.0.0.1', '2026-11-30 23:34:00');
INSERT INTO `wms_operation_log` VALUES (110, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:34:08');
INSERT INTO `wms_operation_log` VALUES (111, 1, 'admin', '张伟', 'ADMIN', 1, '盘点', '生成盘点计划', '计划 PD2026113023340883683，库位 C-01-01，共 1 条明细', '127.0.0.1', '2026-11-30 23:34:08');
INSERT INTO `wms_operation_log` VALUES (112, 1, 'admin', '张伟', 'ADMIN', 1, '盘点', '提交盘点', '计划 PD2026113023340883683，整单提交 1 条实盘，修正 1 条差异', '127.0.0.1', '2026-11-30 23:34:09');
INSERT INTO `wms_operation_log` VALUES (113, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:35:05');
INSERT INTO `wms_operation_log` VALUES (114, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-11-30 23:37:25');
INSERT INTO `wms_operation_log` VALUES (115, NULL, 'admin', NULL, NULL, NULL, '登录', '登录失败', '密码错误（1/5）', '127.0.0.1', '2026-12-01 20:57:17');
INSERT INTO `wms_operation_log` VALUES (116, NULL, 'admin', NULL, NULL, NULL, '登录', '登录失败', '密码错误（2/5）', '127.0.0.1', '2026-12-01 20:57:46');
INSERT INTO `wms_operation_log` VALUES (117, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-12-01 20:58:10');
INSERT INTO `wms_operation_log` VALUES (118, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-12-01 21:05:44');
INSERT INTO `wms_operation_log` VALUES (119, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-12-01 21:06:05');
INSERT INTO `wms_operation_log` VALUES (120, 3, 'operator2', '陈静', 'WAREHOUSE', 2, '登录', '登录成功', '账号 operator2 登录系统', '127.0.0.1', '2026-12-01 21:08:04');
INSERT INTO `wms_operation_log` VALUES (121, 3, 'operator2', '陈静', 'WAREHOUSE', 2, '登录', '登录成功', '账号 operator2 登录系统', '127.0.0.1', '2026-12-01 21:08:30');
INSERT INTO `wms_operation_log` VALUES (122, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-12-01 21:16:10');
INSERT INTO `wms_operation_log` VALUES (123, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-12-01 21:24:46');
INSERT INTO `wms_operation_log` VALUES (124, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-12-01 21:35:12');
INSERT INTO `wms_operation_log` VALUES (125, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-12-01 21:49:13');
INSERT INTO `wms_operation_log` VALUES (126, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-12-01 22:25:07');
INSERT INTO `wms_operation_log` VALUES (127, 1, 'admin', '张伟', 'ADMIN', 1, '系统', '登出', '账号 admin 主动登出', '127.0.0.1', '2026-12-01 22:25:08');
INSERT INTO `wms_operation_log` VALUES (128, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-12-01 22:25:27');
INSERT INTO `wms_operation_log` VALUES (129, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-12-01 22:25:55');
INSERT INTO `wms_operation_log` VALUES (130, 1, 'admin', '张伟', 'ADMIN', 1, '系统', '登出', '账号 admin 主动登出', '127.0.0.1', '2026-12-01 22:25:55');
INSERT INTO `wms_operation_log` VALUES (131, NULL, 'admin', NULL, NULL, NULL, '登录', '登录失败', '密码错误（1/5）', '127.0.0.1', '2026-12-01 22:26:31');
INSERT INTO `wms_operation_log` VALUES (132, NULL, 'admin', NULL, NULL, NULL, '登录', '登录失败', '密码错误（2/5）', '127.0.0.1', '2026-12-01 22:26:36');
INSERT INTO `wms_operation_log` VALUES (133, NULL, 'admin', NULL, NULL, NULL, '登录', '登录失败', '密码错误（3/5）', '127.0.0.1', '2026-12-01 22:27:05');
INSERT INTO `wms_operation_log` VALUES (134, NULL, 'admin', NULL, NULL, NULL, '登录', '登录失败', '密码错误（4/5）', '127.0.0.1', '2026-12-01 22:27:21');
INSERT INTO `wms_operation_log` VALUES (135, NULL, 'admin', NULL, NULL, NULL, '登录', '登录失败', '密码错误次数过多，账号锁定 15 分钟', '127.0.0.1', '2026-12-01 22:28:20');
INSERT INTO `wms_operation_log` VALUES (136, NULL, 'admin', NULL, NULL, NULL, '登录', '登录失败', '账号已锁定', '127.0.0.1', '2026-12-01 22:28:43');
INSERT INTO `wms_operation_log` VALUES (137, NULL, 'admin', NULL, NULL, NULL, '登录', '登录失败', '账号已锁定', '127.0.0.1', '2026-12-01 22:28:49');
INSERT INTO `wms_operation_log` VALUES (138, NULL, 'admin', NULL, NULL, NULL, '登录', '登录失败', '账号已锁定', '127.0.0.1', '2026-12-01 22:33:23');
INSERT INTO `wms_operation_log` VALUES (139, NULL, 'admin', NULL, NULL, NULL, '登录', '登录失败', '账号已锁定', '127.0.0.1', '2026-12-01 22:35:10');
INSERT INTO `wms_operation_log` VALUES (140, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-12-01 22:35:30');
INSERT INTO `wms_operation_log` VALUES (141, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '0:0:0:0:0:0:0:1', '2026-12-01 22:38:23');
INSERT INTO `wms_operation_log` VALUES (142, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '0:0:0:0:0:0:0:1', '2026-12-01 22:38:39');
INSERT INTO `wms_operation_log` VALUES (143, 1, 'admin', '张伟', 'ADMIN', 1, '登录', '登录成功', '账号 admin 登录系统', '127.0.0.1', '2026-12-01 22:39:42');

-- ----------------------------
-- Table structure for wms_outbound_item
-- ----------------------------
DROP TABLE IF EXISTS `wms_outbound_item`;
CREATE TABLE `wms_outbound_item`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_id` bigint(20) NOT NULL,
  `sku_id` bigint(20) NOT NULL,
  `location_id` bigint(20) NOT NULL,
  `qty` int(11) NOT NULL DEFAULT 0,
  `picked_qty` int(11) NOT NULL DEFAULT 0,
  `price` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '下单价格快照',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order`(`order_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '出库单明细' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_outbound_item
-- ----------------------------
INSERT INTO `wms_outbound_item` VALUES (1, 1, 1, 1, 20, 20, 0.00);
INSERT INTO `wms_outbound_item` VALUES (2, 1, 2, 2, 10, 10, 0.00);
INSERT INTO `wms_outbound_item` VALUES (3, 1, 3, 3, 30, 30, 0.00);
INSERT INTO `wms_outbound_item` VALUES (4, 2, 1, 1, 10, 10, 0.00);
INSERT INTO `wms_outbound_item` VALUES (5, 2, 3, 3, 20, 20, 0.00);
INSERT INTO `wms_outbound_item` VALUES (6, 3, 2, 2, 8, 8, 0.00);
INSERT INTO `wms_outbound_item` VALUES (7, 3, 7, 8, 16, 16, 0.00);
INSERT INTO `wms_outbound_item` VALUES (8, 4, 1, 9, 6, 6, 0.00);
INSERT INTO `wms_outbound_item` VALUES (9, 4, 3, 3, 12, 12, 0.00);
INSERT INTO `wms_outbound_item` VALUES (10, 5, 1, 1, 10, 10, 0.00);
INSERT INTO `wms_outbound_item` VALUES (11, 5, 4, 5, 16, 16, 0.00);
INSERT INTO `wms_outbound_item` VALUES (12, 100, 7, 16, 20, 20, 0.00);
INSERT INTO `wms_outbound_item` VALUES (13, 101, 7, 16, 12, 12, 0.00);
INSERT INTO `wms_outbound_item` VALUES (14, 102, 1, 15, 8, 8, 0.00);
INSERT INTO `wms_outbound_item` VALUES (16, 104, 2, 2, 1, 0, 0.00);
INSERT INTO `wms_outbound_item` VALUES (17, 105, 1, 1, 1, 1, 199.00);

-- ----------------------------
-- Table structure for wms_outbound_order
-- ----------------------------
DROP TABLE IF EXISTS `wms_outbound_order`;
CREATE TABLE `wms_outbound_order`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `warehouse_id` bigint(20) NOT NULL DEFAULT 1 COMMENT '所属仓库',
  `customer` varchar(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '待分配' COMMENT '待分配/拣货中/待出库/已出库/已取消',
  `wave_id` bigint(20) NULL DEFAULT NULL,
  `total_qty` int(11) NOT NULL DEFAULT 0,
  `amount` decimal(12, 2) NOT NULL DEFAULT 0.00,
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `shipped_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_outbound_no`(`order_no` ASC) USING BTREE,
  INDEX `idx_status_created`(`status` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_wave`(`wave_id` ASC) USING BTREE,
  INDEX `idx_wh_created`(`warehouse_id` ASC, `created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 107 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '出库单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_outbound_order
-- ----------------------------
INSERT INTO `wms_outbound_order` VALUES (1, 'CK20251128001', 1, '拼多多官方旗舰店', '已出库', NULL, 60, 10740.00, '常规订单', '2026-11-28 20:20:25', '2026-11-28 20:20:25');
INSERT INTO `wms_outbound_order` VALUES (2, 'CK20251130001', 1, '天猫超市华东仓', '待出库', 5, 30, 6570.00, '双十二预pack', '2026-11-30 20:20:25', NULL);
INSERT INTO `wms_outbound_order` VALUES (3, 'CK20251130002', 1, '京东自营旗舰店', '待出库', 5, 24, 5920.00, '加急订单', '2026-11-30 20:20:25', NULL);
INSERT INTO `wms_outbound_order` VALUES (4, 'CK20251130003', 1, '抖音电商官方店', '待出库', 1, 18, 3102.00, NULL, '2026-11-30 20:20:25', NULL);
INSERT INTO `wms_outbound_order` VALUES (5, 'CK20251130004', 1, '线下门店 - 静安店', '已出库', 2, 26, 5174.00, '门店补货', '2026-11-30 20:20:25', '2026-11-30 22:03:17');
INSERT INTO `wms_outbound_order` VALUES (6, 'CK20251124001', 1, '天猫超市华东仓', '已出库', NULL, 120, 23880.00, NULL, '2026-11-24 20:20:25', '2026-11-24 20:20:25');
INSERT INTO `wms_outbound_order` VALUES (7, 'CK20251125001', 1, '京东自营旗舰店', '已出库', NULL, 96, 19104.00, NULL, '2026-11-25 20:20:25', '2026-11-25 20:20:25');
INSERT INTO `wms_outbound_order` VALUES (8, 'CK20251127001', 1, '抖音电商官方店', '已出库', NULL, 140, 27860.00, NULL, '2026-11-27 20:20:25', '2026-11-27 20:20:25');
INSERT INTO `wms_outbound_order` VALUES (9, 'CK20251129001', 1, '线下门店 - 徐汇店', '已出库', NULL, 88, 17512.00, NULL, '2026-11-29 20:20:25', '2026-11-29 20:20:25');
INSERT INTO `wms_outbound_order` VALUES (100, 'CK20251129002', 2, '华南区域门店', '已出库', NULL, 20, 1598.00, '华南门店补货', '2026-11-29 20:20:25', '2026-11-29 20:20:25');
INSERT INTO `wms_outbound_order` VALUES (101, 'CK20251130005', 2, '广州天河体验店', '待出库', 3, 12, 828.00, NULL, '2026-11-30 20:20:25', NULL);
INSERT INTO `wms_outbound_order` VALUES (102, 'CK20251130006', 2, '深圳南山旗舰店', '待出库', 4, 8, 904.00, '华南新店首铺', '2026-11-30 20:20:25', NULL);
INSERT INTO `wms_outbound_order` VALUES (104, 'CK20261130222845333', 1, '天猫超市华东仓', '待分配', NULL, 1, 359.00, '', '2026-11-30 22:28:46', NULL);
INSERT INTO `wms_outbound_order` VALUES (105, 'CK20261130230810612', 1, '????????', '已出库', 6, 1, 199.00, '?????', '2026-11-30 23:08:11', '2026-11-30 23:09:21');

-- ----------------------------
-- Table structure for wms_role
-- ----------------------------
DROP TABLE IF EXISTS `wms_role`;
CREATE TABLE `wms_role`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色编码',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色名称',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色说明',
  `level` int(11) NOT NULL DEFAULT 10 COMMENT '权限级别，数值越大权限越高',
  `builtin` tinyint(4) NOT NULL DEFAULT 0 COMMENT '是否内置角色',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1 启用 0 停用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_code`(`code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_role
-- ----------------------------
INSERT INTO `wms_role` VALUES (1, 'ADMIN', '超级管理员', '全部功能与跨仓数据权限，可维护角色与审计日志', 100, 1, 1, '2026-11-30 21:43:35');
INSERT INTO `wms_role` VALUES (2, 'WAREHOUSE', '仓库管理员', '收发货、波次拣货、库存与盘点作业', 60, 1, 1, '2026-11-30 21:43:35');
INSERT INTO `wms_role` VALUES (3, 'BUYER', '采购员', '采购入库建单，可查看库存与库位', 40, 1, 1, '2026-11-30 21:43:35');
INSERT INTO `wms_role` VALUES (4, 'SALES', '销售员', '销售出库建单，可查看库存、库位与结算', 40, 1, 1, '2026-11-30 21:43:35');
INSERT INTO `wms_role` VALUES (5, 'VIEWER', '只读访客', '只读查看看板、库存、库位与结算', 10, 1, 1, '2026-11-30 21:43:35');
INSERT INTO `wms_role` VALUES (7, 'PICKER', '拣货员', '查看出库单，生成波次并执行拣货', 30, 1, 1, '2026-11-30 22:31:08');

-- ----------------------------
-- Table structure for wms_role_permission
-- ----------------------------
DROP TABLE IF EXISTS `wms_role_permission`;
CREATE TABLE `wms_role_permission`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色编码',
  `perm` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '权限编码',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_role_perm`(`role_code` ASC, `perm` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色权限' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_role_permission
-- ----------------------------
INSERT INTO `wms_role_permission` VALUES (1, 'ADMIN', '*');
INSERT INTO `wms_role_permission` VALUES (17, 'BUYER', 'dashboard:view');
INSERT INTO `wms_role_permission` VALUES (19, 'BUYER', 'inbound:create');
INSERT INTO `wms_role_permission` VALUES (18, 'BUYER', 'inbound:view');
INSERT INTO `wms_role_permission` VALUES (20, 'BUYER', 'inventory:view');
INSERT INTO `wms_role_permission` VALUES (21, 'BUYER', 'location:view');
INSERT INTO `wms_role_permission` VALUES (37, 'PICKER', 'dashboard:view');
INSERT INTO `wms_role_permission` VALUES (38, 'PICKER', 'outbound:view');
INSERT INTO `wms_role_permission` VALUES (39, 'PICKER', 'wave:pick');
INSERT INTO `wms_role_permission` VALUES (22, 'SALES', 'dashboard:view');
INSERT INTO `wms_role_permission` VALUES (25, 'SALES', 'inventory:view');
INSERT INTO `wms_role_permission` VALUES (26, 'SALES', 'location:view');
INSERT INTO `wms_role_permission` VALUES (24, 'SALES', 'outbound:create');
INSERT INTO `wms_role_permission` VALUES (23, 'SALES', 'outbound:view');
INSERT INTO `wms_role_permission` VALUES (27, 'SALES', 'settlement:view');
INSERT INTO `wms_role_permission` VALUES (28, 'VIEWER', 'dashboard:view');
INSERT INTO `wms_role_permission` VALUES (29, 'VIEWER', 'inventory:view');
INSERT INTO `wms_role_permission` VALUES (30, 'VIEWER', 'location:view');
INSERT INTO `wms_role_permission` VALUES (31, 'VIEWER', 'settlement:view');
INSERT INTO `wms_role_permission` VALUES (2, 'WAREHOUSE', 'dashboard:view');
INSERT INTO `wms_role_permission` VALUES (6, 'WAREHOUSE', 'inbound:cancel');
INSERT INTO `wms_role_permission` VALUES (5, 'WAREHOUSE', 'inbound:confirm');
INSERT INTO `wms_role_permission` VALUES (4, 'WAREHOUSE', 'inbound:create');
INSERT INTO `wms_role_permission` VALUES (3, 'WAREHOUSE', 'inbound:view');
INSERT INTO `wms_role_permission` VALUES (12, 'WAREHOUSE', 'inventory:view');
INSERT INTO `wms_role_permission` VALUES (13, 'WAREHOUSE', 'location:view');
INSERT INTO `wms_role_permission` VALUES (9, 'WAREHOUSE', 'outbound:cancel');
INSERT INTO `wms_role_permission` VALUES (8, 'WAREHOUSE', 'outbound:create');
INSERT INTO `wms_role_permission` VALUES (10, 'WAREHOUSE', 'outbound:ship');
INSERT INTO `wms_role_permission` VALUES (7, 'WAREHOUSE', 'outbound:view');
INSERT INTO `wms_role_permission` VALUES (16, 'WAREHOUSE', 'settlement:view');
INSERT INTO `wms_role_permission` VALUES (14, 'WAREHOUSE', 'stocktake:view');
INSERT INTO `wms_role_permission` VALUES (15, 'WAREHOUSE', 'stocktake:write');
INSERT INTO `wms_role_permission` VALUES (36, 'WAREHOUSE', 'warehouse:manage');
INSERT INTO `wms_role_permission` VALUES (40, 'WAREHOUSE', 'wave:assign');
INSERT INTO `wms_role_permission` VALUES (11, 'WAREHOUSE', 'wave:pick');

-- ----------------------------
-- Table structure for wms_settlement
-- ----------------------------
DROP TABLE IF EXISTS `wms_settlement`;
CREATE TABLE `wms_settlement`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `biz_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '业务单号',
  `biz_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '出库结算',
  `amount` decimal(12, 2) NOT NULL DEFAULT 0.00,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '待结算' COMMENT '待结算/已结算',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_biz_no`(`biz_no` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '结算对账' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_settlement
-- ----------------------------
INSERT INTO `wms_settlement` VALUES (1, 'CK20251128001', '出库结算', 10740.00, '已结算', '2026-11-28 20:20:25');
INSERT INTO `wms_settlement` VALUES (2, 'CK20251129001', '出库结算', 17512.00, '待结算', '2026-11-29 20:20:25');
INSERT INTO `wms_settlement` VALUES (3, 'CK20251124001', '出库结算', 23880.00, '已结算', '2026-11-24 20:20:25');
INSERT INTO `wms_settlement` VALUES (4, 'CK20251127001', '出库结算', 27860.00, '已结算', '2026-11-27 20:20:25');
INSERT INTO `wms_settlement` VALUES (5, 'CK20251129002', '出库结算', 1598.00, '已结算', '2026-11-29 20:20:25');
INSERT INTO `wms_settlement` VALUES (6, 'CK20251130004', '出库结算', 3254.00, '待结算', '2026-11-30 22:03:17');
INSERT INTO `wms_settlement` VALUES (7, 'CK20261130230810612', '出库结算', 199.00, '待结算', '2026-11-30 23:09:21');

-- ----------------------------
-- Table structure for wms_sku
-- ----------------------------
DROP TABLE IF EXISTS `wms_sku`;
CREATE TABLE `wms_sku`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sku_code` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `goods_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `category` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '其他',
  `spec` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '件',
  `price` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '参考售价',
  `safe_stock` int(11) NOT NULL DEFAULT 0 COMMENT '安全库存',
  `status` tinyint(4) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_sku_code`(`sku_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '商品 SKU' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_sku
-- ----------------------------
INSERT INTO `wms_sku` VALUES (1, 'SKU1001', '无线蓝牙耳机', '数码配件', '白色 / 标准版', '个', 199.00, 50, 1, '2026-11-30 20:20:24');
INSERT INTO `wms_sku` VALUES (2, 'SKU1002', '机械键盘', '数码配件', '87 键 / 黑轴', '个', 359.00, 30, 1, '2026-11-30 20:20:24');
INSERT INTO `wms_sku` VALUES (3, 'SKU1003', '移动电源', '数码配件', '10000mAh', '个', 129.00, 80, 1, '2026-11-30 20:20:24');
INSERT INTO `wms_sku` VALUES (4, 'SKU1004', '纯棉 T 恤', '服饰服装', 'L / 白色', '件', 79.00, 120, 1, '2026-11-30 20:20:24');
INSERT INTO `wms_sku` VALUES (5, 'SKU1005', '专业运动跑鞋', '服饰服装', '42 码 / 黑色', '双', 299.00, 60, 1, '2026-11-30 20:20:24');
INSERT INTO `wms_sku` VALUES (6, 'SKU1006', '洗衣液', '日用百货', '2kg / 瓶', '瓶', 39.90, 100, 1, '2026-11-30 20:20:24');
INSERT INTO `wms_sku` VALUES (7, 'SKU1007', '原木抽纸', '日用百货', '3 层 / 24 包', '箱', 59.90, 200, 1, '2026-11-30 20:20:24');
INSERT INTO `wms_sku` VALUES (8, 'SKU1008', '不锈钢保温杯', '家居生活', '500ml / 银灰', '个', 89.00, 90, 1, '2026-11-30 20:20:24');
INSERT INTO `wms_sku` VALUES (9, 'SKU1009', '云南咖啡豆', '食品饮料', '500g / 袋', '袋', 69.00, 40, 1, '2026-11-30 20:20:24');
INSERT INTO `wms_sku` VALUES (10, 'SKU1010', '每日坚果礼盒', '食品饮料', '750g / 盒', '盒', 159.00, 25, 1, '2026-11-30 20:20:24');

-- ----------------------------
-- Table structure for wms_stocktake
-- ----------------------------
DROP TABLE IF EXISTS `wms_stocktake`;
CREATE TABLE `wms_stocktake`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `plan_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `location_id` bigint(20) NOT NULL,
  `sku_id` bigint(20) NOT NULL,
  `system_qty` int(11) NOT NULL DEFAULT 0,
  `actual_qty` int(11) NULL DEFAULT NULL,
  `diff` int(11) NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '待盘点' COMMENT '待盘点/已盘点',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `finished_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_plan`(`plan_no` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_location`(`location_id` ASC) USING BTREE,
  INDEX `idx_sku`(`sku_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '盘点单' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_stocktake
-- ----------------------------
INSERT INTO `wms_stocktake` VALUES (1, 'PD20251128001', 1, 1, 320, 318, -2, '已盘点', '2026-11-28 20:20:25', '2026-11-28 20:20:25');
INSERT INTO `wms_stocktake` VALUES (2, 'PD20251130001', 2, 2, 96, 96, 0, '已盘点', '2026-11-30 20:20:25', '2026-11-30 22:03:56');
INSERT INTO `wms_stocktake` VALUES (3, 'PD20251130002', 3, 3, 260, 260, 0, '已盘点', '2026-11-30 20:20:25', '2026-11-30 22:03:57');
INSERT INTO `wms_stocktake` VALUES (4, 'PD20251130003', 17, 4, 120, NULL, NULL, '待盘点', '2026-11-30 20:20:25', NULL);
INSERT INTO `wms_stocktake` VALUES (5, 'PD20261130232443922', 1, 1, 309, 309, 0, '已盘点', '2026-11-30 23:24:44', '2026-11-30 23:33:47');
INSERT INTO `wms_stocktake` VALUES (6, 'PD2026113023335982653', 1, 1, 309, 309, 0, '已盘点', '2026-11-30 23:33:59', '2026-11-30 23:34:00');
INSERT INTO `wms_stocktake` VALUES (7, 'PD2026113023340883683', 9, 1, 180, 181, 1, '已盘点', '2026-11-30 23:34:08', '2026-11-30 23:34:09');

-- ----------------------------
-- Table structure for wms_supplier
-- ----------------------------
DROP TABLE IF EXISTS `wms_supplier`;
CREATE TABLE `wms_supplier`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `name` varchar(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `contact` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `phone` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `status` tinyint(4) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_supplier_code`(`code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '供应商' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_supplier
-- ----------------------------
INSERT INTO `wms_supplier` VALUES (1, 'SUP001', '深圳市启源电子有限公司', '王经理', '13800138001', 1, '2026-11-30 20:20:24');
INSERT INTO `wms_supplier` VALUES (2, 'SUP002', '杭州优品服饰有限公司', '林女士', '13900139002', 1, '2026-11-30 20:20:24');
INSERT INTO `wms_supplier` VALUES (3, 'SUP003', '上海家化供应链有限公司', '周经理', '13700137003', 1, '2026-11-30 20:20:24');

-- ----------------------------
-- Table structure for wms_user
-- ----------------------------
DROP TABLE IF EXISTS `wms_user`;
CREATE TABLE `wms_user`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '登录账号',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '密码（BCrypt，兼容历史 SHA-256）',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '姓名',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'OPERATOR' COMMENT 'ADMIN/OPERATOR',
  `warehouse_id` bigint(20) NOT NULL DEFAULT 1 COMMENT '所属仓库',
  `status` tinyint(4) NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `failed_attempts` int(11) NOT NULL DEFAULT 0 COMMENT '连续登录失败次数',
  `locked_until` datetime NULL DEFAULT NULL COMMENT '锁定截止时间',
  `token_version` int(11) NOT NULL DEFAULT 0 COMMENT '登录凭证版本，改密后递增',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '系统用户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_user
-- ----------------------------
INSERT INTO `wms_user` VALUES (1, 'admin', '123456', '张伟', 'ADMIN', 1, 1, '2026-11-30 20:20:24', 0, NULL, 2);
INSERT INTO `wms_user` VALUES (2, 'operator', '123456', '李强', 'WAREHOUSE', 1, 1, '2026-11-30 20:20:24', 0, NULL, 0);
INSERT INTO `wms_user` VALUES (3, 'operator2', '123456', '陈静', 'WAREHOUSE', 2, 1, '2026-11-30 20:20:24', 0, NULL, 0);
INSERT INTO `wms_user` VALUES (4, 'operator3', '123456', '王磊', 'WAREHOUSE', 2, 1, '2026-11-30 20:20:24', 0, NULL, 0);
INSERT INTO `wms_user` VALUES (5, 'buyer', '123456', '赵敏', 'BUYER', 1, 1, '2026-11-30 20:27:28', 0, NULL, 0);
INSERT INTO `wms_user` VALUES (6, 'sales', '123456', '钱峰', 'SALES', 1, 1, '2026-11-30 20:27:28', 0, NULL, 0);
INSERT INTO `wms_user` VALUES (7, 'viewer', '123456', '孙悦', 'VIEWER', 1, 1, '2026-11-30 20:27:28', 0, NULL, 0);
INSERT INTO `wms_user` VALUES (15, 'picker1', '123456', '刘洋', 'PICKER', 1, 1, '2026-11-30 22:31:08', 0, NULL, 0);
INSERT INTO `wms_user` VALUES (16, 'picker2', '123456', '周涛', 'PICKER', 2, 1, '2026-11-30 22:31:08', 0, NULL, 0);

-- ----------------------------
-- Table structure for wms_warehouse
-- ----------------------------
DROP TABLE IF EXISTS `wms_warehouse`;
CREATE TABLE `wms_warehouse`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `code` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '仓库编码',
  `name` varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '仓库名称',
  `address` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `manager` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '负责人',
  `manager_id` bigint(20) NULL DEFAULT NULL COMMENT '负责人账号 ID，一仓一人',
  `status` tinyint(4) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_code`(`code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '仓库' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_warehouse
-- ----------------------------
INSERT INTO `wms_warehouse` VALUES (1, 'WH001', '华东一号仓', '上海市青浦区华新镇仓储路 88 号', '李强', 2, 1, '2026-11-30 20:20:24');
INSERT INTO `wms_warehouse` VALUES (2, 'WH002', '华南二号仓', '广州市白云区物流大道 6 号', '陈静', 3, 1, '2026-11-30 20:20:24');

-- ----------------------------
-- Table structure for wms_wave
-- ----------------------------
DROP TABLE IF EXISTS `wms_wave`;
CREATE TABLE `wms_wave`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `wave_no` varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `warehouse_id` bigint(20) NOT NULL DEFAULT 1 COMMENT '所属仓库',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '待拣货' COMMENT '待拣货/已拣货/已完成',
  `picker` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `picker_id` bigint(20) NULL DEFAULT NULL COMMENT '指派拣货员账号 ID',
  `order_count` int(11) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `finished_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_wave_no`(`wave_no` ASC) USING BTREE,
  INDEX `idx_wh_status`(`warehouse_id` ASC, `status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '波次' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wms_wave
-- ----------------------------
INSERT INTO `wms_wave` VALUES (1, 'BC20251130001', 1, '已拣货', '刘洋', 15, 1, '2026-11-30 20:20:25', '2026-11-30 22:06:33');
INSERT INTO `wms_wave` VALUES (2, 'BC20251130002', 1, '已完成', '刘洋', 15, 1, '2026-11-30 20:20:25', '2026-11-30 22:03:17');
INSERT INTO `wms_wave` VALUES (3, 'BC20251130003', 2, '已拣货', '周涛', 16, 1, '2026-11-30 20:20:25', '2026-11-30 22:28:31');
INSERT INTO `wms_wave` VALUES (4, 'BC20261130220058118', 2, '已拣货', '周涛', 16, 1, '2026-11-30 22:00:59', '2026-11-30 22:28:29');
INSERT INTO `wms_wave` VALUES (5, 'BC20261130220425218', 1, '已拣货', '刘洋', 15, 2, '2026-11-30 22:04:26', '2026-11-30 22:28:27');
INSERT INTO `wms_wave` VALUES (6, 'BC20261130230810803', 1, '已完成', '刘洋', 15, 1, '2026-11-30 23:08:11', '2026-11-30 23:09:21');

SET FOREIGN_KEY_CHECKS = 1;
