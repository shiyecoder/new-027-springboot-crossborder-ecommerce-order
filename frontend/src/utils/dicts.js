/**
 * 下拉选项常量
 * 与后端 /api/dict/{type} 返回一致，前端缓存一份避免每次进页面都请求
 */
export const PLATFORM_OPTIONS = [
  { label: 'Amazon', value: 'Amazon' },
  { label: 'Shopee', value: 'Shopee' },
  { label: 'TikTok', value: 'TikTok' }
]

export const COUNTRY_OPTIONS = [
  { label: '美国', value: '美国' },
  { label: '英国', value: '英国' },
  { label: '德国', value: '德国' },
  { label: '日本', value: '日本' },
  { label: '新加坡', value: '新加坡' },
  { label: '马来西亚', value: '马来西亚' },
  { label: '巴西', value: '巴西' }
]

export const ORDER_STATUS_OPTIONS = [
  { label: '待处理', value: 0 },
  { label: '已发货', value: 1 },
  { label: '已签收', value: 2 },
  { label: '退款中', value: 3 },
  { label: '已退款', value: 4 }
]

export const DECL_STATUS_OPTIONS = [
  { label: '待审', value: 0 },
  { label: '已通过', value: 1 },
  { label: '已驳回', value: 2 }
]

export const TICKET_TYPE_OPTIONS = [
  { label: '咨询', value: 1 },
  { label: '退款', value: 2 },
  { label: '纠纷', value: 3 },
  { label: '物流异常', value: 4 }
]

export const TICKET_STATUS_OPTIONS = [
  { label: '待处理', value: 0 },
  { label: '处理中', value: 1 },
  { label: '已关闭', value: 2 }
]

export const AUTH_STATUS_OPTIONS = [
  { label: '未授权', value: 0 },
  { label: '已授权', value: 1 },
  { label: '已过期', value: 2 }
]

export const SETTLE_STATUS_OPTIONS = [
  { label: '待核对', value: 0 },
  { label: '已对平', value: 1 },
  { label: '有差异', value: 2 }
]

export const ROLE_OPTIONS = [
  { label: '平台管理员', value: 'ADMIN' },
  { label: '运营', value: 'OPERATOR' },
  { label: '客服', value: 'SERVICE' },
  { label: '报关员', value: 'DECLARANT' },
  { label: '财务', value: 'FINANCE' }
]

export const CARRIER_OPTIONS = [
  { label: '顺丰国际', value: '顺丰国际' },
  { label: '云途物流', value: '云途物流' },
  { label: 'DHL Express', value: 'DHL Express' },
  { label: '燕文物流', value: '燕文物流' },
  { label: '4PX 递四方', value: '4PX 递四方' }
]

export const CATEGORY_OPTIONS = [
  '母婴服饰', '母婴用品', '家纺', '消费电子', '玩具', '家居', '箱包',
  '童装', '美妆工具', '宠物用品', '户外出行'
].map((c) => ({ label: c, value: c }))

export const CURRENCY_OPTIONS = ['USD', 'GBP', 'EUR', 'JPY', 'SGD', 'MYR', 'BRL'].map((c) => ({
  label: c,
  value: c
}))

export const NOTICE_STATUS_OPTIONS = [
  { label: '草稿', value: 0 },
  { label: '已发布', value: 1 },
  { label: '已下线', value: 2 }
]
