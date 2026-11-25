<template>
  <CrudPage
    ref="page"
    title="报关单列表"
    subtitle="全部报关单台账；已通过的记录可导出为报关资料交付货代"
    :fetch="api.getDeclarations"
    :filters="filters"
    :columns="columns"
    action-width="110"
  >
    <template #toolbar>
      <el-button :icon="Download" @click="doExport">导出已通过</el-button>
    </template>
    <template #actions="{ row, reload }">
      <el-button v-if="row.status === 0" link type="primary" @click="openAudit(row, reload)">审核</el-button>
      <el-button v-else link @click="view(row)">查看</el-button>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" :title="dlg.readonly ? '报关单详情' : '审核报关单'" width="660px">
    <el-descriptions :column="2" border size="small">
      <el-descriptions-item label="报关单号">{{ dlg.row.declNo }}</el-descriptions-item>
      <el-descriptions-item label="关联订单">{{ dlg.row.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="HS 编码">{{ dlg.row.hsCode }}</el-descriptions-item>
      <el-descriptions-item label="店铺">{{ dlg.row.shopName }}</el-descriptions-item>
      <el-descriptions-item label="目的国">{{ dlg.row.country }}</el-descriptions-item>
      <el-descriptions-item label="中文品名">{{ dlg.row.goodsNameCn }}</el-descriptions-item>
      <el-descriptions-item label="英文品名">{{ dlg.row.goodsNameEn }}</el-descriptions-item>
      <el-descriptions-item label="成交金额">{{ dlg.row.currency }} {{ money(dlg.row.amount) }}</el-descriptions-item>
      <el-descriptions-item label="申报价值">{{ dlg.row.currency }} {{ money(dlg.row.declaredValue) }}</el-descriptions-item>
      <el-descriptions-item label="审核状态">
        <el-tag :type="DECL_STATUS[dlg.row.status] ? DECL_STATUS[dlg.row.status].type : 'info'" size="small">
          {{ dictText(DECL_STATUS, dlg.row.status) }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="审核时间">{{ formatTime(dlg.row.auditTime) }}</el-descriptions-item>
      <el-descriptions-item label="审核意见" :span="2">{{ dlg.row.auditRemark || '—' }}</el-descriptions-item>
    </el-descriptions>

    <el-form v-if="!dlg.readonly" label-width="90px" style="margin-top: 14px">
      <el-form-item label="审核意见">
        <el-input v-model="reason" type="textarea" :rows="3" placeholder="驳回时必须填写原因" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="dlg.visible = false">{{ dlg.readonly ? '关闭' : '取消' }}</el-button>
      <template v-if="!dlg.readonly">
        <el-button type="danger" plain :loading="saving" @click="audit(false)">驳回</el-button>
        <el-button type="primary" :loading="saving" @click="audit(true)">审核通过</el-button>
      </template>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import { DECL_STATUS, formatTime, money, dictText } from '@/utils/format'
import { DECL_STATUS_OPTIONS } from '@/utils/dicts'

const page = ref(null)
const saving = ref(false)
const reason = ref('')
const dlg = reactive({ visible: false, row: {}, reload: null, readonly: false })

const filters = [
  { key: 'status', label: '报关状态', type: 'select', options: DECL_STATUS_OPTIONS },
  { key: 'hsCode', label: 'HS 编码', type: 'input', placeholder: '如 6109' },
  { key: 'keyword', label: '单号 / 品名', type: 'input', placeholder: '输入后回车' }
]

const columns = [
  { prop: 'declNo', label: '报关单号', minWidth: 155 },
  { prop: 'orderNo', label: '关联订单', minWidth: 165 },
  { prop: 'country', label: '目的国', align: 'center' },
  { prop: 'hsCode', label: 'HS 编码', minWidth: 110 },
  { prop: 'goodsNameCn', label: '中文品名', minWidth: 150 },
  { prop: 'declaredValue', label: '申报价值', type: 'money', align: 'right' },
  { prop: 'status', label: '状态', type: 'tag', dict: DECL_STATUS, align: 'center' },
  { prop: 'createTime', label: '生成时间', type: 'time', minWidth: 140 }
]

function openAudit(row, reload) {
  dlg.row = row
  dlg.reload = reload
  dlg.readonly = false
  reason.value = ''
  dlg.visible = true
}

function view(row) {
  dlg.row = row
  dlg.readonly = true
  dlg.visible = true
}

async function audit(pass) {
  if (!pass && !reason.value.trim()) {
    ElMessage.warning('驳回必须填写原因')
    return
  }
  saving.value = true
  try {
    await api.auditDeclaration(dlg.row.id, { pass, reason: reason.value })
    ElMessage.success(pass ? '已通过审核' : '已驳回')
    dlg.visible = false
    dlg.reload && dlg.reload()
  } finally {
    saving.value = false
  }
}

async function doExport() {
  const rows = await api.exportDeclarations({ status: 1 })
  if (!rows || !rows.length) {
    ElMessage.info('没有已通过的报关单可导出')
    return
  }
  const header = ['报关单号', '订单号', 'HS编码', '中文品名', '英文品名', '申报价值', '目的国']
  const lines = rows.map((r) => [r.declNo, r.orderNo, r.hsCode, r.goodsNameCn, r.goodsNameEn, r.declaredValue, r.country])
  const csv = [header, ...lines].map((l) => l.join(',')).join('\n')
  const blob = new Blob(['\ufeff' + csv], { type: 'text/csv;charset=utf-8' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = '报关资料导出.csv'
  a.click()
  URL.revokeObjectURL(a.href)
  ElMessage.success('已导出 ' + rows.length + ' 条')
}
</script>
