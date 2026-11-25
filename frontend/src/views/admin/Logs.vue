<template>
  <CrudPage
    ref="page"
    title="操作日志"
    subtitle="AOP 统一记录后台写操作，入参中的密码字段已打码"
    :fetch="api.getLogs"
    :filters="filters"
    :columns="columns"
  />
</template>

<script setup>
import CrudPage from '@/components/CrudPage.vue'
import * as api from '@/api'

const filters = [
  {
    key: 'module',
    label: '模块',
    type: 'select',
    options: ['店铺', '订单', '报关', '物流', '工单', '品名', '汇率', '对账', '系统'].map((m) => ({
      label: m,
      value: m
    }))
  }
]

const columns = [
  { prop: 'createTime', label: '时间', type: 'time', minWidth: 160 },
  { prop: 'operatorName', label: '操作人', minWidth: 120 },
  { prop: 'module', label: '模块', align: 'center' },
  { prop: 'action', label: '操作', minWidth: 140 },
  { prop: 'requestUri', label: '请求地址', minWidth: 240 },
  { prop: 'requestMethod', label: '方法', align: 'center', minWidth: 90 },
  { prop: 'costMs', label: '耗时(ms)', align: 'right', minWidth: 100 }
]
</script>
