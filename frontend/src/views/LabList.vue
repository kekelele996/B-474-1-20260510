<template>
  <div>
    <div class="header-actions" v-if="isAdmin">
      <el-button type="primary" @click="showAddDialog">新增实验室</el-button>
    </div>
    
    <el-table :data="labs" style="width: 100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="building" label="楼宇" />
      <el-table-column prop="room" label="房间号" />
      <el-table-column prop="picName" label="负责人" />
      <el-table-column prop="picPhone" label="电话" />
      <el-table-column prop="capacity" label="容量" />
      <el-table-column label="操作" v-if="isAdmin">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑实验室' : '新增实验室'">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="楼宇">
          <el-input v-model="form.building" />
        </el-form-item>
        <el-form-item label="房间号">
          <el-input v-model="form.room" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.picName" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.picPhone" />
        </el-form-item>
        <el-form-item label="容量">
          <el-input-number v-model="form.capacity" />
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

const labs = ref([])
const dialogVisible = ref(false)
const form = ref({})

const fetchLabs = async () => {
  labs.value = await request.get('/labs')
}

const showAddDialog = () => {
  form.value = { capacity: 0 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (form.value.id) {
    await request.put(`/labs/${form.value.id}`, form.value)
    ElMessage.success('实验室已更新')
  } else {
    await request.post('/labs', form.value)
    ElMessage.success('实验室已添加')
  }
  dialogVisible.value = false
  fetchLabs()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确认删除？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/labs/${row.id}`)
    fetchLabs()
    ElMessage.success('已删除')
  })
}

onMounted(fetchLabs)
</script>

<style scoped>
.header-actions {
  margin-bottom: 20px;
}
</style>
