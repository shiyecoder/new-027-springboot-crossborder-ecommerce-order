<template>
  <CrudPage
    ref="page"
    title="品名与定价"
    subtitle="选品参考价与申报比例；申报单价 = 参考单价 × 申报比例，报关单按此折算"
    :fetch="api.getGoodsList"
    :filters="filters"
    :columns="columns"
    action-width="110"
  >
    <template #actions="{ row }">
      <el-button link type="primary" @click="openPrice(row)">调价</el-button>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" title="调整参考价与申报比例" width="580px">
    <el-descriptions :column="2" border size="small" style="margin-bottom: 14px">
      <el-descriptions-item label="中文品名">{{ dlg.row.nameCn }}</el-descriptions-item>
      <el-descriptions-item label="HS 编码">{{ dlg.row.hsCode }}</el-descriptions-item>
      <el-descriptions-item label="当前参考价">{{ dlg.row.currency }} {{ money(dlg.row.unitPrice) }}</el-descriptions-item>
      <el-descriptions-item label="当前申报比例">{{ dlg.row.declaredRatio }}%</el-descriptions-item>
    </el-descriptions>
    <el-form :model="form" label-width="96px">
      <el-form-item label="参考单价">
        <el-input v-model="form.unitPrice" style="width: 140px" />
        <el-select v-model="form.currency" style="width: 110px; margin-left: 8px">
          <el-option v-for="o in CURRENCY_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="申报比例">
        <el-input-number v-model="form.declaredRatio" :min="60" :max="100" :step="5" />
        <span class="muted" style="margin-left: 8px">业务规则：申报价值不低于成交价 60%</span>
      </el-form-item>
      <el-form-item label="申报单价">
        <b>{{ form.currency }} {{ money(declaredUnit) }}</b>
        <span class="muted" style="margin-left: 8px">按比例折算，供报关参考</span>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dlg.visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import { money } from '@/utils/format'
import { CATEGORY_OPTIONS, CURRENCY_OPTIONS } from '@/utils/dicts'

const page = ref(null)
const saving = ref(false)
const dlg = reactive({ visible: false, row: {} })
const form = reactive({ unitPrice: '', currency: 'USD', declaredRatio: 100 })

const filters = [
  { key: 'category', label: '品类', type: 'select', options: CATEGORY_OPTIONS },
  { key: 'keyword', label: '品名', type: 'input', placeholder: '中英文均可' }
]

const columns = [
  { prop: 'coverImage', label: '主图', type: 'image', minWidth: 76 },
  { prop: 'nameCn', label: '中文品名', minWidth: 190 },
  { prop: 'nameEn', label: '英文品名', minWidth: 210 },
  { prop: 'hsCode', label: 'HS 编码', minWidth: 120 },
  { prop: 'category', label: '品类', align: 'center' },
  { prop: 'unitPrice', label: '参考单价', type: 'amount', align: 'right', minWidth: 130 },
  { prop: 'declaredRatio', label: '申报比例', type: 'percent', align: 'right' },
  {
    prop: 'status', label: '状态', align: 'center',
    type: 'tag', dict: { 1: { text: '启用', type: 'success' }, 0: { text: '停用', type: 'info' } }
  }
]

const declaredUnit = computed(() =>
  ((Number(form.unitPrice) || 0) * (Number(form.declaredRatio) || 0) / 100).toFixed(2)
)

function openPrice(row) {
  dlg.row = row
  Object.assign(form, {
    unitPrice: String(row.unitPrice === null ? '' : row.unitPrice),
    currency: row.currency || 'USD',
    declaredRatio: Number(row.declaredRatio) || 100
  })
  dlg.visible = true
}

async function submit() {
  if (!form.unitPrice || Number(form.unitPrice) <= 0) {
    ElMessage.warning('请填写有效的参考单价')
    return
  }
  saving.value = true
  try {
    await api.updateGoods(dlg.row.id, {
      nameCn: dlg.row.nameCn,
      nameEn: dlg.row.nameEn,
      hsCode: dlg.row.hsCode,
      category: dlg.row.category,
      unitPrice: Number(form.unitPrice),
      currency: form.currency,
      declaredRatio: form.declaredRatio,
      status: dlg.row.status
    })
    dlg.visible = false
    ElMessage.success('已更新定价')
    page.value.reload()
  } finally {
    saving.value = false
  }
}
</script>
