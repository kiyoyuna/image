<template>
	<div class="page-container">
		<!-- 图表展示区 -->
		<div class="charts-area">
			<el-row :gutter="20" class="chart-row">
				<el-col :span="6">
					<div class="chart-card">
						<div class="chart-header">
							<h3>总招领数</h3>
						</div>
						<div class="chart-content">
							<div class="number">{{ statistics.total }}</div>
						</div>
					</div>
				</el-col>
				<el-col :span="6">
					<div class="chart-card">
						<div class="chart-header">
							<h3>已发布</h3>
						</div>
						<div class="chart-content">
							<div class="number">{{ statistics.published }}</div>
						</div>
					</div>
				</el-col>
				<el-col :span="6">
					<div class="chart-card">
						<div class="chart-header">
							<h3>已认领</h3>
						</div>
						<div class="chart-content">
							<div class="number">{{ statistics.claimed }}</div>
						</div>
					</div>
				</el-col>
				<el-col :span="6">
					<div class="chart-card">
						<div class="chart-header">
							<h3>认领率</h3>
						</div>
						<div class="chart-content">
							<div class="number">{{ statistics.claimRate }}%</div>
						</div>
					</div>
				</el-col>
			</el-row>

			<el-row :gutter="20" class="chart-row">
				<el-col :span="12">
					<div class="chart-card chart-full">
						<div class="chart-header">
							<h3>招领状态分布</h3>
						</div>
						<div class="chart-content">
							<div id="statusChart" class="chart-container"></div>
						</div>
					</div>
				</el-col>
				<el-col :span="12">
					<div class="chart-card chart-full">
						<div class="chart-header">
							<h3>物品分类分布</h3>
						</div>
						<div class="chart-content">
							<div id="categoryChart" class="chart-container"></div>
						</div>
					</div>
				</el-col>
			</el-row>

			<el-row :gutter="20" class="chart-row">
				<el-col :span="24">
					<div class="chart-card chart-full">
						<div class="chart-header">
							<h3>招领数量趋势</h3>
						</div>
						<div class="chart-content">
							<div id="trendChart" class="chart-container"></div>
						</div>
					</div>
				</el-col>
			</el-row>
		</div>

		<!-- 数据表格区 -->
		<div class="table-area">
			<el-table :data="tableData" border stripe style="width: 100%" class="custom-table">
				<el-table-column prop="kyufi_title" label="物品名称" min-width="150" />
				<el-table-column prop="fi_foundplace" label="拾获地点" min-width="120" />
				<el-table-column prop="fi_foundtime" label="拾获时间" min-width="120" />
				<el-table-column prop="xfcic_name" label="物品分类" min-width="100" />
				<el-table-column prop="fi_status" label="状态" width="100">
					<template #default="{ row }">
						<el-tag :type="getStatusTagType(row.fi_status)" size="small">
							{{ getStatusText(row.fi_status) }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="username" label="发布者" min-width="100" />
				<el-table-column prop="cd" label="发布时间" width="160" />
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
	nextTick,
} from "vue";

import { ElMessage, ElMessageBox } from "element-plus";
import { request } from "@/http/index"; // 请求数据直接用这个
import { GlobalStore } from "@/stores";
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

const userInfo = globalStore.userInfo;

/**
以下属于全局组件可直接使用不要引入：
富文本编辑：<WangEditor height="400px" v-model:value="字段名称" />
单图上传：<UploadImg  v-model:imageUrl="字段名称" />
多图上传：<UploadManyImg  v-model:imageUrl="字段名称" />
文件上传： <UploadFile  v-model:fileUrl="字段名称" />
*/
// 固定代码只能新增不能修改

// 响应式数据
const tableData = ref([]);
const statistics = reactive({
	total: 0,
	published: 0,
	claimed: 0,
	claimRate: 0,
});

// 图表实例
let statusChart = null;
let categoryChart = null;
let trendChart = null;

// 获取状态标签类型
const getStatusTagType = (status) => {
	switch (status) {
		case 2:
			return "info"; // 待审核
		case 3:
			return "warning"; // 已发布
		case 4:
			return "success"; // 已认领
		case 5:
			return "danger"; // 已关闭
		default:
			return "info";
	}
};

// 获取状态文本
const getStatusText = (status) => {
	switch (status) {
		case 2:
			return "待审核";
		case 3:
			return "已发布";
		case 4:
			return "已认领";
		case 5:
			return "已关闭";
		default:
			return "未知";
	}
};

// 初始化图表
const initCharts = () => {
	initStatusChart();
	initCategoryChart();
	initTrendChart();
};

