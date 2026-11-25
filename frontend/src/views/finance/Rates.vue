<template>
  <CrudPage
    ref="page"
    title="汇率管理"
    subtitle="录入后旧汇率自动置为失效；毛利核算与 GMV 折算都取最新生效汇率"
    :fetch="api.getRates"
    :filters="filters"
    :columns="columns"
    action-width="100"
  >
    <template #toolbar>
      <el-button type="primary" :icon="Plus" @click="openNew">录入汇率</el-button>
    </template>
    <template #actions="{ row }">
      <el-button link type="primary" @click="openNew(row)">修正</el-button>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" title="录入汇率" width="520px">
    <el-form :model="form" label-width="90px">
      <el-form-item label="币种">
        <el-select v-model="form.currency" style="width: 200px" @change="onCurrency">
          <el-option v-for="o in CURRENCY_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="汇率">
        <el-input v-model="form.rate" style="width: 200px" placeholder="对人民币，如 7.1240" />
      </el-form-item>
      <el-form-item label="生效日期">
        <el-date-picker v-model="form.effectiveDate" type="date" value-format="YYYY-MM-DD" style="width: 200px" />
      </el-form-item>
      <el-form-item label="来源">
        <el-input v-model="form.source" style="width: 260px" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dlg.visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import { CURRENCY_OPTIONS } from '@/utils/dicts'

const page = ref(null)
const saving = ref(false)
const dlg = reactive({ visible: false })
const form = reactive({ currency: 'USD', rate: '', effectiveDate: '', source: '中国银行现汇买入价' })

const NAME = { USD: '美元', GBP: '英镑', EUR: '欧元', JPY: '日元', SGD: '新加坡元', MYR: '马来西亚林吉特', BRL: '巴西雷亚尔' }

const filters = [{ key: 'currency', label: '币种', type: 'select', options: CURRENCY_OPTIONS }]

const columns = [
  { prop: 'currency', label: '币种', minWidth: 90 },
  { prop: 'currencyName', label: '币种名称', minWidth: 140 },
  { prop: 'rate', label: '对人民币汇率', align: 'right', minWidth: 140 },
  { prop: 'effectiveDate', label: '生效日期', minWidth: 120 },
  { prop: 'source', label: '数据来源', minWidth: 170 },
  {
    prop: 'status', label: '状态', align: 'center',
    type: 'tag', dict: { 1: { text: '生效中', type: 'success' }, 0: { text: '已失效', type: 'info' } }
  }
]

function openNew(row) {
  Object.assign(form, {
    currency: row ? row.currency : 'USD',
    rate: row ? String(row.rate) : '',
    effectiveDate: row ? row.effectiveDate : '',
    source: '中国银行现汇买入价'
  })
  dlg.visible = true
}

function onCurrency() {
  form.currencyName = NAME[form.currency] || ''
}

async function submit() {
  if (!form.rate || Number(form.rate) <= 0) {
    ElMessage.warning('请输入有效汇率')
    return
  }
  saving.value = true
  try {
    await api.saveRate({ ...form, currencyName: NAME[form.currency] })
    dlg.visible = false
    ElMessage.success('已保存，旧汇率自动置为失效')
    page.value.reload()
  } finally {
    saving.value = false
  }
}
</script>
