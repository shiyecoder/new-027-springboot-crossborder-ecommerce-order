<template>
  <CrudPage
    ref="page"
    title="纠纷处理"
    subtitle="买卖双方争议与平台介入记录；处理结果会写入工单并留痕到操作日志"
    :fetch="api.getTickets"
    :extra-params="{ type: 3 }"
    :filters="filters"
    :columns="columns"
    action-width="130"
  >
    <template #head>
      <el-tag type="danger" effect="plain">仅显示纠纷类工单</el-tag>
    </template>
    <template #actions="{ row, reload }">
      <el-button v-if="row.status !== 2" link type="primary" @click="openHandle(row, reload)">介入处理</el-button>
      <el-button v-else link @click="view(row)">查看结论</el-button>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" :title="dlg.readonly ? '纠纷处理结论' : '介入处理纠纷'" width="620px">
    <el-descriptions :column="2" border size="small">
      <el-descriptions-item label="工单号">{{ dlg.row.ticketNo }}</el-descriptions-item>
      <el-descriptions-item label="关联订单">{{ dlg.row.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="争议描述" :span="2">{{ dlg.row.content }}</el-descriptions-item>
      <el-descriptions-item label="处理人">{{ dlg.row.handlerName || '—' }}</el-descriptions-item>
      <el-descriptions-item label="关闭时间">{{ formatTime(dlg.row.closeTime) }}</el-descriptions-item>
    </el-descriptions>
    <el-form label-width="90px" style="margin-top: 16px">
      <el-form-item label="处理结论">
        <el-input v-model="result" type="textarea" :rows="4" :disabled="dlg.readonly"
          placeholder="例如：买家举证不足，驳回索赔；已向平台提交凭证" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dlg.visible = false">{{ dlg.readonly ? '关闭' : '取消' }}</el-button>
      <template v-if="!dlg.readonly">
        <el-button :loading="saving" @click="handle(1)">标记处理中</el-button>
        <el-button type="primary" :loading="saving" @click="handle(2)">结案</el-button>
      </template>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import { TICKET_STATUS, formatTime } from '@/utils/format'
import { TICKET_STATUS_OPTIONS } from '@/utils/dicts'

const page = ref(null)
const saving = ref(false)
const result = ref('')
const dlg = reactive({ visible: false, row: {}, reload: null, readonly: false })

const filters = [
  { key: 'status', label: '处理状态', type: 'select', options: TICKET_STATUS_OPTIONS },
  { key: 'keyword', label: '工单号 / 描述', type: 'input', placeholder: '输入后回车' }
]

const columns = [
  { prop: 'ticketNo', label: '工单号', minWidth: 160 },
  { prop: 'orderNo', label: '关联订单', minWidth: 165 },
  { prop: 'content', label: '争议描述', minWidth: 250 },
  { prop: 'handlerName', label: '处理人', align: 'center' },
  { prop: 'status', label: '状态', type: 'tag', dict: TICKET_STATUS, align: 'center' },
  { prop: 'closeTime', label: '结案时间', type: 'time', minWidth: 160 }
]

function openHandle(row, reload) {
  dlg.row = row
  dlg.reload = reload
  dlg.readonly = false
  result.value = row.result || ''
  dlg.visible = true
}

function view(row) {
  dlg.row = row
  dlg.readonly = true
  result.value = row.result || '—'
  dlg.visible = true
}

async function handle(status) {
  if (status === 2 && !result.value.trim()) {
    ElMessage.warning('结案需要填写处理结论')
    return
  }
  saving.value = true
  try {
    await api.handleTicket(dlg.row.id, { result: result.value, status })
    ElMessage.success(status === 2 ? '纠纷已结案' : '已标记处理中')
    dlg.visible = false
    dlg.reload && dlg.reload()
  } finally {
    saving.value = false
  }
}
</script>
