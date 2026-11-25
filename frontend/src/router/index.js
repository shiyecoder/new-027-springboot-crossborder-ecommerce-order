import { createRouter, createWebHistory } from 'vue-router'
import { state, homePath, loadMenus } from '@/store/user'

/**
 * 路由按角色分区，路径与后端 sys_menu.path 完全一致；
 * 侧栏由后端按角色下发，这里只做兜底与权限拦截。
 */
const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: () => import('@/views/Login.vue'), meta: { public: true } },
  { path: '/account', component: () => import('@/views/Account.vue'), meta: { any: true } },

  /* ---------------- 平台管理员 ---------------- */
  {
    path: '/admin',
    component: () => import('@/layouts/AppLayout.vue'),
    meta: { role: 'ADMIN' },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { fit: true } },
      { path: 'shops', component: () => import('@/views/admin/Shops.vue') },
      { path: 'orders', component: () => import('@/views/admin/Orders.vue') },
      { path: 'logistics', component: () => import('@/views/admin/Logistics.vue') },
      { path: 'declarations', component: () => import('@/views/admin/Declarations.vue') },
      { path: 'goods', component: () => import('@/views/admin/Goods.vue') },
      { path: 'tickets', component: () => import('@/views/admin/Tickets.vue') },
      { path: 'rates', component: () => import('@/views/admin/Rates.vue') },
      { path: 'settlements', component: () => import('@/views/admin/Settlements.vue') },
      { path: 'profit', component: () => import('@/views/admin/Profit.vue') },
      { path: 'users', component: () => import('@/views/admin/Users.vue') },
      { path: 'roles', component: () => import('@/views/admin/Roles.vue') },
      { path: 'menus', component: () => import('@/views/admin/Menus.vue') },
      { path: 'notices', component: () => import('@/views/admin/Notices.vue') },
      { path: 'logs', component: () => import('@/views/admin/Logs.vue') }
    ]
  },

  /* ---------------- 运营 ---------------- */
  {
    path: '/operator',
    component: () => import('@/layouts/AppLayout.vue'),
    meta: { role: 'OPERATOR' },
    children: [
      { path: '', redirect: '/operator/board' },
      { path: 'board', component: () => import('@/views/operator/Board.vue'), meta: { fit: true } },
      { path: 'shops', component: () => import('@/views/operator/Shops.vue') },
      { path: 'orders', component: () => import('@/views/operator/Orders.vue') },
      { path: 'sync', component: () => import('@/views/operator/Sync.vue') },
      { path: 'goods', component: () => import('@/views/operator/Goods.vue') }
    ]
  },

  /* ---------------- 客服 ---------------- */
  {
    path: '/service',
    component: () => import('@/layouts/AppLayout.vue'),
    meta: { role: 'SERVICE' },
    children: [
      { path: '', redirect: '/service/board' },
      { path: 'board', component: () => import('@/views/service/Board.vue'), meta: { fit: true } },
      { path: 'tickets', component: () => import('@/views/service/Tickets.vue') },
      { path: 'refunds', component: () => import('@/views/service/Refunds.vue') },
      { path: 'disputes', component: () => import('@/views/service/Disputes.vue') },
      { path: 'orders', component: () => import('@/views/service/Orders.vue') }
    ]
  },

  /* ---------------- 报关员 ---------------- */
  {
    path: '/declarant',
    component: () => import('@/layouts/AppLayout.vue'),
    meta: { role: 'DECLARANT' },
    children: [
      { path: '', redirect: '/declarant/board' },
      { path: 'board', component: () => import('@/views/declarant/Board.vue'), meta: { fit: true } },
      { path: 'pending', component: () => import('@/views/declarant/Pending.vue') },
      { path: 'list', component: () => import('@/views/declarant/List.vue') },
      { path: 'goods', component: () => import('@/views/declarant/Goods.vue') }
    ]
  },

  /* ---------------- 财务 ---------------- */
  {
    path: '/finance',
    component: () => import('@/layouts/AppLayout.vue'),
    meta: { role: 'FINANCE' },
    children: [
      { path: '', redirect: '/finance/board' },
      { path: 'board', component: () => import('@/views/finance/Board.vue'), meta: { fit: true } },
      { path: 'rates', component: () => import('@/views/finance/Rates.vue') },
      { path: 'profit', component: () => import('@/views/finance/Profit.vue') },
      { path: 'settlements', component: () => import('@/views/finance/Settlements.vue') }
    ]
  },

  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({ history: createWebHistory(), routes })

/** 全局守卫：未登录跳登录页，角色不符跳自己的首页 */
router.beforeEach(async (to) => {
  if (to.meta.public) return true
  if (!state.token) return '/login'
  const role = state.userInfo && state.userInfo.roleCode
  if (!state.loaded) {
    try {
      await loadMenus()
      state.loaded = true
    } catch (e) {
      return '/login'
    }
  }
  if (to.meta.role && to.meta.role !== role && !to.meta.any) {
    return homePath(role)
  }
  return true
})

export default router