// 初始化状态分布图表
const initStatusChart = () => {
	const chartDom = document.getElementById("statusChart");
	if (!chartDom) return;

	statusChart = echarts.init(chartDom);

	const statusCount = {
		pending: 0, // 待审核
		published: 0, // 已发布
		claimed: 0, // 已认领
		closed: 0, // 已关闭
	};

	tableData.value.forEach((item) => {
		switch (item.fi_status) {
			case 2:
				statusCount.pending++;
				break;
			case 3:
				statusCount.published++;
				break;
			case 4:
				statusCount.claimed++;
				break;
			case 5:
				statusCount.closed++;
				break;
		}
	});

	const option = {
		tooltip: {
			trigger: "item",
		},
		legend: {
			orient: "horizontal",
			top: "bottom",
		},
		series: [
			{
				name: "招领状态",
				type: "pie",
				radius: ["40%", "70%"],
				avoidLabelOverlap: false,
				itemStyle: {
					borderRadius: 10,
					borderColor: "#fff",
					borderWidth: 2,
				},
				label: {
					show: true,
					formatter: "{b}: {c} ({d}%)",
				},
				emphasis: {
					label: {
						show: true,
						fontSize: 14,
						fontWeight: "bold",
					},
				},
				data: [
					{ value: statusCount.pending, name: "待审核" },
					{ value: statusCount.published, name: "已发布" },
					{ value: statusCount.claimed, name: "已认领" },
					{ value: statusCount.closed, name: "已关闭" },
				],
			},
		],
	};

	statusChart.setOption(option);
};

// 初始化分类分布图表
const initCategoryChart = () => {
	const chartDom = document.getElementById("categoryChart");
	if (!chartDom) return;

	categoryChart = echarts.init(chartDom);

	// 统计各分类的数量
	const categoryMap = {};
	tableData.value.forEach((item) => {
		const categoryName = item.xfcic_name || "未分类";
		categoryMap[categoryName] = (categoryMap[categoryName] || 0) + 1;
	});

	const categories = Object.keys(categoryMap);
	const counts = Object.values(categoryMap);

	const option = {
		tooltip: {
			trigger: "axis",
			axisPointer: {
				type: "shadow",
			},
		},
		grid: {
			left: "3%",
			right: "4%",
			bottom: "3%",
			top: "10%",
			containLabel: true,
		},
		xAxis: {
			type: "category",
			data: categories,
			axisLabel: {
				rotate: 45,
				interval: 0,
			},
		},
		yAxis: {
			type: "value",
		},
		series: [
			{
				name: "数量",
				type: "bar",
				data: counts,
				itemStyle: {
					color: "#409eff",
				},
			},
		],
	};

	categoryChart.setOption(option);
};

// 初始化趋势图表
const initTrendChart = () => {
	const chartDom = document.getElementById("trendChart");
	if (!chartDom) return;

	trendChart = echarts.init(chartDom);

	// 按日期统计招领数量
	const dateMap = {};
	tableData.value.forEach((item) => {
		const date = item.cd.split(" ")[0]; // 取日期部分
		dateMap[date] = (dateMap[date] || 0) + 1;
	});

	const dates = Object.keys(dateMap).sort();
	const counts = dates.map((date) => dateMap[date]);

	const option = {
		tooltip: {
			trigger: "axis",
		},
		legend: {
			data: ["招领数量"],
		},
		grid: {
			left: "3%",
			right: "4%",
			bottom: "3%",
			top: "10%",
			containLabel: true,
		},
		xAxis: {
			type: "category",
			boundaryGap: false,
			data: dates,
		},
		yAxis: {
			type: "value",
		},
		series: [
			{
				name: "招领数量",
				type: "line",
				smooth: true,
				lineStyle: {
					color: "#5cb87a",
				},
				areaStyle: {
					color: {
						type: "linear",
						x: 0,
						y: 0,
						x2: 0,
						y2: 1,
						colorStops: [
							{
								offset: 0,
								color: "rgba(92, 184, 122, 0.3)",
							},
							{
								offset: 1,
								color: "rgba(92, 184, 122, 0.05)",
							},
						],
					},
				},
				data: counts,
			},
		],
	};

	trendChart.setOption(option);
};

// 计算统计数据
const calculateStatistics = () => {
	const total = tableData.value.length;
	const published = tableData.value.filter((item) => item.fi_status == 3).length;
	const claimed = tableData.value.filter((item) => item.fi_status == 4).length;
	const claimRate = total > 0 ? Math.round((claimed / total) * 100) : 0;

	statistics.total = total;
	statistics.published = published;
	statistics.claimed = claimed;
	statistics.claimRate = claimRate;
};

// 加载数据
const loadData = async () => {
	try {
		const res = await request(
			"/founditem/index",
			{
				limit: 999,
			},
			"get"
		);

		tableData.value = res.data;
		calculateStatistics();
		nextTick(() => {
			initCharts();
		});
	} catch (error) {
		console.error("加载数据失败:", error);
		ElMessage.error("加载数据失败");
	}
};

// 页面挂载时加载数据
onMounted(() => {
	loadData();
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

.charts-area {
	margin-bottom: 24px;
}

.chart-row {
	margin-bottom: 20px;
}

.chart-card {
	background: white;
	border-radius: 12px;
	padding: 20px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
	height: 300px;
}

.chart-card.chart-full {
	height: 400px;
}

.chart-header {
	margin-bottom: 16px;
	padding-bottom: 12px;
	border-bottom: 1px solid #e2e8f0;
}

.chart-header h3 {
	margin: 0;
	font-size: 16px;
	font-weight: 600;
	color: #334155;
}

.chart-content {
	height: calc(100% - 48px);
}

.number {
	font-size: 32px;
	font-weight: bold;
	color: #4f46e5;
	text-align: center;
	line-height: 1.2;
}

.chart-container {
	width: 100%;
	height: 100%;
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
