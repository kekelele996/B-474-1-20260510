<template>
  <div>
    <div class="header-actions">
      <el-form :inline="true" size="small">
        <el-form-item label="状态筛选">
          <el-select v-model="filters.status" placeholder="全部状态" clearable @change="fetchBorrows">
            <el-option label="待审批" value="PENDING" />
            <el-option label="已批准" value="APPROVED" />
            <el-option label="已归还" value="RETURNED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="逾期筛选">
          <el-select v-model="filters.overdue" placeholder="全部" clearable @change="fetchBorrows">
            <el-option label="已逾期" :value="true" />
            <el-option label="未逾期" :value="false" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="isTeacher">
          <el-button type="primary" @click="showApplyDialog">申请借用</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="borrows" style="width: 100%" :row-class-name="tableRowClassName">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="equipment.name" label="设备" />
      <el-table-column prop="applicant.name" label="申请人" />
      <el-table-column prop="startTime" label="开始时间" width="160" />
      <el-table-column prop="endTime" label="结束时间" width="160" />
      <el-table-column label="状态" width="140">
        <template #default="scope">
          <div>
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
            <el-tag v-if="scope.row.overdue" type="danger" size="small" style="margin-left: 5px;">逾期</el-tag>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="approver.name" label="审批人" width="100">
        <template #default="scope">
          <span v-if="scope.row.approver">{{ scope.row.approver.name }}</span>
          <span v-else style="color: #999;">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="approveDate" label="审批时间" width="160">
        <template #default="scope">
          <span v-if="scope.row.approveDate">{{ scope.row.approveDate }}</span>
          <span v-else style="color: #999;">-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250">
        <template #default="scope">
          <div v-if="isAdmin && scope.row.status === 'PENDING'">
            <el-button type="success" size="small" @click="handleApprove(scope.row)">批准</el-button>
            <el-button type="danger" size="small" @click="handleReject(scope.row)">拒绝</el-button>
          </div>
          <div v-if="scope.row.status === 'PENDING' && (isAdmin || scope.row.applicant.id === userStore.user.id)">
            <el-button type="warning" size="small" @click="handleCancel(scope.row)">取消</el-button>
          </div>
          <div v-if="scope.row.status === 'APPROVED' && (isAdmin || isTeacher)">
            <el-button :type="scope.row.overdue ? 'danger' : 'primary'" size="small" @click="handleReturn(scope.row)">
              {{ scope.row.overdue ? '逾期归还' : '归还' }}
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" title="申请借用">
      <el-form :model="form" label-width="100px">
        <el-form-item label="设备">
          <el-select v-model="form.equipmentId" placeholder="选择设备" filterable>
            <el-option 
              v-for="eq in equipments" 
              :key="eq.id" 
              :label="`${eq.name} (${eq.code})`" 
              :value="eq.id" 
              :disabled="eq.status !== 'NORMAL'"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="借用时间">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="用途">
          <el-input v-model="form.purpose" type="textarea" />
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

const borrows = ref([])
const equipments = ref([])
const dialogVisible = ref(false)
const form = ref({})
const dateRange = ref([])

const filters = ref({
  status: null,
  overdue: null
})

const fetchBorrows = async () => {
  const params = {}
  if (isTeacher.value) {
    params.userId = userStore.user.id
  }
  if (filters.value.status) {
    params.status = filters.value.status
  }
  if (filters.value.overdue !== null && filters.value.overdue !== undefined) {
    params.overdue = filters.value.overdue
  }
  borrows.value = await request.get('/borrows', { params })
}

const tableRowClassName = ({ row }) => {
  if (row.overdue) {
    return 'overdue-row'
  }
  return ''
}

const showApplyDialog = async () => {
  equipments.value = await request.get('/equipments')
  form.value = {}
  dateRange.value = []
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.equipmentId || !dateRange.value || dateRange.value.length < 2) {
    ElMessage.error('请填写完整信息')
    return
  }
  
  const payload = {
    equipment: { id: form.value.equipmentId },
    applicant: { id: userStore.user.id },
    startTime: dateRange.value[0],
    endTime: dateRange.value[1],
    purpose: form.value.purpose,
    applyDate: new Date().toISOString().replace('T', ' ').split('.')[0]
  }

  try {
    await request.post('/borrows', payload)
    dialogVisible.value = false
    fetchBorrows()
    ElMessage.success('申请已提交')
  } catch (e) {
    // handled in request.js
  }
}

const handleApprove = async (row) => {
  await request.put(`/borrows/${row.id}/approve?approverId=${userStore.user.id}`)
  fetchBorrows()
  ElMessage.success('已批准')
}

const handleReject = async (row) => {
  await request.put(`/borrows/${row.id}/reject?approverId=${userStore.user.id}`)
  fetchBorrows()
  ElMessage.success('已拒绝')
}

const handleReturn = async (row) => {
  await request.put(`/borrows/${row.id}/return`)
  fetchBorrows()
  ElMessage.success('已归还')
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确认取消申请？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/borrows/${row.id}`)
    fetchBorrows()
    ElMessage.success('已取消')
  })
}

const getStatusType = (status) => {
  if (status === 'APPROVED') return 'success'
  if (status === 'PENDING') return 'warning'
  if (status === 'RETURNED') return 'info'
  return 'danger'
}

const getStatusText = (status) => {
  if (status === 'APPROVED') return '已批准'
  if (status === 'PENDING') return '待审批'
  if (status === 'RETURNED') return '已归还'
  if (status === 'REJECTED') return '已拒绝'
  return status
}

onMounted(fetchBorrows)
</script>

<style scoped>
.header-actions {
  margin-bottom: 20px;
}

:deep(.overdue-row) {
  background-color: #fef0f0 !important;
}

:deep(.overdue-row:hover) {
  background-color: #fde2e2 !important;
}
</style>
