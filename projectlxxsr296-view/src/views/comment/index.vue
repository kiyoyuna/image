<template>
	<div class="page-container">
		<!-- Tab 切换 -->
		<div class="tab-header">
			<el-tabs v-model="activeTab" @tab-change="handleTabChange">
				<el-tab-pane label="帖子评论管理" name="postcomment"></el-tab-pane>
				<el-tab-pane label="失物评论管理" name="lostcomment"></el-tab-pane>
				<el-tab-pane label="招领评论管理" name="foundcomment"></el-tab-pane>
			</el-tabs>
		</div>

		<!-- 筛选区 -->
		<div class="search-area">
			<el-form :model="searchForm" label-width="100px" class="custom-form">
				<el-row :gutter="24">
					<!-- <el-col :span="6">
            <el-form-item label="评论状态">
              <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
                <el-option label="正常" :value="2" />
                <el-option label="已删除" :value="3" />
              </el-select>
            </el-form-item>
          </el-col> -->
					<el-col :span="6" v-if="activeTab == 'postcomment'">
						<el-form-item label="所属帖子">
							<el-select v-model="searchForm.postId" placeholder="请选择帖子" clearable>
								<el-option v-for="item in postOptions" :key="item.id" :label="item.hszpo_title" :value="item.id" />
							</el-select>
						</el-form-item>
					</el-col>
					<el-col :span="6" v-if="activeTab == 'lostcomment'">
						<el-form-item label="所属失物">
							<el-select v-model="searchForm.lostId" placeholder="请选择失物" clearable>
								<el-option v-for="item in lostItemOptions" :key="item.id" :label="item.iazli_title" :value="item.id" />
							</el-select>
						</el-form-item>
					</el-col>
					<el-col :span="6" v-if="activeTab == 'foundcomment'">
						<el-form-item label="所属招领">
							<el-select v-model="searchForm.foundId" placeholder="请选择招领" clearable>
								<el-option v-for="item in foundItemOptions" :key="item.id" :label="item.kyufi_title" :value="item.id" />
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
		<div class="table-area">
			<el-table :data="tableData" border stripe style="width: 100%" class="custom-table">
				<el-table-column prop="username" label="用户名" min-width="120" />
				<el-table-column prop="hszpo_title" label="所属帖子" min-width="150" v-if="activeTab == 'postcomment'" />
				<el-table-column prop="iazli_title" label="所属失物" min-width="150" v-if="activeTab == 'lostcomment'" />
				<el-table-column prop="kyufi_title" label="所属招领" min-width="150" v-if="activeTab == 'foundcomment'" />
				<el-table-column prop="pc_content" label="评论内容" min-width="200" v-if="activeTab == 'postcomment'" />
				<el-table-column prop="lc_content" label="评论内容" min-width="200" v-if="activeTab == 'lostcomment'" />
				<el-table-column prop="fc_content" label="评论内容" min-width="200" v-if="activeTab == 'foundcomment'" />
				<el-table-column prop="pc_status" label="状态" width="100" v-if="activeTab == 'postcomment'">
					<template #default="{ row }">
						<el-tag :type="row.pc_status == 2 ? 'success' : 'danger'" size="small">
							{{ row.pc_status == 2 ? "正常" : "已删除" }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="lc_status" label="状态" width="100" v-if="activeTab == 'lostcomment'">
					<template #default="{ row }">
						<el-tag :type="row.lc_status == 2 ? 'success' : 'danger'" size="small">
							{{ row.lc_status == 2 ? "正常" : "已删除" }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="fc_status" label="状态" width="100" v-if="activeTab == 'foundcomment'">
					<template #default="{ row }">
						<el-tag :type="row.fc_status == 2 ? 'success' : 'danger'" size="small">
							{{ row.fc_status == 2 ? "正常" : "已删除" }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="cd" label="创建时间" width="160" />
				<el-table-column label="操作" width="200" fixed="right" class-name="action-column">
					<template #default="{ row }">
						<el-button size="small" type="primary" class="edit-btn" @click="handleUpdateStatus(row)">更新状态</el-button>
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
const activeTab = ref("postcomment");
const tableData = ref([]);
const postOptions = ref([]);
const lostItemOptions = ref([]);
const foundItemOptions = ref([]);

// 搜索表单
const searchForm = reactive({
	status: "",
	postId: "",
	lostId: "",
	foundId: "",
});

// 分页数据
const pagination = reactive({
	current: 1,
	size: 10,
	total: 0,
});

// 重置搜索
const resetSearch = () => {
	searchForm.status = "";
	searchForm.postId = "";
	searchForm.lostId = "";
	searchForm.foundId = "";
	pagination.current = 1;
	loadData();
};

// 处理搜索
const handleSearch = () => {
	pagination.current = 1;
	loadData();
};

// 加载数据
const loadData = async () => {
	let params = {
		limit: pagination.size,
		pg: pagination.current,
	};

	// 添加搜索条件
	if (searchForm.status != "") {
		params["status"] = searchForm.status;
	}

	if (activeTab.value == "postcomment" && searchForm.postId) {
		params["pc_postid"] = searchForm.postId;
	} else if (activeTab.value == "lostcomment" && searchForm.lostId) {
		params["lc_lostid"] = searchForm.lostId;
	} else if (activeTab.value == "foundcomment" && searchForm.foundId) {
		params["fc_foundid"] = searchForm.foundId;
	}

	try {
		let res;
		switch (activeTab.value) {
			case "postcomment":
				res = await request("/postcomment/index", params, "get");
				break;
			case "lostcomment":
				res = await request("/lostcomment/index", params, "get");
				break;
			case "foundcomment":
				res = await request("/foundcomment/index", params, "get");
				break;
		}

		tableData.value = res.data;
		pagination.total = res.total;
	} catch (error) {
		console.error("加载数据失败:", error);
	}
};

// Tab切换处理
const handleTabChange = () => {
	pagination.current = 1;
	loadData();
};

// 分页大小改变
const handleSizeChange = (val) => {
	pagination.size = val;
	loadData();
};

// 当前页改变
const handleCurrentChange = (val) => {
	pagination.current = val;
	loadData();
};

// 更新状态
const handleUpdateStatus = async (row) => {
	try {
		await ElMessageBox.confirm(`确定要更新此评论的状态吗？`, "确认操作", {
			confirmButtonText: "确定",
			cancelButtonText: "取消",
			type: "warning",
		});

		let res;
		let newStatus;
		if (activeTab.value == "postcomment") {
			newStatus = row.pc_status == 2 ? 3 : 2;
			res = await request(
				"/postcomment/update",
				{
					id: row.id,
					pc_status: newStatus,
				},
				"put"
			);
		} else if (activeTab.value == "lostcomment") {
			newStatus = row.lc_status == 2 ? 3 : 2;
			res = await request(
				"/lostcomment/update",
				{
					id: row.id,
					lc_status: newStatus,
				},
				"put"
			);
		} else if (activeTab.value == "foundcomment") {
			newStatus = row.fc_status == 2 ? 3 : 2;
			res = await request(
				"/foundcomment/update",
				{
					id: row.id,
					fc_status: newStatus,
				},
				"put"
			);
		}

		ElMessage.success("操作成功");
		loadData();
	} catch (error) {
		console.error("更新状态失败:", error);
	}
};

// 删除评论
const handleDelete = async (row) => {
	try {
		await ElMessageBox.confirm(`确定要删除此评论吗？`, "确认删除", {
			confirmButtonText: "确定",
			cancelButtonText: "取消",
			type: "warning",
		});

		let res;
		if (activeTab.value == "postcomment") {
			res = await request("/postcomment/destroy", { id: row.id }, "delete");
		} else if (activeTab.value == "lostcomment") {
			res = await request("/lostcomment/destroy", { id: row.id }, "delete");
		} else if (activeTab.value == "foundcomment") {
			res = await request("/foundcomment/destroy", { id: row.id }, "delete");
		}

		ElMessage.success("删除成功");
		loadData();
	} catch (error) {
		console.error("删除失败:", error);
	}
};

// 加载选项数据
const loadOptions = async () => {
	try {
		// 加载帖子选项
		const postRes = await request("/post/index", { limit: 999 }, "get");
		postOptions.value = postRes.data;

		// 加载失物选项
		const lostRes = await request("/lostitem/index", { limit: 999 }, "get");
		lostItemOptions.value = lostRes.data;

		// 加载招领选项
		const foundRes = await request("/founditem/index", { limit: 999 }, "get");
		foundItemOptions.value = foundRes.data;
	} catch (error) {
		console.error("加载选项失败:", error);
	}
};

// 初始化
onMounted(() => {
	loadOptions();
	loadData();
});
</script>

<style scoped>
.page-container {
	padding: 24px;
	background: #f8fafc;
	min-height: 100vh;
}

.tab-header {
	background: white;
	padding: 16px 24px;
	border-radius: 12px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
	margin-bottom: 20px;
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
	background: #4f46e5;
	border: none;
	border-radius: 8px;
	padding: 10px 24px;
	font-weight: 600;
	transition: all 0.3s ease;
}

.add-btn:hover {
	background: #4338ca;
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
.user-dialog :deep(.el-dialog__header) {
	padding: 24px 24px 0;
}

.user-dialog :deep(.el-dialog__body) {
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
