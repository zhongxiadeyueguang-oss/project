-- 增量 DDL：新增操作日志表（可重复执行）
CREATE TABLE IF NOT EXISTS wms_operation_log (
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
