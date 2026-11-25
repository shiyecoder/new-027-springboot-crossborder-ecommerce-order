<template>
  <CrudPage
    ref="page"
    title="结算对账"
    subtitle="平台结算单与系统订单逐笔核对；确认对平后系统会把结算额对齐到平台金额"
    :fetch="api.getSettlements"
    :filters="filters"
    :columns="columns"
    action-width="120"
  >
    <template #filters>
      <el-button :icon="Download" @click="exportDiff">导出差异表</el-button>
    </template>
    <template #actions="{ row, reload }">
      <el-button v-if="row.status !== 1" link type="primary" @click="doCheck(row, reload)">确认对平</el-button>
      <span v-else class="muted">已对平</span>
    </template>
  </CrudPage>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import { SETTLE_STATUS, money } from '@/utils/format'
import { SETTLE_STATUS_OPTIONS } from '@/utils/dicts'

const page = ref(null)

const filters = [
  { key: 'period', label: '结算月份', type: 'month', placeholder: '选择月份' },
  { key: 'status', label: '核对状态', type: 'select', options: SETTLE_STATUS_OPTIONS }
]

const columns = [
  { prop: 'settleNo', label: '结算单号', minWidth: 150 },
  { prop: 'shopName', label: '店铺', minWidth: 180 },
  { prop: 'period', label: '结算月份', align: 'center' },
  { prop: 'platformAmount', label: '平台结算额', type: 'money', align: 'right', minWidth: 130 },
  { prop: 'systemAmount', label: '系统订单额', type: 'money', align: 'right', minWidth: 130 },
  { prop: 'diffAmount', label: '差异', type: 'money', align: 'right', minWidth: 110 },
  { prop: 'status', label: '状态', type: 'tag', dict: SETTLE_STATUS, align: 'center' }
]

async function doCheck(row, reload) {
  await ElMessageBox.confirm(
    `确认 ${row.settleNo} 对平？系统会把结算额对齐到平台金额。`,
    '确认对平',
    { type: 'warning' }
  )
  await api.checkSettlement(row.id)
  ElMessage.success('已标记对平')
  reload()
}

function exportDiff() {
  const rows = page.value.rows.filter((r) => r.status !== 1)
  if (!rows.length) {
    ElMessage.info('当前没有差异记录')
    return
  }
  const csv = [['结算单号', '店铺', '月份', '平台额', '系统额', '差异'].join(',')]
    .concat(rows.map((r) => [r.settleNo, r.shopName, r.period, r.platformAmount, r.systemAmount, r.diffAmount].join(',')))
    .join('\n')
  const blob = new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = '结算差异表.csv'
  a.click()
  URL.revokeObjectURL(a.href)
}
</script>
