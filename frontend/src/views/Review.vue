<template>
  <div>
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>复核管理</span>
          <el-button type="primary" size="small" @click="loadChecks">
            刷新
          </el-button>
        </div>
      </template>
      <el-table :data="pendingChecks" border stripe>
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
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING_REVIEW'"
              type="primary"
              size="small"
              @click="handleViewDetail(row)"
            >
              查看明细
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      title="盘点单明细"
      width="900px"
    >
      <el-descriptions :column="3" border style="margin-bottom: 20px">
        <el-descriptions-item label="盘点单号">{{ currentCheck?.checkNo }}</el-descriptions-item>
        <el-descriptions-item label="仓库">{{ currentCheck?.warehouseName }}</el-descriptions-item>
        <el-descriptions-item label="创建人">{{ currentCheck?.creator }}</el-descriptions-item>
      </el-descriptions>

      <el-table :data="currentItems" border stripe>
        <el-table-column prop="productName" label="商品名称" width="150" />
        <el-table-column prop="productSpec" label="规格" width="100" />
        <el-table-column prop="productUnit" label="单位" width="80" />
        <el-table-column prop="systemQty" label="系统库存" width="100">
          <template #default="{ row }">
            {{ Number(row.systemQty).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="actualQty" label="实际库存" width="100">
          <template #default="{ row }">
            {{ row.actualQty !== null ? Number(row.actualQty).toFixed(2) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="difference" label="差异数量" width="100">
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

      <el-form :model="reviewForm" label-width="80px" style="margin-top: 20px">
        <el-form-item label="复核人">
          <el-input v-model="reviewForm.reviewer" placeholder="请输入复核人姓名" />
        </el-form-item>
        <el-form-item label="复核意见">
          <el-input
            v-model="reviewForm.comment"
            type="textarea"
            :rows="3"
            placeholder="请输入复核意见（可选）"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="danger" @click="handleReject">驳回</el-button>
          <el-button type="primary" @click="handleApprove">通过</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { checkApi, productApi, warehouseApi } from '../api'

const checks = ref([])
const products = ref([])
const warehouses = ref([])
const dialogVisible = ref(false)
const currentCheck = ref(null)
const currentItems = ref([])
const reviewForm = ref({
  reviewer: '',
  comment: ''
})

const pendingChecks = computed(() => {
  return checks.value.filter(c => c.status === 'PENDING_REVIEW')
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

const loadChecks = async () => {
  const res = await checkApi.getList()
  checks.value = res.data.map(item => ({
    ...item,
    warehouseName: warehouseMap.value[item.warehouseId]?.name || '-'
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

const handleViewDetail = async (row) => {
  currentCheck.value = {
    ...row,
    warehouseName: warehouseMap.value[row.warehouseId]?.name || '-'
  }
  reviewForm.value = {
    reviewer: '',
    comment: ''
  }

  const res = await checkApi.getItems(row.id)
  currentItems.value = res.data.map(item => ({
    ...item,
    productName: productMap.value[item.productId]?.name || '-',
    productSpec: productMap.value[item.productId]?.spec || '-',
    productUnit: productMap.value[item.productId]?.unit || '-'
  }))

  dialogVisible.value = true
}

const handleApprove = async () => {
  if (!reviewForm.value.reviewer) {
    ElMessage.warning('请输入复核人姓名')
    return
  }

  try {
    await ElMessageBox.confirm('确定要通过该盘点单吗？通过后将调整系统库存。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await checkApi.review({
      checkId: currentCheck.value.id,
      reviewer: reviewForm.value.reviewer,
      approved: true,
      comment: reviewForm.value.comment
    })

    ElMessage.success('复核通过')
    dialogVisible.value = false
    await loadChecks()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleReject = async () => {
  if (!reviewForm.value.reviewer) {
    ElMessage.warning('请输入复核人姓名')
    return
  }

  try {
    await ElMessageBox.confirm('确定要驳回该盘点单吗？驳回后需要重新录入实际库存。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await checkApi.review({
      checkId: currentCheck.value.id,
      reviewer: reviewForm.value.reviewer,
      approved: false,
      comment: reviewForm.value.comment
    })

    ElMessage.success('已驳回')
    dialogVisible.value = false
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
  await loadChecks()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.dialog-footer {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}
</style>
