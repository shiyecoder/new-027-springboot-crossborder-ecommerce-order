<template>
  <div class="login">
    <!-- 背景：真实港口夜景图 + 深蓝渐变压暗，贴合跨境主题 -->
    <div class="bg" :style="{ backgroundImage: `url(${bg})` }" />
    <div class="veil" />

    <div class="panel">
      <div class="left">
        <div class="mark">跨 境 通</div>
        <h1>多店铺订单与报关<br />一处收拢，一单不落</h1>
        <p>
          聚合 Amazon / Shopee / TikTok Shop 订单，按目的国规则自动匹配 HS 编码生成报关资料，
          汇率与头程成本实时核算单均毛利。
        </p>
        <div class="stats">
          <div><b>8</b><span>已授权店铺</span></div>
          <div><b>320</b><span>在管订单</span></div>
          <div><b>4 角色</b><span>运营 · 客服 · 报关 · 财务</span></div>
        </div>
        <ul class="points">
          <li>报关未过审，系统直接拦住发货</li>
          <li>申报价值低于成交价 60% 自动预警</li>
          <li>退款工单未关，订单不能标记完成</li>
        </ul>
      </div>

      <div class="right">
        <div class="form-title">账号登录</div>
        <div class="form-sub">内部作业系统，账号由平台管理员分配</div>

        <el-form :model="form" @submit.prevent>
          <el-form-item>
            <el-input v-model="form.username" size="large" placeholder="请输入账号" :prefix-icon="User" />
          </el-form-item>
          <el-form-item>
            <el-input
              v-model="form.password"
              size="large"
              type="password"
              show-password
              placeholder="请输入密码"
              :prefix-icon="Lock"
              @keyup.enter="onLogin"
            />
          </el-form-item>
          <div class="row">
            <el-checkbox v-model="remember">记住账号</el-checkbox>
            <span class="link">忘记密码？请联系管理员</span>
          </div>
          <el-button type="primary" size="large" class="submit" :loading="loading" @click="onLogin">
            登 录
          </el-button>
        </el-form>

        <div class="demo">
          <div class="demo-t">演示账号（管理员 admin123，其余 123456）</div>
          <div class="demo-list">
            <button v-for="a in accounts" :key="a.u" class="chip" @click="fill(a)">
              {{ a.n }} · {{ a.u }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="foot">© 2026 跨境通 · 跨境电商多店铺订单与报关管理系统</div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { doLogin, homePath } from '@/store/user'
import bg from '@/assets/login-bg.jpg'

const router = useRouter()
const loading = ref(false)
const remember = ref(true)
const form = reactive({ username: '', password: '' })

const accounts = [
  { u: 'admin', n: '平台管理员', p: 'admin123' },
  { u: 'operator01', n: '运营', p: '123456' },
  { u: 'service01', n: '客服', p: '123456' },
  { u: 'declarant01', n: '报关员', p: '123456' },
  { u: 'finance01', n: '财务', p: '123456' }
]

/** 点演示账号直接填账号密码，省去现场输入 */
function fill(a) {
  form.username = a.u
  form.password = a.p
}

async function onLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号与密码')
    return
  }
  loading.value = true
  try {
    const data = await doLogin(form.username.trim(), form.password)
    if (remember.value) {
      localStorage.setItem('lastUser', form.username.trim())
    }
    ElMessage.success('欢迎回来，' + (data.userInfo.realName || data.userInfo.username))
    router.push(homePath(data.userInfo.roleCode))
  } catch (e) {
    /* 错误提示已在请求拦截器统一处理 */
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  const last = localStorage.getItem('lastUser')
  if (last) {
    form.username = last
    const hit = accounts.find((a) => a.u === last)
    form.password = hit ? hit.p : '123456'
  }
})
</script>

<style scoped>
.login {
  position: relative;
  min-height: 100vh;
  display: grid;
  place-items: center;
  overflow: hidden;
}
.bg {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  transform: scale(1.04);
}
.veil {
  position: absolute;
  inset: 0;
  background: linear-gradient(120deg, rgba(9, 32, 56, .94) 0%, rgba(11, 40, 70, .86) 45%, rgba(8, 26, 46, .78) 100%);
}
.panel {
  position: relative;
  width: 1000px;
  max-width: calc(100vw - 48px);
  min-height: 540px;
  display: grid;
  grid-template-columns: 1.06fr .94fr;
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 30px 70px rgba(4, 18, 34, .5);
}
.left {
  position: relative;
  padding: 46px 42px;
  color: #fff;
  background: linear-gradient(155deg, #1B5C9E 0%, #123E6B 58%, #0C2B4A 100%);
  overflow: hidden;
}
.left::after {
  content: '';
  position: absolute;
  right: -80px;
  bottom: -80px;
  width: 300px;
  height: 300px;
  border-radius: 50%;
  border: 38px solid rgba(242, 115, 29, .16);
}
.mark { font-size: 13px; letter-spacing: 8px; color: #9FC0E0; }
.left h1 { font-size: 30px; line-height: 44px; font-weight: 600; margin: 18px 0 0; }
.left p { font-size: 13px; line-height: 23px; color: #BCD2E7; margin: 16px 0 0; max-width: 380px; }
.stats { display: flex; gap: 34px; margin-top: 30px; }
.stats b { display: block; font-size: 23px; }
.stats span { font-size: 12px; color: #9FC0E0; }
.points { margin: 26px 0 0; padding: 0; list-style: none; font-size: 12.5px; color: #CFE0EF; }
.points li { position: relative; padding-left: 16px; line-height: 24px; }
.points li::before {
  content: '';
  position: absolute;
  left: 0;
  top: 9px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--c-accent);
}

.right { padding: 54px 48px; display: flex; flex-direction: column; justify-content: center; }
.form-title { font-size: 23px; font-weight: 600; }
.form-sub { font-size: 12.5px; color: var(--c-text-3); margin: 6px 0 24px; }
.row { display: flex; align-items: center; justify-content: space-between; margin: 2px 0 16px; }
.row .link { font-size: 12.5px; color: var(--c-primary); cursor: default; }
.submit { width: 100%; height: 42px; font-size: 15px; letter-spacing: 2px; }
.demo { margin-top: 24px; padding-top: 16px; border-top: 1px dashed var(--c-line); }
.demo-t { font-size: 12px; color: var(--c-text-3); margin-bottom: 8px; }
.demo-list { display: flex; flex-wrap: wrap; gap: 8px; }
.chip {
  border: 1px solid var(--c-line);
  background: #F7F9FC;
  color: var(--c-text-2);
  border-radius: 13px;
  height: 26px;
  padding: 0 10px;
  font-size: 12px;
  cursor: pointer;
}
.chip:hover { border-color: var(--c-primary); color: var(--c-primary); background: #fff; }
.foot {
  position: absolute;
  bottom: 18px;
  font-size: 12px;
  color: rgba(255, 255, 255, .45);
}
</style>
