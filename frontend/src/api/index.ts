import axios from 'axios'
import type { Person, PageRequest, PageResponse, ApiResponse } from '../types'

// 创建axios实例
const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  (config) => {
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  (response) => {
    return response
  },
  (error) => {
    console.error('API Error:', error)
    return Promise.reject(error)
  }
)

// API方法
export const personApi = {
  // 获取分页列表
  getList(params: PageRequest): Promise<ApiResponse<PageResponse<Person>>> {
    return api.get('/persons', { params }).then(res => res.data)
  },

  // 获取单个人员信息
  getById(id: number): Promise<ApiResponse<Person>> {
    return api.get(`/persons/${id}`).then(res => res.data)
  },

  // 新增人员
  create(person: Person): Promise<ApiResponse<Person>> {
    return api.post('/persons', person).then(res => res.data)
  },

  // 更新人员
  update(id: number, person: Person): Promise<ApiResponse<Person>> {
    return api.put(`/persons/${id}`, person).then(res => res.data)
  },

  // 删除人员
  delete(id: number): Promise<ApiResponse<void>> {
    return api.delete(`/persons/${id}`).then(res => res.data)
  },

  // 导出Excel
  exportExcel(params?: { name?: string; category?: string }): Promise<Blob> {
    return api.get('/persons/export', {
      params,
      responseType: 'blob'
    }).then(res => res.data)
  }
}

export default api
