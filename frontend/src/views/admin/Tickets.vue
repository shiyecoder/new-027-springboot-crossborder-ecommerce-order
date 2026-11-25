<template>
  <CrudPage
    ref="page"
    title="客服工单"
    subtitle="退款、纠纷、物流异常的集中处理；退款工单未关闭时订单不能标记完成"
    :fetch="api.getTickets"
    :filters="filters"
    :columns="columns"
    action-width="120"
  >
    <template #actions="{ row, reload }">
      <el-button v-if="row.status !== 2" link type="primary" @click="openHandle(row)">处理</el-button>
      <span v-else class="muted">{{ formatTime(row.closeTime) }}</span>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" title="处理工单" width="620px">
    <el-descriptions :column="2" border size="small">
      <el-descriptions-item label="工单号">{{ dlg.row.ticketNo }}</el-descriptions-item>
      <el-descriptions-item label="关联订单">{{ dlg.row.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="类型">{{ dictText(TICKET_TYPE, dlg.row.type) }}</el-descriptions-item>
      <el-descriptions-item label="订单金额">
        {{ dlg.row.currency }} {{ money(dlg.row.amount) }}
      </el-descriptions-item>
      <el-descriptions-item label="问题描述" :span="2">{{ dlg.row.content }}</el-descriptions-item>
    </el-descriptions>
    <el-form label-width="90px" style="margin-top: 16px">
      <el-form-item label="处理结果">
        <el-input v-model="result" type="textarea" :rows="3" placeholder="例如：与买家协商一致，全额退款并回写平台" />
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
import { TICKET_TYPE, TICKET_STATUS, formatTime, money, dictText } from '@/utils/format'
import { TICKET_TYPE_OPTIONS, TICKET_STATUS_OPTIONS } from '@/utils/dicts'

const page = ref(null)
const saving = ref(false)
const result = ref('')
const dlg = reactive({ visible: false, row: {} })

const filters = [
  { key: 'type', label: '工单类型', type: 'select', options: TICKET_TYPE_OPTIONS },
  { key: 'status', label: '处理状态', type: 'select', options: TICKET_STATUS_OPTIONS },
  { key: 'keyword', label: '工单号 / 描述', type: 'input', placeholder: '输入后回车' }
]

const columns = [
  { prop: 'ticketNo', label: '工单号', minWidth: 160 },
  { prop: 'orderNo', label: '关联订单', minWidth: 165 },
  { prop: 'type', label: '类型', type: 'tag', dict: TICKET_TYPE, align: 'center' },
  { prop: 'content', label: '问题描述', minWidth: 225 },
  { prop: 'handlerName', label: '处理人', align: 'center' },
  { prop: 'status', label: '状态', type: 'tag', dict: TICKET_STATUS, align: 'center' },
  { prop: 'createTime', label: '创建时间', type: 'time', minWidth: 140 }
]

function openHandle(row) {
  dlg.row = row
  result.value = row.result || ''
  dlg.visible = true
}

async function handle(status) {
  if (status === 2 && !result.value.trim()) {
    ElMessage.warning('关闭工单需要填写处理结果')
    return
  }
  saving.value = true
  try {
    await api.handleTicket(dlg.row.id, { result: result.value, status })
    ElMessage.success(status === 2 ? '工单已关闭' : '已标记处理中')
    dlg.visible = false
    page.value.reload()
  } finally {
    saving.value = false
  }
}
</script>
