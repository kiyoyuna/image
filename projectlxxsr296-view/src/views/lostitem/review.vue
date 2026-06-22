<template>
	<div class="page-container">
		<!-- 数据表格区 -->
		<div class="table-area">
			<el-table :data="tableData" border stripe style="width: 100%" class="custom-table">
				<el-table-column prop="iazli_title" label="物品名称" min-width="120" />
				<el-table-column prop="li_lostplace" label="丢失地点" min-width="120" />
				<el-table-column prop="li_losttime" label="丢失时间" width="160" />
				<el-table-column prop="li_color" label="颜色特征" min-width="100" />
				<el-table-column prop="li_brand" label="品牌特征" min-width="100" />
				<el-table-column prop="username" label="提交用户" min-width="100" />
				<el-table-column prop="cd" label="提交时间" width="160" />
				<el-table-column label="操作" width="200" fixed="right" class-name="action-column">
					<template #default="{ row }">
						<el-button size="small" class="view-btn" @click="handleView(row)">查看</el-button>
						<el-button size="small" type="success" class="pass-btn" @click="handlePass(row)">通过</el-button>
						<el-button size="small" type="danger" class="reject-btn" @click="handleReject(row)">拒绝</el-button>
					</template>
				</el-table-column>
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

		<!-- 失物详情 Dialog -->
		<el-dialog title="失物详情" v-model="dialogVisible" width="600px" class="detail-dialog" @close="resetForm">
			<el-descriptions :column="1" border>
				<el-descriptions-item label="物品名称">{{ currentRow.iazli_title }}</el-descriptions-item>
				<el-descriptions-item label="物品分类">{{ currentRow.xfcic_name }}</el-descriptions-item>
				<el-descriptions-item label="丢失地点">{{ currentRow.li_lostplace }}</el-descriptions-item>
				<el-descriptions-item label="丢失时间">{{ currentRow.li_losttime }}</el-descriptions-item>
				<el-descriptions-item label="颜色特征">{{ currentRow.li_color }}</el-descriptions-item>
				<el-descriptions-item label="品牌特征">{{ currentRow.li_brand }}</el-descriptions-item>
				<el-descriptions-item label="特殊标记">{{ currentRow.li_mark }}</el-descriptions-item>
				<el-descriptions-item label="联系方式">{{ currentRow.li_contact }}</el-descriptions-item>
				<el-descriptions-item label="提交用户">{{ currentRow.username }}</el-descriptions-item>
				<el-descriptions-item label="提交时间">{{ currentRow.cd }}</el-descriptions-item>
				<el-descriptions-item label="物品图片">
					<el-image
						v-if="currentRow.li_cover"
						:src="currentRow.li_cover"
						:preview-src-list="[currentRow.li_cover]"
						fit="cover"
						style="width: 100px; height: 100px"
						preview-teleported
					/>
				</el-descriptions-item>
				<el-descriptions-item label="物品图集" v-if="currentRow.li_imgs && currentRow.li_imgs.length > 0">
					<div class="image-gallery">
						<el-image
							v-for="(img, index) in currentRow.li_imgs"
							:key="index"
							:src="img.url"
							:preview-src-list="currentRow.li_imgs.map((item) => item.url)"
							fit="cover"
							style="width: 80px; height: 80px; margin-right: 10px"
							preview-teleported
						/>
					</div>
				</el-descriptions-item>
			</el-descriptions>
		</el-dialog>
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
// import * as echarts from "echarts"; // echarts图表 需要时直接使用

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
const dialogVisible = ref(false);
const currentRow = ref({});

// 分页配置
const pagination = reactive({
	current: 1,
	size: 10,
	total: 0,
});

// 搜索表单
const searchForm = reactive({
	username: "",
	realName: "",
	status: "",
});

// 初始化数据
const init = async () => {
	await fetchData();
};

// 获取数据
const fetchData = async () => {
	const params = {
		li_status: 2, // 待审核状态
		limit: pagination.size,
		pg: pagination.current,
	};

	const res = await request("/lostitem/index", params, "get");
	tableData.value = res.data;
	pagination.total = res.total;
};

// 查看详情
const handleView = (row) => {
	currentRow.value = { ...row };
	dialogVisible.value = true;
};

