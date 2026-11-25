<template>
  <CrudPage
    ref="page"
    title="品名库"
    subtitle="HS 编码与申报要素维护；报关单生成时按品名匹配，修改立即对后续单据生效"
    :fetch="api.getGoodsList"
    :filters="filters"
    :columns="columns"
    action-width="110"
  >
    <template #toolbar>
      <el-button type="primary" :icon="Plus" @click="openNew">新增品名</el-button>
      <el-button @click="$router.push('/declarant/pending')">去审核报关单</el-button>
    </template>
    <template #actions="{ row }">
      <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" :title="dlg.id ? '编辑品名' : '新增品名'" width="600px">
    <el-form :model="form" label-width="96px">
      <el-form-item label="中文品名"><el-input v-model="form.nameCn" style="width: 360px" /></el-form-item>
      <el-form-item label="英文品名"><el-input v-model="form.nameEn" style="width: 360px" /></el-form-item>
      <el-form-item label="HS 编码"><el-input v-model="form.hsCode" style="width: 200px" placeholder="如 6109.10.00" /></el-form-item>
      <el-form-item label="品类">
        <el-select v-model="form.category" style="width: 200px">
          <el-option v-for="o in CATEGORY_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="申报比例">
        <el-input-number v-model="form.declaredRatio" :min="60" :max="100" :step="5" />
        <span class="muted" style="margin-left: 8px">低于 60% 会被系统拦到 60%</span>
      </el-form-item>
      <el-form-item label="参考单价">
        <el-input v-model="form.unitPrice" style="width: 140px" />
        <el-select v-model="form.currency" style="width: 120px; margin-left: 8px">
          <el-option v-for="o in CURRENCY_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">停用</el-radio>
        </el-radio-group>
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
import { CATEGORY_OPTIONS, CURRENCY_OPTIONS } from '@/utils/dicts'

const page = ref(null)
const saving = ref(false)
const dlg = reactive({ visible: false, id: null })
const form = reactive({
  nameCn: '', nameEn: '', hsCode: '', category: '母婴服饰',
  declaredRatio: 100, unitPrice: '', currency: 'USD', status: 1
})

const filters = [
  { key: 'category', label: '品类', type: 'select', options: CATEGORY_OPTIONS },
  { key: 'hsCode', label: 'HS 编码', type: 'input', placeholder: '如 6109' },
  { key: 'keyword', label: '品名', type: 'input', placeholder: '中英文均可' }
]

const columns = [
  { prop: 'coverImage', label: '主图', type: 'image', minWidth: 80 },
  { prop: 'nameCn', label: '中文品名', minWidth: 190 },
  { prop: 'nameEn', label: '英文品名', minWidth: 220 },
  { prop: 'hsCode', label: 'HS 编码', minWidth: 120 },
  { prop: 'category', label: '品类', align: 'center' },
  { prop: 'unitPrice', label: '参考单价', type: 'money', align: 'right' },
  { prop: 'declaredRatio', label: '申报比例', type: 'percent', align: 'right' },
  {
    prop: 'status', label: '状态', align: 'center',
    type: 'tag', dict: { 1: { text: '启用', type: 'success' }, 0: { text: '停用', type: 'info' } }
  }
]

function openNew() {
  dlg.id = null
  Object.assign(form, {
    nameCn: '', nameEn: '', hsCode: '', category: '母婴服饰',
    declaredRatio: 100, unitPrice: '', currency: 'USD', status: 1
  })
  dlg.visible = true
}

function openEdit(row) {
  dlg.id = row.id
  Object.assign(form, {
    nameCn: row.nameCn, nameEn: row.nameEn, hsCode: row.hsCode, category: row.category,
    declaredRatio: Number(row.declaredRatio), unitPrice: row.unitPrice, currency: row.currency,
    status: row.status
  })
  dlg.visible = true
}

async function submit() {
  if (!form.nameCn || !form.nameEn || !form.hsCode) {
    ElMessage.warning('中英文品名与 HS 编码必填')
    return
  }
  saving.value = true
  try {
    const body = { ...form, unitPrice: form.unitPrice === '' ? null : Number(form.unitPrice) }
    if (dlg.id) {
      await api.updateGoods(dlg.id, body)
    } else {
      await api.saveGoods(body)
    }
    dlg.visible = false
    ElMessage.success('已保存')
    page.value.reload()
  } finally {
    saving.value = false
  }
}
</script>
