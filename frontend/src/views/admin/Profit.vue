<template>
  <div class="profit">
    <div class="page-head">
      <div>
        <h1>毛利分析</h1>
        <p>毛利 = 收入（按结算汇率折算）− 采购成本 − 头程运费</p>
      </div>
      <div class="filters">
        <el-date-picker v-model="month" type="month" value-format="YYYY-MM" placeholder="选择月份" style="width: 200px" />
        <el-select v-model="shopId" placeholder="全部店铺" clearable style="width: 220px">
          <el-option v-for="s in shops" :key="s.id" :label="s.shopName" :value="s.id" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button :icon="Download" @click="exportCsv">导出明细</el-button>
      </div>
    </div>

    <div class="kpi-row four" style="margin-bottom: 16px">
      <div class="kpi"><div class="lab">收入</div><div class="val">￥{{ moneyShort(data.revenue) }}</div>
        <div class="sub">共 {{ data.orders || 0 }} 单</div></div>
      <div class="kpi wrn"><div class="lab">采购成本</div><div class="val">￥{{ moneyShort(data.cost) }}</div>
        <div class="sub">占收入 {{ costRatio }}</div></div>
      <div class="kpi acc"><div class="lab">头程运费</div><div class="val">￥{{ moneyShort(data.freight) }}</div>
        <div class="sub">占收入 {{ freightRatio }}</div></div>
      <div class="kpi grn"><div class="lab">毛利</div><div class="val">￥{{ moneyShort(data.profit) }}</div>
        <div class="sub">单均 ￥{{ money(data.avgProfit) }} · 毛利率 {{ data.profitRate || 0 }}%</div></div>
    </div>

    <div class="charts">
      <ChartBox title="近 6 个月毛利与毛利率" sub="单位：元 / %" :option="trendOption" :min-height="200" />
      <ChartBox title="各店铺单均毛利" sub="单位：元" :option="shopOption" :min-height="200" />
    </div>

    <div class="card" style="margin-top: 16px">
      <el-table :data="data.shops || []" stripe>
        <el-table-column prop="shopName" label="店铺" min-width="180" />
        <el-table-column prop="orders" label="订单数" width="100" align="right" />
        <el-table-column label="收入" align="right" min-width="130">
          <template #default="{ row }">{{ money(row.revenue) }}</template>
        </el-table-column>
        <el-table-column label="头程运费" align="right" min-width="120">
          <template #default="{ row }">{{ money(row.freight) }}</template>
        </el-table-column>
        <el-table-column label="采购成本" align="right" min-width="130">
          <template #default="{ row }">{{ money(row.cost) }}</template>
        </el-table-column>
        <el-table-column label="毛利" align="right" min-width="120">
          <template #default="{ row }"><b>{{ money(row.profit) }}</b></template>
        </el-table-column>
        <el-table-column label="毛利率" width="110" align="right">
          <template #default="{ row }">{{ row.profitRate }}%</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import ChartBox from '@/components/ChartBox.vue'
import * as api from '@/api'
import { money, moneyShort } from '@/utils/format'

const data = ref({})
const shops = ref([])
const month = ref('')
const shopId = ref('')

const trendOption = computed(() => {
  const rows = data.value.trend || []
  return {
    tooltip: { trigger: 'axis' },
    legend: { right: 0, top: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
    grid: { left: 8, right: 8, top: 34, bottom: 4, containLabel: true },
    xAxis: { type: 'category', data: rows.map((r) => r.month.slice(5) + '月'), axisLine: { lineStyle: { color: '#E3E9F0' } }, axisLabel: { color: '#8C9AA8' } },
    yAxis: [
      { type: 'value', splitLine: { lineStyle: { color: '#EDF1F6', type: 'dashed' } }, axisLabel: { color: '#8C9AA8' } },
      { type: 'value', axisLabel: { color: '#8C9AA8', formatter: '{value}%' }, splitLine: { show: false } }
    ],
    series: [
      { name: '毛利', type: 'bar', barWidth: 18, itemStyle: { color: '#14508C', borderRadius: [3, 3, 0, 0] }, data: rows.map((r) => r.profit) },
      { name: '毛利率', type: 'line', yAxisIndex: 1, smooth: false, symbolSize: 6, lineStyle: { width: 2, color: '#F2731D' }, itemStyle: { color: '#F2731D' }, data: rows.map((r) => r.profitRate) }
    ]
  }
})

const shopOption = computed(() => {
  const rows = data.value.shops || []
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 8, right: 12, top: 20, bottom: 4, containLabel: true },
    xAxis: { type: 'category', data: rows.map((r) => r.shopName.replace('Shenzhen ', '').replace('OceanBaby ', '')), axisLabel: { color: '#8C9AA8', fontSize: 11, interval: 0, rotate: 18 }, axisLine: { lineStyle: { color: '#E3E9F0' } } },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#EDF1F6', type: 'dashed' } }, axisLabel: { color: '#8C9AA8' } },
    series: [{
      type: 'bar', barWidth: 16, itemStyle: { color: '#F2731D', borderRadius: [3, 3, 0, 0] },
      data: rows.map((r) => (r.orders ? (r.profit / r.orders).toFixed(2) : 0))
    }]
  }
})

const costRatio = computed(() => {
  const d = data.value
  return d.revenue ? ((d.cost / d.revenue) * 100).toFixed(1) + '%' : '—'
})
const freightRatio = computed(() => {
  const d = data.value
  return d.revenue ? ((d.freight / d.revenue) * 100).toFixed(1) + '%' : '—'
})

async function load() {
  data.value = await api.getProfit({ month: month.value || undefined, shopId: shopId.value || undefined })
}

function exportCsv() {
  const rows = data.value.shops || []
  if (!rows.length) {
    ElMessage.info('暂无可导出的数据')
    return
  }
  const head = ['店铺', '订单数', '收入', '头程运费', '采购成本', '毛利', '毛利率']
  const body = rows.map((r) => [r.shopName, r.orders, r.revenue, r.freight, r.cost, r.profit, r.profitRate].join(','))
  const blob = new Blob(['\ufeff' + [head.join(','), ...body].join('\n')], { type: 'text/csv;charset=utf-8' })
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = '毛利明细.csv'
  a.click()
  URL.revokeObjectURL(a.href)
}

onMounted(async () => {
  shops.value = ((await api.getShops({ page: 1, size: 100 })) || {}).records || []
  load()
})
</script>

<style scoped>
.filters { display: flex; gap: 10px; align-items: center; }
.charts { display: grid; grid-template-columns: 1.2fr 1fr; gap: 16px; height: 280px; }
</style>
