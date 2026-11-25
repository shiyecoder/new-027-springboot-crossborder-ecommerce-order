<template>
  <CrudPage
    ref="page"
    title="店铺授权"
    subtitle="授权到期前 30 天会在看板提示；过期或未授权的店铺无法拉取订单"
    :fetch="api.getShops"
    :filters="filters"
    :columns="columns"
    action-width="170"
  >
    <template #toolbar>
      <el-button type="primary" :icon="Plus" @click="openBind">绑定店铺</el-button>
    </template>
    <template #actions="{ row, reload }">
      <el-button link type="primary" @click="reauth(row, reload)">重新授权</el-button>
      <el-button link @click="openEdit(row)">编辑</el-button>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" :title="dlg.title" width="560px">
    <el-form :model="form" label-width="96px">
      <el-form-item label="平台">
        <el-select v-model="form.platform" style="width: 200px">
          <el-option v-for="o in PLATFORM_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="店铺名称"><el-input v-model="form.shopName" style="width: 360px" /></el-form-item>
      <el-form-item label="卖家 ID"><el-input v-model="form.sellerId" style="width: 240px" /></el-form-item>
      <el-form-item label="站点国家">
        <el-select v-model="form.country" style="width: 200px">
          <el-option v-for="o in COUNTRY_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="dlg.mode === 'bind'" label="授权码">
        <el-input v-model="form.authCode" placeholder="平台授权码，留空则为未授权" style="width: 360px" />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import { AUTH_STATUS } from '@/utils/format'
import { PLATFORM_OPTIONS, COUNTRY_OPTIONS, AUTH_STATUS_OPTIONS } from '@/utils/dicts'

const page = ref(null)
const saving = ref(false)
const dlg = reactive({ visible: false, mode: 'bind', title: '绑定店铺', id: null })
const form = reactive({ platform: 'Amazon', shopName: '', sellerId: '', country: '美国', authCode: '' })

const filters = [
  { key: 'platform', label: '平台', type: 'select', options: PLATFORM_OPTIONS },
  { key: 'country', label: '站点国家', type: 'select', options: COUNTRY_OPTIONS },
  { key: 'authStatus', label: '授权状态', type: 'select', options: AUTH_STATUS_OPTIONS },
  { key: 'keyword', label: '店铺 / 卖家 ID', type: 'input', placeholder: '输入后回车' }
]

const columns = [
  { prop: 'platform', label: '平台' },
  { prop: 'shopName', label: '店铺名称', minWidth: 180 },
  { prop: 'sellerId', label: '平台卖家 ID', minWidth: 140 },
  { prop: 'country', label: '站点', align: 'center' },
  { prop: 'authStatus', label: '授权状态', type: 'tag', dict: AUTH_STATUS, align: 'center' },
  { prop: 'authExpireAt', label: '授权到期', minWidth: 120 },
  { prop: 'lastSyncAt', label: '最近同步', type: 'time', minWidth: 160 }
]

function openBind() {
  dlg.mode = 'bind'
  dlg.title = '绑定店铺'
  Object.assign(form, { platform: 'Amazon', shopName: '', sellerId: '', country: '美国', authCode: '' })
  dlg.visible = true
}

function openEdit(row) {
  dlg.mode = 'edit'
  dlg.id = row.id
  dlg.title = '编辑店铺 · ' + row.shopName
  Object.assign(form, {
    platform: row.platform,
    shopName: row.shopName,
    sellerId: row.sellerId,
    country: row.country,
    authCode: ''
  })
  dlg.visible = true
}

async function submit() {
  saving.value = true
  try {
    if (dlg.mode === 'bind') {
      await api.bindShop({ ...form })
    } else {
      await api.updateShop(dlg.id, {
        platform: form.platform,
        shopName: form.shopName,
        sellerId: form.sellerId,
        country: form.country
      })
    }
    dlg.visible = false
    ElMessage.success('已保存')
    page.value.reload()
  } finally {
    saving.value = false
  }
}

async function reauth(row, reload) {
  await ElMessageBox.confirm(`确认对「${row.shopName}」重新授权？系统会顺延 6 个月有效期。`, '重新授权', {
    type: 'warning'
  })
  await api.reauthShop(row.id)
  ElMessage.success('已重新授权')
  reload()
}
</script>
