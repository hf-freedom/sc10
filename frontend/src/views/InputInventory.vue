<template>
  <div>
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>录入实际库存 - 盘点单号：{{ check?.checkNo }}</span>
          <el-button type="info" size="small" @click="goBack">
            返回列表
          </el-button>
        </div>
      </template>

      <el-descriptions :column="4" border style="margin-bottom: 20px">
        <el-descriptions-item label="仓库">{{ warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(check?.status)">
            {{ getStatusText(check?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建人">{{ check?.creator }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(check?.createTime) }}</el-descriptions-item>
      </el-descriptions>

      <el-table :data="checkItems" border stripe>
        <el-table-column prop="productName" label="商品名称" width="150" />
        <el-table-column prop="productSpec" label="规格" width="120" />
        <el-table-column prop="productUnit" label="单位" width="80" />
        <el-table-column prop="systemQty" label="系统库存" width="120">
          <template #default="{ row }">
            {{ Number(row.systemQty).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="实际库存" width="150">
          <template #default="{ row }">
            <el-input-number
              v-model="row.actualQtyInput"
              :min="0"
              :precision="2"
              size="small"
              style="width: 130px"
              @change="handleQtyChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="difference" label="差异数量" width="120">
          <template #default="{ row }">
            <span :style="{ color: getDifferenceColor(row.differenceType) }">
              {{ row.difference !== null ? Number(row.difference).toFixed(2) : '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="differenceType" label="差异类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.differenceType" :type="getDifferenceTagType(row.differenceType)">
              {{ getDifferenceText(row.differenceType) }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 20px">
        <el-button type="primary" @click="handleSubmit">
          提交盘点单
        </el-button>
        <el-button @click="goBack">
          取消
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { checkApi, productApi, warehouseApi } from '../api'

const route = useRoute()
const router = useRouter()

const checkId = computed(() => route.params.id)
const check = ref(null)
const checkItems = ref([])
const products = ref([])
const warehouses = ref([])

const warehouseName = computed(() => {
  if (!check.value) return '-'
  return warehouses.value.find(w => w.id === check.value.warehouseId)?.name || '-'
})

const productMap = computed(() => {
  const map = {}
  products.value.forEach(p => {
    map[p.id] = p
  })
  return map
})

const loadCheck = async () => {
  const [checkRes, itemsRes] = await Promise.all([
    checkApi.getById(checkId.value),
    checkApi.getItems(checkId.value)
  ])
  check.value = checkRes.data
  checkItems.value = itemsRes.data.map(item => ({
    ...item,
    productName: productMap.value[item.productId]?.name || '-',
    productSpec: productMap.value[item.productId]?.spec || '-',
    productUnit: productMap.value[item.productId]?.unit || '-',
    actualQtyInput: item.actualQty !== null ? Number(item.actualQty) : null
  }))
}

const loadProducts = async () => {
  const res = await productApi.getList()
  products.value = res.data
}

const loadWarehouses = async () => {
  const res = await warehouseApi.getList()
  warehouses.value = res.data
}

const handleQtyChange = async (row) => {
  const actualQty = row.actualQtyInput !== null ? row.actualQtyInput : null
  try {
    await checkApi.updateActualQty({
      checkId: checkId.value,
      productId: row.productId,
      actualQty: actualQty
    })
    await loadCheck()
  } catch (error) {
    console.error(error)
  }
}

const handleSubmit = async () => {
  const uninputItems = checkItems.value.filter(item => item.actualQtyInput === null)
  if (uninputItems.length > 0) {
    ElMessage.warning(`还有 ${uninputItems.length} 个商品未录入实际库存`)
    return
  }

  try {
    await ElMessageBox.confirm('确定要提交盘点单吗？提交后将进行差异计算。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await checkApi.submit(checkId.value)
    ElMessage.success('提交成功')
    router.push('/check/create')
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const goBack = () => {
  router.push('/check/create')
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

const getDifferenceColor = (type) => {
  const map = {
    'PROFIT': '#67c23a',
    'LOSS': '#f56c6c',
    'NO_DIFFERENCE': '#909399'
  }
  return map[type] || '#303133'
}

const getDifferenceTagType = (type) => {
  const map = {
    'PROFIT': 'success',
    'LOSS': 'danger',
    'NO_DIFFERENCE': 'info'
  }
  return map[type] || 'info'
}

const getDifferenceText = (type) => {
  const map = {
    'PROFIT': '盘盈',
    'LOSS': '盘亏',
    'NO_DIFFERENCE': '无差异'
  }
  return map[type] || type
}

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

onMounted(async () => {
  await loadProducts()
  await loadWarehouses()
  await loadCheck()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
