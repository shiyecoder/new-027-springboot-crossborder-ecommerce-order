<template>
  <div class="roles">
    <div class="page-head">
      <div>
        <h1>角色管理</h1>
        <p>角色与菜单权限分配；「菜单管理」不参与分配，避免角色自锁</p>
      </div>
      <el-button @click="$router.push('/admin/menus')">查看菜单结构</el-button>
    </div>

    <div class="grid">
      <div class="card pad">
        <div class="title">角色列表</div>
        <el-table :data="roles" highlight-current-row @current-change="pick" style="margin-top: 12px">
          <el-table-column prop="code" label="角色编码" min-width="110" />
          <el-table-column prop="name" label="角色名称" min-width="100" />
          <el-table-column prop="userCount" label="用户数" width="90" align="right" />
          <el-table-column label="菜单数" width="90" align="right">
            <template #default="{ row }">{{ row.menuIds ? row.menuIds.length : 0 }}</template>
          </el-table-column>
        </el-table>
      </div>

      <div class="card pad">
        <div class="between">
          <div>
            <div class="title">分配菜单 · {{ current.name || '未选择' }}</div>
            <div class="muted" style="margin-top: 4px">勾选后该角色登录即可见</div>
          </div>
          <el-button type="primary" :loading="saving" :disabled="!current.id" @click="save">保存</el-button>
        </div>
        <el-tree
          ref="treeRef"
          :data="tree"
          node-key="id"
          show-checkbox
          default-expand-all
          :props="{ label: 'name', children: 'children' }"
          style="margin-top: 14px"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as api from '@/api'

const roles = ref([])
const tree = ref([])
const current = ref({})
const saving = ref(false)
const treeRef = ref(null)

async function load() {
  roles.value = (await api.getRoles()) || []
  tree.value = (await api.getMenuTree()) || []
  if (roles.value.length) {
    pick(roles.value[0])
  }
}

async function pick(row) {
  if (!row) return
  current.value = row
  await nextTick()
  const half = []
  const full = []
  const flatten = (nodes, depth) => {
    nodes.forEach((n) => {
      if (depth >= 0) {
        if (n.children && n.children.length) half.push(n.id)
        else full.push(n.id)
      }
      if (n.children) flatten(n.children, depth + 1)
    })
  }
  flatten(tree.value, 0)
  const ids = row.menuIds || []
  treeRef.value.setCheckedKeys([], false)
  // 只勾选叶子，父级由组件自动推导半选状态
  const leafIds = ids.filter((id) => !half.includes(id))
  treeRef.value.setCheckedKeys(leafIds, false)
}

async function save() {
  if (!current.value.id) return
  saving.value = true
  try {
    const ids = treeRef.value.getCheckedKeys().concat(treeRef.value.getHalfCheckedKeys())
    await api.assignMenus(current.value.id, ids)
    ElMessage.success('权限已保存，该角色下次登录生效')
    await load()
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.grid { display: grid; grid-template-columns: .95fr 1.05fr; gap: 16px; }
.title { font-size: 18px; font-weight: 600; }
.between { display: flex; align-items: flex-start; justify-content: space-between; }
</style>
