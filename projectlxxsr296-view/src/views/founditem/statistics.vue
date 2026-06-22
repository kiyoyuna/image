<template>
  <div class="page-container">
    <!-- 统计卡片区域 -->
    <div class="stats-cards">
      <el-card class="stat-card">
        <div class="card-content">
          <div class="card-icon bg-blue">
            <el-icon><Document /></el-icon>
          </div>
          <div class="card-info">
            <h3 class="card-number">{{ stats.total }}</h3>
            <p class="card-label">总招领数</p>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="card-content">
          <div class="card-icon bg-green">
            <el-icon><Check /></el-icon>
          </div>
          <div class="card-info">
            <h3 class="card-number">{{ stats.published }}</h3>
            <p class="card-label">已发布</p>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="card-content">
          <div class="card-icon bg-orange">
            <el-icon><User /></el-icon>
          </div>
          <div class="card-info">
            <h3 class="card-number">{{ stats.claimed }}</h3>
            <p class="card-label">已认领</p>
          </div>
        </div>
      </el-card>

      <el-card class="stat-card">
        <div class="card-content">
          <div class="card-icon bg-red">
            <el-icon><Close /></el-icon>
          </div>
          <div class="card-info">
            <h3 class="card-number">{{ stats.closed }}</h3>
            <p class="card-label">已关闭</p>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 图表区域 -->
    <div class="chart-section">
      <el-card class="chart-card">
        <template #header>
          <div class="chart-header">
            <span>招领状态分布</span>
          </div>
        </template>
        <div id="statusChart" class="chart-container"></div>
      </el-card>

      <el-card class="chart-card">
        <template #header>
          <div class="chart-header">
            <span>物品分类统计</span>
          </div>
        </template>
        <div id="categoryChart" class="chart-container"></div>
      </el-card>
    </div>

    <div class="chart-section">
      <el-card class="chart-card full-width">
        <template #header>
          <div class="chart-header">
            <span>招领趋势统计</span>
          </div>
        </template>
        <div id="trendChart" class="chart-container"></div>
      </el-card>
    </div>

    <!-- 数据表格 -->
    <div class="table-area">
      <el-table
        :data="tableData"
        border
        stripe
        style="width: 100%"
        class="custom-table"
      >
        <el-table-column prop="kyufi_title" label="物品名称" min-width="150" />
        <el-table-column prop="xfcic_name" label="物品分类" min-width="120" />
        <el-table-column prop="fi_foundplace" label="拾获地点" min-width="150" />
        <el-table-column prop="fi_foundtime" label="拾获时间" width="160" />
        <el-table-column prop="fi_status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.fi_status)">
              {{ getStatusText(row.fi_status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cd" label="创建时间" width="160" />
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-area">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[10, 20, 30, 50]"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          class="custom-pagination"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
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
import { request } from '@/http/index';
import { GlobalStore } from '@/stores';
import * as echarts from "echarts";
import * as Icons from "@element-plus/icons-vue";

const { Document, Check, User, Close } = Icons;

const globalStore = GlobalStore();
const userInfo = globalStore.userInfo

// 统计数据
const stats = reactive({
  total: 0,
  published: 0,
  claimed: 0,
  closed: 0
});

// 图表实例
let statusChart = null;
let categoryChart = null;
let trendChart = null;

// 表格数据
const tableData = ref([]);
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 页面加载
onMounted(async () => {
  initCharts();
  await fetchData();
});

// 销毁时清理图表
onBeforeUnmount(() => {
  if (statusChart) statusChart.dispose();
  if (categoryChart) categoryChart.dispose();
  if (trendChart) trendChart.dispose();
});

// 获取数据
async function fetchData() {
  try {
    const res = await request('/founditem/index', {
      limit: 999
    }, 'get');
    
    tableData.value = res.data || [];
    pagination.total = res.total || 0;
    
    // 计算统计信息
    calculateStats(res.data || []);
    
    // 更新图表
    updateCharts(res.data || []);
  } catch (error) {
    console.error('获取招领数据失败:', error);
  }
}

// 计算统计信息
function calculateStats(data) {
  stats.total = data.length;
  stats.published = data.filter(item => item.fi_status == 3).length;
  stats.claimed = data.filter(item => item.fi_status == 4).length;
  stats.closed = data.filter(item => item.fi_status == 5).length;
}

// 初始化图表
function initCharts() {
  // 状态分布图表
  statusChart = echarts.init(document.getElementById('statusChart'));
  // 分类统计图表
  categoryChart = echarts.init(document.getElementById('categoryChart'));
  // 趋势统计图表
  trendChart = echarts.init(document.getElementById('trendChart'));
}

// 更新图表
function updateCharts(data) {
  updateStatusChart(data);
  updateCategoryChart(data);
  updateTrendChart(data);
}

// 更新状态分布图表
function updateStatusChart(data) {
  const statusCount = {
    '待审核': 0,
    '已发布': 0,
    '已认领': 0,
    '已关闭': 0
  };

  data.forEach(item => {
    switch (item.fi_status) {
      case 2:
        statusCount['待审核']++;
        break;
      case 3:
        statusCount['已发布']++;
        break;
      case 4:
        statusCount['已认领']++;
        break;
      case 5:
        statusCount['已关闭']++;
        break;
    }
  });

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '招领状态',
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
          formatter: '{b}: {c}'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '16',
            fontWeight: 'bold'
          }
        },
        data: Object.entries(statusCount).map(([name, value]) => ({
          value,
          name
        }))
      }
    ]
  };
  
  statusChart.setOption(option);
}

