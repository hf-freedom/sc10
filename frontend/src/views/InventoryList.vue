<template>
  <div>
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span>仓库商品库存列表</span>
          <el-select
            v-model="selectedWarehouse"
            placeholder="选择仓库"
            style="width: 200px"
            clearable
            @change="loadInventories"
          >
            <el-option
              v-for="w in warehouses"
              :key="w.id"
              :label="w.name"
              :value="w.id"
            />
          </el-select>
        </div>
      </template>
      <el-table :data="inventories" border stripe>
        <el-table-column prop="warehouseId" label="仓库ID" width="100" />
        <el-table-column prop="warehouseName" label="仓库名称" width="150" />
        <el-table-column prop="productId" label="商品ID" width="100" />
        <el-table-column prop="productName" label="商品名称" width="150" />
        <el-table-column prop="productSpec" label="规格" width="120" />
        <el-table-column prop="productUnit" label="单位" width="80" />
        <el-table-column prop="systemQty" label="系统库存" width="120">
          <template #default="{ row }">
            {{ Number(row.systemQty).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="frozen" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.frozen ? 'warning' : 'success'">
              {{ row.frozen ? '已冻结' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { warehouseApi, productApi, inventoryApi } from '../api'

const warehouses = ref([])
const products = ref([])
const inventories = ref([])
const selectedWarehouse = ref(null)

const productMap = computed(() => {
  const map = {}
  products.value.forEach(p => {
    map[p.id] = p
  })
  return map
})

const warehouseMap = computed(() => {
  const map = {}
  warehouses.value.forEach(w => {
    map[w.id] = w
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

const loadInventories = async () => {
  const params = selectedWarehouse.value ? { warehouseId: selectedWarehouse.value } : {}
  const res = await inventoryApi.getList(params)
  inventories.value = res.data.map(item => ({
    ...item,
    warehouseName: warehouseMap.value[item.warehouseId]?.name || '-',
    productName: productMap.value[item.productId]?.name || '-',
    productSpec: productMap.value[item.productId]?.spec || '-',
    productUnit: productMap.value[item.productId]?.unit || '-'
  }))
}

onMounted(async () => {
  await loadWarehouses()
  await loadProducts()
  await loadInventories()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
