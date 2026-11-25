<template>
  <CrudPage
    ref="page"
    title="待审报关单"
    subtitle="逐单核对申报要素；申报价值低于成交价 60% 的系统会拦到 60%，不可再下调"
    :fetch="api.getDeclarations"
    :extra-params="{ status: 0 }"
    :filters="filters"
    :columns="columns"
    action-width="150"
  >
    <template #head>
      <el-tag type="warning" effect="plain">仅显示待审</el-tag>
    </template>
    <template #actions="{ row, reload }">
      <el-button link type="primary" @click="openAudit(row, reload)">审核</el-button>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" title="审核报关单" width="660px">
    <el-descriptions :column="2" border size="small">
      <el-descriptions-item label="报关单号">{{ dlg.row.declNo }}</el-descriptions-item>
      <el-descriptions-item label="关联订单">{{ dlg.row.orderNo }}</el-descriptions-item>
      <el-descriptions-item label="店铺">{{ dlg.row.shopName }}</el-descriptions-item>
      <el-descriptions-item label="目的国">{{ dlg.row.country }}</el-descriptions-item>
      <el-descriptions-item label="HS 编码">{{ dlg.row.hsCode }}</el-descriptions-item>
      <el-descriptions-item label="毛重">{{ dlg.row.weight }} kg</el-descriptions-item>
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

    <el-alert
      v-if="!ratioOk"
      type="error"
      :closable="false"
      show-icon
      title="申报价值不足成交价的 60%"
      description="业务规则 3.4-2：申报价值应不低于成交价的 60%，此类单据不能审核通过。"
      style="margin-top: 14px"
    />

    <el-form label-width="90px" style="margin-top: 14px">
      <el-form-item label="审核意见">
        <el-input v-model="reason" type="textarea" :rows="3" placeholder="驳回时必须填写原因，例如：HS 编码与品名不符" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dlg.visible = false">取消</el-button>
      <el-button type="danger" plain :loading="saving" @click="audit(false)">驳回</el-button>
      <el-button type="primary" :loading="saving" :disabled="!ratioOk" @click="audit(true)">审核通过</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import { money } from '@/utils/format'

const page = ref(null)
const saving = ref(false)
const reason = ref('')
const dlg = reactive({ visible: false, row: {}, reload: null })

const filters = [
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

function openAudit(row, reload) {
  dlg.row = row
  dlg.reload = reload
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
    ElMessage.success(pass ? '已通过审核，运营可安排发货' : '已驳回')
    dlg.visible = false
    dlg.reload && dlg.reload()
  } finally {
    saving.value = false
  }
}
</script>
