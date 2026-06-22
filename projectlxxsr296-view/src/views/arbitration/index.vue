<template>
	<div class="page-container">
		<!-- 筛选区 -->
		<div class="search-area">
			<el-form :model="searchForm" label-width="100px" class="custom-form">
				<el-row :gutter="24">
					<el-col :span="6">
						<el-form-item label="仲裁状态">
							<el-select v-model="searchForm.ar_status" placeholder="请选择仲裁状态" clearable>
								<el-option label="待处理" :value="2" />
								<el-option label="已处理" :value="3" />
								<el-option label="已驳回" :value="4" />
							</el-select>
						</el-form-item>
					</el-col>
					<el-col :span="6">
						<el-form-item label="关联认领ID">
							<el-input v-model="searchForm.ar_claimid" placeholder="请输入关联认领申请ID" clearable />
						</el-form-item>
					</el-col>
					<el-col :span="6" class="search-buttons">
						<el-button type="primary" @click="handleSearch">查询</el-button>
						<el-button @click="resetSearch">重置</el-button>
					</el-col>
				</el-row>
			</el-form>
		</div>

		<!-- 操作按钮区 -->
		<div class="action-area">
			<el-button type="primary" class="add-btn" @click="handleAdd">新增仲裁</el-button>
		</div>

		<!-- 数据表格区 -->
		<div class="table-area">
			<el-table :data="tableData" border stripe style="width: 100%" class="custom-table">
				<el-table-column prop="ar_claimid" label="关联认领ID" width="120" />
				<el-table-column prop="ar_reason" label="仲裁理由" min-width="150" show-overflow-tooltip />
				<el-table-column prop="ar_status" label="仲裁状态" width="100">
					<template #default="{ row }">
						<el-tag :type="getStatusType(row.ar_status)">
							{{ getStatusText(row.ar_status) }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="ar_result" label="仲裁结果" min-width="150" show-overflow-tooltip />
				<el-table-column prop="username" label="申请人" width="120" />
				<el-table-column prop="cd" label="创建时间" width="160" />
				<el-table-column label="操作" width="280" fixed="right" class-name="action-column">
					<template #default="{ row }">
						<el-button size="small" class="view-btn" @click="handleView(row)">查看</el-button>
						<el-button size="small" type="primary" class="edit-btn" @click="handleEdit(row)">编辑</el-button>
						<el-button size="small" type="danger" class="delete-btn" @click="handleDelete(row)">删除</el-button>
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

		<!-- 仲裁表单 Dialog -->
		<el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" class="arbitration-dialog" @close="resetForm">
			<el-form :model="arbitrationForm" :rules="rules" ref="arbitrationFormRef" label-width="100px" class="dialog-form">
				<el-form-item label="关联认领" prop="ar_claimid">
					<el-select v-model="arbitrationForm.ar_claimid" placeholder="请选择关联认领申请" :disabled="isViewMode">
						<el-option v-for="item in claimApplyList" :key="item.id" :label="`认领ID: ${item.id}`" :value="item.id" />
					</el-select>
				</el-form-item>

				<el-form-item label="仲裁理由" prop="ar_reason">
					<el-input
						v-model="arbitrationForm.ar_reason"
						type="textarea"
						:rows="4"
						placeholder="请输入仲裁理由"
						:disabled="isViewMode"
					/>
				</el-form-item>

				<el-form-item label="证据材料" prop="ar_evidence">
					<UploadManyImg v-model:imageUrl="arbitrationForm.ar_evidence" :disabled="isViewMode" />
				</el-form-item>

				<el-form-item label="仲裁状态" prop="ar_status" v-if="!isViewMode">
					<el-select v-model="arbitrationForm.ar_status" placeholder="请选择仲裁状态">
						<el-option label="待处理" :value="2" />
						<el-option label="已处理" :value="3" />
						<el-option label="已驳回" :value="4" />
					</el-select>
				</el-form-item>

				<el-form-item label="仲裁状态" v-else>
					<el-tag :type="getStatusType(arbitrationForm.ar_status)">
						{{ getStatusText(arbitrationForm.ar_status) }}
					</el-tag>
				</el-form-item>

				<el-form-item label="仲裁结果" prop="ar_result">
					<el-input
						v-model="arbitrationForm.ar_result"
						type="textarea"
						:rows="4"
						placeholder="请输入仲裁结果"
						:disabled="isViewMode"
					/>
				</el-form-item>
			</el-form>
			<template #footer v-if="!isViewMode">
				<div class="dialog-footer">
					<el-button @click="dialogVisible = false">取消</el-button>
					<el-button type="primary" @click="submitForm">保存</el-button>
				</div>
			</template>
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
const claimApplyList = ref([]);
const searchForm = reactive({
	ar_status: "",
	ar_claimid: "",
});
const pagination = reactive({
	current: 1,
	size: 10,
	total: 0,
});
const dialogVisible = ref(false);
const dialogTitle = ref("");
const isViewMode = ref(false);
const arbitrationFormRef = ref();

// 仲裁表单
const arbitrationForm = reactive({
	id: null,
	ar_claimid: "",
	ar_reason: "",
	ar_evidence: [],
	ar_status: 2,
	ar_result: "",
});

// 验证规则
const rules = {
	ar_claimid: [{ required: true, message: "请选择关联认领申请", trigger: "change" }],
	ar_reason: [{ required: true, message: "请输入仲裁理由", trigger: "blur" }],
	ar_status: [{ required: true, message: "请选择仲裁状态", trigger: "change" }],
};

// 获取数据
const fetchData = async () => {
	try {
		const params = {
			limit: pagination.size,
			pg: pagination.current,
		};

		// 添加搜索条件
		if (searchForm.ar_status != "") {
			params.ar_status = searchForm.ar_status;
		}
		if (searchForm.ar_claimid) {
			params.ar_claimid = searchForm.ar_claimid;
		}

		const res = await request("/arbitration/index", params, "get");
		tableData.value = res.data;
		pagination.total = res.total || 0;
	} catch (error) {
		console.error("获取数据失败:", error);
	}
};

// 获取认领申请列表
const fetchClaimApplyList = async () => {
	try {
		const res = await request("/claimapply/index", { limit: 999 }, "get");
		claimApplyList.value = res.data;
	} catch (error) {
		console.error("获取认领申请列表失败:", error);
	}
};

// 搜索
const handleSearch = () => {
	pagination.current = 1;
	fetchData();
};

// 重置搜索
const resetSearch = () => {
	searchForm.ar_status = "";
	searchForm.ar_claimid = "";
	pagination.current = 1;
	fetchData();
};

// 分页大小改变
const handleSizeChange = (val) => {
	pagination.size = val;
	fetchData();
};

// 当前页改变
const handleCurrentChange = (val) => {
	pagination.current = val;
	fetchData();
};

// 状态类型
const getStatusType = (status) => {
	switch (status) {
		case 2:
			return "warning";
		case 3:
			return "success";
		case 4:
			return "danger";
		default:
			return "info";
	}
};

// 状态文本
const getStatusText = (status) => {
	switch (status) {
		case 2:
			return "待处理";
		case 3:
			return "已处理";
		case 4:
			return "已驳回";
		default:
			return "未知";
	}
};

// 新增
const handleAdd = () => {
	Object.assign(arbitrationForm, {
		id: null,
		ar_claimid: "",
		ar_reason: "",
		ar_evidence: [],
		ar_status: 2,
		ar_result: "",
	});
	dialogTitle.value = "新增仲裁";
	isViewMode.value = false;
	dialogVisible.value = true;
};

// 查看
const handleView = (row) => {
	Object.assign(arbitrationForm, { ...row });
	dialogTitle.value = "查看仲裁";
	isViewMode.value = true;
	dialogVisible.value = true;
};

// 编辑
const handleEdit = (row) => {
	Object.assign(arbitrationForm, { ...row });
	dialogTitle.value = "编辑仲裁";
	isViewMode.value = false;
	dialogVisible.value = true;
};

// 删除
const handleDelete = async (row) => {
	try {
		await ElMessageBox.confirm(`确定要删除这条仲裁记录吗？`, "确认删除", {
			confirmButtonText: "确定",
			cancelButtonText: "取消",
			type: "warning",
		});

		await request("/arbitration/destroy", { id: row.id }, "delete");
		ElMessage.success("删除成功");
		fetchData();
	} catch (error) {
		if (error != "cancel") {
			console.error("删除失败:", error);
			ElMessage.error("删除失败");
		}
	}
};

// 提交表单
const submitForm = async () => {
	try {
		await arbitrationFormRef.value.validate();

		if (arbitrationForm.id) {
			// 更新
			await request(`/arbitration/update?id=${arbitrationForm.id}`, arbitrationForm, "put");
			ElMessage.success("更新成功");
		} else {
			// 创建
			await request("/arbitration/store", arbitrationForm, "post");
			ElMessage.success("创建成功");
		}

		dialogVisible.value = false;
		fetchData();
	} catch (error) {
		console.error("提交失败:", error);
		ElMessage.error("提交失败");
	}
};

// 重置表单
const resetForm = () => {
	if (arbitrationFormRef.value) {
		arbitrationFormRef.value.clearValidate();
	}
};

onMounted(() => {
	fetchData();
	fetchClaimApplyList();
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

.edit-btn {
	background: #dbeafe;
	color: #1d4ed8;
	border: 1px solid #bfdbfe;
}

.edit-btn:hover {
	background: #bfdbfe;
	color: #1e40af;
	transform: translateY(-1px);
}

.delete-btn {
	background: #fee2e2;
	color: #dc2626;
	border: 1px solid #fecaca;
}

.delete-btn:hover {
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
.arbitration-dialog :deep(.el-dialog__header) {
	padding: 24px 24px 0;
}

.arbitration-dialog :deep(.el-dialog__body) {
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
</style>
