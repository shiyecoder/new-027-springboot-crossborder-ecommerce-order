<template>
  <div class="dash">
    <div class="kpi-row four">
      <div class="kpi wrn"><div class="lab">待审报关单</div><div class="val">{{ d.pending || 0 }}</div>
        <div class="sub">超过 1 个工作日会提醒运营</div></div>
      <div class="kpi grn"><div class="lab">今日已通过</div><div class="val">{{ d.passedToday || 0 }}</div>
        <div class="sub">审通过后运营才能发货</div></div>
      <div class="kpi red"><div class="lab">累计驳回</div><div class="val">{{ d.rejected || 0 }}</div>
        <div class="sub">驳回须填写原因</div></div>
      <div class="kpi acc"><div class="lab">累计报关单量</div><div class="val">{{ totalDecl }}</div>
        <div class="sub">含待审、已通过与已驳回</div></div>
    </div>

    <div class="grid" style="grid-template-columns: 1.05fr 0.8fr 1.35fr">
      <ChartBox title="待审目的国分布" sub="仅待审报关单" :option="countryOption" />
      <ChartBox title="审核状态构成" sub="全部报关单" :option="statusOption" />
      <div class="panel">
        <div class="phead">
          <div>
            <div class="t">待审队列</div>
            <div class="muted">按生成时间倒序，先进先审</div>
          </div>
          <el-button link type="primary" @click="$router.push('/declarant/pending')">去审核</el-button>
        </div>
        <div v-if="!rows.length" class="empty-tip">当前没有待审报关单</div>
        <div v-else class="plist">
          <div v-for="r in rows" :key="r.id" class="prow">
            <div class="pmain">
              <b>{{ r.declNo }}</b>
              <span class="muted">{{ r.goodsNameCn }} · {{ r.country }}</span>
            </div>
            <div class="pright">
              <b>{{ money(r.declaredValue) }}</b>
              <span class="ph">{{ ratio(r) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 报关工作台：待审量 + 目的国分布 + 审核状态构成 + 待审队列
 * 审核状态构成的三个总数通过列表接口的 total 取得，避免新增统计接口
 */
import { computed, onMounted, ref } from 'vue'
import ChartBox from '@/components/ChartBox.vue'
import * as api from '@/api'
import { money } from '@/utils/format'

const d = ref({})
const rows = ref([])
const counts = ref({ 0: 0, 1: 0, 2: 0 })

/** 报关单总量：三个状态的 total 相加，避免再加一个统计接口 */
const totalDecl = computed(() => counts.value[0] + counts.value[1] + counts.value[2])

const countryOption = computed(() => {
  const list = d.value.countryPending || []
  return {
    grid: { left: 6, right: 12, top: 16, bottom: 2, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: {
      type: 'category', data: list.map((r) => r.name),
      axisLine: { lineStyle: { color: '#E3E9F0' } },
      axisLabel: { color: '#5A6B7B', fontSize: 10.5, interval: 0 }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#EDF1F6', type: 'dashed' } },
      axisLabel: { color: '#8C9AA8', fontSize: 10 }
    },
    series: [{
      type: 'bar', barWidth: 18,
      itemStyle: { color: '#3C2E1E', borderRadius: [3, 3, 0, 0] },
      data: list.map((r) => r.value)
    }]
  }
})

const statusOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0, itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 10.5 } },
  series: [{
    type: 'pie', radius: ['46%', '68%'], center: ['50%', '44%'],
    label: { show: false },
    data: [
      { name: '待审', value: counts.value[0], itemStyle: { color: '#E0A020' } },
      { name: '已通过', value: counts.value[1], itemStyle: { color: '#12A150' } },
      { name: '已驳回', value: counts.value[2], itemStyle: { color: '#D64545' } }
    ]
  }]
}))

function ratio(r) {
  if (!r.amount) return '—'
  return '申报率 ' + (Number(r.declaredValue) / Number(r.amount) * 100).toFixed(1) + '%'
}

onMounted(async () => {
  d.value = await api.getDeclarantStat()
  const list = await api.getDeclarations({ status: 0, page: 1, size: 8 })
  rows.value = (list && list.records) || []
  const totals = await Promise.all([0, 1, 2].map((s) => api.getDeclarations({ status: s, page: 1, size: 1 })))
  counts.value = { 0: totals[0].total, 1: totals[1].total, 2: totals[2].total }
})
</script>

<style scoped>

.dash { display: flex; flex-direction: column; gap: 12px; flex: 1; min-height: 0; }
.grid { flex: 1; min-height: 0; display: grid; gap: 12px; }
.panel {
  background: #fff; border: 1px solid var(--c-line); border-radius: 10px;
  box-shadow: var(--shadow); padding: 14px 16px; display: flex;
  flex-direction: column; min-height: 0; overflow: hidden;
}
.phead { display: flex; align-items: flex-start; justify-content: space-between; margin-bottom: 8px; }
.phead .t { font-size: 15px; font-weight: 600; }
.plist { flex: 1; min-height: 0; overflow: auto; margin: 0 -4px; padding: 0 4px; }
.prow {
  display: flex; align-items: center; justify-content: space-between; gap: 10px;
  padding: 8px 0; border-bottom: 1px dashed #EDF1F6;
}
.prow:last-child { border-bottom: none; }
.pmain { display: flex; flex-direction: column; gap: 2px; min-width: 0; }
.pmain b { font-size: 13.5px; font-weight: 600; }
.pmain span { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.ph { color: var(--c-text-3); font-size: 12px; }
.empty-tip { flex: 1; display: flex; align-items: center; justify-content: center; color: var(--c-text-3); font-size: 13px; }
.pright { display: flex; flex-direction: column; align-items: flex-end; gap: 2px; }
.pright b { font-size: 13px; font-weight: 600; }
</style>
