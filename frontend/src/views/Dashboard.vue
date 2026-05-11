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
          <template #header>逾期未还</template>
          <div class="stat-value stat-overdue">{{ stats.overdueCount }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <template #header>待维修</template>
          <div class="stat-value">{{ stats.repairCount }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px;">
      <template #header>提醒</template>
      <el-alert
        v-if="stats.overdueCount > 0"
        :title="`有 ${stats.overdueCount} 台设备已逾期未还，请尽快处理！`"
        type="error"
        show-icon
        :closable="false"
      />
      <div v-else>暂无提醒。</div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../api/request'

const stats = ref({
  equipmentCount: 0,
  borrowCount: 0,
  overdueCount: 0,
  repairCount: 0
})

onMounted(async () => {
  try {
    const equips = await request.get('/equipments')
    stats.value.equipmentCount = equips.length

    const borrows = await request.get('/borrows')
    stats.value.borrowCount = borrows.filter(b => b.status === 'APPROVED').length

    const overdueStats = await request.get('/borrows/overdue/stats')
    stats.value.overdueCount = overdueStats.overdueCount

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
.stat-overdue {
  color: #F56C6C;
}
</style>
