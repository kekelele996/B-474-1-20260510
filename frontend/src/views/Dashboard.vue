<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>设备总数</template>
          <div class="stat-value">{{ stats.equipmentCount }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>当前借用</template>
          <div class="stat-value">{{ stats.borrowCount }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>待维修</template>
          <div class="stat-value">{{ stats.repairCount }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="overdue-card">
          <template #header>逾期未还</template>
          <div class="stat-value overdue-value">{{ stats.overdue }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px;">
      <template #header>逾期提醒</template>
      <el-alert
        v-if="stats.overdue > 0"
        :title="`有 ${stats.overdue} 台设备已逾期未还，请及时处理！`"
        type="error"
        show-icon
        :closable="false"
      />
      <div v-else>
        <el-alert
          title="当前没有逾期设备"
          type="success"
          show-icon
          :closable="false"
        />
      </div>
      
      <div v-if="overdueList.length > 0" style="margin-top: 20px;">
        <h4>逾期设备列表：</h4>
        <el-table :data="overdueList" size="small">
          <el-table-column prop="equipment.name" label="设备名称" />
          <el-table-column prop="applicant.name" label="借用人" />
          <el-table-column prop="endTime" label="应归还时间" width="160" />
          <el-table-column label="逾期状态">
            <template #default>
              <el-tag type="danger" size="small">已逾期</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../api/request'

const stats = ref({
  equipmentCount: 0,
  borrowCount: 0,
  repairCount: 0,
  overdue: 0
})

const overdueList = ref([])

onMounted(async () => {
  try {
    const equips = await request.get('/equipments')
    stats.value.equipmentCount = equips.length
    
    const borrowStats = await request.get('/borrows/stats')
    stats.value.borrowCount = borrowStats.borrowCount || 0
    stats.value.overdue = borrowStats.overdueCount || 0
    
    if (stats.value.overdue > 0) {
      overdueList.value = await request.get('/borrows/overdue')
    }

    const repairs = await request.get('/repairs')
    stats.value.repairCount = repairs.filter(r => r.status !== 'FINISHED').length
  } catch (e) {
    console.error(e)
  }
})
</script>

<style scoped>
.stat-value {
  font-size: 24px;
  font-weight: bold;
  text-align: center;
  color: #409EFF;
}

.overdue-card .stat-value {
  color: #F56C6C;
}

.overdue-value {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.6;
  }
}
</style>
