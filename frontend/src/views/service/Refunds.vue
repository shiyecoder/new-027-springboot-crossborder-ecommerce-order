<template>
  <CrudPage
    ref="page"
    title="退款处理"
    subtitle="退款工单未关闭时订单不可标记完成；关闭前请与买家确认退款金额与去向"
    :fetch="api.getTickets"
    :extra-params="{ type: 2 }"
    :filters="filters"
    :columns="columns"
    action-width="120"
  >
    <template #head>
      <el-tag type="warning" effect="plain">仅显示退款类工单</el-tag>
    </template>
    <template #actions="{ row, reload }">
      <el-button v-if="row.status !== 2" link type="primary" @click="openHandle(row, reload)">处理</el-button>
      <span v-else class="muted">{{ formatTime(row.closeTime) }}</span>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" title="处理退款工单" width="640px">
    <el-descriptions :column="2" border size="small">
      <el-descriptions-item label="工单号">{{ dlg.row.ticketNo }}</el-descriptions-item>
      <el-descriptions-item label="关联订单">{{ dlg.row.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="买家诉求">{{ dlg.row.content }}</el-descriptions-item>
      <el-descriptions-item label="订单金额">{{ dlg.row.currency }} {{ money(dlg.row.amount) }}</el-descriptions-item>
      <el-descriptions-item label="当前状态" :span="2">
        <el-tag :type="TICKET_STATUS[dlg.row.status] ? TICKET_STATUS[dlg.row.status].type : 'info'" size="small">
          {{ dictText(TICKET_STATUS, dlg.row.status) }}
        </el-tag>
      </el-descriptions-item>
    </el-descriptions>

    <el-form label-width="96px" style="margin-top: 16px">
      <el-form-item label="退款结论">
        <el-radio-group v-model="form.conclusion">
          <el-radio value="全额">全额退款</el-radio>
          <el-radio value="部分">部分退款</el-radio>
          <el-radio value="驳回">驳回退款</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="处理说明">
        <el-input v-model="form.result" type="textarea" :rows="3"
          placeholder="例如：商品外包装破损，全额退款并回写平台售后单" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="dlg.visible = false">取消</el-button>
      <el-button :loading="saving" @click="handle(1)">标记处理中</el-button>
      <el-button type="primary" :loading="saving" @click="handle(2)">关闭工单</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import { TICKET_STATUS, formatTime, money, dictText } from '@/utils/format'
import { TICKET_STATUS_OPTIONS } from '@/utils/dicts'

const page = ref(null)
const saving = ref(false)
const dlg = reactive({ visible: false, row: {}, reload: null })
const form = reactive({ conclusion: '全额', result: '' })

const filters = [
  { key: 'status', label: '处理状态', type: 'select', options: TICKET_STATUS_OPTIONS },
  { key: 'keyword', label: '工单号 / 描述', type: 'input', placeholder: '输入后回车' }
]

const columns = [
  { prop: 'ticketNo', label: '工单号', minWidth: 160 },
  { prop: 'orderNo', label: '关联订单', minWidth: 165 },
  { prop: 'content', label: '买家诉求', minWidth: 235 },
  { prop: 'amount', label: '订单金额', type: 'amount', align: 'right', minWidth: 130 },
  { prop: 'handlerName', label: '处理人', align: 'center' },
  { prop: 'status', label: '状态', type: 'tag', dict: TICKET_STATUS, align: 'center' },
  { prop: 'createTime', label: '创建时间', type: 'time', minWidth: 140 }
]

function openHandle(row, reload) {
  dlg.row = row
  dlg.reload = reload
  form.conclusion = '全额'
  form.result = row.result || ''
  dlg.visible = true
}

async function handle(status) {
  if (status === 2 && !form.result.trim()) {
    ElMessage.warning('关闭工单需要填写处理说明')
    return
  }
  saving.value = true
  try {
    const text = form.result.trim()
    const result = status === 2 ? form.conclusion + '退款：' + text : text
    await api.handleTicket(dlg.row.id, { result, status })
    ElMessage.success(status === 2 ? '退款工单已关闭' : '已标记处理中')
    dlg.visible = false
    dlg.reload && dlg.reload()
  } finally {
    saving.value = false
  }
}
</script>
