<template>
  <div class="crud">
    <div class="page-head">
      <div>
        <h1>{{ title }}</h1>
        <p v-if="subtitle">{{ subtitle }}</p>
      </div>
      <div class="head-actions">
        <slot name="head" />
      </div>
    </div>

    <!-- 搜索区：下拉 200px、输入 220px，符合组件规范 -->
    <div v-if="filters.length" class="card pad filter-bar" style="margin-bottom: 16px">
      <div v-for="f in filters" :key="f.key" class="field">
        <span class="lab">{{ f.label }}</span>
        <el-select
          v-if="f.type === 'select'"
          v-model="query[f.key]"
          :placeholder="f.placeholder || '全部'"
          clearable
          size="default"
        >
          <el-option v-for="o in f.options || []" :key="o.value" :label="o.label" :value="o.value" />
        </el-select>
        <el-date-picker
          v-else-if="f.type === 'month'"
          v-model="query[f.key]"
          type="month"
          value-format="YYYY-MM"
          placeholder="选择月份"
          style="width: 200px"
        />
        <el-input
          v-else
          v-model="query[f.key]"
          :placeholder="f.placeholder || '请输入'"
          clearable
          @keyup.enter="reload"
        />
      </div>
      <div class="btns">
        <el-button type="primary" @click="reload">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <slot name="filters" />
      </div>
    </div>

    <div class="card">
      <div v-if="$slots.toolbar" class="toolbar">
        <slot name="toolbar" :reload="reload" />
      </div>
      <el-table
        v-loading="loading"
        :data="rows"
        :row-key="rowKey"
        stripe
        style="width: 100%"
        :empty-text="emptyText"
        @selection-change="(v) => (selection = v)"
      >
        <el-table-column v-if="selectable" type="selection" width="44" />
        <el-table-column
          v-for="c in columns"
          :key="c.prop"
          :prop="c.prop"
          :label="c.label"
          :align="c.align || 'left'"
          :min-width="c.minWidth || 110"
          show-overflow-tooltip
        >
          <template #default="{ row, $index }">
            <template v-if="c.type === 'index'">{{ ($index + 1) + (page - 1) * size }}</template>

            <el-tag
              v-else-if="c.type === 'tag'"
              :type="tagType(c.dict, row[c.prop])"
              size="small"
              effect="plain"
            >{{ tagText(c.dict, row[c.prop]) }}</el-tag>

            <span v-else-if="c.type === 'money'" class="money">
              {{ row[c.prop] === null || row[c.prop] === undefined ? '—' : money(row[c.prop]) }}
            </span>

            <span v-else-if="c.type === 'amount'">
              {{ row[c.prop] === null || row[c.prop] === undefined ? '—'
                : (row.currency || '') + ' ' + money(row[c.prop]) }}
            </span>

            <span v-else-if="c.type === 'time'">{{ formatTime(row[c.prop]) }}</span>

            <el-image
              v-else-if="c.type === 'image'"
              :src="row[c.prop]"
              :preview-src-list="[row[c.prop]]"
              preview-teleported
              fit="cover"
              class="thumb"
            />

            <span v-else-if="c.type === 'percent'">{{ row[c.prop] === null ? '—' : row[c.prop] + '%' }}</span>

            <span v-else>{{ row[c.prop] === null || row[c.prop] === undefined || row[c.prop] === '' ? '—' : row[c.prop] }}</span>
          </template>
        </el-table-column>

        <el-table-column v-if="$slots.actions" label="操作" :width="actionWidth" align="left" fixed="right">
          <template #default="{ row }">
            <slot name="actions" :row="row" :reload="reload" />
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <span class="muted">共 {{ total }} 条</span>
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="sizes, prev, pager, next, jumper"
          background
          @size-change="reload"
          @current-change="load"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * CrudPage —— 通用列表页
 * 所有列表都由后端分页（规范第 3 条），搜索条件、列、行操作由各业务页传入。
 */
import { onMounted, reactive, ref, watch } from 'vue'
import { formatTime, money, dictText, dictType } from '@/utils/format'

const props = defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  fetch: { type: Function, required: true },
  filters: { type: Array, default: () => [] },
  columns: { type: Array, default: () => [] },
  extraParams: { type: Object, default: () => ({}) },
  rowKey: { type: String, default: 'id' },
  selectable: { type: Boolean, default: false },
  actionWidth: { type: [Number, String], default: 160 },
  emptyText: { type: String, default: '暂无数据' },
  autoLoad: { type: Boolean, default: true }
})

const emit = defineEmits(['loaded'])

const rows = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)
const selection = ref([])
const query = reactive({})

props.filters.forEach((f) => {
  query[f.key] = f.default !== undefined ? f.default : ''
})

function params() {
  const p = { page: page.value, size: size.value }
  Object.keys(query).forEach((k) => {
    const v = query[k]
    if (v !== '' && v !== null && v !== undefined) p[k] = v
  })
  return Object.assign(p, props.extraParams)
}

async function load() {
  loading.value = true
  try {
    const data = await props.fetch(params())
    rows.value = (data && data.records) || []
    total.value = (data && data.total) || 0
    emit('loaded', data)
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  load()
}

function reset() {
  Object.keys(query).forEach((k) => {
    const f = props.filters.find((x) => x.key === k)
    query[k] = f && f.default !== undefined ? f.default : ''
  })
  reload()
}

onMounted(() => {
  if (props.autoLoad) load()
})

watch(
  () => props.extraParams,
  () => reload(),
  { deep: true }
)

function tagText(dict, v) {
  return dict ? dictText(dict, v) : (v === null || v === undefined ? '—' : v)
}

function tagType(dict, v) {
  return dict ? dictType(dict, v) : 'info'
}

defineExpose({ reload, load, rows, selection, query })
</script>

<style scoped>
.field { display: flex; flex-direction: column; gap: 6px; }
.field .lab { font-size: 12px; color: var(--c-text-2); }
.btns { display: flex; gap: 8px; }
.head-actions { display: flex; gap: 8px; }
.toolbar {
  padding: 12px 16px 0;
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}
.thumb { width: 44px; height: 33px; border-radius: 4px; display: block; }
.pager {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  padding: 12px 16px;
  border-top: 1px solid #eef2f7;
}
</style>
