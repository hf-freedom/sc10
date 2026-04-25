import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/inventory'
  },
  {
    path: '/inventory',
    name: 'Inventory',
    component: () => import('../views/InventoryList.vue'),
    meta: { title: '库存列表' }
  },
  {
    path: '/check/create',
    name: 'CreateCheck',
    component: () => import('../views/CreateCheck.vue'),
    meta: { title: '创建盘点单' }
  },
  {
    path: '/check/input/:id',
    name: 'InputInventory',
    component: () => import('../views/InputInventory.vue'),
    meta: { title: '录入实际库存' }
  },
  {
    path: '/check/review',
    name: 'Review',
    component: () => import('../views/Review.vue'),
    meta: { title: '复核管理' }
  },
  {
    path: '/flow',
    name: 'InventoryFlow',
    component: () => import('../views/InventoryFlow.vue'),
    meta: { title: '库存流水' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title || '库存盘点系统'
  next()
})

export default router
