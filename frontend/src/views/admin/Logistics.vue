<template>
  <CrudPage
    ref="page"
    title="物流管理"
    subtitle="发货回传与轨迹同步，同一运单号不可重复绑定"
    :fetch="api.getLogistics"
    :filters="filters"
    :columns="columns"
    action-width="120"
  >
    <template #actions="{ row }">
      <el-button link type="primary" @click="openTracks(row)">轨迹</el-button>
    </template>
  </CrudPage>

  <el-dialog v-model="dlg.visible" :title="'轨迹 · ' + (dlg.row.trackingNo || '')" width="620px">
    <div class="summary">
      <span>承运商：{{ dlg.row.carrier }}</span>
      <span>订单：{{ dlg.row.orderNo }}</span>
      <span>发货：{{ formatTime(dlg.row.shipTime) }}</span>
    </div>
    <el-timeline style="margin-top: 16px; padding-left: 4px">
      <el-timeline-item
        v-for="t in tracks"
        :key="t.id"
        :timestamp="formatTime(t.trackTime)"
        placement="top"
      >
        <div class="desc">{{ t.description }}</div>
        <div class="muted">{{ t.location }}</div>
      </el-timeline-item>
    </el-timeline>
    <el-empty v-if="!tracks.length" description="暂无轨迹记录" />
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'
import { formatTime } from '@/utils/format'
import { CARRIER_OPTIONS } from '@/utils/dicts'

const dlg = reactive({ visible: false, row: {} })
const tracks = ref([])

const filters = [
  { key: 'carrier', label: '承运商', type: 'select', options: CARRIER_OPTIONS },
  { key: 'keyword', label: '运单号', type: 'input', placeholder: '输入后回车' }
]

const columns = [
  { prop: 'trackingNo', label: '运单号', minWidth: 160 },
  { prop: 'orderNo', label: '关联订单', minWidth: 165 },
  { prop: 'carrier', label: '承运商', minWidth: 120 },
  { prop: 'country', label: '目的国', align: 'center' },
  { prop: 'shipTime', label: '发货时间', type: 'time', minWidth: 150 },
  { prop: 'lastStatus', label: '最新轨迹', minWidth: 175 },
  { prop: 'lastUpdate', label: '轨迹更新', type: 'time', minWidth: 160 }
]

async function openTracks(row) {
  dlg.row = row
  dlg.visible = true
  tracks.value = (await api.getTracks(row.id)) || []
}
</script>

<style scoped>
.summary { display: flex; gap: 24px; font-size: 13px; color: var(--c-text-2); }
.desc { font-size: 13.5px; }
</style>
