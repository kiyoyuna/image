<template>
	<div class="page-container">
		<!-- 消息推送表单 -->
		<div class="form-area">
			<el-card class="form-card">
				<template #header>
					<div class="card-header">
						<span class="card-title">消息推送</span>
					</div>
				</template>
				<el-form :model="pushForm" :rules="rules" ref="pushFormRef" label-width="100px" class="push-form">
					<el-row :gutter="24">
						<el-col :span="12">
							<el-form-item label="目标类型" prop="mp_targettype">
								<el-select v-model="pushForm.mp_targettype" placeholder="请选择目标类型" @change="handleTargetTypeChange">
									<el-option label="指定用户" :value="2" />
									<el-option label="全部用户" :value="3" />
								</el-select>
							</el-form-item>
						</el-col>
						<el-col :span="12" v-if="pushForm.mp_targettype == 2">
							<el-form-item label="目标用户" prop="targetUsers">
								<el-select v-model="pushForm.targetUsers" multiple placeholder="请选择目标用户" filterable>
									<el-option v-for="item in userList" :key="item.id" :label="item.user_name" :value="item.id" />
								</el-select>
							</el-form-item>
						</el-col>
					</el-row>

					<el-form-item label="消息标题" prop="mp_title">
						<el-input v-model="pushForm.mp_title" placeholder="请输入消息标题" />
					</el-form-item>

					<el-form-item label="消息内容" prop="mp_content">
						<el-input
							v-model="pushForm.mp_content"
							type="textarea"
							:rows="4"
							placeholder="请输入消息内容"
							maxlength="500"
							show-word-limit
						/>
					</el-form-item>

					<el-form-item>
						<el-button type="primary" @click="handlePush" :loading="pushLoading">发送消息</el-button>
						<el-button @click="resetPushForm">重置</el-button>
					</el-form-item>
				</el-form>
			</el-card>
		</div>

		<!-- 消息记录表格 -->
		<div class="table-area">
			<el-card class="table-card">
				<template #header>
					<div class="card-header">
						<span class="card-title">推送记录</span>
					</div>
				</template>

				<!-- 筛选区 -->
				<div class="search-area">
					<el-form :model="searchForm" label-width="80px" class="custom-form">
						<el-row :gutter="24">
							<el-col :span="6">
								<el-form-item label="消息标题">
									<el-input v-model="searchForm.mp_title" placeholder="请输入消息标题" clearable />
								</el-form-item>
							</el-col>
							<el-col :span="6">
								<el-form-item label="目标类型">
									<el-select v-model="searchForm.mp_targettype" placeholder="请选择目标类型" clearable>
										<el-option label="指定用户" :value="2" />
										<el-option label="全部用户" :value="3" />
									</el-select>
								</el-form-item>
							</el-col>
							<el-col :span="6" class="search-buttons">
								<el-button type="primary" @click="handleSearch">查询</el-button>
								<el-button @click="resetSearch">重置</el-button>
							</el-col>
						</el-row>
					</el-form>
				</div>

				<!-- 数据表格区 -->
				<div class="table-content">
					<el-table :data="tableData" border stripe style="width: 100%" class="custom-table">
						<el-table-column prop="mp_title" label="消息标题" min-width="150" />
						<el-table-column prop="mp_content" label="消息内容" min-width="200" show-tooltip-when-overflow />
						<el-table-column prop="mp_targettype" label="目标类型" width="100">
							<template #default="{ row }">
								<el-tag :type="row.mp_targettype == 2 ? 'info' : 'warning'">
									{{ row.mp_targettype == 2 ? "指定用户" : "全部用户" }}
								</el-tag>
							</template>
						</el-table-column>
						<el-table-column prop="mp_sendcount" label="发送数量" width="100" align="center" />
						<el-table-column prop="mp_readcount" label="已读数量" width="100" align="center" />
						<el-table-column prop="username" label="推送人" width="120" />
						<el-table-column prop="cd" label="推送时间" width="160" />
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

// 推送表单数据
const pushFormRef = ref();
const pushForm = reactive({
	mp_targettype: null,
	targetUsers: [],
	mp_title: "",
	mp_content: "",
});

// 推送加载状态
const pushLoading = ref(false);

// 用户列表
const userList = ref([]);

// 表格相关数据
const tableData = ref([]);
const pagination = reactive({
	current: 1,
	size: 10,
	total: 0,
});
const searchForm = reactive({
	mp_title: "",
	mp_targettype: "",
});

// 表单验证规则
const rules = {
	mp_targettype: [{ required: true, message: "请选择目标类型", trigger: "change" }],
	targetUsers: [
		{
			validator: (rule, value, callback) => {
				if (pushForm.mp_targettype == 2 && (!value || value.length == 0)) {
					callback(new Error("请选择目标用户"));
				} else {
					callback();
				}
			},
			trigger: "change",
		},
	],
	mp_title: [
		{ required: true, message: "请输入消息标题", trigger: "blur" },
		{ max: 100, message: "消息标题长度不能超过100个字符", trigger: "blur" },
	],
	mp_content: [
		{ required: true, message: "请输入消息内容", trigger: "blur" },
		{ max: 500, message: "消息内容长度不能超过500个字符", trigger: "blur" },
	],
};

