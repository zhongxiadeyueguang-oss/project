-- ============================================================
-- 供应链 WMS 仓储管理系统 - 数据库初始化脚本
-- MySQL 8.0+  执行方式：mysql -uroot -p < db/init.sql
-- ============================================================
CREATE DATABASE IF NOT EXISTS wms DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE wms;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS wms_role_permission;
DROP TABLE IF EXISTS wms_role;
DROP TABLE IF EXISTS wms_settlement;
DROP TABLE IF EXISTS wms_stocktake;
DROP TABLE IF EXISTS wms_wave;
DROP TABLE IF EXISTS wms_outbound_item;
DROP TABLE IF EXISTS wms_outbound_order;
DROP TABLE IF EXISTS wms_inbound_item;
DROP TABLE IF EXISTS wms_inbound_order;
DROP TABLE IF EXISTS wms_inventory_flow;
DROP TABLE IF EXISTS wms_inventory_batch;
DROP TABLE IF EXISTS wms_inventory;
DROP TABLE IF EXISTS wms_location;
DROP TABLE IF EXISTS wms_sku;
DROP TABLE IF EXISTS wms_supplier;
DROP TABLE IF EXISTS wms_warehouse;
DROP TABLE IF EXISTS wms_user;

SET FOREIGN_KEY_CHECKS = 1;

