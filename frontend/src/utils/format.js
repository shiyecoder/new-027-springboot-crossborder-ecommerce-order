/**
 * 全局时间 / 金额格式化 + 业务状态字典
 * 全系统统一调用，禁止在模板里手写 slice 或 toLocaleString（规范第 9 条）
 */

function pad(n) {
  return n < 10 ? '0' + n : '' + n
}

/**
 * @param {string|number|Date} value 后端统一返回 yyyy-MM-dd HH:mm:ss
 * @param {string} pattern 支持 YYYY MM DD HH mm ss
 */
export function formatTime(value, pattern = 'YYYY-MM-DD HH:mm:ss') {
  if (!value) return '—'
  let d
  if (value instanceof Date) {
    d = value
  } else if (typeof value === 'number') {
    d = new Date(value)
  } else {
    d = new Date(String(value).replace(/-/g, '/').replace('T', ' ').slice(0, 19))
  }
  if (isNaN(d.getTime())) return String(value)
  return pattern
    .replace('YYYY', d.getFullYear())
    .replace('MM', pad(d.getMonth() + 1))
    .replace('DD', pad(d.getDate()))
    .replace('HH', pad(d.getHours()))
    .replace('mm', pad(d.getMinutes()))
    .replace('ss', pad(d.getSeconds()))
}

export function formatDate(value) {
  return formatTime(value, 'YYYY-MM-DD')
}

export function formatMinute(value) {
  return formatTime(value, 'MM-DD HH:mm')
}

/** 金额：千分位 + 两位小数 */
export function money(value) {
  if (value === null || value === undefined || value === '') return '—'
  const n = Number(value)
  if (isNaN(n)) return String(value)
  return n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

/** 金额简写：超过 1 万显示万元 */
export function moneyShort(value) {
  const n = Number(value || 0)
  if (Math.abs(n) >= 10000) return (n / 10000).toFixed(1) + ' 万'
  return money(n)
}

/** 图库路径：后端只存 /uploads/** 相对路径，本地开发走 vite 代理 */
export function imageUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return path
}

/* ---------------- 状态字典（与后端枚举一一对应） ---------------- */

export const ORDER_STATUS = {
  0: { text: '待处理', type: 'info' },
  1: { text: '已发货', type: 'primary' },
  2: { text: '已签收', type: 'success' },
  3: { text: '退款中', type: 'warning' },
  4: { text: '已退款', type: 'danger' }
}

export const DECL_STATUS = {
  0: { text: '待审', type: 'warning' },
  1: { text: '已通过', type: 'success' },
  2: { text: '已驳回', type: 'danger' }
}

export const TICKET_TYPE = {
  1: { text: '咨询', type: 'info' },
  2: { text: '退款', type: 'warning' },
  3: { text: '纠纷', type: 'danger' },
  4: { text: '物流异常', type: 'primary' }
}

export const TICKET_STATUS = {
  0: { text: '待处理', type: 'warning' },
  1: { text: '处理中', type: 'primary' },
  2: { text: '已关闭', type: 'info' }
}

export const AUTH_STATUS = {
  0: { text: '未授权', type: 'info' },
  1: { text: '已授权', type: 'success' },
  2: { text: '已过期', type: 'warning' }
}

export const SETTLE_STATUS = {
  0: { text: '待核对', type: 'info' },
  1: { text: '已对平', type: 'success' },
  2: { text: '有差异', type: 'danger' }
}

export const ROLE_LABEL = {
  ADMIN: '平台管理员',
  OPERATOR: '运营',
  SERVICE: '客服',
  DECLARANT: '报关员',
  FINANCE: '财务'
}

export const ROLE_THEME = {
  ADMIN: { bg: '#0E3A66', mark: '管', title: '跨境通 · 平台管理' },
  OPERATOR: { bg: '#123E4A', mark: '运', title: '跨境通 · 运营工作台' },
  SERVICE: { bg: '#3A2A46', mark: '服', title: '跨境通 · 客服中心' },
  DECLARANT: { bg: '#3C2E1E', mark: '关', title: '跨境通 · 报关中心' },
  FINANCE: { bg: '#1E3A2C', mark: '财', title: '跨境通 · 财务中心' }
}

export function dictText(dict, key) {
  return dict[key] ? dict[key].text : '—'
}

export function dictType(dict, key) {
  return dict[key] ? dict[key].type : 'info'
}
