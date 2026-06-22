<template>
  <div class="page-container">
    <!-- 统计概览 -->
    <div class="stats-overview">
      <el-card class="overview-card">
        <div class="overview-item">
          <div class="overview-number">{{ statistics.totalApplications }}</div>
          <div class="overview-label">总申请数</div>
        </div>
        <div class="overview-item">
          <div class="overview-number">{{ statistics.successfulClaims }}</div>
          <div class="overview-label">成功认领数</div>
        </div>
        <div class="overview-item">
          <div class="overview-number success-rate">{{ statistics.successRate }}%</div>
          <div class="overview-label">认领成功率</div>
        </div>
      </el-card>
    </div>

    <!-- 图表区域 -->
    <div class="chart-section">
      <el-card class="chart-card">
        <template #header>
          <div class="chart-header">
            <span>认领申请趋势图</span>
          </div>
        </template>
        <div ref="trendChartRef" class="chart-container"></div>
      </el-card>
    </div>

    <!-- 按分类统计 -->
    <div class="chart-section">
      <el-card class="chart-card">
        <template #header>
          <div class="chart-header">
            <span>各分类认领成功率</span>
          </div>
        </template>
        <div ref="categoryChartRef" class="chart-container"></div>
      </el-card>
    </div>

    <!-- 详细数据表格 -->
    <div class="table-section">
      <el-card class="table-card">
        <template #header>
          <div class="table-header">
            <span>认领申请明细</span>
          </div>
        </template>
        
        <el-table
          :data="tableData"
          border
          stripe
          style="width: 100%"
          class="custom-table"
        >
          <el-table-column prop="iazli_title" label="失物名称" min-width="120" />
          <el-table-column prop="kyufi_title" label="招领物品" min-width="120" />
          <el-table-column prop="username" label="申请人" min-width="100" />
          <el-table-column prop="li_categoryid" label="失物分类" min-width="100">
            <template #default="{ row }">
              {{ getCategoryName(row.li_categoryid) }}
            </template>
          </el-table-column>
          <el-table-column prop="fi_categoryid" label="招领分类" min-width="100">
            <template #default="{ row }">
              {{ getCategoryName(row.fi_categoryid) }}
            </template>
          </el-table-column>
          <el-table-column prop="ca_status" label="申请状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.ca_status)" size="small">
                {{ getStatusText(row.ca_status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="cd" label="申请时间" width="160" />
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
// 固定代码只能新增不能修改
import { 
  ref, 
  reactive, 
  onMounted, 
  onUpdated, 
  onBeforeUnmount, 
  computed, 
  watch, 
  watchEffect, 
  provide, 
  inject, 
  nextTick 
} from 'vue';

import { ElMessage, ElMessageBox } from 'element-plus'
import { request } from '@/http/index'; // 请求数据直接用这个
import { GlobalStore } from '@/stores';
const globalStore = GlobalStore();
import * as echarts from "echarts"; // echarts图表 需要时直接使用

/**
* 当前登录用户信息数据，包含用户的角色数据比如教练、商家等
* 使用方法：
- 获取用户基本信息 
const userInfo = globalStore.userInfo
返回值：{
    id:'用户id',
    user_name:'用户名称',
    avatar:'头像',
    role_id:'角色id',
}

*/

const userInfo = globalStore.userInfo

/**
以下属于全局组件可直接使用不要引入：
富文本编辑：<WangEditor height="400px" v-model:value="字段名称" />
单图上传：<UploadImg  v-model:imageUrl="字段名称" />
多图上传：<UploadManyImg  v-model:imageUrl="字段名称" />
文件上传： <UploadFile  v-model:fileUrl="字段名称" />
*/
// 固定代码只能新增不能修改

// 响应式数据
const tableData = ref([])
const categoryMap = ref({})
const statistics = ref({
  totalApplications: 0,
  successfulClaims: 0,
  successRate: 0
})

// 图表引用
const trendChartRef = ref(null)
const categoryChartRef = ref(null)

// 初始化数据
onMounted(async () => {
  await loadData()
  initCharts()
})

// 加载数据
async function loadData() {
  try {
    // 获取认领申请数据
    const claimRes = await request('/claimapply/index', { limit: 999 }, 'get')
    tableData.value = claimRes.data
    
    // 获取分类数据
    const categoryRes = await request('/itemcategory/index', { limit: 999 }, 'get')
    const categories = categoryRes.data
    // 构建分类ID到名称的映射
    categoryMap.value = {}
    categories.forEach(item => {
      categoryMap.value[item.id] = item.xfcic_name
    })
    
    // 计算统计数据
    calculateStatistics()
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

// 计算统计数据
function calculateStatistics() {
  const total = tableData.value.length
  const successful = tableData.value.filter(item => item.ca_status == 3).length
  const rate = total > 0 ? ((successful / total) * 100).toFixed(2) : 0
  
  statistics.value = {
    totalApplications: total,
    successfulClaims: successful,
    successRate: rate
  }
}

// 获取分类名称
function getCategoryName(categoryId) {
  return categoryMap.value[categoryId] || '未知分类'
}

// 获取状态文本
function getStatusText(status) {
  const statusMap = {
    2: '待审核',
    3: '审核通过',
    4: '审核拒绝'
  }
  return statusMap[status] || '未知状态'
}

// 获取状态类型
function getStatusType(status) {
  const typeMap = {
    2: 'warning',
    3: 'success',
    4: 'danger'
  }
  return typeMap[status] || 'info'
}

// 初始化图表
function initCharts() {
  nextTick(() => {
    initTrendChart()
    initCategoryChart()
  })
}

// 初始化趋势图
function initTrendChart() {
  if (!trendChartRef.value) return
  
  const chart = echarts.init(trendChartRef.value)
  
  // 按月份统计申请数量和成功数量
  const monthlyData = {}
  tableData.value.forEach(item => {
    const date = new Date(item.cd)
    const monthKey = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
    
    if (!monthlyData[monthKey]) {
      monthlyData[monthKey] = { applications: 0, successes: 0 }
    }
    
    monthlyData[monthKey].applications++
    if (item.ca_status == 3) {
      monthlyData[monthKey].successes++
    }
  })
  
  const months = Object.keys(monthlyData).sort()
  const applicationCounts = months.map(month => monthlyData[month].applications)
  const successCounts = months.map(month => monthlyData[month].successes)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['申请数量', '成功数量']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: [
      {
        type: 'category',
        data: months,
        axisTick: {
          alignWithLabel: true
        }
      }
    ],
    yAxis: [
      {
        type: 'value'
      }
    ],
    series: [
      {
        name: '申请数量',
        type: 'bar',
        barWidth: '35%',
        barGap: '30%',
        data: applicationCounts,
        itemStyle: {
          color: '#409EFF'
        }
      },
      {
        name: '成功数量',
        type: 'bar',
        barWidth: '35%',
        data: successCounts,
        itemStyle: {
          color: '#67C23A'
        }
      }
    ]
  }
  
  chart.setOption(option)
}

// 初始化分类成功率图表
function initCategoryChart() {
  if (!categoryChartRef.value) return
  
  const chart = echarts.init(categoryChartRef.value)
  
  // 按分类统计成功率
  const categoryStats = {}
  
  // 统计失物分类
  tableData.value.forEach(item => {
    const categoryId = item.li_categoryid
    const categoryName = getCategoryName(categoryId)
    
    if (!categoryStats[categoryName]) {
      categoryStats[categoryName] = { total: 0, success: 0 }
    }
    
    categoryStats[categoryName].total++
    if (item.ca_status == 3) {
      categoryStats[categoryName].success++
    }
  })
  
  const categories = Object.keys(categoryStats)
  const successRates = categories.map(cat => {
    const stats = categoryStats[cat]
    return stats.total > 0 ? ((stats.success / stats.total) * 100).toFixed(2) : 0
  })
  
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br/>{a}: {c}%'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: categories,
      axisLabel: {
        rotate: 45,
        fontSize: 12
      }
    },
    yAxis: {
      type: 'value',
      name: '成功率(%)',
      min: 0,
      max: 100
    },
    series: [
      {
        name: '认领成功率',
        type: 'bar',
        data: successRates,
        itemStyle: {
          color: '#5470C6'
        }
      }
    ]
  }
  
  chart.setOption(option)
}

// 监听窗口大小变化，重新调整图表大小
watch(() => window.innerWidth, () => {
  nextTick(() => {
    if (trendChartRef.value) {
      const trendChart = echarts.getInstanceByDom(trendChartRef.value)
      if (trendChart) trendChart.resize()
    }
    if (categoryChartRef.value) {
      const categoryChart = echarts.getInstanceByDom(categoryChartRef.value)
      if (categoryChart) categoryChart.resize()
    }
  })
})
</script>

<style scoped>
.page-container {
  padding: 24px;
  background: #f8fafc;
  min-height: 100vh;
}

/* 统计概览样式 */
.stats-overview {
  margin-bottom: 24px;
}

.overview-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.overview-card :deep(.el-card__body) {
  display: flex;
  justify-content: space-around;
  padding: 24px;
}

.overview-item {
  text-align: center;
  flex: 1;
}

.overview-number {
  font-size: 28px;
  font-weight: bold;
  color: #4f46e5;
  margin-bottom: 8px;
}

.success-rate {
  color: #10b981 !important;
}

.overview-label {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

/* 图表区域样式 */
.chart-section {
  margin-bottom: 24px;
}

.chart-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.chart-card :deep(.el-card__header) {
  background: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
  padding: 16px 24px;
  font-weight: 600;
  color: #334155;
}

.chart-header {
  font-size: 16px;
  font-weight: 600;
  color: #334155;
}

.chart-container {
  width: 100%;
  height: 400px;
}

/* 表格区域样式 */
.table-section {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.table-card :deep(.el-card__header) {
  background: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
  padding: 16px 24px;
  font-weight: 600;
  color: #334155;
}

.table-header {
  font-size: 16px;
  font-weight: 600;
  color: #334155;
}

.custom-table {
  border: none;
}

.custom-table :deep(.el-table__header th) {
  background: #f1f5f9;
  font-weight: 600;
  color: #334155;
}

.custom-table :deep(.el-table__body td) {
  color: #475569;
}
</style>