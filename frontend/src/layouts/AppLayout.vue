<template>
  <div class="app">
    <aside class="side" :style="{ background: theme.bg }">
      <div class="brand">
        <span class="dot">{{ theme.mark }}</span>
        <span class="t">{{ theme.title }}</span>
      </div>

      <nav class="nav">
        <template v-for="group in groups" :key="group.label">
          <div class="grp">{{ group.label }}</div>
          <router-link
            v-for="item in group.items"
            :key="item.path"
            :to="item.path"
            class="item"
            :class="{ on: route.path === item.path }"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.name }}</span>
            <span v-if="item.badge" class="badge">{{ item.badge }}</span>
          </router-link>
        </template>
      </nav>

      <div class="navfoot">
        <router-link to="/account" class="item" :class="{ on: route.path === '/account' }">
          <el-icon><User /></el-icon><span>个人信息</span>
        </router-link>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <div class="crumb">
          <span class="muted">{{ currentGroup }} /</span>
          <b>{{ currentName }}</b>
        </div>
        <div class="right">
          <el-popover placement="bottom-end" :width="320" trigger="click">
            <template #reference>
              <div class="bell"><el-icon><Bell /></el-icon><i v-if="notices.length" /></div>
            </template>
            <div class="notice-title">公告</div>
            <div v-if="!notices.length" class="muted" style="padding: 8px 0">暂无公告</div>
            <div v-for="n in notices" :key="n.id" class="notice-item">
              <div class="nt">{{ n.title }}</div>
              <div class="muted">{{ n.content }}</div>
              <div class="muted" style="margin-top: 2px">{{ formatTime(n.publishAt) }}</div>
            </div>
          </el-popover>
          <el-tag size="small" effect="plain">{{ roleName }}</el-tag>
          <el-avatar :size="30" :src="avatar">
            {{ (state.userInfo && state.userInfo.realName ? state.userInfo.realName[0] : '用') }}
          </el-avatar>
          <span class="name">{{ (state.userInfo && state.userInfo.realName) || '' }}</span>
          <el-button link size="small" @click="onLogout">退出</el-button>
        </div>
      </header>

      <section class="content" :class="{ fit: route.meta.fit }">
        <router-view />
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  User, Bell, Grid, Shop, Document, Van, Stamp, PriceTag, ChatDotRound,
  Money, Tickets, Postcard, Menu as MenuIcon, Notification, Clock, Refresh, TrendCharts
} from '@element-plus/icons-vue'
import { state, clearSession } from '@/store/user'
import { ROLE_LABEL, ROLE_THEME, formatTime } from '@/utils/format'
import * as api from '@/api'

const route = useRoute()
const router = useRouter()
const notices = ref([])

const role = computed(() => (state.userInfo && state.userInfo.roleCode) || 'OPERATOR')
const theme = computed(() => ROLE_THEME[role.value] || ROLE_THEME.OPERATOR)
const roleName = computed(() => ROLE_LABEL[role.value] || '用户')
const avatar = computed(() => (state.userInfo && state.userInfo.avatar) || undefined)

/** 后端 icon 标识 → Element Plus 图标 */
const ICONS = {
  dashboard: Grid,
  shop: Shop,
  order: Document,
  logistics: Van,
  customs: Stamp,
  goods: PriceTag,
  ticket: ChatDotRound,
  rate: Money,
  settlement: Tickets,
  profit: TrendCharts,
  user: User,
  role: Postcard,
  menu: MenuIcon,
  notice: Notification,
  log: Clock,
  sync: Refresh
}

/**
 * 「菜单管理」既不在侧栏出现，也不进入角色分配树（硬性要求 12）。
 * 页面本身保留，管理员可直接访问 /admin/menus 维护菜单结构。
 */
const HIDDEN = ['/admin/menus']

const groups = computed(() => {
  const menus = state.menus || []
  const result = []
  const singles = []
  menus.forEach((m) => {
    if (HIDDEN.includes(m.path)) return
    const kids = (m.children || []).filter((c) => c.path && !HIDDEN.includes(c.path))
    if (kids.length) {
      result.push({
        label: m.name,
        items: kids.map((c) => ({ name: c.name, path: c.path, icon: ICONS[c.icon] || Grid }))
      })
    } else if (m.path) {
      singles.push({ name: m.name, path: m.path, icon: ICONS[m.icon] || Grid })
    }
  })
  if (singles.length) result.unshift({ label: '工作台', items: singles })
  return result.length ? result : fallback()
})

