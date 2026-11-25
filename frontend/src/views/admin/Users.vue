<template>
  <CrudPage
    ref="page"
    title="用户管理"
    subtitle="五个角色的作业账号，密码统一 BCrypt 存储"
    :fetch="api.getUsers"
    :filters="filters"
    :columns="columns"
    action-width="200"
  >
    <template #toolbar>
      <el-button type="primary" :icon="Plus" @click="openNew">新增用户</el-button>
    </template>
    <template #actions="{ row, reload }">
      <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
      <el-button link @click="reset(row, reload)">重置密码</el-button>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" :title="dlg.id ? '编辑用户' : '新增用户'" width="560px">
    <el-form :model="form" label-width="90px">
      <el-form-item label="登录账号">
        <el-input v-model="form.username" :disabled="!!dlg.id" style="width: 240px" />
      </el-form-item>
      <el-form-item v-if="!dlg.id" label="初始密码">
        <el-input v-model="form.password" placeholder="留空默认 123456" style="width: 240px" />
      </el-form-item>
      <el-form-item label="姓名"><el-input v-model="form.realName" style="width: 240px" /></el-form-item>
      <el-form-item label="手机号"><el-input v-model="form.phone" style="width: 240px" /></el-form-item>
      <el-form-item label="角色">
        <el-select v-model="form.roleCode" style="width: 200px">
          <el-option v-for="o in ROLE_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">正常</el-radio>
          <el-radio :value="0">禁用</el-radio>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import { ROLE_OPTIONS } from '@/utils/dicts'

const page = ref(null)
const saving = ref(false)
const dlg = reactive({ visible: false, id: null })
const form = reactive({ username: '', password: '', realName: '', phone: '', roleCode: 'OPERATOR', status: 1 })

const STATUS = { 1: { text: '正常', type: 'success' }, 0: { text: '禁用', type: 'info' } }

const filters = [
  { key: 'roleCode', label: '角色', type: 'select', options: ROLE_OPTIONS },
  {
    key: 'status', label: '状态', type: 'select',
    options: [{ label: '正常', value: 1 }, { label: '禁用', value: 0 }]
  },
  { key: 'keyword', label: '账号 / 姓名', type: 'input', placeholder: '输入后回车' }
]

const columns = [
  { prop: 'username', label: '账号', minWidth: 130 },
  { prop: 'realName', label: '姓名', minWidth: 100 },
  { prop: 'roleName', label: '角色', align: 'center', minWidth: 110 },
  { prop: 'phone', label: '手机号', minWidth: 140 },
  { prop: 'status', label: '状态', type: 'tag', dict: STATUS, align: 'center' },
  { prop: 'lastLoginAt', label: '最后登录', type: 'time', minWidth: 160 }
]

function openNew() {
  dlg.id = null
  Object.assign(form, { username: '', password: '', realName: '', phone: '', roleCode: 'OPERATOR', status: 1 })
  dlg.visible = true
}

function openEdit(row) {
  dlg.id = row.id
  Object.assign(form, {
    username: row.username, password: '', realName: row.realName,
    phone: row.phone, roleCode: row.roleCode, status: row.status
  })
  dlg.visible = true
}

async function submit() {
  if (!form.username) {
    ElMessage.warning('登录账号必填')
    return
  }
  saving.value = true
  try {
    if (dlg.id) {
      await api.updateUser(dlg.id, {
        realName: form.realName, phone: form.phone, roleCode: form.roleCode, status: form.status
      })
    } else {
      await api.saveUser({ ...form })
    }
    dlg.visible = false
    ElMessage.success('已保存')
    page.value.reload()
  } finally {
    saving.value = false
  }
}

async function reset(row, reload) {
  await ElMessageBox.confirm(`确认把「${row.username}」的密码重置为 123456？`, '重置密码', { type: 'warning' })
  await api.resetUserPwd(row.id)
  ElMessage.success('已重置为 123456')
  reload()
}
</script>
