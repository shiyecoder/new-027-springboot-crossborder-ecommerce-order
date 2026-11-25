<template>
  <div class="dash">
    <div class="kpi-row">
      <div class="kpi acc"><div class="lab">今日订单</div><div class="val">{{ d.todayOrders || 0 }}</div>
        <div class="sub">全部店铺合计</div></div>
      <div class="kpi"><div class="lab">待处理订单</div><div class="val">{{ d.pendingOrders || 0 }}</div>
        <div class="sub">未生成或未通过报关</div></div>
      <div class="kpi wrn"><div class="lab">待审报关单</div><div class="val">{{ d.pendingDeclarations || 0 }}</div>
        <div class="sub">报关员待复核</div></div>
      <div class="kpi grn"><div class="lab">本月 GMV</div><div class="val">￥{{ moneyShort(d.monthGmv) }}</div>
        <div class="sub">按结算汇率折算</div></div>
      <div class="kpi red"><div class="lab">退款工单</div><div class="val">{{ d.refundTickets || 0 }}</div>
        <div class="sub">未关闭，阻断订单完成</div></div>
      <div class="kpi cool"><div class="lab">单均毛利</div><div class="val">￥{{ money(d.avgProfit) }}</div>
        <div class="sub">毛利率 {{ d.profitRate || 0 }}%</div></div>
    </div>

    <div class="grid">
      <ChartBox class="c1" title="近 14 天订单量" sub="按下单时间统计" :option="dayOption" />
      <ChartBox class="c2" title="店铺订单构成" sub="本月按店铺" :option="shopOption" />
      <ChartBox class="c3" title="目的国分布" sub="本月订单数" :option="countryOption" />
      <ChartBox class="c4" title="报关审核状态" sub="全部报关单" :option="declOption" />
      <ChartBox class="c5" title="订单状态分布" sub="全部订单" :option="statusOption" />
      <ChartBox class="c6" title="毛利趋势" sub="近 6 个月（元）" :option="profitOption" />
    </div>
  </div>
</template>

<script setup>
/**
 * 平台总览：6 个图表 + 6 个 KPI，整页控制在一屏内（不出现滚动条）
 */
import { computed, onMounted, ref } from 'vue'
import ChartBox from '@/components/ChartBox.vue'
import * as api from '@/api'
import { money, moneyShort } from '@/utils/format'

const d = ref({})

const dayOption = computed(() => {
  const rows = d.value.daySeries || []
  return {
    grid: { left: 6, right: 10, top: 16, bottom: 2, containLabel: true },
    xAxis: { type: 'category', data: rows.map((r) => r.date), axisLabel: { color: '#8C9AA8', fontSize: 10, interval: 2 }, axisLine: { lineStyle: { color: '#E3E9F0' } } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#EDF1F6', type: 'dashed' } }, axisLabel: { color: '#8C9AA8', fontSize: 10 } },
    series: [{
      type: 'bar', barWidth: 12, itemStyle: { color: '#14508C', borderRadius: [3, 3, 0, 0] },
      data: rows.map((r) => r.count)
    }]
  }
})

const shopOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { orient: 'vertical', right: 0, top: 'center', itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 10 } },
  series: [{
    type: 'pie', radius: ['52%', '74%'], center: ['36%', '52%'],
    label: { show: false },
    data: (d.value.shopPie || []).map((r) => ({ name: r.name, value: r.value }))
  }]
}))

const countryOption = computed(() => {
  const rows = d.value.countryDist || []
  return {
    grid: { left: 6, right: 10, top: 16, bottom: 2, containLabel: true },
    xAxis: { type: 'category', data: rows.map((r) => r.name), axisLabel: { color: '#8C9AA8', fontSize: 10 }, axisLine: { lineStyle: { color: '#E3E9F0' } } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#EDF1F6', type: 'dashed' } }, axisLabel: { color: '#8C9AA8', fontSize: 10 } },
    series: [{ type: 'bar', barWidth: 14, itemStyle: { color: '#F2731D', borderRadius: [3, 3, 0, 0] }, data: rows.map((r) => r.value) }]
  }
})

const declOption = computed(() => {
  const rows = d.value.declStatus || []
  return {
    grid: { left: 6, right: 10, top: 16, bottom: 2, containLabel: true },
    xAxis: { type: 'category', data: rows.map((r) => r.name), axisLabel: { color: '#8C9AA8', fontSize: 10 }, axisLine: { lineStyle: { color: '#E3E9F0' } } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#EDF1F6', type: 'dashed' } }, axisLabel: { color: '#8C9AA8', fontSize: 10 } },
    series: [{
      type: 'bar', barWidth: 22,
      itemStyle: {
        borderRadius: [3, 3, 0, 0],
        color: (p) => ['#E0A020', '#12A150', '#D64545'][p.dataIndex]
      },
      data: rows.map((r) => r.value)
    }]
  }
})

const statusOption = computed(() => {
  const rows = d.value.orderStatus || []
  return {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 10 } },
    series: [{
      type: 'pie', radius: ['48%', '68%'], center: ['50%', '44%'],
      label: { show: false },
      data: rows.map((r) => ({ name: r.name, value: r.value }))
    }]
  }
})

const profitOption = computed(() => {
  const rows = d.value.profitTrend || []
  return {
    grid: { left: 6, right: 10, top: 16, bottom: 2, containLabel: true },
    xAxis: { type: 'category', data: rows.map((r) => r.month.slice(5) + '月'), axisLabel: { color: '#8C9AA8', fontSize: 10 }, axisLine: { lineStyle: { color: '#E3E9F0' } } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#EDF1F6', type: 'dashed' } }, axisLabel: { color: '#8C9AA8', fontSize: 10 } },
    series: [{
      type: 'line', smooth: false, symbolSize: 6, lineStyle: { width: 2 }, areaStyle: { opacity: 0.08 },
      data: rows.map((r) => r.profit)
    }]
  }
})

onMounted(async () => {
  d.value = await api.getDashboard()
})
</script>

<style scoped>
.dash { display: flex; flex-direction: column; gap: 12px; flex: 1; min-height: 0; }
.grid {
  flex: 1;
  min-height: 0;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  grid-template-rows: 1fr 1fr;
  gap: 12px;
}
</style>
