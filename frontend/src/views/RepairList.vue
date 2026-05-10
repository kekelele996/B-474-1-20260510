<template>
  <div>
    <div class="header-actions" v-if="isTeacher">
      <el-button type="primary" @click="showReportDialog">申请报修</el-button>
    </div>

    <el-table :data="repairs" style="width: 100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="equipment.name" label="设备" />
      <el-table-column prop="description" label="故障描述" />
      <el-table-column prop="reportDate" label="报修日期" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'FINISHED' ? 'success' : 'danger'">{{ getStatusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="finishDate" label="完成日期" />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button 
            v-if="isAdmin && scope.row.status !== 'FINISHED'" 
            type="success" 
            size="small" 
            @click="handleFinish(scope.row)"
          >完成维修</el-button>
          <el-button 
            v-if="scope.row.status === 'REPORTED' && (isAdmin || scope.row.reporter.id === userStore.user.id)"
            type="danger" 
            size="small" 
            @click="handleCancel(scope.row)"
          >取消报修</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="申请报修">
      <el-form :model="form" label-width="100px">
        <el-form-item label="设备">
          <el-select v-model="form.equipmentId" placeholder="选择设备" filterable>
            <el-option 
              v-for="eq in equipments" 
              :key="eq.id" 
              :label="`${eq.name} (${eq.code})`" 
              :value="eq.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="故障描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="维修单位">
          <el-input v-model="form.repairCompany" />
        </el-form-item>
        <el-form-item label="维修费用">
          <el-input-number v-model="form.cost" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交</el-button>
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
const isTeacher = computed(() => userStore.role === 'TEACHER')

const repairs = ref([])
const equipments = ref([])
const dialogVisible = ref(false)
const form = ref({})

const fetchRepairs = async () => {
  repairs.value = await request.get('/repairs')
}

const showReportDialog = async () => {
  equipments.value = await request.get('/equipments')
  form.value = { cost: 0 }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const payload = {
    equipment: { id: form.value.equipmentId },
    description: form.value.description,
    repairCompany: form.value.repairCompany,
    cost: form.value.cost,
    reporter: { id: userStore.user.id }
  }
  await request.post('/repairs', payload)
  dialogVisible.value = false
  fetchRepairs()
  ElMessage.success('已报修')
}

const handleFinish = async (row) => {
  await request.put(`/repairs/${row.id}/finish`)
  fetchRepairs()
  ElMessage.success('维修已完成')
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确认取消报修？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/repairs/${row.id}`)
    fetchRepairs()
    ElMessage.success('已取消')
  })
}

const getStatusText = (status) => {
  if (status === 'REPORTED') return '已上报'
  if (status === 'IN_PROGRESS') return '维修中'
  if (status === 'FINISHED') return '已完成'
  return status
}

onMounted(fetchRepairs)
</script>

<style scoped>
.header-actions {
  margin-bottom: 20px;
}
</style>
