-- 一次性角色迁移：将旧 OPERATOR 角色升级为 WAREHOUSE，并补齐各角色演示账号
UPDATE wms_user SET role = 'WAREHOUSE' WHERE role = 'OPERATOR';

INSERT IGNORE INTO wms_user (username, password, real_name, role, warehouse_id) VALUES
('buyer', '123456', '赵采购', 'BUYER', 1),
('sales', '123456', '钱销售', 'SALES', 1),
('viewer', '123456', '孙财务', 'VIEWER', 1);