function fallback() {
  const map = {
    ADMIN: [{ label: '工作台', items: [{ name: '平台总览', path: '/admin/dashboard', icon: Grid }] }],
    OPERATOR: [{ label: '工作台', items: [{ name: '运营看板', path: '/operator/board', icon: Grid }] }],
    SERVICE: [{ label: '工作台', items: [{ name: '客服工作台', path: '/service/board', icon: Grid }] }],
    DECLARANT: [{ label: '工作台', items: [{ name: '报关工作台', path: '/declarant/board', icon: Grid }] }],
    FINANCE: [{ label: '工作台', items: [{ name: '财务看板', path: '/finance/board', icon: Grid }] }]
  }
  return map[role.value] || map.OPERATOR
}

const currentName = computed(() => {
  for (const g of groups.value) {
    const hit = g.items.find((i) => i.path === route.path)
    if (hit) return hit.name
  }
  return route.path === '/account' ? '个人信息' : '工作台'
})
const currentGroup = computed(() => {
  if (route.path === '/account') return '账号'
  for (const g of groups.value) {
    if (g.items.some((i) => i.path === route.path)) return g.label
  }
  return '工作台'
})

async function onLogout() {
  try {
    await ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' })
    try {
      await api.logout()
    } catch (e) {
      /* 退出接口失败不影响本地清理 */
    }
    clearSession()
    router.push('/login')
  } catch (e) {
    /* 取消 */
  }
}

onMounted(async () => {
  try {
    notices.value = (await api.getNotices()) || []
  } catch (e) {
    notices.value = []
  }
})
</script>

<style scoped>
.app { display: flex; height: 100vh; overflow: hidden; }

.side { width: 216px; flex: 0 0 216px; display: flex; flex-direction: column; color: #fff; }
.brand {
  height: 56px; display: flex; align-items: center; gap: 10px; padding: 0 14px;
  border-bottom: 1px solid rgba(255, 255, 255, .07); white-space: nowrap; overflow: hidden;
}
.brand .dot {
  width: 30px; height: 30px; flex: 0 0 30px; border-radius: 8px; background: var(--c-accent);
  display: grid; place-items: center; font-size: 14px; font-weight: 700;
}
.brand .t { font-size: 14.5px; font-weight: 600; }

.nav { flex: 1; overflow-y: auto; padding: 6px 0 12px; }
.nav::-webkit-scrollbar { width: 6px; }
.nav::-webkit-scrollbar-thumb { background: rgba(255, 255, 255, .12); border-radius: 3px; }
.grp { font-size: 11px; color: rgba(255, 255, 255, .42); padding: 14px 20px 6px; letter-spacing: .4px; }
.item {
  display: flex; align-items: center; gap: 9px; height: 38px; margin: 1px 8px; padding: 0 12px;
  border-radius: 6px; font-size: 13.5px; color: rgba(255, 255, 255, .78); text-decoration: none;
}
.item:hover { background: rgba(255, 255, 255, .08); color: #fff; }
.item.on {
  background: rgba(255, 255, 255, .14); color: #fff; font-weight: 500;
  box-shadow: inset 3px 0 0 var(--c-accent);
}
.item .el-icon { font-size: 16px; opacity: .92; }
.badge {
  margin-left: auto; font-size: 11px; background: var(--c-accent); color: #fff;
  border-radius: 8px; padding: 0 6px; line-height: 16px;
}

.navfoot { padding: 8px; border-top: 1px solid rgba(255, 255, 255, .07); }

.main { flex: 1; display: flex; flex-direction: column; min-width: 0; }
.topbar {
  height: 56px; flex: 0 0 56px; background: #fff; border-bottom: 1px solid var(--c-line);
  display: flex; align-items: center; justify-content: space-between; padding: 0 20px;
}
.crumb { font-size: 13px; color: var(--c-text-2); }
.crumb b { color: var(--c-text); font-weight: 500; }
.right { display: flex; align-items: center; gap: 12px; }
.right .name { font-size: 13px; }
.bell { position: relative; cursor: pointer; color: var(--c-text-2); display: flex; }
.bell i {
  position: absolute; top: -1px; right: -1px; width: 6px; height: 6px;
  background: var(--c-danger); border-radius: 50%;
}
.notice-title { font-weight: 600; margin-bottom: 8px; }
.notice-item { padding: 8px 0; border-top: 1px solid var(--c-line); }
.notice-item .nt { font-size: 13px; font-weight: 500; margin-bottom: 2px; }

.content { flex: 1; overflow-y: auto; padding: 20px; }
.content.fit { overflow: hidden; display: flex; flex-direction: column; }
</style>
