<template>
  <div class="chart-box">
    <div class="head">
      <div>
        <div class="t">{{ title }}</div>
        <div v-if="sub" class="muted">{{ sub }}</div>
      </div>
      <slot name="extra" />
    </div>
    <div ref="el" class="body" :style="{ minHeight: minHeight + 'px' }" />
  </div>
</template>

<script setup>
/**
 * ChartBox —— ECharts 统一封装
 * 只负责容器、尺寸自适应与统一主题色（design-system 第五节），业务 option 由页面传入。
 */
import { onBeforeUnmount, onMounted, ref, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  title: { type: String, default: '' },
  sub: { type: String, default: '' },
  option: { type: Object, default: () => ({}) },
  minHeight: { type: Number, default: 120 }
})

const el = ref(null)
let chart = null
let observer = null

function render() {
  if (!chart) return
  chart.setOption(
    {
      color: ['#14508C', '#F2731D', '#12A150', '#E0A020', '#5B7A99', '#8E6BB5', '#2AA3B5'],
      grid: { left: 8, right: 8, top: 24, bottom: 4, containLabel: true },
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      ...props.option
    },
    true
  )
}

onMounted(async () => {
  await nextTick()
  chart = echarts.init(el.value)
  render()
  observer = new ResizeObserver(() => chart && chart.resize())
  observer.observe(el.value)
})

watch(() => props.option, render, { deep: true })

onBeforeUnmount(() => {
  if (observer) observer.disconnect()
  if (chart) chart.dispose()
})
</script>

<style scoped>
.chart-box {
  background: #fff;
  border: 1px solid var(--c-line);
  border-radius: 10px;
  box-shadow: var(--shadow);
  padding: 14px 16px 8px;
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
}
.head { display: flex; align-items: flex-start; justify-content: space-between; margin-bottom: 6px; }
.head .t { font-size: 15px; font-weight: 600; }
.body { flex: 1; width: 100%; min-height: 0; }
</style>
