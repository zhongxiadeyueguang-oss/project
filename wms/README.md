# 云仓 WMS · 供应链仓储管理系统

面向中小电商 / 连锁门店的仓储作业系统，覆盖 **入库、出库、波次拣货、库存查询、库位可视化、盘点、结算对账、系统管理** 全流程。

- 后端：Java 17 + Spring Boot 3.2 + MyBatis-Plus + MySQL 8 + JWT
- 前端：Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios + ECharts
- 数据库：MySQL 8（库名 `wms`），无其它中间件依赖，开箱即用

## 目录结构

```
wms/
├── db/init.sql              # 建库建表 + 种子数据（可重复执行）
├── docker-compose.yml       # 可选：Docker 启动 MySQL（自动导入 init.sql）
├── backend/                 # Spring Boot 后端，端口 8080，上下文 /api
└── frontend/                # Vue 3 前端，开发端口 5173，代理 /api
```

## 快速启动

### 环境要求

JDK 17+、Maven 3.9+、Node.js 18+、MySQL 8.0+。

### 1. 初始化数据库

已安装本机 MySQL 时（在项目根目录执行）：

```bash
mysql -uroot -p < db/init.sql
```

或使用 Docker（会自动执行 `db/init.sql`）：

```bash
docker compose up -d
```

> 已有旧库升级（新增角色权限表、操作日志表）时，执行一次：
> `java -jar backend/target/wms-server-1.0.0.jar --spring.profiles.active=seed --spring.main.web-application-type=none`

> 默认连接：`localhost:3306/wms`，账号 `root`，密码为演示密码（见 `backend/src/main/resources/application.yml`）。
> 也可通过环境变量覆盖：`DB_USERNAME`、`DB_PASSWORD`；正式环境请务必修改。

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
# 或：mvn -DskipTests package && java -jar target/wms-server-1.0.0.jar
```

启动后接口地址：<http://localhost:8080/api>

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 <http://localhost:5173>

### 默认账号

每个账号绑定一个仓库，登录后默认只能看到、操作本仓数据（看板、单据、库存、库位、盘点、结算均按仓库隔离）；拥有 `warehouse:all` 权限的角色（默认超级管理员）可跨仓查看与操作。

| 账号 | 密码 | 角色 | 所属仓库 |
| --- | --- | --- | --- |
| admin | 123456 | 超级管理员 | 华东一号仓 |
| operator | 123456 | 仓库管理员 | 华东一号仓 |
| picker1 | 123456 | 拣货员 | 华东一号仓 |
| buyer | 123456 | 采购员 | 华东一号仓 |
| sales | 123456 | 销售员 | 华东一号仓 |
| viewer | 123456 | 只读访客 | 华东一号仓 |
| operator2 | 123456 | 仓库管理员 | 华南二号仓 |
| operator3 | 123456 | 仓库管理员 | 华南二号仓 |
| picker2 | 123456 | 拣货员 | 华南二号仓 |

### 角色与权限

系统采用动态 RBAC：角色与权限存储在 `wms_role` / `wms_role_permission`，超级管理员可在「系统管理 → 角色权限」中新增角色、启停角色、按功能分组勾选权限；创建用户时从角色列表中选择角色。修改角色权限后，相关账号重新登录即可生效。

内置角色（可调整权限，不可删除）：

| 角色 | 职责 | 默认权限 |
| --- | --- | --- |
| 超级管理员 | 维护用户、角色、基础数据，跨仓查看与审计 | 全部权限（`*`，含跨仓） |
| 仓库管理员 | 日常收发货、波次拣货、库存维护与盘点 | 看板、入库（建单/确认/取消）、出库（建单/取消/出库）、波次拣货、库存、库位、盘点（读写）、结算（只读）、仓库负责人资格 |
| 拣货员 | 接收波次并执行拣货 | 看板、出库（只读）、波次拣货 |
| 采购员 | 采购入库建单 | 看板、库存、库位、入库（仅建单，不能确认入库） |
| 销售员 | 销售出库建单 | 看板、库存、库位、结算（只读）、出库（仅建单，不能出库确认） |
| 只读访客 | 领导 / 财务查看数据 | 看板、库存、库位、结算（只读） |

权限按「查看 / 建单 / 审核确认 / 取消 / 出库 / 拣货 / 结算 / 仓库负责人 / 系统 / 数据范围」细分，共 22 项；`warehouse:all` 控制跨仓数据范围。系统管理拆分为 `user:manage`（用户）、`basedata:manage`（商品/仓库/库位/供应商）、`role:manage`（角色权限）、`audit:view`（操作日志），可组合出财务、审计、只读主管等自定义角色。

角色带权限级别：超级管理员 100、仓库管理员 60、采购员/销售员 40、拣货员 30、只读访客 10。给用户分配角色时，只能选择**低于自己级别**的角色，且任何人都不能分配超级管理员；自定义角色可在角色编辑中设置 1-99 的级别。

> 注意：角色停用后，该角色下的账号无法登录；修改角色或所属仓库后，账号需重新登录。

## 核心业务流

**入库**：新建入库单 → 待入库 → 确认入库（增加实时库存 + 写入批次库存）

**出库**：新建出库单（按库位锁定库存）→ 选择「待分配」单据生成波次 → 整单拣货（实拣 = 应拣，缺货先取消对应「拣货中」订单）→ 出库确认（扣减库存 + 生成结算单）→ 波次自动完成

**盘点**：按库位生成盘点计划（快照系统库存）→ 录入实盘数量 → 差异自动修正库存

**结算**：出库确认自动生成结算单 → 对账确认结算

## 关键设计与亮点

- 多仓数据隔离：账号绑定 `warehouse_id`，JWT 携带仓库标识，看板、单据、库存、库位、盘点、结算查询均按仓库过滤；出入库只能选择本仓库库位
- 库存扣减使用 `UPDATE ... WHERE qty - locked_qty >= #{qty}` 原子锁库，避免超卖
- 库存表通过原子 SQL 与 `version` 版本号记录变更，入库、锁定、扣减、盘点保持一致
- 单据状态机约束：待分配 → 拣货中 → 待出库 → 已出库，非法流转直接拒绝；拣货中支持缺货退单（释放锁定库存，波次内订单全部取消时波次自动结束）
- 波次合并拣货：同波次订单按库区排序生成拣货明细
- 金额快照：出库单按下单时商品参考价计算，结算金额按实拣数量计算
- 盘点校验实盘数量不得小于已锁定库存，防止可用库存为负
- JWT 无状态鉴权 + 全局异常处理 + 统一返回体 `{code, message, data}`
- 权限粒度：22 项功能权限 + 跨仓数据权限，角色可在系统管理页动态配置，前后端按同一份权限数据控制菜单、按钮与接口
- 操作审计：登录、建单、确认/取消、拣货、出库、盘点、结算、角色与基础数据变更写入 `wms_operation_log`，系统管理页「操作日志」可按模块、仓库、关键字检索
- 看板：近 7 日出入库趋势、品类库存分布、低库存预警（ECharts）

