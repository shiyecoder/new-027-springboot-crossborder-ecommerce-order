<template>
  <div class="dash">
    <div class="kpi-row four">
      <div class="kpi wrn"><div class="lab">待核对结算单</div><div class="val">{{ f.pendingSettlements || 0 }}</div>
        <div class="sub">平台账单与系统订单对账</div></div>
      <div class="kpi red"><div class="lab">差异合计</div>
        <div class="val">{{ (f.diffTotal || 0) < 0 ? '-' : '' }}￥{{ moneyShort(Math.abs(f.diffTotal || 0)) }}</div>
        <div class="sub">多为佣金与仓储费未同步</div></div>
      <div class="kpi grn"><div class="lab">本月毛利</div><div class="val">￥{{ moneyShort(p.profit) }}</div>
        <div class="sub">毛利率 {{ p.profitRate || 0 }}%</div></div>
      <div class="kpi cool"><div class="lab">失效汇率</div><div class="val">{{ f.expiredRates || 0 }}</div>
        <div class="sub">在册 {{ f.rateTotal || 0 }} 个币种</div></div>
    </div>

    <div class="grid" style="grid-template-columns: 1.25fr 1fr 1.1fr">
      <ChartBox title="近 6 个月毛利与毛利率" sub="单位：元 / %" :option="trendOption" />
      <ChartBox title="店铺毛利排行" sub="本月，单位：元" :option="shopOption" />
      <div class="panel">
        <div class="phead">
          <div>
            <div class="t">差异结算单</div>
            <div class="muted">未对平的结算记录</div>
          </div>
          <el-button link type="primary" @click="$router.push('/finance/settlements')">去对账</el-button>
        </div>
        <div v-if="!(f.diffList || []).length" class="empty-tip">全部结算单均已对平</div>
        <div v-else class="plist">
          <div v-for="s in f.diffList" :key="s.id" class="prow">
            <div class="pmain">
              <b>{{ s.settleNo }}</b>
              <span class="muted">{{ s.period }} · {{ s.currency }}</span>
            </div>
            <div class="pright">
              <b class="neg">{{ money(s.diffAmount) }}</b>
              <span class="ph">差异</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 财务看板：结算健康度 + 毛利趋势 + 店铺毛利排行 + 差异清单
 */
import { computed, onMounted, ref } from 'vue'
import ChartBox from '@/components/ChartBox.vue'
import * as api from '@/api'
import { money, moneyShort } from '@/utils/format'

const f = ref({})
const p = ref({})

const trendOption = computed(() => {
  const rows = p.value.trend || []
  return {
    tooltip: { trigger: 'axis' },
    legend: { right: 0, top: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
    grid: { left: 6, right: 6, top: 32, bottom: 2, containLabel: true },
    xAxis: {
      type: 'category', data: rows.map((r) => r.month.slice(5) + '月'),
      axisLine: { lineStyle: { color: '#E3E9F0' } },
      axisLabel: { color: '#8C9AA8', fontSize: 10.5 }
    },
    yAxis: [
      { type: 'value', splitLine: { lineStyle: { color: '#EDF1F6', type: 'dashed' } }, axisLabel: { color: '#8C9AA8', fontSize: 10 } },
      { type: 'value', axisLabel: { color: '#8C9AA8', fontSize: 10, formatter: '{value}%' }, splitLine: { show: false } }
    ],
    series: [
      { name: '毛利', type: 'bar', barWidth: 16, itemStyle: { color: '#1E3A2C', borderRadius: [3, 3, 0, 0] }, data: rows.map((r) => r.profit) },
      { name: '毛利率', type: 'line', yAxisIndex: 1, symbolSize: 6, lineStyle: { width: 2, color: '#F2731D' }, itemStyle: { color: '#F2731D' }, data: rows.map((r) => r.profitRate) }
    ]
  }
})

const shopOption = computed(() => {
  const rows = (p.value.shops || []).slice(0, 8)
  return {
    grid: { left: 6, right: 10, top: 16, bottom: 2, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: {
      type: 'category', data: rows.map((r) => r.shopName),
      axisLine: { lineStyle: { color: '#E3E9F0' } },
      axisLabel: { color: '#5A6B7B', fontSize: 9.5, interval: 0, rotate: 22 }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#EDF1F6', type: 'dashed' } },
      axisLabel: { color: '#8C9AA8', fontSize: 10 }
    },
    series: [{
      type: 'bar', barWidth: 14,
      itemStyle: { color: '#12A150', borderRadius: [3, 3, 0, 0] },
      data: rows.map((r) => r.profit)
    }]
  }
})

onMounted(async () => {
  f.value = await api.getFinanceStat()
  p.value = await api.getProfit({ month: new Date().toISOString().slice(0, 7) })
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
.pright .neg { color: var(--c-danger); }
</style>
