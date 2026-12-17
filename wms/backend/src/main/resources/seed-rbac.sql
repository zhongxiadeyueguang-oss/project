-- 增量 DDL / 数据：角色与权限（可重复执行）
CREATE TABLE IF NOT EXISTS wms_role (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    code        VARCHAR(30)  NOT NULL COMMENT '角色编码',
    name        VARCHAR(50)  NOT NULL COMMENT '角色名称',
    description VARCHAR(200) DEFAULT NULL COMMENT '角色说明',
    level       INT          NOT NULL DEFAULT 10 COMMENT '权限级别，数值越大权限越高',
    builtin     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否内置角色',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 启用 0 停用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (code)
) ENGINE = InnoDB COMMENT = '角色';

CREATE TABLE IF NOT EXISTS wms_role_permission (
    id        BIGINT      NOT NULL AUTO_INCREMENT,
    role_code VARCHAR(30) NOT NULL COMMENT '角色编码',
    perm      VARCHAR(50) NOT NULL COMMENT '权限编码',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_perm (role_code, perm)
) ENGINE = InnoDB COMMENT = '角色权限';

INSERT IGNORE INTO wms_role (code, name, description, level, builtin, status) VALUES
('ADMIN', '超级管理员', '全部功能与跨仓数据权限，可维护角色与审计日志', 100, 1, 1),
('WAREHOUSE', '仓库管理员', '收发货、波次拣货、库存与盘点作业', 60, 1, 1),
('BUYER', '采购员', '采购入库建单，可查看库存与库位', 40, 1, 1),
('SALES', '销售员', '销售出库建单，可查看库存、库位与结算', 40, 1, 1),
('PICKER', '拣货员', '查看出库单，生成波次并执行拣货', 30, 1, 1),
('VIEWER', '只读访客', '只读查看看板、库存、库位与结算', 10, 1, 1);

INSERT IGNORE INTO wms_role_permission (role_code, perm) VALUES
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
