<template>
  <CrudPage
    ref="page"
    title="公告管理"
    subtitle="站内公告与按角色定向推送，发布后目标角色登录即可在顶栏看到"
    :fetch="api.getNoticesAdmin"
    :filters="filters"
    :columns="columns"
    action-width="140"
  >
    <template #toolbar>
      <el-button type="primary" :icon="Plus" @click="openNew">发布公告</el-button>
    </template>
    <template #actions="{ row, reload }">
      <el-button v-if="row.publishStatus !== 1" link type="primary" @click="publish(row, 1, reload)">发布</el-button>
      <el-button v-else link @click="publish(row, 2, reload)">下线</el-button>
      <el-button link @click="openEdit(row)">编辑</el-button>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" :title="dlg.id ? '编辑公告' : '发布公告'" width="680px">
    <el-form :model="form" label-width="90px">
      <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
      <el-form-item label="正文">
        <el-input v-model="form.content" type="textarea" :rows="5" />
      </el-form-item>
      <el-form-item label="目标角色">
        <el-select v-model="form.targetRole" clearable placeholder="全体" style="width: 200px">
          <el-option v-for="o in ROLE_OPTIONS" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.publishStatus">
          <el-radio :value="0">草稿</el-radio>
          <el-radio :value="1">立即发布</el-radio>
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
import { ROLE_OPTIONS, NOTICE_STATUS_OPTIONS } from '@/utils/dicts'

const page = ref(null)
const saving = ref(false)
const dlg = reactive({ visible: false, id: null })
const form = reactive({ title: '', content: '', targetRole: '', publishStatus: 1 })

const STATUS = {
  0: { text: '草稿', type: 'info' },
  1: { text: '已发布', type: 'success' },
  2: { text: '已下线', type: 'info' }
}

const filters = [
  { key: 'publishStatus', label: '发布状态', type: 'select', options: NOTICE_STATUS_OPTIONS },
  { key: 'targetRole', label: '目标角色', type: 'select', options: ROLE_OPTIONS }
]

const columns = [
  { prop: 'title', label: '标题', minWidth: 300 },
  { prop: 'targetRole', label: '目标角色', align: 'center' },
  { prop: 'publishStatus', label: '状态', type: 'tag', dict: STATUS, align: 'center' },
  { prop: 'publishAt', label: '发布时间', type: 'time', minWidth: 160 },
  { prop: 'createTime', label: '创建时间', type: 'time', minWidth: 140 }
]

function openNew() {
  dlg.id = null
  Object.assign(form, { title: '', content: '', targetRole: '', publishStatus: 1 })
  dlg.visible = true
}

function openEdit(row) {
  dlg.id = row.id
  Object.assign(form, {
    title: row.title, content: row.content, targetRole: row.targetRole || '', publishStatus: row.publishStatus
  })
  dlg.visible = true
}

async function submit() {
  if (!form.title || !form.content) {
    ElMessage.warning('标题与正文必填')
    return
  }
  saving.value = true
  try {
    const body = { ...form, targetRole: form.targetRole || null }
    if (dlg.id) {
      await api.updateNotice(dlg.id, body)
    } else {
      await api.saveNotice(body)
    }
    dlg.visible = false
    ElMessage.success('已保存')
    page.value.reload()
  } finally {
    saving.value = false
  }
}

async function publish(row, status, reload) {
  await api.updateNotice(row.id, { publishStatus: status })
  ElMessage.success(status === 1 ? '已发布' : '已下线')
  reload()
}
</script>
