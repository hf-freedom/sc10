import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

api.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export const warehouseApi = {
  getList: () => api.get('/warehouses'),
  getById: (id) => api.get(`/warehouses/${id}`)
}

export const productApi = {
  getList: () => api.get('/products'),
  getById: (id) => api.get(`/products/${id}`)
}

export const inventoryApi = {
  getList: (params) => api.get('/inventories', { params }),
  getById: (id) => api.get(`/inventories/${id}`)
}

export const checkApi = {
  getList: () => api.get('/checks'),
  getById: (id) => api.get(`/checks/${id}`),
  getItems: (id) => api.get(`/checks/${id}/items`),
  create: (data) => api.post('/checks', data),
  start: (id) => api.post(`/checks/${id}/start`),
  updateActualQty: (data) => api.post('/checks/actual-qty', data),
  submit: (id) => api.post(`/checks/${id}/submit`),
  review: (data) => api.post('/checks/review', data),
  cancel: (id) => api.post(`/checks/${id}/cancel`)
}

export const flowApi = {
  getList: (params) => api.get('/flows', { params }),
  getById: (id) => api.get(`/flows/${id}`)
}

export default api
