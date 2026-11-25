<template>
  <div class="sync">
    <div class="page-head">
      <div>
        <h1>订单同步</h1>
        <p>按店铺拉取平台新订单；授权过期或未授权的店铺会被直接拒绝</p>
      </div>
    </div>

    <div class="body">
      <div class="card pad left">
        <div class="stitle">同步设置</div>
        <el-form label-width="88px" style="margin-top: 12px">
          <el-form-item label="目标店铺">
            <el-select v-model="form.shopId" placeholder="请选择店铺" style="width: 100%">
              <el-option v-for="s in shops" :key="s.id" :label="s.shopName + ' · ' + s.platform" :value="s.id">
                <span>{{ s.shopName }}</span>
                <span class="opt-tail">{{ PLATFORM_TAG[s.authStatus] }}</span>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="时间范围">
            <el-radio-group v-model="form.dateRange">
              <el-radio-button value="today">今天</el-radio-button>
              <el-radio-button value="3d">近 3 天</el-radio-button>
              <el-radio-button value="7d">近 7 天</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" :disabled="!form.shopId" @click="doSync">
              开始同步
            </el-button>
            <el-button @click="loadShops">刷新店铺</el-button>
          </el-form-item>
        </el-form>

        <div v-if="picked" class="shopinfo">
          <div><span>平台</span><b>{{ picked.platform }}</b></div>
          <div><span>站点</span><b>{{ picked.country }}</b></div>
          <div><span>授权</span><b>{{ PLATFORM_TAG[picked.authStatus] }}</b></div>
          <div><span>最近同步</span><b>{{ formatTime(picked.lastSyncAt) }}</b></div>
        </div>

        <div v-if="result" class="result">
          <div class="stitle">本次同步结果</div>
          <div class="nums">
            <div><b>{{ result.added }}</b><span>新增订单</span></div>
            <div><b>{{ result.updated }}</b><span>状态更新</span></div>
          </div>
          <div class="muted" style="margin-top: 8px">
            同步店铺 {{ result.shopName }}，时间 {{ formatTime(result.syncAt) }}；新增订单进入「待处理」，需生成报关资料后才能发货。
          </div>
        </div>
      </div>

      <div class="card right">
        <div class="rhead">
          <div>
            <div class="stitle">店铺同步状态</div>
            <div class="muted">按最近同步时间倒序，异常店铺会置顶提示</div>
          </div>
          <el-button link type="primary" @click="$router.push('/operator/shops')">管理授权</el-button>
        </div>
        <el-table :data="shops" stripe height="100%" style="width: 100%">
          <el-table-column prop="shopName" label="店铺" min-width="180" />
          <el-table-column prop="platform" label="平台" width="100" />
          <el-table-column prop="country" label="站点" width="90" align="center" />
          <el-table-column prop="authStatus" label="授权" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="AUTH_STATUS[row.authStatus] ? AUTH_STATUS[row.authStatus].type : 'info'"
                size="small" effect="plain">{{ PLATFORM_TAG[row.authStatus] }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="lastSyncAt" label="最近同步" min-width="160">
            <template #default="{ row }">{{ formatTime(row.lastSyncAt) }}</template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as api from '@/api'
import { AUTH_STATUS, formatTime } from '@/utils/format'

const shops = ref([])
const loading = ref(false)
const result = ref(null)
const form = reactive({ shopId: '', dateRange: 'today' })

const PLATFORM_TAG = { 0: '未授权', 1: '已授权', 2: '已过期' }

const picked = computed(() => shops.value.find((s) => s.id === form.shopId))

async function loadShops() {
  const data = await api.getShops({ page: 1, size: 100 })
  shops.value = (data && data.records) || []
  if (!form.shopId && shops.value.length) {
    const ok = shops.value.find((s) => s.authStatus === 1)
    form.shopId = ok ? ok.id : shops.value[0].id
  }
}

async function doSync() {
  loading.value = true
  try {
    result.value = await api.syncOrders({ shopId: form.shopId, dateRange: form.dateRange })
    ElMessage.success('同步完成：新增 ' + result.value.added + ' 单')
    await loadShops()
  } finally {
    loading.value = false
  }
}

onMounted(loadShops)
</script>

<style scoped>
.sync { display: flex; flex-direction: column; height: 100%; min-height: 0; }
.body { flex: 1; min-height: 0; display: grid; grid-template-columns: 420px 1fr; gap: 16px; }
.left { align-self: start; }
.right { display: flex; flex-direction: column; min-height: 0; overflow: hidden; }
.right .rhead { display: flex; align-items: flex-start; justify-content: space-between; padding: 14px 16px 6px; }
.stitle { font-size: 15px; font-weight: 600; }
.opt-tail { float: right; color: var(--c-text-3); font-size: 12px; }
.shopinfo {
  display: grid; grid-template-columns: 1fr 1fr; gap: 8px 12px;
  background: #F7F9FC; border-radius: 8px; padding: 12px; margin-top: 4px;
}
.shopinfo span { color: var(--c-text-3); font-size: 12px; margin-right: 6px; }
.result { margin-top: 14px; border-top: 1px dashed var(--c-line); padding-top: 12px; }
.nums { display: flex; gap: 26px; margin-top: 10px; }
.nums b { font-size: 24px; font-weight: 600; color: var(--c-primary); }
.nums span { display: block; color: var(--c-text-3); font-size: 12px; margin-top: 2px; }
</style>
