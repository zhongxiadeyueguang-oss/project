import request from './request'

/* ---------------- 认证 ---------------- */
export const login = (data) => request.post('/auth/login', data)
export const logout = () => request.post('/auth/logout')
export const getProfile = () => request.get('/auth/profile')
export const changePassword = (data) => request.post('/auth/password', data)

/* ---------------- 看板 ---------------- */
export const getOverview = (params) => request.get('/dashboard/overview', { params })
export const getTrend = (params) => request.get('/dashboard/trend', { params })

/* ---------------- 入库 ---------------- */
export const getInboundOrders = (params) => request.get('/inbound/orders', { params })
export const getInboundDetail = (id) => request.get(`/inbound/orders/${id}`)
export const createInbound = (data) => request.post('/inbound/orders', data)
export const confirmInbound = (id) => request.post(`/inbound/orders/${id}/confirm`)
export const cancelInbound = (id) => request.post(`/inbound/orders/${id}/cancel`)

/* ---------------- 出库 ---------------- */
export const getOutboundOrders = (params) => request.get('/outbound/orders', { params })
export const getOutboundDetail = (id) => request.get(`/outbound/orders/${id}`)
export const getCustomers = (params) => request.get('/outbound/customers', { params })
export const createOutbound = (data) => request.post('/outbound/orders', data)
export const cancelOutbound = (id) => request.post(`/outbound/orders/${id}/cancel`)
export const revokeOutbound = (id) => request.post(`/outbound/orders/${id}/revoke`)
export const batchCancelOutbound = (ids) => request.post('/outbound/orders/batch-cancel', { ids })
export const shipOutbound = (id) => request.post(`/outbound/orders/${id}/ship`)
export const getWaves = (params) => request.get('/outbound/waves', { params })
export const getWaveDetail = (id) => request.get(`/outbound/waves/${id}`)
export const assignWave = (data) => request.post('/outbound/waves/assign', data)
export const reassignWave = (id, pickerId) => request.post(`/outbound/waves/${id}/reassign`, { pickerId })
export const cancelWave = (id) => request.post(`/outbound/waves/${id}/cancel`)
export const pickWave = (data) => request.post('/outbound/waves/pick', data)

/* ---------------- 库存 ---------------- */
export const getInventory = (params) => request.get('/inventory', { params })
export const getInventorySummary = (params) => request.get('/inventory/summary', { params })
export const getInventoryFlows = (params) => request.get('/inventory/flows', { params })
export const getWarningCount = (params) => request.get('/inventory/warning-count', { params })
export const getBatches = (params) => request.get('/inventory/batches', { params })
export const getLocationMap = (params) => request.get('/inventory/locations', { params })
export const getLocationStock = (id) => request.get(`/inventory/locations/${id}/stock`)
export const getCategories = () => request.get('/inventory/categories')

/* ---------------- 盘点 ---------------- */
export const getStocktakes = (params) => request.get('/stocktake', { params })
export const getStocktakePlan = (planNo) => request.get(`/stocktake/plans/${planNo}`)
export const createStocktake = (data) => request.post('/stocktake/plans', data)
export const submitStocktake = (data) => request.post('/stocktake/submit', data)
export const cancelStocktakePlan = (planNo) => request.post(`/stocktake/plans/${planNo}/cancel`)

/* ---------------- 结算 ---------------- */
export const getSettlements = (params) => request.get('/settlement', { params })
export const getSettlementSummary = (params) => request.get('/settlement/summary', { params })
export const settleOrder = (id) => request.post(`/settlement/${id}/settle`)

/* ---------------- 基础数据 ---------------- */
export const getWarehouses = () => request.get('/base/warehouses')
export const saveWarehouse = (data) => request.post('/base/warehouses', data)
export const deleteWarehouse = (id) => request.delete(`/base/warehouses/${id}`)
export const getLocations = (params) => request.get('/base/locations', { params })
export const saveLocation = (data) => request.post('/base/locations', data)
export const deleteLocation = (id) => request.delete(`/base/locations/${id}`)
export const getSkus = (params) => request.get('/base/skus', { params })
export const getAllSkus = () => request.get('/base/skus/all')
export const saveSku = (data) => request.post('/base/skus', data)
export const deleteSku = (id) => request.delete(`/base/skus/${id}`)
export const getSuppliers = () => request.get('/base/suppliers')
export const saveSupplier = (data) => request.post('/base/suppliers', data)
export const deleteSupplier = (id) => request.delete(`/base/suppliers/${id}`)

/* ---------------- 用户 ---------------- */
export const getUsers = (params) => request.get('/users', { params })
export const getUserOptions = (params) => request.get('/users/options', { params })
export const createUser = (data) => request.post('/users', data)
export const updateUser = (id, data) => request.put(`/users/${id}`, data)
export const resetUserPassword = (id) => request.post(`/users/${id}/reset-password`)
export const deleteUser = (id) => request.delete(`/users/${id}`)

/* ---------------- 角色与权限 ---------------- */
export const getRoles = () => request.get('/roles')
export const getRoleOptions = () => request.get('/roles/options')
export const getPermissionCatalog = () => request.get('/roles/permissions')
export const saveRole = (data) => request.post('/roles', data)
export const deleteRole = (id) => request.delete(`/roles/${id}`)

/* ---------------- 审计日志 ---------------- */
export const getOperationLogs = (params) => request.get('/logs', { params })
