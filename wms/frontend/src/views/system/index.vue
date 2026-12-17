<template>
  <div class="page">
    <div class="page-head">
      <div>
        <h2 class="page-title">系统管理</h2>
        <p class="page-desc">维护账号、角色权限、商品、仓库库位与供应商等基础数据，并查看系统操作日志。</p>
      </div>
    </div>

    <div class="card">
      <el-tabs v-model="activeTab">
        <!-- 用户 -->
        <el-tab-pane v-if="userStore.can('user:manage')" label="用户管理" name="users">
          <div class="toolbar">
            <el-input v-model="userKw" placeholder="搜索账号 / 姓名" clearable :prefix-icon="Search" @keyup.enter="loadUsers" />
            <el-button type="primary" plain @click="loadUsers">查询</el-button>
            <span class="spacer"></span>
            <el-button type="primary" :icon="Plus" @click="openUserDialog()">新增用户</el-button>
          </div>
          <el-table v-loading="userLoading" :data="users" size="large">
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="username" label="账号" width="150">
              <template #default="{ row }"><span class="mono">{{ row.username }}</span></template>
            </el-table-column>
            <el-table-column prop="realName" label="姓名" width="130" />
            <el-table-column label="角色" width="130">
              <template #default="{ row }">
                <span class="tag" :class="roleTagClass(row.role)">
                  {{ roleLabel(row.role) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="110" align="center">
              <template #default="{ row }">
                <span class="tag" :class="row.status === 1 ? 'tag-done' : 'tag-warn'">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="创建时间" min-width="160">
              <template #default="{ row }"><span class="muted">{{ dateTime(row.createdAt) }}</span></template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openUserDialog(row)">编辑</el-button>
                <el-button link type="primary" @click="resetPassword(row)">重置密码</el-button>
                <el-button link type="danger" @click="removeUser(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 商品 -->
        <el-tab-pane v-if="userStore.can('basedata:manage')" label="商品档案" name="skus">
          <div class="toolbar">
            <el-input v-model="skuKw" placeholder="搜索 SKU / 商品名称" clearable :prefix-icon="Search" @keyup.enter="loadSkus" />
            <el-button type="primary" plain @click="loadSkus">查询</el-button>
            <span class="spacer"></span>
            <el-button type="primary" :icon="Plus" @click="openSkuDialog()">新增商品</el-button>
          </div>
          <el-table v-loading="skuLoading" :data="skus" size="large">
            <el-table-column prop="skuCode" label="SKU 编码" width="130">
              <template #default="{ row }"><span class="mono">{{ row.skuCode }}</span></template>
            </el-table-column>
            <el-table-column prop="goodsName" label="商品名称" min-width="160" show-overflow-tooltip />
            <el-table-column prop="category" label="品类" width="115" />
            <el-table-column prop="spec" label="规格" min-width="130" show-overflow-tooltip />
            <el-table-column prop="unit" label="单位" width="70" />
            <el-table-column label="参考价" width="105" align="right">
              <template #default="{ row }">¥{{ money(row.price) }}</template>
            </el-table-column>
            <el-table-column prop="safeStock" label="安全库存" width="100" align="right" />
            <el-table-column label="操作" width="130" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openSkuDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="removeSku(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="skuPage"
            :page-size="10"
            :total="skuTotal"
            layout="total, prev, pager, next"
            @current-change="loadSkus"
          />
        </el-tab-pane>

        <!-- 仓库 -->
        <el-tab-pane v-if="userStore.can('basedata:manage')" label="仓库管理" name="warehouses">
          <div class="toolbar">
            <el-input v-model="warehouseKw" placeholder="搜索编码 / 名称 / 地址 / 负责人" clearable :prefix-icon="Search" />
            <span class="spacer"></span>
            <el-button type="primary" :icon="Plus" @click="openWarehouseDialog()">新增仓库</el-button>
          </div>
          <el-table v-loading="warehouseLoading" :data="filteredWarehouses" size="large">
            <el-table-column prop="code" label="仓库编码" width="130">
              <template #default="{ row }"><span class="mono">{{ row.code }}</span></template>
            </el-table-column>
            <el-table-column prop="name" label="仓库名称" width="180" />
            <el-table-column prop="address" label="地址" min-width="240" show-overflow-tooltip />
            <el-table-column prop="manager" label="负责人" width="120" />
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <span class="tag" :class="row.status === 1 ? 'tag-done' : 'tag-warn'">
                  {{ row.status === 1 ? '启用' : '停用' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openWarehouseDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="removeWarehouse(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 库位 -->
        <el-tab-pane v-if="userStore.can('basedata:manage')" label="库位管理" name="locations">
          <div class="toolbar">
            <el-select v-if="userStore.isAdmin" v-model="locationWarehouseId" placeholder="全部仓库" @change="loadLocations" style="width: 180px">
              <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
            </el-select>
            <span class="spacer"></span>
            <el-button type="primary" :icon="Plus" @click="openLocationDialog()">新增库位</el-button>
          </div>
          <el-table v-loading="locationLoading" :data="locations" size="large">
            <el-table-column label="仓库" min-width="200" show-overflow-tooltip>
              <template #default="{ row }">{{ warehouseName(row.warehouseId) }}</template>
            </el-table-column>
            <el-table-column prop="code" label="库位编码" min-width="160" show-overflow-tooltip>
              <template #default="{ row }"><span class="mono">{{ row.code }}</span></template>
            </el-table-column>
            <el-table-column prop="zone" label="库区" width="80" />
            <el-table-column prop="type" label="类型" min-width="130" />
            <el-table-column prop="capacity" label="容量" width="90" align="right" />
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <span class="tag" :class="row.status === 1 ? 'tag-done' : 'tag-warn'">
                  {{ row.status === 1 ? '可用' : '停用' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openLocationDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="removeLocation(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 供应商 -->
        <el-tab-pane v-if="userStore.can('basedata:manage')" label="供应商" name="suppliers">
          <div class="toolbar">
            <el-input v-model="supplierKw" placeholder="搜索编码 / 名称 / 联系人 / 电话" clearable :prefix-icon="Search" />
            <span class="spacer"></span>
            <el-button type="primary" :icon="Plus" @click="openSupplierDialog()">新增供应商</el-button>
          </div>
          <el-table v-loading="supplierLoading" :data="filteredSuppliers" size="large">
            <el-table-column prop="code" label="供应商编码" width="140">
              <template #default="{ row }"><span class="mono">{{ row.code }}</span></template>
            </el-table-column>
            <el-table-column prop="name" label="供应商名称" min-width="220" show-overflow-tooltip />
            <el-table-column prop="contact" label="联系人" width="120" />
            <el-table-column prop="phone" label="联系电话" width="150" />
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openSupplierDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="removeSupplier(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 角色权限 -->
        <el-tab-pane v-if="userStore.can('role:manage')" label="角色权限" name="roles">
          <div class="toolbar">
            <span class="muted">角色决定菜单与操作权限；非超级管理员只能维护级别低于自己的角色</span>
            <span class="spacer"></span>
            <el-button type="primary" :icon="Plus" @click="openRoleDialog()">新增角色</el-button>
          </div>
          <el-table v-loading="roleLoading" :data="roles" size="large">
            <el-table-column label="角色名称" min-width="160" show-overflow-tooltip>
              <template #default="{ row }">
                <span class="role-name">{{ row.name }}</span>
                <span v-if="row.builtin === 1" class="tag tag-cancel" style="margin-left: 8px">内置</span>
              </template>
            </el-table-column>
            <el-table-column prop="code" label="角色编码" width="140">
              <template #default="{ row }"><span class="mono">{{ row.code }}</span></template>
            </el-table-column>
            <el-table-column prop="level" label="级别" width="80" align="right" />
            <el-table-column prop="description" label="说明" min-width="240" show-overflow-tooltip />
            <el-table-column label="权限" width="100">
              <template #default="{ row }">{{ permissionText(row) }}</template>
            </el-table-column>
            <el-table-column prop="userCount" label="用户数" width="90" align="right" />
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <span class="tag" :class="row.status === 1 ? 'tag-done' : 'tag-warn'">
                  {{ row.status === 1 ? '启用' : '停用' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <template v-if="canManageRole(row)">
                  <el-button link type="primary" @click="openRoleDialog(row)">编辑</el-button>
                  <el-button v-if="row.builtin !== 1" link type="danger" @click="removeRole(row)">删除</el-button>
                </template>
                <span v-else class="muted">无权限</span>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- 操作日志 -->
        <el-tab-pane v-if="userStore.can('audit:view')" label="操作日志" name="logs">
          <div class="toolbar">
            <el-input v-model="logQuery.kw" placeholder="搜索账号 / 动作 / 详情" clearable :prefix-icon="Search" @keyup.enter="searchLogs" />
            <el-select v-model="logQuery.module" placeholder="全部模块" clearable @change="searchLogs">
              <el-option v-for="m in LOG_MODULES" :key="m" :label="m" :value="m" />
            </el-select>
            <el-select v-if="userStore.isAdmin" v-model="logQuery.warehouseId" placeholder="全部仓库" clearable @change="searchLogs">
              <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
            </el-select>
            <el-button type="primary" plain @click="searchLogs">查询</el-button>
            <el-button @click="resetLogs">重置</el-button>
            <span class="spacer"></span>
            <span class="muted">共 {{ logTotal }} 条操作记录</span>
          </div>
          <el-table v-loading="logLoading" :data="logs" size="large">
            <el-table-column label="操作时间" width="170">
              <template #default="{ row }"><span class="muted">{{ dateTime(row.createdAt) }}</span></template>
            </el-table-column>
            <el-table-column label="操作人" width="170">
              <template #default="{ row }">
                <span>{{ row.realName || row.username }}</span>
                <span class="muted"> · {{ row.username }}</span>
              </template>
            </el-table-column>
            <el-table-column label="角色" width="130">
              <template #default="{ row }">
                <span class="tag" :class="roleTagClass(row.role)">{{ row.roleName || roleLabel(row.role) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="warehouseName" label="仓库" width="120" show-overflow-tooltip />
            <el-table-column label="模块" width="90">
              <template #default="{ row }"><span class="type-pill">{{ row.module }}</span></template>
            </el-table-column>
            <el-table-column prop="action" label="动作" width="140" />
            <el-table-column prop="detail" label="操作详情" min-width="260" show-overflow-tooltip />
            <el-table-column prop="ip" label="来源 IP" width="130" />
          </el-table>
          <el-pagination
            v-model:current-page="logQuery.page"
            v-model:page-size="logQuery.size"
            :total="logTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @size-change="loadLogs"
            @current-change="loadLogs"
          />
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 用户弹窗 -->
    <el-dialog v-model="userDialog" :title="userForm.id ? '编辑用户' : '新增用户'" width="520px">
      <el-form :model="userForm" label-width="96px">
        <el-form-item label="账号" required>
          <el-input v-model="userForm.username" :disabled="!!userForm.id" placeholder="登录账号" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="userForm.realName" placeholder="真实姓名" />
        </el-form-item>
        <el-form-item :label="userForm.id ? '新密码' : '密码'">
          <el-input v-model="userForm.password" type="password" show-password :placeholder="userForm.id ? '留空则不修改' : '默认 123456'" />
        </el-form-item>
        <el-form-item label="所属仓库" required>
          <el-select v-model="userForm.warehouseId" placeholder="请选择仓库" style="width: 100%">
            <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="userForm.role" style="width: 100%" placeholder="请选择角色" :disabled="userForm.originalRole === 'ADMIN'">
            <el-option v-for="r in roleSelectOptions" :key="r.code" :label="r.name" :value="r.code" :disabled="r.current" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="userForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <div class="user-tip muted">修改角色或所属仓库后，该账号需重新登录才会生效。</div>
      </el-form>
      <template #footer>
        <el-button @click="userDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingUser" @click="saveUser">保存</el-button>
      </template>
    </el-dialog>

    <!-- 商品弹窗 -->
    <el-dialog v-model="skuDialog" :title="skuForm.id ? '编辑商品' : '新增商品'" width="620px">
      <el-form :model="skuForm" label-width="96px">
        <el-row :gutter="14">
          <el-col :span="12">
            <el-form-item label="SKU 编码" required>
              <el-input v-model="skuForm.skuCode" :disabled="!!skuForm.id" placeholder="如 SKU1011" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品名称" required>
              <el-input v-model="skuForm.goodsName" placeholder="商品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品类">
              <el-input v-model="skuForm.category" placeholder="如 数码配件" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格">
              <el-input v-model="skuForm.spec" placeholder="如 白色 / 标准版" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位">
              <el-input v-model="skuForm.unit" placeholder="件 / 个 / 箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="参考价">
              <el-input-number v-model="skuForm.price" :min="0" :precision="2" :step="10" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="安全库存">
              <el-input-number v-model="skuForm.safeStock" :min="0" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="skuDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingSku" @click="saveSkuItem">保存</el-button>
      </template>
    </el-dialog>

    <!-- 仓库弹窗 -->
    <el-dialog v-model="warehouseDialog" :title="warehouseForm.id ? '编辑仓库' : '新增仓库'" width="560px">
      <el-form :model="warehouseForm" label-width="112px">
        <el-form-item label="仓库编码" required>
          <el-input v-model="warehouseForm.code" :disabled="!!warehouseForm.id" placeholder="如 WH003" />
        </el-form-item>
        <el-form-item label="仓库名称" required>
          <el-input v-model="warehouseForm.name" placeholder="如 华北三号仓" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="warehouseForm.address" placeholder="仓库详细地址" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-select
            v-model="warehouseForm.managerId"
            filterable
            clearable
            placeholder="请选择仓库负责人"
            style="width: 100%"
            no-data-text="暂无可选仓库管理员（已在其他仓库担任负责人的账号不会重复出现）"
          >
            <el-option v-for="m in managerSelectOptions" :key="m.value" :label="m.label" :value="m.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="warehouseDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingWarehouse" @click="saveWarehouseItem">保存</el-button>
      </template>
    </el-dialog>

    <!-- 库位弹窗 -->
    <el-dialog v-model="locationDialog" :title="locationForm.id ? '编辑库位' : '新增库位'" width="520px">
      <el-form :model="locationForm" label-width="96px">
        <el-form-item v-if="userStore.isAdmin" label="所属仓库" required>
          <el-select v-model="locationForm.warehouseId" placeholder="请选择仓库" style="width: 100%">
            <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="库位编码" required>
          <el-input v-model="locationForm.code" placeholder="如 A-01-03" />
        </el-form-item>
        <el-form-item label="库区" required>
          <el-input v-model="locationForm.zone" placeholder="如 A" maxlength="10" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="locationForm.type" style="width: 100%">
            <el-option label="存储区" value="存储区" />
            <el-option label="拣货区" value="拣货区" />
            <el-option label="暂存区" value="暂存区" />
          </el-select>
        </el-form-item>
        <el-form-item label="容量">
          <el-input-number v-model="locationForm.capacity" :min="0" style="width: 100%" controls-position="right" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="locationForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="locationDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingLocation" @click="saveLocationItem">保存</el-button>
      </template>
    </el-dialog>

    <!-- 供应商弹窗 -->
    <el-dialog v-model="supplierDialog" :title="supplierForm.id ? '编辑供应商' : '新增供应商'" width="560px">
      <el-form :model="supplierForm" label-width="112px">
        <el-form-item label="供应商编码" required>
          <el-input v-model="supplierForm.code" :disabled="!!supplierForm.id" placeholder="如 SUP004" />
        </el-form-item>
        <el-form-item label="供应商名称" required>
          <el-input v-model="supplierForm.name" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="supplierForm.contact" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="supplierForm.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="supplierDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingSupplier" @click="saveSupplierItem">保存</el-button>
      </template>
    </el-dialog>

    <!-- 角色弹窗 -->
    <el-dialog v-model="roleDialog" :title="roleForm.id ? '编辑角色' : '新增角色'" width="720px" top="6vh">
      <el-form :model="roleForm" label-width="96px">
        <el-row :gutter="14">
          <el-col :span="12">
            <el-form-item label="角色编码" required>
              <el-input v-model="roleForm.code" :disabled="!!roleForm.id" placeholder="如 FINANCE" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="角色名称" required>
              <el-input v-model="roleForm.name" placeholder="如 财务专员" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="角色说明">
          <el-input v-model="roleForm.description" placeholder="简要说明该角色的职责与使用范围" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="roleForm.status" :active-value="1" :inactive-value="0" :disabled="roleForm.code === 'ADMIN'" />
          <span class="muted" style="margin-left: 10px">停用后该角色下的账号将无法登录</span>
        </el-form-item>
        <el-form-item label="权限级别">
          <el-input-number v-model="roleForm.level" :min="1" :max="roleLevelMax" :disabled="roleForm.code === 'ADMIN'" />
          <span class="muted" style="margin-left: 10px">数值越大权限越高；分配用户时只能选择低于自己级别的角色</span>
        </el-form-item>
        <el-divider content-position="left">权限配置</el-divider>
        <el-alert
          v-if="roleForm.code === 'ADMIN'"
          type="info"
          :closable="false"
          show-icon
          title="超级管理员固定拥有全部权限，不可调整"
        />
        <div v-else class="perm-groups">
          <div v-for="group in permissionCatalog" :key="group.name" class="perm-group">
            <div class="perm-group-title">{{ group.name }}</div>
            <el-checkbox-group v-model="roleForm.permissions">
              <el-checkbox v-for="item in group.items" :key="item.code" :value="item.code">
                {{ item.label }}
              </el-checkbox>
            </el-checkbox-group>
          </div>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="roleDialog = false">取消</el-button>
        <el-button type="primary" :loading="savingRole" @click="saveRoleItem">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import {
  createUser, deleteLocation as apiDeleteLocation, deleteRole as apiDeleteRole, deleteSku as apiDeleteSku,
  deleteSupplier as apiDeleteSupplier, deleteUser, deleteWarehouse as apiDeleteWarehouse,
  getLocations, getOperationLogs, getPermissionCatalog, getRoleOptions, getRoles, getSkus, getSuppliers,
  getUserOptions, getUsers, getWarehouses, resetUserPassword, saveLocation, saveRole, saveSku, saveSupplier,
  saveWarehouse, updateUser
} from '@/api'
import { dateTime, money } from '@/utils/format'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const defaultTab = () => {
  if (userStore.can('user:manage')) return 'users'
  if (userStore.can('basedata:manage')) return 'skus'
  if (userStore.can('role:manage')) return 'roles'
  if (userStore.can('audit:view')) return 'logs'
  return ''
}
const activeTab = ref(defaultTab())

const ROLE_TAG = {
  ADMIN: 'tag-role-admin',
  WAREHOUSE: 'tag-role-warehouse',
  PICKER: 'tag-role-picker',
  BUYER: 'tag-role-buyer',
  SALES: 'tag-role-sales',
  VIEWER: 'tag-role-viewer'
}
const ROLE_TAG_FALLBACK = ['tag-role-alt1', 'tag-role-alt2', 'tag-role-alt3', 'tag-role-alt4']
const roleTagClass = (role) => {
  if (!role) return 'tag-cancel'
  if (ROLE_TAG[role]) return ROLE_TAG[role]
  let hash = 0
  for (let i = 0; i < role.length; i += 1) hash = (hash * 31 + role.charCodeAt(i)) % 997
  return ROLE_TAG_FALLBACK[hash % ROLE_TAG_FALLBACK.length]
}

/* ---------------- 角色与权限 ---------------- */
const roles = ref([])
const roleOptions = ref([])
const permissionCatalog = ref([])
const roleLoading = ref(false)
const roleDialog = ref(false)
const savingRole = ref(false)
const roleForm = reactive({ id: null, code: '', name: '', description: '', level: 10, status: 1, permissions: [] })
const currentRoleOption = ref(null)

const roleNameMap = computed(() => {
  const map = {}
  roleOptions.value.forEach((r) => { map[r.code] = r.name })
  roles.value.forEach((r) => { map[r.code] = r.name })
  return map
})

const roleSelectOptions = computed(() => {
  const list = roleOptions.value.map((r) => ({ ...r, current: false }))
  if (currentRoleOption.value && !list.some((r) => r.code === currentRoleOption.value.code)) {
    list.push({ ...currentRoleOption.value, current: true })
  }
  return list
})

const roleLabel = (code) => roleNameMap.value[code] || {
  ADMIN: '超级管理员',
  WAREHOUSE: '仓库管理员',
  PICKER: '拣货员',
  BUYER: '采购员',
  SALES: '销售员',
  VIEWER: '只读访客'
}[code] || code || '-'
const permissionText = (row) => (row.permissions || []).includes('*')
  ? '全部'
  : `${(row.permissions || []).length} 项`

const currentRoleLevel = computed(() => {
  const code = userStore.user?.role
  const found = roles.value.find((r) => r.code === code)
  return found ? Number(found.level || 0) : 0
})
// 非超级管理员只能维护级别低于自己的角色
const canManageRole = (row) => userStore.user?.role === 'ADMIN'
  || Number(row.level || 0) < currentRoleLevel.value
const roleLevelMax = computed(() => {
  if (roleForm.code === 'ADMIN') return 100
  if (userStore.user?.role === 'ADMIN') return 99
  return Math.max(1, currentRoleLevel.value - 1)
})

const loadRoleOptions = async () => {
  if (!userStore.can('user:manage')) return
  roleOptions.value = await getRoleOptions()
}

const loadRoles = async () => {
  if (!userStore.can('role:manage')) return
  roleLoading.value = true
  try {
    roles.value = await getRoles()
    permissionCatalog.value = await getPermissionCatalog()
  } finally {
    roleLoading.value = false
  }
}

const openRoleDialog = async (row) => {
  if (!permissionCatalog.value.length) {
    permissionCatalog.value = await getPermissionCatalog()
  }
  Object.assign(roleForm, row
    ? {
        id: row.id, code: row.code, name: row.name, description: row.description || '',
        level: row.level ?? 10, status: row.status, permissions: [...(row.permissions || [])]
      }
    : { id: null, code: '', name: '', description: '', level: 10, status: 1, permissions: [] })
  roleDialog.value = true
}

const saveRoleItem = async () => {
  if (!roleForm.name.trim()) return ElMessage.warning('请输入角色名称')
  if (!roleForm.id && !roleForm.code.trim()) return ElMessage.warning('请输入角色编码')
  savingRole.value = true
  try {
    await saveRole({
      id: roleForm.id,
      code: roleForm.code,
      name: roleForm.name,
      description: roleForm.description,
      level: roleForm.level,
      status: roleForm.status,
      permissions: roleForm.code === 'ADMIN' ? ['*'] : roleForm.permissions
    })
    ElMessage.success('角色已保存，相关账号需重新登录生效')
    roleDialog.value = false
    await loadRoles()
    await loadRoleOptions()
    if (userStore.can('user:manage')) loadUsers()
  } finally {
    savingRole.value = false
  }
}

const removeRole = async (row) => {
  await ElMessageBox.confirm(`确定删除角色「${row.name}」？`, '删除角色', {
    type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消'
  }).catch(() => Promise.reject())
  await apiDeleteRole(row.id)
  ElMessage.success('角色已删除')
  await loadRoles()
  await loadRoleOptions()
}

/* ---------------- 操作日志 ---------------- */
const LOG_MODULES = ['登录', '入库', '出库', '波次', '盘点', '结算', '系统']
const logs = ref([])
const logTotal = ref(0)
const logLoading = ref(false)
const logQuery = reactive({ page: 1, size: 10, kw: '', module: '', warehouseId: null })

const loadLogs = async () => {
  logLoading.value = true
  try {
    const data = await getOperationLogs({
      page: logQuery.page,
      size: logQuery.size,
      kw: logQuery.kw || undefined,
      module: logQuery.module || undefined,
      warehouseId: logQuery.warehouseId || undefined
    })
    logs.value = data.records || []
    logTotal.value = Number(data.total || 0)
  } finally {
    logLoading.value = false
  }
}

const searchLogs = () => {
  logQuery.page = 1
  loadLogs()
}

const resetLogs = () => {
  logQuery.kw = ''
  logQuery.module = ''
  logQuery.warehouseId = null
  logQuery.page = 1
  loadLogs()
}

/* ---------------- 用户 ---------------- */
const users = ref([])
const userKw = ref('')
const userLoading = ref(false)
const userDialog = ref(false)
const savingUser = ref(false)
const userForm = reactive({ id: null, username: '', realName: '', password: '', role: 'WAREHOUSE', originalRole: '', warehouseId: null, status: 1 })

const loadUsers = async () => {
  userLoading.value = true
  try {
    const data = await getUsers({ page: 1, size: 100, kw: userKw.value })
    users.value = data.records || []
  } finally {
    userLoading.value = false
  }
}

const openUserDialog = async (row) => {
  if (!warehouses.value.length) loadWarehouses()
  if (!roleOptions.value.length) await loadRoleOptions()
  currentRoleOption.value = row && !roleOptions.value.some((r) => r.code === row.role)
    ? { code: row.role, name: roleLabel(row.role), level: 0 }
    : null
  const fallbackRole = [...roleOptions.value]
    .sort((a, b) => (a.level ?? 0) - (b.level ?? 0))[0]?.code || 'VIEWER'
  Object.assign(userForm, row
    ? { id: row.id, username: row.username, realName: row.realName, password: '', role: row.role, originalRole: row.role, warehouseId: row.warehouseId, status: row.status }
    : { id: null, username: '', realName: '', password: '', role: fallbackRole, originalRole: '', warehouseId: null, status: 1 })
  userDialog.value = true
}

const saveUser = async () => {
  if (!userForm.username.trim()) return ElMessage.warning('请输入账号')
  if (!userForm.warehouseId) return ElMessage.warning('请选择所属仓库')
  if (!userForm.role) return ElMessage.warning('请选择角色')
  if (userForm.password && (userForm.password.length < 8 || !/[A-Za-z]/.test(userForm.password) || !/\d/.test(userForm.password))) {
    return ElMessage.warning('密码至少 8 位且须同时包含字母和数字')
  }
  savingUser.value = true
  try {
    if (userForm.id) {
      await updateUser(userForm.id, {
        username: userForm.username, realName: userForm.realName, password: userForm.password,
        role: userForm.role, warehouseId: userForm.warehouseId, status: userForm.status
      })
      ElMessage.success('用户已更新')
    } else {
      await createUser({
        username: userForm.username, realName: userForm.realName, password: userForm.password,
        role: userForm.role, warehouseId: userForm.warehouseId, status: userForm.status
      })
      ElMessage.success('用户已创建，初始密码 ' + (userForm.password || '123456'))
    }
    userDialog.value = false
    loadUsers()
  } finally {
    savingUser.value = false
  }
}

const resetPassword = async (row) => {
  await ElMessageBox.confirm(`将账号 ${row.username} 的密码重置为 123456？`, '重置密码', { type: 'warning' }).catch(() => Promise.reject())
  await resetUserPassword(row.id)
  ElMessage.success('密码已重置为 123456')
}

const removeUser = async (row) => {
  await ElMessageBox.confirm(`确定删除用户 ${row.username}？`, '删除用户', { type: 'warning' }).catch(() => Promise.reject())
  await deleteUser(row.id)
  ElMessage.success('用户已删除')
  loadUsers()
}

/* ---------------- 商品 ---------------- */
const skus = ref([])
const skuKw = ref('')
const skuPage = ref(1)
const skuTotal = ref(0)
const skuLoading = ref(false)
const skuDialog = ref(false)
const savingSku = ref(false)
const skuForm = reactive({ id: null, skuCode: '', goodsName: '', category: '', spec: '', unit: '件', price: 0, safeStock: 0, status: 1 })

const loadSkus = async () => {
  skuLoading.value = true
  try {
    const data = await getSkus({ page: skuPage.value, size: 10, kw: skuKw.value })
    skus.value = data.records || []
    skuTotal.value = Number(data.total || 0)
  } finally {
    skuLoading.value = false
  }
}

const openSkuDialog = (row) => {
  Object.assign(skuForm, row
    ? { ...row }
    : { id: null, skuCode: '', goodsName: '', category: '', spec: '', unit: '件', price: 0, safeStock: 0, status: 1 })
  skuDialog.value = true
}

const saveSkuItem = async () => {
  if (!skuForm.skuCode.trim() || !skuForm.goodsName.trim()) return ElMessage.warning('请填写 SKU 编码与商品名称')
  savingSku.value = true
  try {
    await saveSku({ ...skuForm })
    ElMessage.success('商品已保存')
    skuDialog.value = false
    loadSkus()
  } finally {
    savingSku.value = false
  }
}

const removeSku = async (row) => {
  await ElMessageBox.confirm(`确定删除商品 ${row.goodsName}？`, '删除商品', { type: 'warning' }).catch(() => Promise.reject())
  await apiDeleteSku(row.id)
  ElMessage.success('商品已删除')
  loadSkus()
}

/* ---------------- 仓库 ---------------- */
const warehouses = ref([])
const warehouseLoading = ref(false)
const warehouseKw = ref('')
const warehouseDialog = ref(false)
const savingWarehouse = ref(false)
const warehouseForm = reactive({ id: null, code: '', name: '', address: '', managerId: null, manager: '', status: 1 })
const managerOptions = ref([])

const filteredWarehouses = computed(() => {
  const kw = warehouseKw.value.trim().toLowerCase()
  if (!kw) return warehouses.value
  return warehouses.value.filter((w) =>
    [w.code, w.name, w.address, w.manager].some((v) => String(v || '').toLowerCase().includes(kw))
  )
})

const managerSelectOptions = computed(() => {
  const list = [...managerOptions.value]
  const currentId = warehouseForm.managerId
  if (currentId && !list.some((m) => m.value === currentId)) {
    const name = warehouseForm.manager || `用户 #${currentId}`
    list.unshift({ value: currentId, label: `${name}（当前负责人）` })
  }
  return list
})

const loadManagerOptions = async (currentWarehouseId) => {
  const users = await getUserOptions({ perm: 'warehouse:manage' })
  // 一个账号只能负责一个仓库：已在其他仓库担任负责人的账号不再出现
  const taken = new Set(
    warehouses.value
      .filter((w) => w.id !== currentWarehouseId && w.managerId)
      .map((w) => Number(w.managerId))
  )
  managerOptions.value = users
    .filter((u) => u.role !== 'ADMIN' && !taken.has(Number(u.id)))
    .map((u) => ({
      value: u.id,
      label: `${u.realName || u.username}（${u.username}）`
    }))
}

const loadWarehouses = async () => {
  warehouseLoading.value = true
  try {
    warehouses.value = await getWarehouses()
  } finally {
    warehouseLoading.value = false
  }
}

const openWarehouseDialog = async (row) => {
  Object.assign(warehouseForm, row
    ? { ...row }
    : { id: null, code: '', name: '', address: '', managerId: null, manager: '', status: 1 })
  managerOptions.value = []
  await loadWarehouses()
  await loadManagerOptions(row?.id ?? null)
  warehouseDialog.value = true
}

const saveWarehouseItem = async () => {
  if (!warehouseForm.code.trim() || !warehouseForm.name.trim()) return ElMessage.warning('请填写仓库编码与名称')
  savingWarehouse.value = true
  try {
    await saveWarehouse({ ...warehouseForm })
    ElMessage.success('仓库已保存')
    warehouseDialog.value = false
    loadWarehouses()
  } finally {
    savingWarehouse.value = false
  }
}

const removeWarehouse = async (row) => {
  await ElMessageBox.confirm(`确定删除仓库 ${row.name}？`, '删除仓库', { type: 'warning' }).catch(() => Promise.reject())
  await apiDeleteWarehouse(row.id)
  ElMessage.success('仓库已删除')
  loadWarehouses()
}

/* ---------------- 库位 ---------------- */
const locations = ref([])
const locationWarehouseId = ref(null)
const locationLoading = ref(false)
const locationDialog = ref(false)
const savingLocation = ref(false)
const locationForm = reactive({ id: null, warehouseId: null, code: '', zone: '', type: '存储区', capacity: 500, status: 1 })

const warehouseName = (id) => warehouses.value.find((w) => w.id === id)?.name || '-'

const loadLocations = async () => {
  if (!userStore.can('basedata:manage')) return
  locationLoading.value = true
  try {
    locations.value = await getLocations({ warehouseId: locationWarehouseId.value || undefined, includeDisabled: true })
  } finally {
    locationLoading.value = false
  }
}

const openLocationDialog = (row) => {
  if (!warehouses.value.length) loadWarehouses()
  Object.assign(locationForm, row
    ? { ...row }
    : {
        id: null,
        warehouseId: locationWarehouseId.value || userStore.user?.warehouseId,
        code: '', zone: '', type: '存储区', capacity: 500, status: 1
      })
  locationDialog.value = true
}

const saveLocationItem = async () => {
  if (userStore.isAdmin && !locationForm.warehouseId) return ElMessage.warning('请选择所属仓库')
  if (!locationForm.code.trim() || !locationForm.zone.trim()) return ElMessage.warning('请填写库位编码与库区')
  savingLocation.value = true
  try {
    await saveLocation({ ...locationForm })
    ElMessage.success('库位已保存')
    locationDialog.value = false
    loadLocations()
  } finally {
    savingLocation.value = false
  }
}

const removeLocation = async (row) => {
  await ElMessageBox.confirm(`确定删除库位 ${row.code}？`, '删除库位', { type: 'warning' }).catch(() => Promise.reject())
  await apiDeleteLocation(row.id)
  ElMessage.success('库位已删除')
  loadLocations()
}

/* ---------------- 供应商 ---------------- */
const suppliers = ref([])
const supplierLoading = ref(false)
const supplierKw = ref('')
const supplierDialog = ref(false)
const savingSupplier = ref(false)
const supplierForm = reactive({ id: null, code: '', name: '', contact: '', phone: '', status: 1 })

const filteredSuppliers = computed(() => {
  const kw = supplierKw.value.trim().toLowerCase()
  if (!kw) return suppliers.value
  return suppliers.value.filter((s) =>
    [s.code, s.name, s.contact, s.phone].some((v) => String(v || '').toLowerCase().includes(kw))
  )
})

const loadSuppliers = async () => {
  supplierLoading.value = true
  try {
    suppliers.value = await getSuppliers()
  } finally {
    supplierLoading.value = false
  }
}

const openSupplierDialog = (row) => {
  Object.assign(supplierForm, row
    ? { ...row }
    : { id: null, code: '', name: '', contact: '', phone: '', status: 1 })
  supplierDialog.value = true
}

const saveSupplierItem = async () => {
  if (!supplierForm.code.trim() || !supplierForm.name.trim()) return ElMessage.warning('请填写供应商编码与名称')
  savingSupplier.value = true
  try {
    await saveSupplier({ ...supplierForm })
    ElMessage.success('供应商已保存')
    supplierDialog.value = false
    loadSuppliers()
  } finally {
    savingSupplier.value = false
  }
}

const removeSupplier = async (row) => {
  await ElMessageBox.confirm(`确定删除供应商 ${row.name}？`, '删除供应商', { type: 'warning' }).catch(() => Promise.reject())
  await apiDeleteSupplier(row.id)
  ElMessage.success('供应商已删除')
  loadSuppliers()
}

onMounted(async () => {
  if (userStore.can('user:manage')) {
    loadRoleOptions()
    loadUsers()
  }
  if (userStore.can('basedata:manage')) {
    loadSkus()
    loadSuppliers()
  }
  if (userStore.can('user:manage') || userStore.can('basedata:manage') || userStore.can('audit:view')) {
    await loadWarehouses()
  }
  if (userStore.can('basedata:manage')) {
    if (userStore.isAdmin) {
      // 跟随顶部仓库切换，未选具体仓库时显示全部仓库
      locationWarehouseId.value = userStore.scopeWarehouseId || null
    }
    loadLocations()
  }
  if (userStore.can('role:manage')) {
    loadRoles()
  }
  if (userStore.can('audit:view')) {
    loadLogs()
  }
})
</script>

<style scoped>
.toolbar .el-input {
  width: 300px;
}

.tag {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 12px;
}

.type-pill {
  background: #f4f6fb;
  color: #475467;
  border-radius: 6px;
  padding: 3px 9px;
  font-size: 12px;
}

.user-tip {
  margin: -6px 0 4px 96px;
  font-size: 12px;
  line-height: 1.6;
}

.role-name {
  font-weight: 650;
}

.perm-groups {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 14px;
}

.perm-group {
  border: 1px solid var(--line);
  border-radius: 10px;
  padding: 12px 14px;
  background: #fbfcfe;
}

.perm-group-title {
  font-size: 13px;
  font-weight: 700;
  color: var(--ink);
  margin-bottom: 8px;
}

.perm-group :deep(.el-checkbox) {
  width: 100%;
  margin-right: 0;
  height: 28px;
}
</style>
