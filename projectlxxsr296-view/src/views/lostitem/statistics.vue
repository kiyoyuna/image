<template>
	<div class="page-container">
		<!-- 统计卡片区 -->
		<div class="stats-cards">
			<el-card class="stat-card">
				<div class="card-content">
					<div class="card-icon bg-blue">
						<el-icon><Document /></el-icon>
					</div>
					<div class="card-info">
						<h3 class="card-number">{{ statistics.total }}</h3>
						<p class="card-label">总失物数量</p>
					</div>
				</div>
			</el-card>

			<el-card class="stat-card">
				<div class="card-content">
					<div class="card-icon bg-green">
						<el-icon><Check /></el-icon>
					</div>
					<div class="card-info">
						<h3 class="card-number">{{ statistics.published }}</h3>
						<p class="card-label">已发布数量</p>
					</div>
				</div>
			</el-card>

			<el-card class="stat-card">
				<div class="card-content">
					<div class="card-icon bg-orange">
						<el-icon><CircleCheck /></el-icon>
					</div>
					<div class="card-info">
						<h3 class="card-number">{{ statistics.claimed }}</h3>
						<p class="card-label">已认领数量</p>
					</div>
				</div>
			</el-card>

			<el-card class="stat-card">
				<div class="card-content">
					<div class="card-icon bg-red">
						<el-icon><Close /></el-icon>
					</div>
					<div class="card-info">
						<h3 class="card-number">{{ statistics.closed }}</h3>
						<p class="card-label">已关闭数量</p>
					</div>
				</div>
			</el-card>
		</div>

		<!-- 图表区域 -->
		<div class="chart-section">
			<el-card class="chart-card">
				<template #header>
					<div class="chart-header">
						<span>失物状态分布统计</span>
					</div>
				</template>
				<div class="chart-container" id="statusChart"></div>
			</el-card>

			<el-card class="chart-card">
				<template #header>
					<div class="chart-header">
						<span>失物分类统计</span>
					</div>
				</template>
				<div class="chart-container" id="categoryChart"></div>
			</el-card>
		</div>

		<div class="chart-section">
			<el-card class="chart-card full-width">
				<template #header>
					<div class="chart-header">
						<span>失物时间趋势统计</span>
					</div>
				</template>
				<div class="chart-container" id="timeChart"></div>
			</el-card>
		</div>

		<!-- 数据表格区 -->
		<div class="table-area">
			<el-table :data="tableData" border stripe style="width: 100%" class="custom-table">
				<el-table-column prop="iazli_title" label="物品名称" min-width="150" />
				<el-table-column prop="xflci_name" label="物品分类" min-width="120" />
				<el-table-column prop="li_lostplace" label="丢失地点" min-width="150" />
				<el-table-column prop="li_losttime" label="丢失时间" min-width="150" />
				<el-table-column prop="li_status" label="状态" width="100">
					<template #default="{ row }">
						<el-tag :type="getStatusTagType(row.li_status)" size="small">
							{{ getStatusText(row.li_status) }}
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
// import * as Icons from "@element-plus/icons-vue";
import { Document, Check, CircleCheck, Close } from "@element-plus/icons-vue";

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

// 统计数据
const statistics = reactive({
	total: 0,
	published: 0,
	claimed: 0,
	closed: 0,
});

// 图表实例
let statusChart = null;
let categoryChart = null;
let timeChart = null;

// 表格数据
const tableData = ref([]);
const pagination = reactive({
	current: 1,
	size: 20,
	total: 0,
});

// 获取失物数据
const fetchLostItems = async () => {
	try {
		const res = await request(
			"/lostitem/index",
			{
				limit: 999,
			},
			"get"
		);

		tableData.value = res.data || [];
		pagination.total = res.total || 0;

		// 计算统计数据
		calculateStatistics(res.data || []);

		// 渲染图表
		nextTick(() => {
			renderStatusChart(res.data || []);
			renderCategoryChart(res.data || []);
			renderTimeChart(res.data || []);
		});
	} catch (error) {
		console.error("获取失物数据失败:", error);
		ElMessage.error("获取失物数据失败");
	}
};

// 计算统计数据
const calculateStatistics = (data) => {
	statistics.total = data.length;
	statistics.published = data.filter((item) => item.li_status == 3).length;
	statistics.claimed = data.filter((item) => item.li_status == 4).length;
	statistics.closed = data.filter((item) => item.li_status == 5).length;
};

