<template>
  <div class="dash">
    <div class="kpi-row four">
      <div class="kpi acc"><div class="lab">今日新增订单</div><div class="val">{{ d.todayOrders || 0 }}</div>
        <div class="sub">全部店铺合计</div></div>
      <div class="kpi wrn"><div class="lab">待处理订单</div><div class="val">{{ d.pendingOrders || 0 }}</div>
        <div class="sub">报关未过或未发货</div></div>
      <div class="kpi red"><div class="lab">授权异常店铺</div><div class="val">{{ d.expiredShops || 0 }}</div>
        <div class="sub">过期 / 未授权，无法同步</div></div>
      <div class="kpi cool"><div class="lab">待生成报关</div><div class="val">{{ d.noDeclOrders || 0 }}</div>
        <div class="sub">未审通过不能发货</div></div>
    </div>

    <div class="grid" style="grid-template-columns: 1.25fr 1fr 1fr">
      <ChartBox title="各店铺今日单量" sub="今日 0 点起按店铺统计" :option="shopOption" />
      <ChartBox title="订单状态分布" sub="在库全部订单" :option="statusOption" />
      <div class="panel">
        <div class="phead">
          <div>
            <div class="t">授权异常店铺</div>
            <div class="muted">授权过期或未授权的店铺无法拉单</div>
          </div>
          <el-button link type="primary" @click="$router.push('/operator/shops')">去处理</el-button>
        </div>
        <div v-if="!(d.expiredShopList || []).length" class="empty-tip">全部店铺授权正常</div>
        <div v-else class="plist">
          <div v-for="s in d.expiredShopList" :key="s.id" class="prow">
            <div class="pmain">
              <b>{{ s.shopName }}</b>
              <span class="muted">{{ s.platform }} · {{ s.country }}</span>
            </div>
            <el-tag :type="s.authStatus === 2 ? 'warning' : 'info'" size="small" effect="plain">
              {{ s.authStatus === 2 ? '已过期' : '未授权' }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 运营工作台：只看与本岗相关的量——今日单量、待处理、店铺授权健康度
 */
import { computed, onMounted, ref } from 'vue'
import ChartBox from '@/components/ChartBox.vue'
import * as api from '@/api'

const d = ref({})

const shopOption = computed(() => {
  const rows = (d.value.shopSeries || []).slice(0, 8).reverse()
  return {
    grid: { left: 6, right: 18, top: 10, bottom: 2, containLabel: true },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#EDF1F6', type: 'dashed' } },
      axisLabel: { color: '#8C9AA8', fontSize: 10 }
    },
    yAxis: {
      type: 'category',
      data: rows.map((r) => r.name),
      axisLine: { lineStyle: { color: '#E3E9F0' } },
      axisTick: { show: false },
      axisLabel: { color: '#5A6B7B', fontSize: 10.5 }
    },
    series: [{
      type: 'bar', barWidth: 12,
      itemStyle: { color: '#14508C', borderRadius: [0, 3, 3, 0] },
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
    data: (d.value.orderStatus || []).map((r) => ({ name: r.name, value: r.value }))
  }]
}))

onMounted(async () => {
  d.value = await api.getOperatorStat()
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
