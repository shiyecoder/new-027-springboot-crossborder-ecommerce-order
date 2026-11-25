<template>
  <CrudPage
    ref="page"
    title="订单管理"
    subtitle="多平台订单归一化后的统一视图，按国家、状态、店铺筛选"
    :fetch="api.getOrders"
    :filters="filters"
    :columns="columns"
    action-width="140"
  >
    <template #actions="{ row, reload }">
      <el-button link type="primary" @click="openDetail(row)">详情</el-button>
      <el-button v-if="row.status === 0" link type="primary" @click="genDecl(row, reload)">生成报关</el-button>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" title="订单详情" width="760px">
    <div v-if="detail.order" class="detail">
      <div class="row">
        <el-image :src="detail.order.coverImage" fit="cover" class="cover" :preview-src-list="[detail.order.coverImage]" preview-teleported />
        <div class="kv">
          <div><span>统一单号</span><b>{{ detail.order.platformOrderNo }}</b></div>
          <div><span>店铺</span><b>{{ detail.shop ? detail.shop.shopName : '—' }}</b></div>
          <div><span>买家</span><b>{{ detail.order.buyerName }}</b></div>
          <div><span>金额</span><b>{{ detail.order.currency }} {{ money(detail.order.amount) }}</b></div>
          <div><span>状态</span><b>{{ dictText(ORDER_STATUS, detail.order.status) }}</b></div>
          <div><span>下单</span><b>{{ formatTime(detail.order.createTime) }}</b></div>
        </div>
      </div>
      <el-divider content-position="left">商品明细</el-divider>
      <el-table :data="items" size="small">
        <el-table-column prop="name" label="商品" min-width="200" />
        <el-table-column prop="qty" label="数量" width="80" align="center" />
        <el-table-column prop="price" label="单价" width="120" align="right">
          <template #default="{ row }">{{ money(row.price) }}</template>
        </el-table-column>
      </el-table>
      <el-divider content-position="left">流转状态</el-divider>
      <div class="flow">
        <div :class="['step', detail.declaration && detail.declaration.status === 1 ? 'ok' : '']">
          报关审核{{ detail.declaration ? '（' + dictText(DECL_STATUS, detail.declaration.status) + '）' : '（未生成）' }}
        </div>
        <div :class="['step', detail.order.status >= 1 ? 'ok' : '']">
          发货{{ detail.logistics ? ' · ' + detail.logistics.trackingNo : '' }}
        </div>
        <div :class="['step', detail.order.status === 2 ? 'ok' : '']">签收</div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import { ORDER_STATUS, DECL_STATUS, formatTime, money, dictText } from '@/utils/format'
import { COUNTRY_OPTIONS, ORDER_STATUS_OPTIONS } from '@/utils/dicts'

const page = ref(null)
const dlg = reactive({ visible: false })
const detail = ref({})

const filters = [
  { key: 'country', label: '目的国', type: 'select', options: COUNTRY_OPTIONS },
  { key: 'status', label: '订单状态', type: 'select', options: ORDER_STATUS_OPTIONS },
  { key: 'keyword', label: '订单号 / 买家', type: 'input', placeholder: '输入后回车' }
]

const columns = [
  { prop: 'platformOrderNo', label: '统一单号', minWidth: 170 },
  { prop: 'shopName', label: '店铺', minWidth: 140 },
  { prop: 'buyerName', label: '买家', minWidth: 130 },
  { prop: 'country', label: '目的国', align: 'center' },
  { prop: 'amount', label: '金额', type: 'amount', align: 'right', minWidth: 130 },
  { prop: 'status', label: '订单状态', type: 'tag', dict: ORDER_STATUS, align: 'center' },
  { prop: 'declarationStatus', label: '报关', type: 'tag', dict: DECL_STATUS, align: 'center' },
  { prop: 'createTime', label: '下单时间', type: 'time', minWidth: 140 }
]

const items = computed(() => {
  const raw = detail.value.order && detail.value.order.items
  if (!raw) return []
  try {
    return JSON.parse(raw)
  } catch (e) {
    return []
  }
})

async function openDetail(row) {
  detail.value = await api.getOrder(row.id)
  dlg.visible = true
}

async function genDecl(row, reload) {
  const res = await api.createDeclaration([row.id])
  const ok = res && res[0] && !res[0].skipped
  ElMessage[ok ? 'success' : 'warning'](ok ? '已生成报关单 ' + res[0].declNo : (res[0] ? res[0].reason : '生成失败'))
  reload()
}
</script>

<style scoped>
.detail .row { display: flex; gap: 20px; }
.cover { width: 180px; height: 135px; border-radius: 8px; }
.kv { flex: 1; display: grid; grid-template-columns: 1fr 1fr; gap: 10px 24px; }
.kv span { color: var(--c-text-3); font-size: 12.5px; margin-right: 8px; }
.flow { display: flex; gap: 10px; }
.step {
  flex: 1; text-align: center; padding: 10px; border-radius: 8px;
  background: #F5F7FA; color: var(--c-text-3); font-size: 13px;
}
.step.ok { background: var(--c-primary-light); color: var(--c-primary); font-weight: 500; }
</style>