// 更新分类统计图表
function updateCategoryChart(data) {
  const categoryMap = {};
  
  data.forEach(item => {
    if (item.xfcic_name) {
      categoryMap[item.xfcic_name] = (categoryMap[item.xfcic_name] || 0) + 1;
    }
  });

  const categories = Object.keys(categoryMap);
  const counts = Object.values(categoryMap);

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: categories,
      axisTick: {
        alignWithLabel: true
      }
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '数量',
        type: 'bar',
        barWidth: '60%',
        data: counts,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' }
          ])
        }
      }
    ]
  };
  
  categoryChart.setOption(option);
}

// 更新趋势统计图表
function updateTrendChart(data) {
  // 按创建时间分组统计
  const dateMap = {};
  
  data.forEach(item => {
    if (item.cd) {
      const date = item.cd.split(' ')[0]; // 取日期部分
      dateMap[date] = (dateMap[date] || 0) + 1;
    }
  });

  const dates = Object.keys(dateMap).sort();
  const counts = dates.map(date => dateMap[date]);

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '招领数量',
        type: 'line',
        smooth: true,
        lineStyle: {
          color: '#5470c6',
          width: 2
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              {
                offset: 0,
                color: 'rgba(84, 112, 198, 0.3)'
              },
              {
                offset: 1,
                color: 'rgba(84, 112, 198, 0.05)'
              }
            ]
          }
        },
        data: counts
      }
    ]
  };
  
  trendChart.setOption(option);
}

// 获取状态标签类型
function getStatusTagType(status) {
  switch (status) {
    case 2: return 'warning';
    case 3: return 'info';
    case 4: return 'success';
    case 5: return 'danger';
    default: return 'info';
  }
}

// 获取状态文本
function getStatusText(status) {
  switch (status) {
    case 2: return '待审核';
    case 3: return '已发布';
    case 4: return '已认领';
    case 5: return '已关闭';
    default: return '未知';
  }
}

// 分页相关方法
function handleSizeChange(size) {
  pagination.size = size;
  fetchData();
}

function handleCurrentChange(current) {
  pagination.current = current;
  fetchData();
}
</script>

<style scoped>
.page-container {
  padding: 24px;
  background: #f8fafc;
  min-height: 100vh;
  box-sizing: border-box;
  overflow-y: auto;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  border-radius: 12px;
  overflow: hidden;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.card-content {
  display: flex;
  align-items: center;
  padding: 16px;
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.card-icon i {
  font-size: 24px;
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

.bg-red {
  background: linear-gradient(135deg, #ef4444 0%, #f87171 100%);
}

.card-info {
  flex: 1;
}

.card-number {
  font-size: 24px;
  font-weight: bold;
  color: #1f2937;
  margin: 0 0 4px 0;
}

.card-label {
  font-size: 14px;
  color: #6b7280;
  margin: 0;
}

.chart-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.chart-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.chart-card.full-width {
  grid-column: 1 / -1;
}

.chart-header {
  font-weight: 600;
  color: #374151;
}

.chart-container {
  width: 100%;
  height: 400px;
}

.table-area {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin-top: 24px;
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

.pagination-area {
  padding: 20px 24px;
  border-top: 1px solid #e2e8f0;
  display: flex;
  justify-content: flex-end;
}

.custom-pagination :deep(.el-pagination__total) {
  margin-right: 20px;
  color: #64748b;
}

.custom-pagination :deep(.el-pagination .el-input__inner) {
  border-radius: 6px;
}
</style>
