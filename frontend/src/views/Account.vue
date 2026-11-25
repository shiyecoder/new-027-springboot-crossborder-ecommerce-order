<template>
  <div class="account">
    <div class="page-head">
      <div>
        <h1>个人信息</h1>
        <p>资料、头像与密码修改，保存后顶栏同步更新</p>
      </div>
    </div>

    <div class="grid">
      <div class="card pad">
        <div class="title">基本资料</div>
        <div class="body">
          <div class="avatar-box">
            <el-avatar :size="88" :src="form.avatar">{{ form.realName ? form.realName[0] : '用' }}</el-avatar>
            <el-upload
              :show-file-list="false"
              :before-upload="beforeAvatar"
              :http-request="doUploadAvatar"
              accept="image/*"
            >
              <el-button size="small" :loading="uploading" style="margin-top: 10px">更换头像</el-button>
            </el-upload>
            <div class="muted" style="margin-top: 6px">JPG/PNG，≤2MB</div>
          </div>
          <div class="fields">
            <div class="field">
              <label>姓名</label>
              <el-input v-model="form.realName" style="width: 240px" />
            </div>
            <div class="field">
              <label>手机号</label>
              <el-input v-model="form.phone" style="width: 240px" />
            </div>
            <div class="field">
              <label>登录账号</label>
              <el-input :model-value="form.username" disabled style="width: 240px" />
            </div>
            <div class="field">
              <label>角色</label>
              <el-input :model-value="form.roleName" disabled style="width: 240px" />
            </div>
            <div>
              <el-button type="primary" :loading="saving" @click="saveProfile">保存资料</el-button>
            </div>
          </div>
        </div>
      </div>

      <div class="card pad">
        <div class="title">修改密码</div>
        <div class="muted" style="margin: 4px 0 18px">6-20 位，需同时包含字母与数字</div>
        <div class="field" style="margin-bottom: 16px">
          <label>原密码</label>
          <el-input v-model="pwd.oldPassword" type="password" show-password style="width: 240px" />
        </div>
        <div class="field" style="margin-bottom: 16px">
          <label>新密码</label>
          <el-input v-model="pwd.newPassword" type="password" show-password style="width: 240px" />
        </div>
        <div class="field" style="margin-bottom: 20px">
          <label>确认新密码</label>
          <el-input v-model="pwd.confirm" type="password" show-password style="width: 240px" />
        </div>
        <el-button type="primary" :loading="changing" @click="savePassword">修改密码</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 个人信息：改资料、改密码、上传头像（规范第 14 条）
 * 头像上传后立即写回全局状态，顶栏同步显示
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { state, refreshProfile } from '@/store/user'
import * as api from '@/api'

const saving = ref(false)
const changing = ref(false)
const uploading = ref(false)

const form = reactive({
  username: '',
  realName: '',
  phone: '',
  avatar: '',
  roleName: ''
})
const pwd = reactive({ oldPassword: '', newPassword: '', confirm: '' })

function fill() {
  const u = state.userInfo || {}
  form.username = u.username || ''
  form.realName = u.realName || ''
  form.phone = u.phone || ''
  form.avatar = u.avatar || ''
  form.roleName = u.roleName || ''
}

function beforeAvatar(file) {
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.warning('头像不能超过 2MB')
    return false
  }
  return true
}

async function doUploadAvatar(opt) {
  uploading.value = true
  try {
    const data = await api.uploadFile(opt.file, 'avatar')
    form.avatar = data.url
    await api.updateProfile({ avatar: data.url })
    await refreshProfile()
    fill()
    ElMessage.success('头像已更新')
  } finally {
    uploading.value = false
  }
}

async function saveProfile() {
  if (!form.realName) {
    ElMessage.warning('姓名不能为空')
    return
  }
  saving.value = true
  try {
    await api.updateProfile({ realName: form.realName, phone: form.phone, avatar: form.avatar })
    await refreshProfile()
    fill()
    ElMessage.success('资料已保存')
  } finally {
    saving.value = false
  }
}

async function savePassword() {
  if (!pwd.oldPassword || !pwd.newPassword) {
    ElMessage.warning('请填写完整')
    return
  }
  if (pwd.newPassword !== pwd.confirm) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  changing.value = true
  try {
    await api.changePassword({ oldPassword: pwd.oldPassword, newPassword: pwd.newPassword })
    pwd.oldPassword = ''
    pwd.newPassword = ''
    pwd.confirm = ''
    ElMessage.success('密码已修改，请牢记新密码')
  } finally {
    changing.value = false
  }
}

onMounted(fill)
</script>

<style scoped>
.grid { display: grid; grid-template-columns: 1.15fr .85fr; gap: 16px; }
.title { font-size: 18px; font-weight: 600; }
.body { display: flex; gap: 28px; margin-top: 18px; }
.avatar-box { text-align: center; }
.fields { flex: 1; display: flex; flex-direction: column; gap: 16px; }
.field { display: flex; flex-direction: column; gap: 6px; }
.field label { font-size: 12.5px; color: var(--c-text-2); }
</style>
