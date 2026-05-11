<template>
  <div>
    <div class="header-actions">
      <el-button v-if="isAdmin" type="primary" @click="showAddDialog">新增设备</el-button>
      <el-input v-model="search" placeholder="搜索名称/型号" style="width: 200px; margin-left: 10px" />
    </div>

    <el-table :data="filteredEquipments" style="width: 100%">
      <el-table-column prop="code" label="编号" width="120" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="model" label="型号" />
      <el-table-column prop="lab.name" label="所属实验室" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="purchaseDate" label="采购日期" />
      <el-table-column label="操作" v-if="isAdmin">
        <template #default="scope">
          <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="新增设备">
      <el-form :model="form" label-width="120px">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="型号">
          <el-input v-model="form.model" />
        </el-form-item>
        <el-form-item label="生产厂商">
          <el-input v-model="form.manufacturer" />
        </el-form-item>
        <el-form-item label="所属实验室">
          <el-select v-model="form.labId" placeholder="选择实验室">
            <el-option v-for="lab in labs" :key="lab.id" :label="lab.name" :value="lab.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="采购日期">
          <el-date-picker v-model="form.purchaseDate" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" />
        </el-form-item>
        <el-form-item label="使用年限(年)">
          <el-input-number v-model="form.lifeSpan" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../api/request'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 'ADMIN')

const equipments = ref([])
const labs = ref([])
const search = ref('')
const dialogVisible = ref(false)
const form = ref({})

const filteredEquipments = computed(() => {
  if (!search.value) return equipments.value
  return equipments.value.filter(e => 
    e.name?.toLowerCase().includes(search.value.toLowerCase()) || 
    e.model?.toLowerCase().includes(search.value.toLowerCase())
  )
})

const getStatusType = (status) => {
  if (status === 'NORMAL') return 'success'
  if (status === 'BORROWED') return 'warning'
  if (status === 'REPAIRING') return 'danger'
  return 'info'
}

const getStatusText = (status) => {
  if (status === 'NORMAL') return '正常'
  if (status === 'BORROWED') return '借用中'
  if (status === 'REPAIRING') return '维修中'
  if (status === 'SCRAPPED') return '报废'
  return status
}

const fetchData = async () => {
  equipments.value = await request.get('/equipments')
  labs.value = await request.get('/labs')
}

const showAddDialog = () => {
  form.value = { price: 0, lifeSpan: 5 }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  // Construct payload
  const payload = {
    ...form.value,
    lab: { id: form.value.labId }
  }
  await request.post('/equipments', payload)
  dialogVisible.value = false
  fetchData()
  ElMessage.success('设备已添加')
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除？', '警告', { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }).then(async () => {
    await request.delete(`/equipments/${row.id}`)
    fetchData()
    ElMessage.success('已删除')
  })
}

onMounted(fetchData)
</script>

<style scoped>
.header-actions {
  margin-bottom: 20px;
  display: flex;
}
</style>
