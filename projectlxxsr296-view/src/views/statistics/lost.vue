<template>
  <div class="page-container">
    <!-- 图表统计区 -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon bg-blue">
              <i class="el-icon-document"></i>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ statistics.totalItems }}</div>
              <div class="stat-label">总失物数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon bg-green">
              <i class="el-icon-check"></i>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ statistics.claimedCount }}</div>
              <div class="stat-label">已认领</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon bg-orange">
              <i class="el-icon-clock"></i>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ statistics.pendingCount }}</div>
              <div class="stat-label">待认领</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon bg-red">
              <i class="el-icon-close"></i>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ statistics.claimRate }}%</div>
              <div class="stat-label">认领率</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 图表区域 -->
    <div class="charts-section">
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="chart-container">
            <h3>失物状态分布</h3>
            <div ref="statusChartRef" class="chart"></div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="chart-container">
            <h3>失物分类分布</h3>
            <div ref="categoryChartRef" class="chart"></div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="24">
          <div class="chart-container">
            <h3>失物时间趋势</h3>
            <div ref="trendChartRef" class="chart-large"></div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 数据表格区 -->
    <div class="table-area">
      <div class="table-header">
        <h3>失物数据明细</h3>
      </div>
      <el-table
        :data="tableData"
        border
        stripe
        style="width: 100%"
        class="custom-table"
      >
        <el-table-column prop="iazli_title" label="物品名称" min-width="150" />
        <el-table-column prop="xflc_name" label="分类" width="120" />
        <el-table-column prop="li_lostplace" label="丢失地点" min-width="150" />
        <el-table-column prop="li_losttime" label="丢失时间" width="160" />
        <el-table-column prop="li_status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.li_status)">
              {{ getStatusText(row.li_status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="发布者" width="120" />
        <el-table-column prop="cd" label="发布时间" width="160" />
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

// 图表引用
const statusChartRef = ref(null);
const categoryChartRef = ref(null);
const trendChartRef = ref(null);

// 统计数据
const statistics = reactive({
  totalItems: 0,
  claimedCount: 0,
  pendingCount: 0,
  claimRate: 0
});

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 表格数据
const tableData = ref([]);

// 图表实例
let statusChart = null;
let categoryChart = null;
let trendChart = null;

// 获取数据
const fetchData = async () => {
  const res = await request('/lostitem/index', {
    limit: 999
  }, 'get');
  
  tableData.value = res.data;
  pagination.total = res.total;
  
  // 计算统计数据
  calculateStatistics(res.data);
  
  // 渲染图表
  nextTick(() => {
    renderStatusChart(res.data);
    renderCategoryChart(res.data);
    renderTrendChart(res.data);
  });
};

// 计算统计数据
const calculateStatistics = (data) => {
  statistics.totalItems = data.length;
  statistics.claimedCount = data.filter(item => item.li_status == 4).length; // 已认领
  statistics.pendingCount = data.filter(item => item.li_status == 3).length; // 已发布（待认领）
  statistics.claimRate = statistics.totalItems > 0 
    ? Math.round((statistics.claimedCount / statistics.totalItems) * 100) 
    : 0;
};

// 渲染状态分布图表
const renderStatusChart = (data) => {
  if (!statusChartRef.value) return;
  
  statusChart = echarts.init(statusChartRef.value);
  
  const statusMap = {
    2: '待审核',
    3: '已发布',
    4: '已认领',
    5: '已关闭'
  };
  
  const statusCount = {};
  data.forEach(item => {
    const statusText = statusMap[item.li_status];
    statusCount[statusText] = (statusCount[statusText] || 0) + 1;
  });
  
  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'horizontal',
      bottom: 0
    },
    series: [
      {
        name: '状态分布',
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
          formatter: '{b}: {c} ({d}%)'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        data: Object.keys(statusCount).map(key => ({
          value: statusCount[key],
          name: key
        }))
      }
    ]
  };
  
  statusChart.setOption(option);
};

// 渲染分类分布图表
const renderCategoryChart = (data) => {
  if (!categoryChartRef.value) return;
  
  categoryChart = echarts.init(categoryChartRef.value);
  
  const categoryCount = {};
  data.forEach(item => {
    const category = item.xfcic_name;
    if (category) {
      categoryCount[category] = (categoryCount[category] || 0) + 1;
    }
  });
  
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
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: Object.keys(categoryCount)
    },
    series: [
      {
        name: '分类数量',
        type: 'bar',
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        data: Object.values(categoryCount)
      }
    ]
  };
  
  categoryChart.setOption(option);
};

// 渲染时间趋势图表
const renderTrendChart = (data) => {
  if (!trendChartRef.value) return;
  
  trendChart = echarts.init(trendChartRef.value);
  
  // 按月份统计
  const monthData = {};
  data.forEach(item => {
    const date = new Date(item.cd);
    const monthKey = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`;
    
    if (!monthData[monthKey]) {
      monthData[monthKey] = 0;
    }
    monthData[monthKey]++;
  });
  
  const sortedMonths = Object.keys(monthData).sort();
  const seriesData = sortedMonths.map(month => monthData[month]);
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['失物数量']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: sortedMonths
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '失物数量',
        type: 'line',
        smooth: true,
        lineStyle: {
          color: '#409EFF'
        },
        areaStyle: {
          opacity: 0.1
        },
        data: seriesData
      }
    ]
  };
  
  trendChart.setOption(option);
};

// 获取状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case 2:
      return 'warning';
    case 3:
      return 'info';
    case 4:
      return 'success';
    case 5:
      return 'danger';
    default:
      return 'info';
  }
};

// 获取状态文本
const getStatusText = (status) => {
  switch (status) {
    case 2:
      return '待审核';
    case 3:
      return '已发布';
    case 4:
      return '已认领';
    case 5:
      return '已关闭';
    default:
      return '未知';
  }
};

// 分页相关方法
const handleSizeChange = (val) => {
  pagination.size = val;
  fetchData();
};

const handleCurrentChange = (val) => {
  pagination.current = val;
  fetchData();
};

// 页面加载时获取数据
onMounted(() => {
  fetchData();
});

// 组件卸载时销毁图表
onBeforeUnmount(() => {
  if (statusChart) {
    statusChart.dispose();
  }
  if (categoryChart) {
    categoryChart.dispose();
  }
  if (trendChart) {
    trendChart.dispose();
  }
});
</script>

    

<style scoped>
.page-container {
  padding: 24px;
  background: #f8fafc;
  min-height: 100vh;
}

/* 统计卡片样式 */
.stats-cards {
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
  color: white;
}

.bg-blue {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
}

.bg-green {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.bg-orange {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.bg-red {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #1f2937;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #6b7280;
}

/* 图表区域 */
.charts-section {
  margin-bottom: 24px;
}

.chart-container {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin-bottom: 20px;
}

.chart-container h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.chart {
  height: 300px;
  width: 100%;
}

.chart-large {
  height: 400px;
  width: 100%;
}

/* 表格区域 */
.table-area {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.table-header {
  padding: 20px 24px;
  border-bottom: 1px solid #e5e7eb;
}

.table-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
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

/* 分页区域 */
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