// 目标类型变化处理
const handleTargetTypeChange = (val) => {
	if (val != 2) {
		pushForm.targetUsers = [];
	}
};

// 获取用户列表
const getUserList = async () => {
	try {
		const res = await request("/user/index", { limit: 999 }, "get");
		userList.value = res.data;
	} catch (error) {
		console.error("获取用户列表失败:", error);
	}
};

// 推送消息
const handlePush = async () => {
	try {
		await pushFormRef.value.validate();

		pushLoading.value = true;

		// 构建请求数据
		const requestData = {
			mp_targettype: pushForm.mp_targettype,
			mp_title: pushForm.mp_title,
			mp_content: pushForm.mp_content,
		};

		// 如果是指定用户，则设置目标用户ID
		if (pushForm.mp_targettype == 2 && pushForm.targetUsers.length > 0) {
			requestData.mp_targetids = pushForm.targetUsers.join(",");
			requestData.mp_sendcount = pushForm.targetUsers.length;
		} else {
			// 全部用户，发送数量设为0或根据实际情况设置
			requestData.mp_sendcount = 0; // 或者通过接口获取总用户数
		}

		requestData.mp_readcount = 0;
		const res = await request("/messagepushrecord/store", requestData, "post");

		ElMessage.success("消息推送成功");

		// 重置表单
		resetPushForm();

		// 刷新表格数据
		fetchTableData();
	} catch (error) {
		console.error("推送消息失败:", error);
		ElMessage.error("消息推送失败");
	} finally {
		pushLoading.value = false;
	}
};

// 重置推送表单
const resetPushForm = () => {
	pushForm.mp_targettype = null;
	pushForm.targetUsers = [];
	pushForm.mp_title = "";
	pushForm.mp_content = "";
};

// 获取表格数据
const fetchTableData = async () => {
	try {
		const params = {
			page: pagination.current,
			limit: pagination.size,
		};

		// 添加搜索条件
		if (searchForm.mp_title) {
			params.mp_title = searchForm.mp_title;
		}
		if (searchForm.mp_targettype != "") {
			params.mp_targettype = searchForm.mp_targettype;
		}

		const res = await request("/messagepushrecord/index", params, "get");

		tableData.value = res.data;
		pagination.total = res.total;
	} catch (error) {
		console.error("获取数据失败:", error);
	}
};

// 搜索处理
const handleSearch = () => {
	pagination.current = 1;
	fetchTableData();
};

// 重置搜索
const resetSearch = () => {
	searchForm.mp_title = "";
	searchForm.mp_targettype = "";
	pagination.current = 1;
	fetchTableData();
};

// 分页大小改变
const handleSizeChange = (size) => {
	pagination.size = size;
	pagination.current = 1;
	fetchTableData();
};

// 当前页改变
const handleCurrentChange = (current) => {
	pagination.current = current;
	fetchTableData();
};

// 初始化数据
onMounted(() => {
	getUserList();
	fetchTableData();
});
</script>

<style scoped>
.page-container {
	padding: 24px;
	background: #f8fafc;
	min-height: 100vh;
}

.form-area {
	margin-bottom: 24px;
}

.form-card {
	border-radius: 12px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.card-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.card-title {
	font-weight: 600;
	color: #334155;
	font-size: 16px;
}

.push-form {
	max-width: 800px;
	margin: 0 auto;
}

.push-form :deep(.el-form-item__label) {
	font-weight: 600;
	color: #475569;
}

.push-form :deep(.el-input__inner),
.push-form :deep(.el-textarea__inner) {
	border-radius: 8px;
	border: 1px solid #e2e8f0;
	transition: all 0.3s ease;
}

.push-form :deep(.el-input__inner):focus,
.push-form :deep(.el-textarea__inner:focus) {
	border-color: #4f46e5;
	box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

/* 搜索区域样式 */
.search-area {
	background: #f1f5f9;
	padding: 16px;
	border-radius: 8px;
	margin-bottom: 16px;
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

/* 表格卡片样式 */
.table-card {
	border-radius: 12px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.table-content {
	margin-top: 16px;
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

/* 按钮样式 */
.el-button {
	border-radius: 8px;
	padding: 10px 20px;
	font-weight: 500;
	transition: all 0.3s ease;
}

.el-button--primary {
	background: #4f46e5;
	border-color: #4f46e5;
}

.el-button--primary:hover {
	background: #4338ca;
	border-color: #4338ca;
	transform: translateY(-1px);
	box-shadow: 0 4px 8px rgba(79, 70, 229, 0.2);
}

.el-button--default:hover {
	transform: translateY(-1px);
	box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}
</style>
