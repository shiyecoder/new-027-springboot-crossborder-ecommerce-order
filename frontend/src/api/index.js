import request from './request'

/* ---------------- 认证与账号 ---------------- */
export const login = (data) => request.post('/auth/login', data)
export const logout = () => request.post('/auth/logout')
export const getProfile = () => request.get('/auth/profile')
export const updateProfile = (data) => request.put('/auth/profile', data)
export const changePassword = (data) => request.put('/auth/password', data)
export const getMenus = () => request.get('/auth/menus')
export const getDict = (type) => request.get(`/dict/${type}`)
export const getNotices = () => request.get('/notice/list')
export const uploadFile = (file, bizType = 'common') => {
  const form = new FormData()
  form.append('file', file)
  form.append('bizType', bizType)
  return request.post('/file/upload', form, { headers: { 'Content-Type': 'multipart/form-data' } })
}

/* ---------------- 店铺 ---------------- */
export const getShops = (params) => request.get('/shop/list', { params })
export const bindShop = (data) => request.post('/shop/bind', data)
export const reauthShop = (id) => request.put(`/shop/${id}/auth`)
export const updateShop = (id, data) => request.put(`/shop/${id}`, data)

/* ---------------- 订单 ---------------- */
export const getOrders = (params) => request.get('/order/list', { params })
export const getOrder = (id) => request.get(`/order/${id}`)
export const syncOrders = (data) => request.post('/order/sync', data)
export const shipOrder = (id, data) => request.put(`/order/${id}/ship`, data)
export const completeOrder = (id) => request.put(`/order/${id}/complete`)

/* ---------------- 报关 ---------------- */
export const getDeclarations = (params) => request.get('/declaration/list', { params })
export const getDeclaration = (id) => request.get(`/declaration/${id}`)
export const createDeclaration = (orderIds) => request.post('/declaration', { orderIds })
export const auditDeclaration = (id, data) => request.put(`/declaration/${id}/audit`, data)
export const exportDeclarations = (params) => request.get('/declaration/export', { params })

/* ---------------- 物流 ---------------- */
export const getLogistics = (params) => request.get('/logistics/list', { params })
export const createLogistics = (data) => request.post('/logistics', data)
export const getTracks = (id) => request.get(`/logistics/${id}/tracks`)

/* ---------------- 工单 ---------------- */
export const getTickets = (params) => request.get('/ticket/list', { params })
export const createTicket = (data) => request.post('/ticket', data)
export const handleTicket = (id, data) => request.put(`/ticket/${id}/handle`, data)

/* ---------------- 品名库 ---------------- */
export const getGoodsList = (params) => request.get('/goods/list', { params })
export const getAllGoods = () => request.get('/goods/all')
export const saveGoods = (data) => request.post('/goods', data)
export const updateGoods = (id, data) => request.put(`/goods/${id}`, data)

/* ---------------- 财务 ---------------- */
export const getRates = (params) => request.get('/finance/rates', { params })
export const saveRate = (data) => request.post('/finance/rates', data)
export const getSettlements = (params) => request.get('/finance/settlements', { params })
export const checkSettlement = (id) => request.put(`/finance/settlements/${id}/check`)
export const getProfit = (params) => request.get('/stat/profit', { params })

/* ---------------- 统计 ---------------- */
export const getDashboard = () => request.get('/stat/dashboard')
export const getOperatorStat = () => request.get('/stat/operator')
export const getServiceStat = () => request.get('/stat/service')
export const getDeclarantStat = () => request.get('/stat/declarant')
export const getFinanceStat = () => request.get('/stat/finance')

/* ---------------- 后台管理 ---------------- */
export const getUsers = (params) => request.get('/admin/users', { params })
export const saveUser = (data) => request.post('/admin/users', data)
export const updateUser = (id, data) => request.put(`/admin/users/${id}`, data)
export const resetUserPwd = (id) => request.put(`/admin/users/${id}/reset`)
export const getRoles = () => request.get('/admin/roles')
export const assignMenus = (id, menuIds) => request.put(`/admin/roles/${id}/menus`, { menuIds })
export const getMenuTree = () => request.get('/admin/menus/tree')
export const getMenusRaw = () => request.get('/admin/menus')
export const getNoticesAdmin = (params) => request.get('/admin/notices', { params })
export const saveNotice = (data) => request.post('/admin/notices', data)
export const updateNotice = (id, data) => request.put(`/admin/notices/${id}`, data)
export const getLogs = (params) => request.get('/admin/logs', { params })
