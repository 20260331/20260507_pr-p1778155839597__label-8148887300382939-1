// 人员信息接口
export interface Person {
  id?: number
  name: string
  gender: string
  idCard: string
  queryCount: string
  category: string
  baseQualification: number
  creditMultiplier: string
  expectedRate: number
  createdAt?: string
  updatedAt?: string
}

// 分页请求参数
export interface PageRequest {
  page: number
  size: number
  name?: string
  category?: string
}

// 分页响应
export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}

// API响应
export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

// 查询次数选项
export const QUERY_COUNT_OPTIONS = [
  { label: '0-10', value: '0-10' },
  { label: '11-15', value: '11-15' },
  { label: '15+', value: '15+' }
]

// 种类选项
export const CATEGORY_OPTIONS = [
  { label: '社保', value: '社保' },
  { label: '个税', value: '个税' },
  { label: '公积金', value: '公积金' },
  { label: '房月供', value: '房月供' },
  { label: '流水', value: '流水' }
]

// 测额倍率选项 - 流水
export const CREDIT_MULTIPLIER_FLOW_OPTIONS = [
  { label: '20%', value: '20%' },
  { label: '30%', value: '30%' },
  { label: '40%', value: '40%' },
  { label: '50%', value: '50%' }
]

// 测额倍率选项 - 其他
export const CREDIT_MULTIPLIER_OTHER_OPTIONS = [
  { label: '24', value: '24' },
  { label: '36', value: '36' },
  { label: '48', value: '48' },
  { label: '60', value: '60' }
]
