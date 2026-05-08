<template>
  <div class="person-list-container">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="hover">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="姓名">
          <el-input
            v-model="searchForm.name"
            placeholder="请输入姓名"
            clearable
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="种类">
          <el-select style="width: 150px;" v-model="searchForm.category" placeholder="请选择种类" clearable>
            <el-option
              v-for="item in CATEGORY_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 工具栏 -->
    <el-card class="toolbar-card" shadow="hover">
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增
        </el-button>
        <el-button type="success" @click="handleExport" :loading="exportLoading">
          <el-icon><Download /></el-icon>
          导出Excel
        </el-button>
      </div>
    </el-card>

    <!-- 数据表格 -->
    <el-card class="table-card" shadow="hover">
      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        border
        style="width: 100%"
        :header-cell-style="{ background: '#f5f7fa', color: '#606266' }"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="姓名" width="100" align="center" />
        <el-table-column prop="gender" label="性别" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.gender === '男' ? 'primary' : 'danger'" size="small">
              {{ row.gender }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" width="180" align="center" />
        <el-table-column prop="queryCount" label="查询次数" width="100" align="center" />
        <el-table-column prop="category" label="种类" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="info" size="small">{{ row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="baseQualification" label="基础资质" width="100" align="center" />
        <el-table-column prop="creditMultiplier" label="测额倍率" width="100" align="center" />
        <el-table-column prop="expectedRate" label="期望利率" width="100" align="center">
          <template #default="{ row }">
            {{ row.expectedRate }}%
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑表单弹窗 -->
    <PersonForm
      v-model:visible="formVisible"
      :edit-data="editData"
      @success="handleFormSuccess"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { saveAs } from 'file-saver'
import type { Person } from '../types'
import { CATEGORY_OPTIONS } from '../types'
import { personApi } from '../api'
import PersonForm from '../components/PersonForm.vue'

const loading = ref(false)
const exportLoading = ref(false)
const tableData = ref<Person[]>([])
const formVisible = ref(false)
const editData = ref<Person | null>(null)

const searchForm = reactive({
  name: '',
  category: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 获取列表数据
const fetchData = async () => {
  loading.value = true
  try {
    const response = await personApi.getList({
      page: pagination.page - 1,
      size: pagination.size,
      name: searchForm.name || undefined,
      category: searchForm.category || undefined
    })
    
    if (response.code === 200) {
      tableData.value = response.data.content
      pagination.total = response.data.totalElements
      
      // 如果没有数据，自动弹出新增表单
      if (tableData.value.length === 0 && pagination.page === 1) {
        setTimeout(() => {
          if (tableData.value.length === 0) {
            handleAdd()
          }
        }, 500)
      }
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || '获取数据失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.page = 1
  fetchData()
}

// 重置
const handleReset = () => {
  searchForm.name = ''
  searchForm.category = ''
  pagination.page = 1
  fetchData()
}

// 新增
const handleAdd = () => {
  editData.value = null
  formVisible.value = true
}

// 编辑
const handleEdit = (row: Person) => {
  editData.value = { ...row }
  formVisible.value = true
}

// 删除
const handleDelete = (row: Person) => {
  ElMessageBox.confirm(
    `确定要删除 "${row.name}" 的信息吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      if (row.id) {
        await personApi.delete(row.id)
        ElMessage.success('删除成功')
        fetchData()
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 导出Excel
const handleExport = async () => {
  exportLoading.value = true
  try {
    const blob = await personApi.exportExcel({
      name: searchForm.name || undefined,
      category: searchForm.category || undefined
    })
    
    const filename = `人员信息_${new Date().toLocaleDateString()}.xlsx`
    saveAs(blob, filename)
    ElMessage.success('导出成功')
  } catch (error: any) {
    ElMessage.error('导出失败')
  } finally {
    exportLoading.value = false
  }
}

// 表单提交成功
const handleFormSuccess = () => {
  fetchData()
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.page = 1
  fetchData()
}

// 页码改变
const handleCurrentChange = (page: number) => {
  pagination.page = page
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.person-list-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.search-card,
.toolbar-card,
.table-card {
  border-radius: 8px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.search-form .el-form-item {
  margin-bottom: 0;
}

.toolbar {
  display: flex;
  gap: 10px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

:deep(.el-table) {
  border-radius: 8px;
}

:deep(.el-card__body) {
  padding: 16px;
}
</style>