## 主要接口

```
POST /api/auth/login                     登录
GET  /api/dashboard/overview             看板汇总
GET  /api/inbound/orders                 入库单分页
POST /api/inbound/orders                 创建入库单
POST /api/inbound/orders/{id}/confirm    入库确认
GET  /api/outbound/orders                出库单分页
POST /api/outbound/orders                创建出库单（锁库存）
POST /api/outbound/waves/assign          分配波次
POST /api/outbound/waves/pick            提交拣货
POST /api/outbound/orders/{id}/ship      出库确认
GET  /api/inventory                      库存分页查询
GET  /api/inventory/locations            库位可视化
POST /api/stocktake/plans                生成盘点计划
POST /api/stocktake/submit               提交盘点结果
GET  /api/settlement                     结算对账
POST /api/settlement/{id}/settle         确认结算（需 settlement:write）
GET  /api/logs                           操作日志分页（需 audit:view，支持 module / warehouseId / kw）
GET  /api/roles                          角色列表与权限（需 role:manage）
GET  /api/roles/options                  启用角色选项（需 user:manage）
GET  /api/roles/permissions              权限目录（需 role:manage）
POST /api/roles                          新增/编辑角色与权限（需 role:manage）
DELETE /api/roles/{id}                   删除自定义角色（需 role:manage）
```

## 上线前注意

- 修改数据库默认密码与 `wms.jwt.secret`，通过环境变量注入，不要提交到代码库
- 密码摘要当前为 SHA-256（演示用），生产建议改为 BCrypt 加盐
- CORS 收敛到实际前端域名

## 常见问题

- **前端 401**：登录态过期，重新登录即可；token 存在 localStorage。
- **数据库连接失败**：确认 MySQL 已启动、`wms` 库已导入，并核对 `application.yml` 中的账号密码。
- **端口冲突**：后端改 `server.port`，前端改 `vite.config.js` 的 `server.port` 与 proxy 目标。
