<template>
  <div class="dash">
    <div class="kpi-row four">
      <div class="kpi wrn"><div class="lab">待处理工单</div><div class="val">{{ d.pending || 0 }}</div>
        <div class="sub">含退款、纠纷、物流异常</div></div>
      <div class="kpi acc"><div class="lab">处理中</div><div class="val">{{ d.handling || 0 }}</div>
        <div class="sub">已响应待闭环</div></div>
      <div class="kpi grn"><div class="lab">今日已关闭</div><div class="val">{{ d.closedToday || 0 }}</div>
        <div class="sub">今日闭环工单</div></div>
      <div class="kpi red"><div class="lab">未结退款</div><div class="val">{{ d.refundPending || 0 }}</div>
        <div class="sub">未关闭会阻断订单完成</div></div>
    </div>

    <div class="grid" style="grid-template-columns: 1.15fr 0.85fr 1.3fr">
      <ChartBox title="工单类型分布" sub="全部工单" :option="typeOption" />
      <ChartBox title="处理进度" sub="待处理 / 处理中" :option="statusOption" />
      <div class="panel">
        <div class="phead">
          <div>
            <div class="t">待我处理</div>
            <div class="muted">按创建时间倒序，最新 6 条</div>
          </div>
          <el-button link type="primary" @click="$router.push('/service/tickets')">全部工单</el-button>
        </div>
        <div v-if="!(d.recent || []).length" class="empty-tip">暂无待处理工单</div>
        <div v-else class="plist">
          <div v-for="t in d.recent" :key="t.id" class="prow">
            <div class="pmain">
              <b>{{ dictText(TICKET_TYPE, t.type) }} · {{ t.ticketNo }}</b>
              <span class="muted">{{ t.content }}</span>
            </div>
            <el-tag :type="TICKET_STATUS[t.status] ? TICKET_STATUS[t.status].type : 'info'" size="small" effect="plain">
              {{ dictText(TICKET_STATUS, t.status) }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 客服工作台：工单池健康度 + 待办清单
 */
import { computed, onMounted, ref } from 'vue'
import ChartBox from '@/components/ChartBox.vue'
import * as api from '@/api'
import { TICKET_TYPE, TICKET_STATUS, dictText } from '@/utils/format'

const d = ref({})

const typeOption = computed(() => {
  const rows = d.value.typeDist || []
  return {
    grid: { left: 6, right: 10, top: 18, bottom: 2, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: {
      type: 'category', data: rows.map((r) => r.name),
      axisLine: { lineStyle: { color: '#E3E9F0' } },
      axisLabel: { color: '#5A6B7B', fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#EDF1F6', type: 'dashed' } },
      axisLabel: { color: '#8C9AA8', fontSize: 10 }
    },
    series: [{
      type: 'bar', barWidth: 22,
      itemStyle: {
        borderRadius: [3, 3, 0, 0],
        color: (p) => ['#5B7A99', '#E0A020', '#D64545', '#14508C'][p.dataIndex]
      },
      data: rows.map((r) => r.value)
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
      { name: '待处理', value: d.value.pending || 0, itemStyle: { color: '#E0A020' } },
      { name: '处理中', value: d.value.handling || 0, itemStyle: { color: '#14508C' } }
    ]
  }]
}))

onMounted(async () => {
  d.value = await api.getServiceStat()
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
</style>
