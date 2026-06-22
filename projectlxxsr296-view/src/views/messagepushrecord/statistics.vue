<template>
  <div class="page-container">
    <!-- 统计卡片区域 -->
    <div class="stats-cards">
      <el-card class="stat-card">
        <div class="stat-item">
          <div class="stat-icon bg-blue">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ statistics.totalMessages }}</p>
            <p class="stat-label">总推送数</p>
          </div>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-item">
          <div class="stat-icon bg-green">
            <el-icon><Check /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ statistics.totalReads }}</p>
            <p class="stat-label">总阅读数</p>
          </div>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-item">
          <div class="stat-icon bg-orange">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ statistics.readRate }}%</p>
            <p class="stat-label">平均阅读率</p>
          </div>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="stat-item">
          <div class="stat-icon bg-purple">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ statistics.totalTargets }}</p>
            <p class="stat-label">目标用户数</p>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 图表区域 -->
    <div class="chart-section">
      <el-card class="chart-card">
        <template #header>
          <div class="chart-header">
            <span>消息推送趋势图</span>
          </div>
        </template>
        <div ref="trendChartRef" class="chart-container"></div>
      </el-card>
    </div>

    <div class="chart-section">
      <el-card class="chart-card">
        <template #header>
          <div class="chart-header">
            <span>按类型统计</span>
          </div>
        </template>
        <div ref="typeChartRef" class="chart-container"></div>
      </el-card>
    </div>

    <!-- 数据表格区 -->
    <div class="table-area">
      <el-table
        :data="tableData"
        border
        stripe
        style="width: 100%"
        class="custom-table"
      >
        <el-table-column prop="mp_title" label="消息标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="mp_targettype" label="目标类型" width="120">
          <template #default="{ row }">
            <el-tag :type="row.mp_targettype == 2 ? 'info' : 'primary'">
              {{ row.mp_targettype == 2 ? '指定用户' : '全部用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="mp_sendcount" label="发送数量" width="100" align="center" />
        <el-table-column prop="mp_readcount" label="已读数量" width="100" align="center" />
        <el-table-column prop="readRate" label="阅读率" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getReadRateType(row)">
              {{ getReadRateText(row) }}%
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cd" label="创建时间" width="160" />
      </el-table>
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
import * as Icons from "@element-plus/icons-vue" // 全部导入
const { Document, Check, TrendCharts, User } = Icons // 解构需要的图标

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
const statistics = ref({
  totalMessages: 0,
  totalReads: 0,
  readRate: 0,
  totalTargets: 0
})

// 图表引用
const trendChartRef = ref(null)
const typeChartRef = ref(null)
let trendChart = null
let typeChart = null

// 计算阅读率类型
const getReadRateType = (row) => {
  const rate = (row.mp_readcount / row.mp_sendcount) * 100
  if (rate >= 80) return 'success'
  if (rate >= 50) return 'warning'
  return 'danger'
}

// 计算阅读率文本
const getReadRateText = (row) => {
  return ((row.mp_readcount / row.mp_sendcount) * 100).toFixed(2)
}

// 初始化数据
const init = async () => {
  try {
    const res = await request('/messagepushrecord/index', {
      limit: 999
    }, 'get')
    
    // 处理数据
    const processedData = res.data.map(item => ({
      ...item,
      readRate: item.mp_sendcount > 0 ? ((item.mp_readcount / item.mp_sendcount) * 100).toFixed(2) : 0
    }))
    
    tableData.value = processedData
    
    // 计算统计信息
    calculateStatistics(res.data)
    
    // 渲染图表
    nextTick(() => {
      renderTrendChart(res.data)
      renderTypeChart(res.data)
    })
  } catch (error) {
    console.error('获取数据失败:', error)
  }
}

// 计算统计信息
const calculateStatistics = (data) => {
  let totalMessages = 0
  let totalReads = 0
  let totalTargets = 0
  
  data.forEach(item => {
    totalMessages += 1
    totalReads += item.mp_readcount || 0
    totalTargets += item.mp_sendcount || 0
  })
  
  const readRate = totalMessages > 0 ? ((totalReads / totalTargets) * 100).toFixed(2) : 0
  
  statistics.value = {
    totalMessages,
    totalReads,
    readRate,
    totalTargets
  }
}

// 渲染趋势图
const renderTrendChart = (data) => {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  
  // 按日期分组数据
  const dateMap = new Map()
  data.forEach(item => {
    const date = item.cd.split(' ')[0] // 取日期部分
    if (!dateMap.has(date)) {
      dateMap.set(date, { sendCount: 0, readCount: 0 })
    }
    const dayData = dateMap.get(date)
    dayData.sendCount += item.mp_sendcount || 0
    dayData.readCount += item.mp_readcount || 0
  })
  
  const dates = Array.from(dateMap.keys()).sort()
  const sendCounts = dates.map(date => dateMap.get(date).sendCount)
  const readCounts = dates.map(date => dateMap.get(date).readCount)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      }
    },
    legend: {
      data: ['发送数量', '已读数量']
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
        boundaryGap: false,
        data: dates
      }
    ],
    yAxis: [
      {
        type: 'value'
      }
    ],
    series: [
      {
        name: '发送数量',
        type: 'line',
        stack: '总量',
        areaStyle: {},
        emphasis: {
          focus: 'series'
        },
        data: sendCounts
      },
      {
        name: '已读数量',
        type: 'line',
        stack: '总量',
        areaStyle: {},
        emphasis: {
          focus: 'series'
        },
        data: readCounts
      }
    ]
  }
  
  trendChart.setOption(option)
}

// 渲染类型统计图
const renderTypeChart = (data) => {
  if (!typeChartRef.value) return
  
  typeChart = echarts.init(typeChartRef.value)
  
  // 按类型统计
  const typeStats = {
    '指定用户': 0,
    '全部用户': 0
  }
  
  data.forEach(item => {
    if (item.mp_targettype == 2) {
      typeStats['指定用户'] += 1
    } else {
      typeStats['全部用户'] += 1
    }
  })
  
  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'horizontal',
      top: '5%'
    },
    series: [
      {
        name: '目标类型分布',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}: {c}条 ({d}%)'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '16',
            fontWeight: 'bold'
          }
        },
        data: [
          { value: typeStats['指定用户'], name: '指定用户' },
          { value: typeStats['全部用户'], name: '全部用户' }
        ]
      }
    ]
  }
  
  typeChart.setOption(option)
}

// 页面销毁时清理图表
onBeforeUnmount(() => {
  if (trendChart) {
    trendChart.dispose()
  }
  if (typeChart) {
    typeChart.dispose()
  }
})

// 初始化
onMounted(() => {
  init()
})
</script>

<style scoped>
.page-container {
  padding: 24px;
  background: #f8fafc;
  min-height: 100vh;
}

/* 统计卡片区域 */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 16px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  color: white;
}

.bg-blue {
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
}

.bg-green {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
}

.bg-orange {
  background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
}

.bg-purple {
  background: linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #1f2937;
  margin: 0 0 4px 0;
}

.stat-label {
  font-size: 14px;
  color: #6b7280;
  margin: 0;
}

/* 图表区域 */
.chart-section {
  margin-bottom: 24px;
}

.chart-card {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.chart-header {
  font-weight: 600;
  color: #374151;
}

.chart-container {
  width: 100%;
  height: 400px;
}

/* 表格区域 */
.table-area {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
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