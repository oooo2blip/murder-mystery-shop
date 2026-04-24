<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6" v-for="(card, index) in statCards" :key="index">
        <el-card class="stat-card" :body-style="{ padding: '20px' }">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-label">{{ card.label }}</p>
              <p class="stat-value">{{ card.value }}</p>
              <p class="stat-trend" :class="card.trend > 0 ? 'up' : 'down'">
                <el-icon v-if="card.trend > 0"><TrendCharts /></el-icon>
                <el-icon v-else><BottomRight /></el-icon>
                {{ Math.abs(card.trend) }}% 较昨日
              </p>
            </div>
            <div class="stat-icon" :style="{ background: card.iconBg }">
              <el-icon :size="28" :color="card.iconColor">
                <component :is="card.icon" />
              </el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>收入趋势</span>
              <el-radio-group v-model="timeRange" size="small">
                <el-radio-button label="week">本周</el-radio-button>
                <el-radio-button label="month">本月</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div class="chart-placeholder">
            <div class="chart-lines">
              <div class="line-item" v-for="(income, index) in incomeData" :key="index">
                <div class="line-bar" :style="{ height: (income / maxIncome * 100) + '%' }">
                  <span class="bar-value">¥{{ income }}</span>
                </div>
                <span class="line-label">{{ incomeDates[index] }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card>
          <template #header>
            <span>最近预约</span>
          </template>
          <el-table :data="recentBookings" style="width: 100%" :show-header="false">
            <el-table-column prop="contactName" width="80">
              <template #default="{ row }">
                <el-avatar :size="36" class="booking-avatar">
                  {{ row.contactName.charAt(0) }}
                </el-avatar>
              </template>
            </el-table-column>
            <el-table-column prop="contactName">
              <template #default="{ row }">
                <div class="booking-info">
                  <p class="booking-name">{{ row.contactName }}</p>
                  <p class="booking-detail">{{ row.scriptName }} · {{ row.playerCount }}人</p>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="status" width="60" align="right">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="small">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>今日场次</span>
          </template>
          <div class="session-list">
            <div class="session-item" v-for="session in todaySessions" :key="session.id">
              <div class="session-time">
                <span class="time-start">{{ session.startTime }}</span>
                <span class="time-end">- {{ session.endTime }}</span>
              </div>
              <div class="session-info">
                <p class="session-name">{{ session.scriptName }}</p>
                <p class="session-room">{{ session.room }} · {{ session.dm || '未分配DM' }}</p>
              </div>
              <el-tag :type="session.status === 1 ? 'success' : 'info'" size="small">
                {{ session.status === 1 ? '进行中' : '已结束' }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card>
          <template #header>
            <span>热门剧本</span>
          </template>
          <div class="script-list">
            <div class="script-item" v-for="(script, index) in hotScripts" :key="script.id">
              <span class="script-rank" :class="'rank-' + (index + 1)">{{ index + 1 }}</span>
              <div class="script-info">
                <p class="script-name">{{ script.name }}</p>
                <p class="script-type">{{ script.type }} · {{ script.playerCount }}人</p>
              </div>
              <span class="script-count">{{ script.count }}场</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <router-link to="/bookings" class="action-item">
              <el-icon :size="32" color="#10b981"><Plus /></el-icon>
              <span>新增预约</span>
            </router-link>
            <router-link to="/sessions" class="action-item">
              <el-icon :size="32" color="#3b82f6"><Calendar /></el-icon>
              <span>场次管理</span>
            </router-link>
            <router-link to="/members" class="action-item">
              <el-icon :size="32" color="#8b5cf6"><UserFilled /></el-icon>
              <span>会员管理</span>
            </router-link>
            <router-link to="/orders" class="action-item">
              <el-icon :size="32" color="#f59e0b"><Ticket /></el-icon>
              <span>订单查看</span>
            </router-link>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { getStats, getRecentBookings, getIncomeTrend } from '@/api/dashboard'

const timeRange = ref('week')
const statCards = ref([
  { label: '剧本总数', value: 0, trend: 12, icon: 'Document', iconBg: '#d1fae5', iconColor: '#059669' },
  { label: '今日预约', value: 0, trend: 8, icon: 'Calendar', iconBg: '#dbeafe', iconColor: '#2563eb' },
  { label: '今日收入', value: '¥0', trend: 15, icon: 'Money', iconBg: '#fef3c7', iconColor: '#d97706' },
  { label: '会员总数', value: 0, trend: 5, icon: 'User', iconBg: '#ede9fe', iconColor: '#7c3aed' }
])

const incomeDates = ref([])
const incomeData = ref([])
const recentBookings = ref([])

const maxIncome = computed(() => Math.max(...incomeData.value, 1))

const todaySessions = ref([
  { id: 1, scriptName: '恐怖游轮', startTime: '14:00', endTime: '17:30', room: 'A101', dm: '张三', status: 1 },
  { id: 2, scriptName: '死者在幻夜中醒来', startTime: '19:00', endTime: '23:00', room: 'A102', dm: '李四', status: 2 },
  { id: 3, scriptName: '年轮', startTime: '20:00', endTime: '23:30', room: 'B201', dm: null, status: 1 }
])

const hotScripts = ref([
  { id: 1, name: '年轮', type: '硬核推理', playerCount: 5, count: 128 },
  { id: 2, name: '恐怖游轮', type: '恐怖惊悚', playerCount: 6, count: 96 },
  { id: 3, name: '死者在幻夜中醒来', type: '硬核推理', playerCount: 7, count: 85 },
  { id: 4, name: '青楼', type: '欢乐机制', playerCount: 7, count: 72 },
  { id: 5, name: '窗边的女人', type: '恐怖推理', playerCount: 6, count: 65 }
])

const getStatusType = (status) => {
  const statusMap = { 1: 'success', 2: 'warning', 3: 'info', 4: 'danger' }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = { 1: '待确认', 2: '已确认', 3: '已完成', 4: '已取消' }
  return statusMap[status] || '未知'
}

const fetchData = async () => {
  try {
    const [statsRes, bookingsRes, incomeRes] = await Promise.all([
      getStats(),
      getRecentBookings(),
      getIncomeTrend()
    ])
    
    statCards.value[0].value = statsRes.data.scriptCount
    statCards.value[1].value = statsRes.data.todayBookingCount
    statCards.value[2].value = '¥' + statsRes.data.todayIncome
    statCards.value[3].value = statsRes.data.memberCount
    
    recentBookings.value = bookingsRes.data || []
    incomeDates.value = incomeRes.data.dates || []
    incomeData.value = incomeRes.data.incomes || []
  } catch (error) {
    console.error('获取看板数据失败:', error)
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.dashboard-container {
  padding: 0;
}

.mt-20 {
  margin-top: 20px;
}

.stat-card {
  border: none;
  border-radius: 8px;
  transition: transform 0.2s, box-shadow 0.2s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-label {
  color: #6b7280;
  font-size: 14px;
  margin: 0 0 8px 0;
}

.stat-value {
  color: #1f2937;
  font-size: 28px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.stat-trend {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
  margin: 0;
}

.stat-trend.up {
  color: #10b981;
}

.stat-trend.down {
  color: #ef4444;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-placeholder {
  height: 300px;
  display: flex;
  align-items: flex-end;
  padding: 20px 0;
}

.chart-lines {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  width: 100%;
  height: 260px;
}

.line-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 60px;
  height: 100%;
  justify-content: flex-end;
}

.line-bar {
  width: 40px;
  background: linear-gradient(180deg, #10b981 0%, #059669 100%);
  border-radius: 4px 4px 0 0;
  position: relative;
  transition: height 0.3s ease;
  min-height: 20px;
}

.bar-value {
  position: absolute;
  top: -24px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 12px;
  color: #6b7280;
  white-space: nowrap;
}

.line-label {
  font-size: 12px;
  color: #6b7280;
  margin-top: 8px;
}

.booking-avatar {
  background-color: #10b981;
}

.booking-info {
  margin-left: 0;
}

.booking-name {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  color: #1f2937;
}

.booking-detail {
  margin: 2px 0 0 0;
  font-size: 12px;
  color: #6b7280;
}

.session-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.session-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
}

.session-time {
  display: flex;
  flex-direction: column;
  margin-right: 16px;
  min-width: 80px;
}

.time-start {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.time-end {
  font-size: 12px;
  color: #6b7280;
}

.session-info {
  flex: 1;
}

.session-name {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  color: #1f2937;
}

.session-room {
  margin: 2px 0 0 0;
  font-size: 12px;
  color: #6b7280;
}

.script-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.script-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
}

.script-rank {
  width: 24px;
  height: 24px;
  border-radius: 4px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 12px;
  font-weight: 600;
  margin-right: 12px;
}

.script-rank.rank-1 {
  background: #fbbf24;
  color: #fff;
}

.script-rank.rank-2 {
  background: #9ca3af;
  color: #fff;
}

.script-rank.rank-3 {
  background: #d97706;
  color: #fff;
}

.script-rank.rank-4,
.script-rank.rank-5 {
  background: #e5e7eb;
  color: #6b7280;
}

.script-info {
  flex: 1;
}

.script-name {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  color: #1f2937;
}

.script-type {
  margin: 2px 0 0 0;
  font-size: 12px;
  color: #6b7280;
}

.script-count {
  font-size: 14px;
  font-weight: 500;
  color: #10b981;
}

.quick-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px 12px;
  background: #f9fafb;
  border-radius: 8px;
  text-decoration: none;
  color: #6b7280;
  transition: all 0.2s;
}

.action-item:hover {
  background: #f0fdf4;
  transform: translateY(-2px);
}

.action-item span {
  margin-top: 8px;
  font-size: 13px;
}
</style>
