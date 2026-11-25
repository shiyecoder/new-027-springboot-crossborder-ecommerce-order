<template>
  <CrudPage
    ref="page"
    title="报关资料"
    subtitle="按品名库匹配 HS 编码生成，申报价值不得低于成交价的 60%"
    :fetch="api.getDeclarations"
    :filters="filters"
    :columns="columns"
    action-width="130"
  >
    <template #toolbar>
      <el-button :icon="Download" @click="doExport">导出 PDF</el-button>
    </template>
    <template #actions="{ row, reload }">
      <el-button v-if="row.status !== 1" link type="primary" @click="openAudit(row)">审核</el-button>
      <span v-else class="muted">{{ formatTime(row.auditTime) }}</span>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" title="审核报关单" width="640px">
    <el-descriptions :column="2" border size="small">
      <el-descriptions-item label="报关单号">{{ dlg.row.declNo }}</el-descriptions-item>
      <el-descriptions-item label="关联订单">{{ dlg.row.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="HS 编码">{{ dlg.row.hsCode }}</el-descriptions-item>
      <el-descriptions-item label="目的国">{{ dlg.row.country }}</el-descriptions-item>
      <el-descriptions-item label="中文品名">{{ dlg.row.goodsNameCn }}</el-descriptions-item>
      <el-descriptions-item label="英文品名">{{ dlg.row.goodsNameEn }}</el-descriptions-item>
      <el-descriptions-item label="成交金额">{{ dlg.row.currency }} {{ money(dlg.row.amount) }}</el-descriptions-item>
      <el-descriptions-item label="申报价值">
        {{ dlg.row.currency }} {{ money(dlg.row.declaredValue) }}
        <el-tag :type="ratioOk ? 'success' : 'danger'" size="small" effect="plain" style="margin-left: 6px">
          {{ ratioText }}
        </el-tag>
      </el-descriptions-item>
    </el-descriptions>
    <el-form label-width="90px" style="margin-top: 16px">
      <el-form-item label="审核意见">
        <el-input v-model="reason" type="textarea" :rows="3" placeholder="驳回时必须填写原因" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="danger" plain :loading="saving" @click="audit(false)">驳回</el-button>
      <el-button type="primary" :loading="saving" :disabled="!ratioOk" @click="audit(true)">审核通过</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import { DECL_STATUS, formatTime, money } from '@/utils/format'
import { DECL_STATUS_OPTIONS } from '@/utils/dicts'

const page = ref(null)
const saving = ref(false)
const reason = ref('')
const dlg = reactive({ visible: false, row: {} })

const filters = [
  { key: 'status', label: '报关状态', type: 'select', options: DECL_STATUS_OPTIONS },
  { key: 'hsCode', label: 'HS 编码', type: 'input', placeholder: '如 6109.10' },
  { key: 'keyword', label: '单号 / 品名', type: 'input', placeholder: '输入后回车' }
]

const columns = [
  { prop: 'declNo', label: '报关单号', minWidth: 155 },
  { prop: 'orderNo', label: '关联订单', minWidth: 165 },
  { prop: 'shopName', label: '店铺', minWidth: 120 },
  { prop: 'hsCode', label: 'HS 编码', minWidth: 95 },
  { prop: 'goodsNameCn', label: '中文品名', minWidth: 160 },
  { prop: 'declaredValue', label: '申报价值', type: 'money', align: 'right', minWidth: 100 },
  { prop: 'status', label: '状态', type: 'tag', dict: DECL_STATUS, align: 'center', minWidth: 96 },
  { prop: 'createTime', label: '生成时间', type: 'time', minWidth: 140 }
]

const ratioOk = computed(() => {
  const r = dlg.row
  if (!r || !r.amount) return false
  return Number(r.declaredValue) >= Number(r.amount) * 0.6
})

const ratioText = computed(() => {
  const r = dlg.row
  if (!r || !r.amount) return '—'
  return (Number(r.declaredValue) / Number(r.amount) * 100).toFixed(1) + '% 成交价'
})

function openAudit(row) {
  dlg.row = row
  reason.value = ''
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
    page.value.reload()
  } finally {
    saving.value = false
  }
}

async function doExport() {
  const rows = await api.exportDeclarations({ status: 1 })
  const header = ['报关单号', '订单号', 'HS编码', '中文品名', '英文品名', '申报价值']
  const lines = rows.map((r) => [r.declNo, r.orderNo, r.hsCode, r.goodsNameCn, r.goodsNameEn, r.declaredValue])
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