// 审核通过
const handlePass = async (row) => {
	try {
		await ElMessageBox.confirm("确定要通过该失物审核吗？", "审核确认", {
			confirmButtonText: "确定",
			cancelButtonText: "取消",
			type: "success",
		});

		await request(
			"/lostitem/update",
			{
				id: row.id,
				li_status: 3, // 已发布
			},
			"put"
		);

		ElMessage.success("审核通过成功");
		await fetchData(); // 刷新数据
	} catch (error) {
		if (error != "cancel") {
			ElMessage.error("审核失败");
		}
	}
};

// 审核拒绝
const handleReject = async (row) => {
	try {
		await ElMessageBox.confirm("确定要拒绝该失物审核吗？", "审核确认", {
			confirmButtonText: "确定",
			cancelButtonText: "取消",
			type: "warning",
		});

		await request(
			"/lostitem/update",
			{
				id: row.id,
				li_status: 5, // 已关闭
			},
			"put"
		);

		ElMessage.success("审核拒绝成功");
		await fetchData(); // 刷新数据
	} catch (error) {
		if (error != "cancel") {
			ElMessage.error("审核失败");
		}
	}
};

// 分页大小改变
const handleSizeChange = (val) => {
	pagination.size = val;
	pagination.current = 1;
	fetchData();
};

// 当前页改变
const handleCurrentChange = (val) => {
	pagination.current = val;
	fetchData();
};

// 重置表单
const resetForm = () => {
	currentRow.value = {};
};

onMounted(() => {
	init();
});
</script>

<style scoped>
.page-container {
	padding: 24px;
	background: #f8fafc;
	min-height: 100vh;
}

/* 搜索区域样式 */
.search-area {
	background: white;
	padding: 24px;
	border-radius: 12px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
	margin-bottom: 20px;
}

.custom-form :deep(.el-form-item__label) {
	font-weight: 600;
	color: #475569;
}

.custom-form :deep(.el-input__inner),
.custom-form :deep(.el-select .el-input__inner) {
	border-radius: 8px;
	border: 1px solid #e2e8f0;
	transition: all 0.3s ease;
}

.custom-form :deep(.el-input__inner):focus,
.custom-form :deep(.el-select .el-input__inner:focus) {
	border-color: #4f46e5;
	box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

.search-buttons {
	display: flex;
	align-items: flex-end;
	justify-content: flex-end;
	gap: 12px;
}

/* 操作按钮区域 */
.action-area {
	margin-bottom: 20px;
	display: flex;
	justify-content: flex-end;
}

.add-btn {
	background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
	border: none;
	border-radius: 8px;
	padding: 10px 24px;
	font-weight: 600;
	transition: all 0.3s ease;
}

.add-btn:hover {
	transform: translateY(-2px);
	box-shadow: 0 4px 12px rgba(79, 70, 229, 0.3);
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

/* 操作按钮样式 */
.action-column :deep(.el-button) {
	margin-right: 8px;
	border-radius: 6px;
	padding: 6px 12px;
	font-size: 13px;
	font-weight: 500;
	transition: all 0.2s ease;
}

.view-btn {
	background: #f1f5f9;
	color: #64748b;
	border: 1px solid #e2e8f0;
}

.view-btn:hover {
	background: #e2e8f0;
	color: #475569;
}

.pass-btn {
	background: #dcfce7;
	color: #16a34a;
	border: 1px solid #bbf7d0;
}

.pass-btn:hover {
	background: #bbf7d0;
	color: #15803d;
	transform: translateY(-1px);
}

.reject-btn {
	background: #fee2e2;
	color: #dc2626;
	border: 1px solid #fecaca;
}

.reject-btn:hover {
	background: #fecaca;
	color: #b91c1c;
	transform: translateY(-1px);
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

/* Dialog 样式 */
.detail-dialog :deep(.el-dialog__header) {
	padding: 24px 24px 0;
}

.detail-dialog :deep(.el-dialog__body) {
	padding: 0 24px 24px;
}

.dialog-form :deep(.el-form-item__label) {
	font-weight: 600;
	color: #475569;
}

.dialog-form :deep(.el-input__inner) {
	border-radius: 8px;
}

.dialog-form :deep(.el-radio__label) {
	font-weight: 500;
}

.dialog-footer {
	display: flex;
	justify-content: flex-end;
	gap: 12px;
	padding: 0 24px 24px;
}

.image-gallery {
	display: flex;
	flex-wrap: wrap;
	gap: 10px;
}

.el-descriptions :deep(.el-descriptions__label) {
	font-weight: 600;
	color: #475569;
}
</style>