-- ------------------------- 用户 -------------------------
CREATE TABLE wms_user (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username   VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password   VARCHAR(100) NOT NULL COMMENT '密码（明文）',
    real_name  VARCHAR(50)  DEFAULT NULL COMMENT '姓名',
    role       VARCHAR(20)  NOT NULL DEFAULT 'WAREHOUSE' COMMENT '角色编码，对应 wms_role.code',
    warehouse_id BIGINT     NOT NULL DEFAULT 1 COMMENT '所属仓库',
    status     TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    failed_attempts INT     NOT NULL DEFAULT 0 COMMENT '连续登录失败次数',
    locked_until DATETIME   DEFAULT NULL COMMENT '锁定截止时间',
    token_version INT       NOT NULL DEFAULT 0 COMMENT '登录凭证版本，改密后递增',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB COMMENT '系统用户';

-- ------------------------- 仓库 / 库位 -------------------------
CREATE TABLE wms_warehouse (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    code       VARCHAR(30) NOT NULL COMMENT '仓库编码',
    name       VARCHAR(60) NOT NULL COMMENT '仓库名称',
    address    VARCHAR(200) DEFAULT NULL,
    manager    VARCHAR(50)  DEFAULT NULL COMMENT '负责人姓名（展示用）',
    manager_id BIGINT       DEFAULT NULL COMMENT '负责人账号 ID，一仓一人',
    status     TINYINT      NOT NULL DEFAULT 1,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
) ENGINE = InnoDB COMMENT '仓库';

CREATE TABLE wms_location (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    warehouse_id BIGINT      NOT NULL,
    code         VARCHAR(30) NOT NULL COMMENT '库位编码',
    zone         VARCHAR(10) NOT NULL COMMENT '库区 A/B/C',
    type         VARCHAR(20) NOT NULL DEFAULT '存储区' COMMENT '存储区/拣货区/暂存区',
    capacity     INT         NOT NULL DEFAULT 500 COMMENT '容量',
    status       TINYINT     NOT NULL DEFAULT 1 COMMENT '1可用 0停用',
    PRIMARY KEY (id),
    UNIQUE KEY uk_wh_code (warehouse_id, code),
    KEY idx_warehouse (warehouse_id)
) ENGINE = InnoDB COMMENT '库位';

-- ------------------------- 商品 / 供应商 -------------------------
CREATE TABLE wms_sku (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    sku_code   VARCHAR(40)  NOT NULL,
    goods_name VARCHAR(100) NOT NULL,
    category   VARCHAR(30)  NOT NULL DEFAULT '其他',
    spec       VARCHAR(60)  DEFAULT NULL,
    unit       VARCHAR(10)  NOT NULL DEFAULT '件',
    price      DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '参考售价',
    safe_stock INT          NOT NULL DEFAULT 0 COMMENT '安全库存',
    status     TINYINT      NOT NULL DEFAULT 1,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sku_code (sku_code)
) ENGINE = InnoDB COMMENT '商品 SKU';

CREATE TABLE wms_supplier (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    code       VARCHAR(30) NOT NULL,
    name       VARCHAR(80) NOT NULL,
    contact    VARCHAR(30) DEFAULT NULL,
    phone      VARCHAR(30) DEFAULT NULL,
    status     TINYINT     NOT NULL DEFAULT 1,
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_supplier_code (code)
) ENGINE = InnoDB COMMENT '供应商';

-- ------------------------- 库存 -------------------------
CREATE TABLE wms_inventory (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    sku_id      BIGINT   NOT NULL,
    location_id BIGINT   NOT NULL,
    qty         INT      NOT NULL DEFAULT 0 COMMENT '实物库存',
    locked_qty  INT      NOT NULL DEFAULT 0 COMMENT '出库锁定',
    version     INT      NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sku_location (sku_id, location_id),
    KEY idx_location (location_id)
) ENGINE = InnoDB COMMENT '实时库存';

CREATE TABLE wms_inventory_batch (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    sku_id          BIGINT      NOT NULL,
    location_id     BIGINT      NOT NULL,
    batch_no        VARCHAR(40) NOT NULL,
    production_date DATE        DEFAULT NULL,
    expire_date     DATE        DEFAULT NULL,
    qty             INT         NOT NULL DEFAULT 0,
    created_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_sku_location_batch (sku_id, location_id, batch_no),
    KEY idx_sku_expire (sku_id, expire_date)
) ENGINE = InnoDB COMMENT '批次库存';

-- 库存流水：入库/出库/盘点等每次库存变动的审计记录
CREATE TABLE wms_inventory_flow (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    warehouse_id BIGINT      NOT NULL,
    sku_id       BIGINT      NOT NULL,
    location_id  BIGINT      NOT NULL,
    biz_type     VARCHAR(20) NOT NULL COMMENT '入库/出库/盘点调整',
    biz_no       VARCHAR(40) DEFAULT NULL COMMENT '关联业务单号',
    change_qty   INT         NOT NULL COMMENT '变动数量，正数增加负数减少',
    before_qty   INT         NOT NULL COMMENT '变动前库存',
    after_qty    INT         NOT NULL COMMENT '变动后库存',
    batch_no     VARCHAR(40) DEFAULT NULL,
    remark       VARCHAR(200) DEFAULT NULL,
    created_at   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_wh_created (warehouse_id, created_at),
    KEY idx_sku_created (sku_id, created_at),
    KEY idx_location (location_id)
) ENGINE = InnoDB COMMENT '库存流水';

-- ------------------------- 入库 -------------------------
CREATE TABLE wms_inbound_order (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    order_no    VARCHAR(40) NOT NULL,
    warehouse_id BIGINT     NOT NULL DEFAULT 1 COMMENT '所属仓库',
    supplier_id BIGINT      NOT NULL,
    type        VARCHAR(20) NOT NULL DEFAULT '采购入库' COMMENT '采购入库/退货入库',
    status      VARCHAR(20) NOT NULL DEFAULT '待入库' COMMENT '待入库/已入库/已取消',
    total_qty   INT         NOT NULL DEFAULT 0,
    remark      VARCHAR(200) DEFAULT NULL,
    created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    finished_at DATETIME    DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_inbound_no (order_no),
    KEY idx_status_created (status, created_at),
    KEY idx_wh_created (warehouse_id, created_at)
) ENGINE = InnoDB COMMENT '入库单';

CREATE TABLE wms_inbound_item (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    order_id    BIGINT NOT NULL,
    sku_id      BIGINT NOT NULL,
    location_id BIGINT NOT NULL,
    qty         INT    NOT NULL DEFAULT 0,
    batch_no    VARCHAR(40) DEFAULT NULL,
    production_date DATE DEFAULT NULL COMMENT '生产日期',
    expire_date DATE DEFAULT NULL COMMENT '到期日期',
    PRIMARY KEY (id),
    KEY idx_order (order_id)
) ENGINE = InnoDB COMMENT '入库单明细';

-- ------------------------- 出库 / 波次 -------------------------
CREATE TABLE wms_outbound_order (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    order_no   VARCHAR(40) NOT NULL,
    warehouse_id BIGINT    NOT NULL DEFAULT 1 COMMENT '所属仓库',
    customer   VARCHAR(80) NOT NULL,
    status     VARCHAR(20) NOT NULL DEFAULT '待分配' COMMENT '待分配/拣货中/待出库/已出库/已取消',
    wave_id    BIGINT      DEFAULT NULL,
    total_qty  INT         NOT NULL DEFAULT 0,
    amount     DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    remark     VARCHAR(200) DEFAULT NULL,
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    shipped_at DATETIME    DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_outbound_no (order_no),
    KEY idx_status_created (status, created_at),
    KEY idx_wave (wave_id),
    KEY idx_wh_created (warehouse_id, created_at)
) ENGINE = InnoDB COMMENT '出库单';

CREATE TABLE wms_outbound_item (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    order_id    BIGINT NOT NULL,
    sku_id      BIGINT NOT NULL,
    location_id BIGINT NOT NULL,
    qty         INT    NOT NULL DEFAULT 0,
    picked_qty  INT    NOT NULL DEFAULT 0,
    price       DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '下单价格快照',
    PRIMARY KEY (id),
    KEY idx_order (order_id)
) ENGINE = InnoDB COMMENT '出库单明细';

CREATE TABLE wms_wave (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    wave_no     VARCHAR(40) NOT NULL,
    warehouse_id BIGINT     NOT NULL DEFAULT 1 COMMENT '所属仓库',
    status      VARCHAR(20) NOT NULL DEFAULT '待拣货' COMMENT '待拣货/已拣货/已完成/已取消',
    picker      VARCHAR(50) DEFAULT NULL COMMENT '拣货员姓名（展示用）',
    picker_id   BIGINT      DEFAULT NULL COMMENT '指派拣货员账号 ID',
    order_count INT         NOT NULL DEFAULT 0,
    created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    finished_at DATETIME    DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_wave_no (wave_no),
    KEY idx_wh_status (warehouse_id, status)
) ENGINE = InnoDB COMMENT '波次';

-- ------------------------- 盘点 -------------------------
CREATE TABLE wms_stocktake (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    plan_no     VARCHAR(40) NOT NULL,
    location_id BIGINT      NOT NULL,
    sku_id      BIGINT      NOT NULL,
    system_qty  INT         NOT NULL DEFAULT 0,
    actual_qty  INT         DEFAULT NULL,
    diff        INT         DEFAULT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT '待盘点' COMMENT '待盘点/已盘点',
    created_at  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    finished_at DATETIME    DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_plan (plan_no),
    KEY idx_status (status),
    KEY idx_location (location_id),
    KEY idx_sku (sku_id)
) ENGINE = InnoDB COMMENT '盘点单';

-- ------------------------- 结算 -------------------------
CREATE TABLE wms_settlement (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    biz_no     VARCHAR(40) NOT NULL COMMENT '业务单号',
    biz_type   VARCHAR(20) NOT NULL DEFAULT '出库结算',
    amount     DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    status     VARCHAR(20) NOT NULL DEFAULT '待结算' COMMENT '待结算/已结算',
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_no (biz_no),
    KEY idx_status (status)
) ENGINE = InnoDB COMMENT '结算对账';

-- ------------------------- 操作日志 -------------------------
CREATE TABLE wms_operation_log (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    user_id      BIGINT      DEFAULT NULL COMMENT '操作人 ID',
    username     VARCHAR(50) DEFAULT NULL COMMENT '操作账号',
    real_name    VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
    role         VARCHAR(20) DEFAULT NULL COMMENT '操作人角色',
    warehouse_id BIGINT      DEFAULT NULL COMMENT '归属仓库',
    module       VARCHAR(20) NOT NULL COMMENT '模块：登录/入库/出库/波次/盘点/结算/系统',
    action       VARCHAR(50) NOT NULL COMMENT '动作',
    detail       VARCHAR(255) DEFAULT NULL COMMENT '操作摘要',
    ip           VARCHAR(64) DEFAULT NULL COMMENT '来源 IP',
    created_at   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_created_at (created_at),
    KEY idx_user (user_id),
    KEY idx_module (module)
) ENGINE = InnoDB COMMENT '操作日志';

-- ============================================================
-- 种子数据
-- ============================================================
-- 密码均为 123456（明文）
INSERT INTO wms_user (username, password, real_name, role, warehouse_id) VALUES
('admin', '123456', '张伟', 'ADMIN', 1),
('operator', '123456', '李强', 'WAREHOUSE', 1),
('buyer', '123456', '赵敏', 'BUYER', 1),
('sales', '123456', '钱峰', 'SALES', 1),
('viewer', '123456', '孙悦', 'VIEWER', 1),
('operator2', '123456', '陈静', 'WAREHOUSE', 2),
('operator3', '123456', '王磊', 'WAREHOUSE', 2),
('picker1', '123456', '刘洋', 'PICKER', 1),
('picker2', '123456', '周涛', 'PICKER', 2);

INSERT INTO wms_warehouse (code, name, address, manager, manager_id) VALUES
('WH001', '华东一号仓', '上海市青浦区华新镇仓储路 88 号', '李强', 2),
('WH002', '华南二号仓', '广州市白云区物流大道 6 号', '陈静', 6);

INSERT INTO wms_location (warehouse_id, code, zone, type, capacity) VALUES
(1, 'A-01-01', 'A', '存储区', 500), (1, 'A-01-02', 'A', '存储区', 500),
(1, 'A-02-01', 'A', '存储区', 500), (1, 'A-02-02', 'A', '存储区', 500),
(1, 'B-01-01', 'B', '存储区', 600), (1, 'B-01-02', 'B', '存储区', 600),
(1, 'B-02-01', 'B', '存储区', 600), (1, 'B-02-02', 'B', '存储区', 600),
(1, 'C-01-01', 'C', '拣货区', 800), (1, 'C-01-02', 'C', '拣货区', 800),
(1, 'C-02-01', 'C', '拣货区', 800), (1, 'C-02-02', 'C', '拣货区', 800),
(1, 'D-01-01', 'D', '暂存区', 300), (1, 'D-01-02', 'D', '暂存区', 300),
(2, 'A-01-01', 'A', '存储区', 400), (2, 'A-01-02', 'A', '存储区', 400),
(2, 'B-01-01', 'B', '拣货区', 400), (2, 'B-01-02', 'B', '拣货区', 400);

INSERT INTO wms_supplier (code, name, contact, phone) VALUES
('SUP001', '深圳市启源电子有限公司', '王经理', '13800138001'),
('SUP002', '杭州优品服饰有限公司', '林女士', '13900139002'),
('SUP003', '上海家化供应链有限公司', '周经理', '13700137003');

INSERT INTO wms_sku (sku_code, goods_name, category, spec, unit, price, safe_stock) VALUES
('SKU1001', '无线蓝牙耳机', '数码配件', '白色 / 标准版', '个', 199.00, 50),
('SKU1002', '机械键盘', '数码配件', '87 键 / 黑轴', '个', 359.00, 30),
('SKU1003', '移动电源', '数码配件', '10000mAh', '个', 129.00, 80),
('SKU1004', '纯棉 T 恤', '服饰服装', 'L / 白色', '件', 79.00, 120),
('SKU1005', '专业运动跑鞋', '服饰服装', '42 码 / 黑色', '双', 299.00, 60),
('SKU1006', '洗衣液', '日用百货', '2kg / 瓶', '瓶', 39.90, 100),
('SKU1007', '原木抽纸', '日用百货', '3 层 / 24 包', '箱', 59.90, 200),
('SKU1008', '不锈钢保温杯', '家居生活', '500ml / 银灰', '个', 89.00, 90),
('SKU1009', '云南咖啡豆', '食品饮料', '500g / 袋', '袋', 69.00, 40),
('SKU1010', '每日坚果礼盒', '食品饮料', '750g / 盒', '盒', 159.00, 25);

-- 库存：含两处低库存用于预警演示
INSERT INTO wms_inventory (sku_id, location_id, qty, locked_qty) VALUES
(1, 1, 320, 12), (1, 9, 180, 0),
(2, 2, 96, 6), (2, 10, 40, 0),
(3, 3, 260, 20), (4, 5, 480, 30),
(5, 6, 150, 10), (6, 7, 620, 0),
(7, 8, 900, 40), (8, 11, 210, 0),
(9, 4, 20, 0), (9, 12, 18, 0),
(10, 13, 12, 2), (10, 14, 10, 0),
(1, 15, 90, 8), (4, 17, 120, 0),
(7, 16, 150, 12), (2, 18, 40, 0);

INSERT INTO wms_inventory_batch (sku_id, location_id, batch_no, production_date, expire_date, qty) VALUES
(1, 1, 'B20251001', '2025-10-01', '2027-10-01', 200),
(1, 1, 'B20251115', '2025-11-15', '2027-11-15', 120),
(7, 8, 'B20250920', '2025-09-20', '2027-09-20', 500),
(7, 8, 'B20251110', '2025-11-10', '2027-11-10', 400),
(9, 4, 'B20251101', '2025-11-01', '2026-11-01', 20),
(9, 12, 'B20251105', '2025-11-05', '2026-11-05', 18);

-- 入库单（含历史数据，用于看板趋势）
INSERT INTO wms_inbound_order (order_no, warehouse_id, supplier_id, type, status, total_qty, remark, created_at, finished_at) VALUES
('RK20251124001', 1, 1, '采购入库', '已入库', 300, '双十一补货', DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY)),
('RK20251126001', 1, 2, '采购入库', '已入库', 240, '服饰季度上新', DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY)),
('RK20251128001', 1, 3, '采购入库', '已入库', 500, '日用百货常规补货', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
('RK20251129001', 1, 1, '退货入库', '已入库', 40, '电商退货二次质检', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
('RK20251130001', 1, 2, '采购入库', '待入库', 200, '冬季新品到仓待验', NOW(), NULL),
('RK20251130002', 1, 3, '采购入库', '待入库', 320, '食品类补货待入库', NOW(), NULL);

INSERT INTO wms_inbound_item (order_id, sku_id, location_id, qty, batch_no) VALUES
(1, 1, 1, 200, 'B20251001'), (1, 3, 3, 100, 'B20251020'),
(2, 4, 5, 120, 'B20251110'), (2, 5, 6, 120, 'B20251112'),
(3, 6, 7, 300, 'B20251120'), (3, 7, 8, 200, 'B20251110'),
(4, 1, 1, 40, 'B20251115'),
(5, 2, 2, 80, 'B20251128'), (5, 4, 5, 120, 'B20251128'),
(6, 7, 8, 200, 'B20251129'), (6, 9, 4, 120, 'B20251129');

-- 出库单
INSERT INTO wms_outbound_order (order_no, warehouse_id, customer, status, wave_id, total_qty, amount, remark, created_at, shipped_at) VALUES
('CK20251128001', 1, '拼多多官方旗舰店', '已出库', NULL, 60, 10740.00, '常规订单', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
('CK20251130001', 1, '天猫超市华东仓', '待分配', NULL, 30, 6570.00, '双十二预pack', NOW(), NULL),
('CK20251130002', 1, '京东自营旗舰店', '待分配', NULL, 24, 5920.00, '加急订单', NOW(), NULL),
('CK20251130003', 1, '抖音电商官方店', '拣货中', 1, 18, 3102.00, NULL, NOW(), NULL),
('CK20251130004', 1, '线下门店 - 静安店', '待出库', 2, 26, 5174.00, '门店补货', NOW(), NULL);

INSERT INTO wms_outbound_item (order_id, sku_id, location_id, qty, picked_qty) VALUES
(1, 1, 1, 20, 20), (1, 2, 2, 10, 10), (1, 3, 3, 30, 30),
(2, 1, 1, 10, 0), (2, 3, 3, 20, 0),
(3, 2, 2, 8, 0), (3, 7, 8, 16, 0),
(4, 1, 9, 6, 0), (4, 3, 3, 12, 0),
(5, 1, 1, 10, 10), (5, 4, 5, 16, 16);

INSERT INTO wms_wave (wave_no, warehouse_id, status, picker, picker_id, order_count, created_at, finished_at) VALUES
('BC20251130001', 1, '待拣货', '刘洋', 8, 1, NOW(), NULL),
('BC20251130002', 1, '已拣货', '刘洋', 8, 1, NOW(), NOW());

-- 历史出库单用于趋势
INSERT INTO wms_outbound_order (order_no, warehouse_id, customer, status, wave_id, total_qty, amount, created_at, shipped_at) VALUES
('CK20251124001', 1, '天猫超市华东仓', '已出库', NULL, 120, 23880.00, DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY)),
('CK20251125001', 1, '京东自营旗舰店', '已出库', NULL, 96, 19104.00, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY)),
('CK20251127001', 1, '抖音电商官方店', '已出库', NULL, 140, 27860.00, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
('CK20251129001', 1, '线下门店 - 徐汇店', '已出库', NULL, 88, 17512.00, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 盘点
INSERT INTO wms_stocktake (plan_no, location_id, sku_id, system_qty, actual_qty, diff, status, created_at, finished_at) VALUES
('PD20251128001', 1, 1, 320, 318, -2, '已盘点', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
('PD20251130001', 2, 2, 96, NULL, NULL, '待盘点', NOW(), NULL),
('PD20251130002', 3, 3, 260, NULL, NULL, '待盘点', NOW(), NULL);

-- 结算
INSERT INTO wms_settlement (biz_no, biz_type, amount, status, created_at) VALUES
('CK20251128001', '出库结算', 10740.00, '已结算', DATE_SUB(NOW(), INTERVAL 2 DAY)),
('CK20251129001', '出库结算', 17512.00, '待结算', DATE_SUB(NOW(), INTERVAL 1 DAY)),
('CK20251124001', '出库结算', 23880.00, '已结算', DATE_SUB(NOW(), INTERVAL 6 DAY)),
('CK20251127001', '出库结算', 27860.00, '已结算', DATE_SUB(NOW(), INTERVAL 3 DAY));

-- ============================================================
-- 华南二号仓（warehouse_id = 2）业务数据，用于多仓数据隔离演示
-- 账号 operator2 / 123456 只能看到本仓数据
-- ============================================================
INSERT INTO wms_inbound_order (id, order_no, warehouse_id, supplier_id, type, status, total_qty, remark, created_at, finished_at) VALUES
(100, 'RK20251129002', 2, 2, '采购入库', '已入库', 150, '华南仓补货', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(101, 'RK20251130003', 2, 3, '采购入库', '待入库', 200, '华南仓待验收', NOW(), NULL);

INSERT INTO wms_inbound_item (order_id, sku_id, location_id, qty, batch_no) VALUES
(100, 7, 16, 150, 'B20251129'),
(101, 7, 16, 200, 'B20251130');

INSERT INTO wms_wave (id, wave_no, warehouse_id, status, picker, picker_id, order_count, created_at, finished_at) VALUES
(3, 'BC20251130003', 2, '待拣货', '周涛', 9, 1, NOW(), NULL);

INSERT INTO wms_outbound_order (id, order_no, warehouse_id, customer, status, wave_id, total_qty, amount, remark, created_at, shipped_at) VALUES
(100, 'CK20251129002', 2, '华南区域门店', '已出库', NULL, 20, 1598.00, '华南门店补货', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
(101, 'CK20251130005', 2, '广州天河体验店', '拣货中', 3, 12, 828.00, NULL, NOW(), NULL),
(102, 'CK20251130006', 2, '深圳南山旗舰店', '待分配', NULL, 8, 904.00, '华南新店首铺', NOW(), NULL);

INSERT INTO wms_outbound_item (order_id, sku_id, location_id, qty, picked_qty) VALUES
(100, 7, 16, 20, 20),
(101, 7, 16, 12, 0),
(102, 1, 15, 8, 0);

INSERT INTO wms_stocktake (plan_no, location_id, sku_id, system_qty, actual_qty, diff, status, created_at, finished_at) VALUES
('PD20251130003', 17, 4, 120, NULL, NULL, '待盘点', NOW(), NULL);

INSERT INTO wms_settlement (biz_no, biz_type, amount, status, created_at) VALUES
('CK20251129002', '出库结算', 1598.00, '已结算', DATE_SUB(NOW(), INTERVAL 1 DAY));

-- ============================================================
-- 角色与权限：管理员可在系统管理-角色权限中自定义角色
-- ============================================================
CREATE TABLE wms_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    code        VARCHAR(30)  NOT NULL COMMENT '角色编码',
    name        VARCHAR(50)  NOT NULL COMMENT '角色名称',
    description VARCHAR(200) DEFAULT NULL COMMENT '角色说明',
    level       INT          NOT NULL DEFAULT 10 COMMENT '权限级别，数值越大权限越高',
    builtin     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否内置角色',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (code)
) ENGINE = InnoDB COMMENT '角色';

CREATE TABLE wms_role_permission (
    id        BIGINT      NOT NULL AUTO_INCREMENT,
    role_code VARCHAR(30) NOT NULL COMMENT '角色编码',
    perm      VARCHAR(50) NOT NULL COMMENT '权限编码',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_perm (role_code, perm)
) ENGINE = InnoDB COMMENT '角色权限';

INSERT INTO wms_role (code, name, description, level, builtin, status) VALUES
('ADMIN', '超级管理员', '全部功能与跨仓数据权限，可维护角色与审计日志', 100, 1, 1),
('WAREHOUSE', '仓库管理员', '收发货、波次拣货、库存与盘点作业', 60, 1, 1),
('BUYER', '采购员', '采购入库建单，可查看库存与库位', 40, 1, 1),
('SALES', '销售员', '销售出库建单，可查看库存、库位与结算', 40, 1, 1),
('PICKER', '拣货员', '查看出库单，生成波次并执行拣货', 30, 1, 1),
('VIEWER', '只读访客', '只读查看看板、库存、库位与结算', 10, 1, 1);

INSERT INTO wms_role_permission (role_code, perm) VALUES
('ADMIN', '*'),
('WAREHOUSE', 'dashboard:view'),
('WAREHOUSE', 'inbound:view'),
('WAREHOUSE', 'inbound:create'),
('WAREHOUSE', 'inbound:confirm'),
('WAREHOUSE', 'inbound:cancel'),
('WAREHOUSE', 'outbound:view'),
('WAREHOUSE', 'outbound:create'),
('WAREHOUSE', 'outbound:cancel'),
('WAREHOUSE', 'outbound:ship'),
('WAREHOUSE', 'wave:assign'),
('WAREHOUSE', 'wave:pick'),
('WAREHOUSE', 'inventory:view'),
('WAREHOUSE', 'location:view'),
('WAREHOUSE', 'stocktake:view'),
('WAREHOUSE', 'stocktake:write'),
('WAREHOUSE', 'settlement:view'),
('WAREHOUSE', 'warehouse:manage'),
('BUYER', 'dashboard:view'),
('BUYER', 'inbound:view'),
('BUYER', 'inbound:create'),
('BUYER', 'inventory:view'),
('BUYER', 'location:view'),
('SALES', 'dashboard:view'),
('SALES', 'outbound:view'),
('SALES', 'outbound:create'),
('SALES', 'inventory:view'),
('SALES', 'location:view'),
('SALES', 'settlement:view'),
('PICKER', 'dashboard:view'),
('PICKER', 'outbound:view'),
('PICKER', 'wave:pick'),
('VIEWER', 'dashboard:view'),
('VIEWER', 'inventory:view'),
('VIEWER', 'location:view'),
('VIEWER', 'settlement:view');
