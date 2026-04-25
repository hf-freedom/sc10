<template>
  <div>
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>库存流水</span>
          <el-button type="primary" size="small" @click="loadFlows">
            刷新
          </el-button>
        </div>
      </template>

      <el-form :inline="true" style="margin-bottom: 20px">
        <el-form-item label="仓库">
          <el-select
            v-model="filterWarehouseId"
            placeholder="选择仓库"
            clearable
            style="width: 150px"
            @change="loadFlows"
          >
            <el-option
              v-for="w in warehouses"
              :key="w.id"
              :label="w.name"
              :value="w.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="商品">
          <el-select
            v-model="filterProductId"
            placeholder="选择商品"
            clearable
            style="width: 150px"
            @change="loadFlows"
          >
            <el-option
              v-for="p in products"
              :key="p.id"
              :label="p.name"
              :value="p.id"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <el-table :data="flows" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="flowNo" label="流水号" width="180" />
        <el-table-column prop="warehouseName" label="仓库" width="120" />
        <el-table-column prop="productName" label="商品" width="120" />
        <el-table-column prop="flowType" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getFlowTypeColor(row.flowType)">
              {{ getFlowTypeText(row.flowType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="beforeQty" label="调整前" width="100">
          <template #default="{ row }">
            {{ Number(row.beforeQty).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="afterQty" label="调整后" width="100">
          <template #default="{ row }">
            {{ Number(row.afterQty).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="changeQty" label="变动数量" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.changeQty > 0 ? '#67c23a' : '#f56c6c' }">
              {{ row.changeQty > 0 ? '+' : '' }}{{ Number(row.changeQty).toFixed(2) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="operator" label="操作人" width="100" />
        <el-table-column prop="remark" label="备注" min-width="200" />
        <el-table-column prop="createTime" label="时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { flowApi, warehouseApi, productApi } from '../api'

const flows = ref([])
const warehouses = ref([])
const products = ref([])
const filterWarehouseId = ref(null)
const filterProductId = ref(null)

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

const loadWarehouses = async () => {
  const res = await warehouseApi.getList()
  warehouses.value = res.data
}

const loadProducts = async () => {
  const res = await productApi.getList()
  products.value = res.data
}

const loadFlows = async () => {
  const params = {}
  if (filterWarehouseId.value) {
    params.warehouseId = filterWarehouseId.value
  }
  if (filterProductId.value) {
    params.productId = filterProductId.value
  }

  const res = await flowApi.getList(params)
  flows.value = res.data.map(item => ({
    ...item,
    warehouseName: warehouseMap.value[item.warehouseId]?.name || '-',
    productName: productMap.value[item.productId]?.name || '-'
  }))
}

const getFlowTypeColor = (type) => {
  const map = {
    'CHECK_PROFIT': 'success',
    'CHECK_LOSS': 'danger'
  }
  return map[type] || 'info'
}

const getFlowTypeText = (type) => {
  const map = {
    'CHECK_PROFIT': '盘盈',
    'CHECK_LOSS': '盘亏'
  }
  return map[type] || type
}

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

onMounted(async () => {
  await loadWarehouses()
  await loadProducts()
  await loadFlows()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
