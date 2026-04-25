<template>
  <div>
    <el-card class="page-card">
      <template #header>
        <span>创建盘点单</span>
      </template>
      <el-form :model="form" label-width="120px" style="max-width: 600px">
        <el-form-item label="选择仓库" required>
          <el-select
            v-model="form.warehouseId"
            placeholder="请选择仓库"
            style="width: 100%"
            @change="loadProductsByWarehouse"
          >
            <el-option
              v-for="w in warehouses"
              :key="w.id"
              :label="w.name"
              :value="w.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="选择商品">
          <el-checkbox-group v-model="form.productIds">
            <el-checkbox
              v-for="p in availableProducts"
              :key="p.id"
              :label="p.id"
              style="margin: 8px 0; width: 200px"
            >
              {{ p.name }} ({{ p.spec }}) - {{ p.unit }}
            </el-checkbox>
          </el-checkbox-group>
          <div style="margin-top: 10px; color: #909399; font-size: 12px">
            提示：不选择商品则默认盘点该仓库下所有商品
          </div>
        </el-form-item>
        <el-form-item label="创建人">
          <el-input
            v-model="form.creator"
            placeholder="请输入创建人姓名"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleCreate" :loading="loading">
            创建盘点单
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>盘点单列表</span>
          <el-button type="primary" size="small" @click="loadChecks">
            刷新
          </el-button>
        </div>
      </template>
      <el-table :data="checks" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="checkNo" label="盘点单号" width="180" />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="creator" label="创建人" width="100" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'DRAFT'"
              type="primary"
              size="small"
              @click="handleStart(row)"
            >
              开始盘点
            </el-button>
            <el-button
              v-if="row.status === 'IN_PROGRESS'"
              type="primary"
              size="small"
              @click="handleInput(row)"
            >
              录入库存
            </el-button>
            <el-button
              v-if="row.status === 'IN_PROGRESS'"
              type="success"
              size="small"
              @click="handleSubmit(row)"
            >
              提交
            </el-button>
            <el-button
              v-if="row.status !== 'COMPLETED' && row.status !== 'CANCELLED'"
              type="danger"
              size="small"
              @click="handleCancel(row)"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { warehouseApi, productApi, inventoryApi, checkApi } from '../api'

const router = useRouter()

const warehouses = ref([])
const products = ref([])
const inventories = ref([])
const checks = ref([])
const loading = ref(false)

const form = ref({
  warehouseId: null,
  productIds: [],
  creator: '管理员'
})

const warehouseMap = computed(() => {
  const map = {}
  warehouses.value.forEach(w => {
    map[w.id] = w
  })
  return map
})

const productMap = computed(() => {
  const map = {}
  products.value.forEach(p => {
    map[p.id] = p
  })
  return map
})

const warehouseInventories = computed(() => {
  if (!form.value.warehouseId) return []
  return inventories.value.filter(inv => inv.warehouseId === form.value.warehouseId)
})

const availableProducts = computed(() => {
  return warehouseInventories.value.map(inv => ({
    ...productMap.value[inv.productId],
    inventoryId: inv.id
  })).filter(p => p.id)
})

const loadWarehouses = async () => {
  const res = await warehouseApi.getList()
  warehouses.value = res.data
}

const loadProducts = async () => {
  const res = await productApi.getList()
  products.value = res.data
}

const loadInventories = async () => {
  const res = await inventoryApi.getList()
  inventories.value = res.data
}

const loadChecks = async () => {
  const res = await checkApi.getList()
  checks.value = res.data.map(item => ({
    ...item,
    warehouseName: warehouseMap.value[item.warehouseId]?.name || '-'
  }))
}

const loadProductsByWarehouse = () => {
  form.value.productIds = []
}

const handleCreate = async () => {
  if (!form.value.warehouseId) {
    ElMessage.warning('请选择仓库')
    return
  }
  loading.value = true
  try {
    await checkApi.create(form.value)
    ElMessage.success('盘点单创建成功')
    form.value.productIds = []
    await loadChecks()
  } finally {
    loading.value = false
  }
}

const handleStart = async (row) => {
  try {
    await ElMessageBox.confirm('确定要开始盘点吗？开始后将冻结相关商品库存。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await checkApi.start(row.id)
    ElMessage.success('开始盘点成功')
    await loadChecks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleInput = (row) => {
  router.push(`/check/input/${row.id}`)
}

const handleSubmit = async (row) => {
  try {
    await ElMessageBox.confirm('确定要提交盘点单吗？提交后将进行差异计算。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await checkApi.submit(row.id)
    ElMessage.success('提交成功')
    await loadChecks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该盘点单吗？取消后将解除库存冻结。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await checkApi.cancel(row.id)
    ElMessage.success('取消成功')
    await loadChecks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const getStatusType = (status) => {
  const map = {
    'DRAFT': 'info',
    'IN_PROGRESS': 'primary',
    'PENDING_REVIEW': 'warning',
    'COMPLETED': 'success',
    'CANCELLED': 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'DRAFT': '草稿',
    'IN_PROGRESS': '盘点中',
    'PENDING_REVIEW': '待复核',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return map[status] || status
}

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

onMounted(async () => {
  await loadWarehouses()
  await loadProducts()
  await loadInventories()
  await loadChecks()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
