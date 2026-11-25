<template>
  <div class="profit">
    <div class="page-head">
      <div>
        <h1>毛利分析</h1>
        <p>毛利 = 收入（按结算汇率折算）− 采购成本 − 头程运费；毛利率 = 毛利 ÷ 收入</p>
      </div>
      <div class="filters">
        <el-date-picker v-model="month" type="month" value-format="YYYY-MM" placeholder="选择月份" style="width: 180px" />
        <el-select v-model="shopId" placeholder="全部店铺" clearable style="width: 210px">
          <el-option v-for="s in shops" :key="s.id" :label="s.shopName" :value="s.id" />
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button :icon="Download" @click="exportCsv">导出明细</el-button>
      </div>
    </div>

    <div class="kpi-row four" style="margin-bottom: 16px">
      <div class="kpi"><div class="lab">收入</div><div class="val">￥{{ moneyShort(d.revenue) }}</div>
        <div class="sub">共 {{ d.orders || 0 }} 单</div></div>
      <div class="kpi wrn"><div class="lab">采购成本</div><div class="val">￥{{ moneyShort(d.cost) }}</div>
        <div class="sub">占收入 {{ ratio(d.cost) }}</div></div>
      <div class="kpi acc"><div class="lab">头程运费</div><div class="val">￥{{ moneyShort(d.freight) }}</div>
        <div class="sub">占收入 {{ ratio(d.freight) }}</div></div>
      <div class="kpi grn"><div class="lab">毛利</div><div class="val">￥{{ moneyShort(d.profit) }}</div>
        <div class="sub">单均 ￥{{ money(d.avgProfit) }} · 毛利率 {{ d.profitRate || 0 }}%</div></div>
    </div>

    <div class="mid">
      <ChartBox title="成本结构" sub="当前筛选范围" :option="pieOption" />
      <ChartBox title="店铺毛利率排行" sub="单位：%" :option="rateOption" />
      <div class="card panel">
        <div class="phead">
          <div class="t">店铺明细</div>
          <span class="muted">共 {{ (d.shops || []).length }} 家</span>
        </div>
        <el-table :data="d.shops || []" size="small" height="100%" stripe empty-text="暂无数据">
          <el-table-column prop="shopName" label="店铺" min-width="150" show-overflow-tooltip />
          <el-table-column prop="orders" label="订单" width="64" align="right" />
          <el-table-column label="毛利" width="100" align="right">
            <template #default="{ row }"><b>{{ money(row.profit) }}</b></template>
          </el-table-column>
          <el-table-column label="毛利率" width="80" align="right">
            <template #default="{ row }">{{ row.profitRate }}%</template>
          </el-table-column>
        </el-table>
      </div>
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

const d = ref({})
const shops = ref([])
const month = ref('')
const shopId = ref('')

function ratio(v) {
  const r = Number(d.value.revenue || 0)
  return r ? ((Number(v || 0) / r) * 100).toFixed(1) + '%' : '—'
}

const pieOption = computed(() => ({
  tooltip: { trigger: 'item', valueFormatter: (v) => '￥' + money(v) },
  legend: { bottom: 0, itemWidth: 8, itemHeight: 8, textStyle: { fontSize: 10.5 } },
  series: [{
    type: 'pie', radius: ['46%', '68%'], center: ['50%', '44%'],
    label: { show: false },
    data: [
      { name: '采购成本', value: Number(d.value.cost || 0), itemStyle: { color: '#E0A020' } },
      { name: '头程运费', value: Number(d.value.freight || 0), itemStyle: { color: '#5B7A99' } },
      { name: '毛利', value: Number(d.value.profit || 0), itemStyle: { color: '#12A150' } }
    ]
  }]
}))

const rateOption = computed(() => {
  const rows = [...(d.value.shops || [])].sort((a, b) => b.profitRate - a.profitRate).slice(0, 8)
  return {
    grid: { left: 6, right: 16, top: 10, bottom: 2, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#EDF1F6', type: 'dashed' } },
      axisLabel: { color: '#8C9AA8', fontSize: 10, formatter: '{value}%' }
    },
    yAxis: {
      type: 'category', data: rows.map((r) => r.shopName).reverse(),
      axisLine: { lineStyle: { color: '#E3E9F0' } },
      axisTick: { show: false },
      axisLabel: { color: '#5A6B7B', fontSize: 10 }
    },
    series: [{
      type: 'bar', barWidth: 11,
      itemStyle: { color: '#14508C', borderRadius: [0, 3, 3, 0] },
      data: rows.map((r) => r.profitRate).reverse()
    }]
  }
})

async function load() {
  d.value = await api.getProfit({
    month: month.value || undefined,
    shopId: shopId.value || undefined
  })
}

function exportCsv() {
  const rows = d.value.shops || []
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
  ElMessage.success('已导出 ' + rows.length + ' 家店铺')
}

onMounted(async () => {
  const data = await api.getShops({ page: 1, size: 100 })
  shops.value = (data && data.records) || []
  month.value = new Date().toISOString().slice(0, 7)
  load()
})
</script>

<style scoped>
.summary { display: flex; gap: 14px; align-items: center; }
.profit { display: flex; flex-direction: column; height: 100%; min-height: 0; }
</style>
