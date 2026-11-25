<template>
  <div class="menus">
    <div class="page-head">
      <div>
        <h1>菜单管理</h1>
        <p>系统菜单与路由结构，侧栏与「分配菜单」树都按此表下发</p>
      </div>
    </div>

    <div class="card pad tip">
      菜单结构由后端 <code>sys_menu</code> 维护。<b>「菜单管理」自身不参与分配</b>，
      也不出现在侧栏中，避免某个角色把权限改坏后再也进不来。
    </div>

    <div class="card" style="margin-top: 16px">
      <el-table :data="tree" row-key="id" default-expand-all :tree-props="{ children: 'children' }">
        <el-table-column prop="name" label="菜单名称" min-width="220" />
        <el-table-column prop="path" label="路由地址" min-width="200">
          <template #default="{ row }">{{ row.path || '—' }}</template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="120" align="center" />
        <el-table-column prop="sort" label="排序" width="80" align="right" />
        <el-table-column label="类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="row.type === 1 ? 'primary' : 'info'" effect="plain">
              {{ row.type === 1 ? '目录' : '菜单' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import * as api from '@/api'

const tree = ref([])

onMounted(async () => {
  tree.value = (await api.getMenuTree()) || []
})
</script>

<style scoped>
.tip { border-left: 3px solid var(--c-primary); font-size: 13.5px; line-height: 24px; }
</style>