// 渲染状态分布图表
const renderStatusChart = (data) => {
	if (!statusChart) {
		statusChart = echarts.init(document.getElementById("statusChart"));
	}

	const statusCount = {};
	data.forEach((item) => {
		const status = item.li_status;
		statusCount[status] = (statusCount[status] || 0) + 1;
	});

	const option = {
		tooltip: {
			trigger: "item",
			formatter: "{a} <br/>{b}: {c} ({d}%)",
		},
		legend: {
			orient: "horizontal",
			bottom: 10,
		},
		series: [
			{
				name: "状态分布",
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
					formatter: "{b}: {c}",
				},
				emphasis: {
					label: {
						show: true,
						fontSize: "16",
						fontWeight: "bold",
					},
				},
				data: [
					{ value: statusCount[2] || 0, name: "待审核" },
					{ value: statusCount[3] || 0, name: "已发布" },
					{ value: statusCount[4] || 0, name: "已认领" },
					{ value: statusCount[5] || 0, name: "已关闭" },
				],
			},
		],
	};

	statusChart.setOption(option);
};

// 渲染分类统计图表
const renderCategoryChart = (data) => {
	if (!categoryChart) {
		categoryChart = echarts.init(document.getElementById("categoryChart"));
	}

	const categoryCount = {};
	data.forEach((item) => {
		const category = item.xflci_name;
		if (category) {
			categoryCount[category] = (categoryCount[category] || 0) + 1;
		}
	});

	const categories = Object.keys(categoryCount);
	const counts = Object.values(categoryCount);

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
			axisTick: {
				alignWithLabel: true,
			},
		},
		yAxis: {
			type: "value",
		},
		series: [
			{
				name: "数量",
				type: "bar",
				barWidth: "60%",
				data: counts,
				itemStyle: {
					color: "#4f46e5",
				},
			},
		],
	};

	categoryChart.setOption(option);
};

// 渲染时间趋势图表
const renderTimeChart = (data) => {
	if (!timeChart) {
		timeChart = echarts.init(document.getElementById("timeChart"));
	}

	// 按创建时间统计
	const timeCount = {};
	data.forEach((item) => {
		const date = item.cd ? new Date(item.cd).toLocaleDateString() : "";
		if (date) {
			timeCount[date] = (timeCount[date] || 0) + 1;
		}
	});

	const dates = Object.keys(timeCount).sort();
	const counts = dates.map((date) => timeCount[date]);

	const option = {
		tooltip: {
			trigger: "axis",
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
				name: "每日新增",
				type: "line",
				smooth: true,
				lineStyle: {
					color: "#10b981",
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
								color: "rgba(16, 185, 129, 0.3)",
							},
							{
								offset: 1,
								color: "rgba(16, 185, 129, 0.05)",
							},
						],
					},
				},
				data: counts,
			},
		],
	};

	timeChart.setOption(option);
};

// 获取状态标签类型
const getStatusTagType = (status) => {
	switch (status) {
		case 2:
			return "warning";
		case 3:
			return "info";
		case 4:
			return "success";
		case 5:
			return "danger";
		default:
			return "info";
	}
};

// 获取状态文字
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

// 处理分页大小变化
const handleSizeChange = (val) => {
	pagination.size = val;
	fetchLostItems();
};

// 处理当前页变化
const handleCurrentChange = (val) => {
	pagination.current = val;
	fetchLostItems();
};

// 页面销毁时清理图表
onBeforeUnmount(() => {
	if (statusChart) {
		statusChart.dispose();
	}
	if (categoryChart) {
		categoryChart.dispose();
	}
	if (timeChart) {
		timeChart.dispose();
	}
});

onMounted(() => {
	fetchLostItems();
});
</script>

<style scoped>
.page-container {
	padding: 24px;
	background: #f8fafc;
	min-height: 100vh;
	box-sizing: border-box;
	overflow-y: auto;
}

/* 统计卡片样式 */
.stats-cards {
	display: grid;
	grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
	gap: 20px;
	margin-bottom: 24px;
}

.stat-card {
	border-radius: 12px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
	transition: all 0.3s ease;
}

.stat-card:hover {
	transform: translateY(-2px);
	box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.card-content {
	display: flex;
	align-items: center;
	gap: 16px;
}

.card-icon {
	width: 60px;
	height: 60px;
	border-radius: 12px;
	display: flex;
	align-items: center;
	justify-content: center;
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

.card-info {
	flex: 1;
}

.card-number {
	margin: 0;
	font-size: 28px;
	font-weight: 700;
	color: #1e293b;
}

.card-label {
	margin: 4px 0 0 0;
	font-size: 14px;
	color: #64748b;
}

/* 图表区域 */
.chart-section {
	display: grid;
	grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
	gap: 20px;
	margin-bottom: 24px;
}

.chart-card {
	border-radius: 12px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.chart-card.full-width {
	grid-column: 1 / -1;
}

.chart-header {
	font-weight: 600;
	color: #334155;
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
