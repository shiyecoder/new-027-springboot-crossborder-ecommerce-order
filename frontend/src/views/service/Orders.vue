<template>
  <CrudPage
    ref="page"
    title="订单查询"
    subtitle="客服只读视图；可查报关、物流与历史工单，不提供发货与生成报关操作"
    :fetch="api.getOrders"
    :filters="filters"
    :columns="columns"
    action-width="120"
  >
    <template #actions="{ row }">
      <el-button link type="primary" @click="openDetail(row)">详情</el-button>
      <el-button link type="primary" @click="$router.push('/service/tickets')">查工单</el-button>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" title="订单详情" width="780px">
    <div v-if="detail.order">
      <div class="row">
        <el-image :src="detail.order.coverImage" fit="cover" class="cover"
          :preview-src-list="[detail.order.coverImage]" preview-teleported />
        <div class="kv">
          <div><span>统一单号</span><b>{{ detail.order.platformOrderNo }}</b></div>
          <div><span>店铺</span><b>{{ detail.shop ? detail.shop.shopName : '—' }}</b></div>
          <div><span>买家</span><b>{{ detail.order.buyerName }}</b></div>
          <div><span>金额</span><b>{{ detail.order.currency }} {{ money(detail.order.amount) }}</b></div>
          <div><span>订单状态</span><b>{{ dictText(ORDER_STATUS, detail.order.status) }}</b></div>
          <div><span>报关状态</span>
            <b>{{ detail.declaration ? dictText(DECL_STATUS, detail.declaration.status) : '未生成' }}</b>
          </div>
          <div><span>运单号</span><b>{{ detail.logistics ? detail.logistics.trackingNo : '—' }}</b></div>
          <div><span>承运商</span><b>{{ detail.logistics ? detail.logistics.carrier : '—' }}</b></div>
        </div>
      </div>

      <el-divider content-position="left">历史工单（{{ (detail.tickets || []).length }}）</el-divider>
      <el-table :data="detail.tickets || []" size="small" empty-text="该订单暂无工单">
        <el-table-column prop="ticketNo" label="工单号" min-width="160" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">{{ dictText(TICKET_TYPE, row.type) }}</template>
        </el-table-column>
        <el-table-column prop="content" label="描述" min-width="260" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">{{ dictText(TICKET_STATUS, row.status) }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import {
  ORDER_STATUS, DECL_STATUS, TICKET_TYPE, TICKET_STATUS, formatTime, money, dictText
} from '@/utils/format'
import { COUNTRY_OPTIONS, ORDER_STATUS_OPTIONS } from '@/utils/dicts'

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
  { prop: 'buyerName', label: '买家', minWidth: 100 },
  { prop: 'country', label: '目的国', align: 'center' },
  { prop: 'amount', label: '金额', type: 'amount', align: 'right', minWidth: 130 },
  { prop: 'status', label: '订单状态', type: 'tag', dict: ORDER_STATUS, align: 'center' },
  { prop: 'declarationStatus', label: '报关', type: 'tag', dict: DECL_STATUS, align: 'center' },
  { prop: 'createTime', label: '下单时间', type: 'time', minWidth: 140 }
]

async function openDetail(row) {
  detail.value = await api.getOrder(row.id)
  dlg.visible = true
}
</script>

<style scoped>
.row { display: flex; gap: 20px; }
.cover { width: 170px; height: 128px; border-radius: 8px; }
.kv { flex: 1; display: grid; grid-template-columns: 1fr 1fr; gap: 10px 24px; }
.kv span { color: var(--c-text-3); font-size: 12.5px; margin-right: 8px; }
</style>
