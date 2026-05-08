<template>
  <el-dialog
    v-model="dialogVisible"
    :title="isEdit ? '编辑人员信息' : '新增人员信息'"
    width="600px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="100px"
      label-position="right"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="姓名" prop="name">
            <el-input v-model="formData.name" placeholder="请输入姓名" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="性别" prop="gender">
            <el-select v-model="formData.gender" placeholder="请选择性别" style="width: 100%">
              <el-option label="男" value="男" />
              <el-option label="女" value="女" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="身份证号" prop="idCard">
        <el-input v-model="formData.idCard" placeholder="请输入身份证号" maxlength="18" />
      </el-form-item>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="查询次数" prop="queryCount">
            <el-select v-model="formData.queryCount" placeholder="请选择查询次数" style="width: 100%">
              <el-option
                v-for="item in QUERY_COUNT_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="种类" prop="category">
            <el-select 
              v-model="formData.category" 
              placeholder="请选择种类" 
              style="width: 100%"
              @change="handleCategoryChange"
            >
              <el-option
                v-for="item in CATEGORY_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="基础资质" prop="baseQualification">
            <el-input-number
              v-model="formData.baseQualification"
              :min="0"
              :precision="2"
              placeholder="请输入基础资质"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="测额倍率" prop="creditMultiplier">
            <el-select 
              v-model="formData.creditMultiplier" 
              placeholder="请选择测额倍率" 
              style="width: 100%"
              :disabled="!formData.category"
            >
              <el-option
                v-for="item in creditMultiplierOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="期望利率" prop="expectedRate">
        <el-input-number
          v-model="formData.expectedRate"
          :min="0"
          :max="100"
          :precision="2"
          placeholder="请输入期望利率"
          style="width: 100%"
        />
      </el-form-item>
    </el-form>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">
          {{ isEdit ? '更新' : '提交' }}
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import type { Person } from '../types'
import {
  QUERY_COUNT_OPTIONS,
  CATEGORY_OPTIONS,
  CREDIT_MULTIPLIER_FLOW_OPTIONS,
  CREDIT_MULTIPLIER_OTHER_OPTIONS
} from '../types'
import { personApi } from '../api'

const props = defineProps<{
  visible: boolean
  editData?: Person | null
}>()

const emit = defineEmits<{
  'update:visible': [value: boolean]
  'success': []
}>()

const formRef = ref<FormInstance>()
const loading = ref(false)

const dialogVisible = computed({
  get: () => props.visible,
  set: (val) => emit('update:visible', val)
})

const isEdit = computed(() => !!props.editData?.id)

const initialFormData = (): Person => ({
  name: '',
  gender: '',
  idCard: '',
  queryCount: '',
  category: '',
  baseQualification: 0,
  creditMultiplier: '',
  expectedRate: 0
})

const formData = ref<Person>(initialFormData())

// 根据种类计算测额倍率选项
const creditMultiplierOptions = computed(() => {
  if (formData.value.category === '流水') {
    return CREDIT_MULTIPLIER_FLOW_OPTIONS
  }
  return CREDIT_MULTIPLIER_OTHER_OPTIONS
})

// 身份证号验证
const validateIdCard = (_rule: any, value: string, callback: any) => {
  if (!value) {
    callback(new Error('请输入身份证号'))
  } else if (!/^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/.test(value)) {
    callback(new Error('请输入有效的身份证号'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在2到20个字符', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  idCard: [
    { required: true, validator: validateIdCard, trigger: 'blur' }
  ],
  queryCount: [
    { required: true, message: '请选择查询次数', trigger: 'change' }
  ],
  category: [
    { required: true, message: '请选择种类', trigger: 'change' }
  ],
  baseQualification: [
    { required: true, message: '请输入基础资质', trigger: 'blur' }
  ],
  creditMultiplier: [
    { required: true, message: '请选择测额倍率', trigger: 'change' }
  ],
  expectedRate: [
    { required: true, message: '请输入期望利率', trigger: 'blur' }
  ]
}

// 监听编辑数据变化
watch(() => props.editData, (newVal) => {
  if (newVal) {
    formData.value = { ...newVal }
  } else {
    formData.value = initialFormData()
  }
}, { immediate: true })

// 种类变化时清空测额倍率
const handleCategoryChange = () => {
  formData.value.creditMultiplier = ''
}

const handleClose = () => {
  formRef.value?.resetFields()
  formData.value = initialFormData()
  emit('update:visible', false)
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        if (isEdit.value && props.editData?.id) {
          await personApi.update(props.editData.id, formData.value)
          ElMessage.success('更新成功')
        } else {
          await personApi.create(formData.value)
          ElMessage.success('新增成功')
        }
        emit('success')
        handleClose()
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || '操作失败')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
