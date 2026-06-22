<template>
	<div class="arbitration-page">
		<!-- 提交仲裁申请表单 -->
		<div class="form-section">
			<h2 class="section-title">提交仲裁申请</h2>
			<el-form :model="formData" label-width="100px" class="arbitration-form">
				<el-form-item label="认领申请" prop="ar_claimid">
					<el-select v-model="formData.ar_claimid" placeholder="请选择可仲裁的认领申请" style="width: 100%" filterable>
						<el-option
							v-for="item in claimApplyOptions"
							:key="item.id"
							:label="`#${item.id} - ${getStatusText(item.ca_status)} | ${item.kyufi_title || item.iazli_title || '未命名物品'}`"
							:value="item.id"
						>
							<div class="claim-option">
								<span class="claim-id">#{{ item.id }}</span>
								<span class="claim-status" :class="`status-${item.ca_status}`">{{ getStatusText(item.ca_status) }}</span>
								<span class="claim-title">{{ item.iazli_title || item.kyufi_title || "未命名物品" }}</span>
							</div>
						</el-option>
					</el-select>
				</el-form-item>

				<el-form-item label="仲裁理由" prop="ar_reason">
					<el-input v-model="formData.ar_reason" type="textarea" :rows="4" placeholder="请详细说明仲裁理由..." />
				</el-form-item>

				<el-form-item label="证据材料" prop="ar_evidence">
					<UploadManyImg v-model:imageUrl="formData.ar_evidence" />
				</el-form-item>

				<el-form-item>
					<el-button type="primary" @click="submitArbitration" :loading="submitting"> 提交仲裁申请 </el-button>
				</el-form-item>
			</el-form>
		</div>

		<!-- 历史仲裁记录 -->
		<div class="history-section">
			<h2 class="section-title">我的仲裁记录</h2>
			<div v-if="arbitrationList.length == 0" class="empty-state">
				<img src="https://cdn-icons-png.flaticon.com/512/3096/3096673.png" alt="无记录" class="empty-icon" />
				<p>暂无仲裁记录</p>
			</div>
			<div v-else class="records-list">
				<div v-for="record in arbitrationList" :key="record.id" class="record-card">
					<div class="record-header">
						<div class="record-info">
							<h3 class="record-title">仲裁 #{{ record.id }}</h3>
							<span class="record-status" :class="`status-${record.ar_status}`">{{
								getArbitrationStatusText(record.ar_status)
							}}</span>
						</div>
						<span class="record-time">{{ record.cd }}</span>
					</div>
					<div class="record-content">
						<p class="record-reason">{{ record.ar_reason }}</p>
						<div v-if="record.ar_evidence && record.ar_evidence.length" class="evidence-images">
							<img
								v-for="(img, index) in record.ar_evidence"
								:key="index"
								:src="img.url"
								:alt="'证据 ' + (index + 1)"
								class="evidence-img"
							/>
						</div>
					</div>
					<div class="claim-reference">
						<span>关联认领申请: #{{ record.ar_claimid }}</span>
					</div>
				</div>
			</div>
		</div>
	</div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 表单数据
const formData = ref({
	ar_claimid: null,
	ar_reason: "",
	ar_evidence: [],
	ar_status: 2, // 默认待处理
	ar_result: "",
});

// 可选的认领申请
const claimApplyOptions = ref([]);

// 仲裁记录列表
const arbitrationList = ref([]);

// 提交状态
const submitting = ref(false);

// 获取可仲裁的认领申请（仅显示已拒绝或争议中的）
const fetchClaimApplyOptions = async () => {
	const res = await request(
		"/claimapply/index",
		{
			userid: userInfo.id,
		},
		"get"
	);

	// 过滤出可以仲裁的状态：审核拒绝(4) 或 审核通过(3)但可能有争议（根据业务，这里按需求只允许已拒绝的）
	// 根据题目要求：“仅允许对‘已拒绝’或‘争议中’的申请发起仲裁”，但模型中没有“争议中”状态
	// 所以我们只取 ca_status = 4（审核拒绝）的
	claimApplyOptions.value = res.data.filter((item) => item.ca_status == 4);
};

// 获取仲裁记录
const fetchArbitrationList = async () => {
	const res = await request(
		"/arbitration/index",
		{
			userid: userInfo.id,
		},
		"get"
	);
	arbitrationList.value = res.data;
};

// 状态文本映射
const getStatusText = (status) => {
	const map = {
		2: "待审核",
		3: "审核通过",
		4: "审核拒绝",
	};
	return map[status] || "未知状态";
};

const getArbitrationStatusText = (status) => {
	const map = {
		2: "待处理",
		3: "已处理",
		4: "已驳回",
	};
	return map[status] || "未知状态";
};

// 提交仲裁申请
const submitArbitration = async () => {
	// 校验必填项
	if (!formData.value.ar_claimid) {
		ElMessage.warning("请选择认领申请");
		return;
	}
	if (!formData.value.ar_reason) {
		ElMessage.warning("请填写仲裁理由");
		return;
	}
	if (!formData.value.ar_evidence || formData.value.ar_evidence.length == 0) {
		ElMessage.warning("请上传至少一张证据图片");
		return;
	}

	submitting.value = true;
	try {
		const res = await request(
			"/arbitration/store",
			{
				ar_claimid: formData.value.ar_claimid,
				ar_reason: formData.value.ar_reason,
				ar_evidence: formData.value.ar_evidence,
				ar_status: 2,
				ar_result: "",
			},
			"post"
		);

		ElMessage.success("仲裁申请提交成功！");

		// 重置表单
		formData.value = {
			ar_claimid: null,
			ar_reason: "",
			ar_evidence: [],
			ar_status: 2,
			ar_result: "",
		};

		// 刷新列表
		await fetchArbitrationList();
	} catch (error) {
		ElMessage.error("提交失败，请重试");
	} finally {
		submitting.value = false;
	}
};

onMounted(async () => {
	await fetchClaimApplyOptions();
	await fetchArbitrationList();
});
</script>

<style scoped>
.arbitration-page {
	max-width: 1000px;
	margin: 0 auto;
	padding: 20px;
	background: #f9fafb;
	min-height: 100vh;
}

.section-title {
	font-size: 24px;
	color: #1a73e8;
	margin-bottom: 24px;
	padding-bottom: 12px;
	border-bottom: 2px solid #e0e0e0;
	font-weight: 600;
}

.form-section,
.history-section {
	background: white;
	border-radius: 12px;
	padding: 24px;
	box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
	margin-bottom: 32px;
}

.arbitration-form {
	max-width: 600px;
}

.claim-option {
	display: flex;
	flex-direction: column;
	padding: 8px 0;
}

.claim-id {
	font-weight: bold;
	color: #1a73e8;
}

.claim-status {
	font-size: 12px;
	margin: 4px 0;
	padding: 2px 6px;
	border-radius: 4px;
	display: inline-block;
}

.status-2 {
	background-color: #e3f2fd;
	color: #1976d2;
}
.status-3 {
	background-color: #e8f5e9;
	color: #2e7d32;
}
.status-4 {
	background-color: #ffebee;
	color: #c62828;
}

.claim-title {
	font-size: 14px;
	color: #333;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.empty-state {
	text-align: center;
	padding: 40px 0;
}

.empty-icon {
	width: 80px;
	height: 80px;
	opacity: 0.6;
	margin-bottom: 16px;
}

.records-list {
	display: flex;
	flex-direction: column;
	gap: 16px;
}

.record-card {
	border: 1px solid #e0e0e0;
	border-radius: 10px;
	padding: 20px;
	background: #fafafa;
	transition: box-shadow 0.3s ease;
}

.record-card:hover {
	box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.record-header {
	display: flex;
	justify-content: space-between;
	align-items: flex-start;
	margin-bottom: 12px;
}

.record-info {
	display: flex;
	align-items: center;
	gap: 12px;
}

.record-title {
	margin: 0;
	font-size: 18px;
	color: #1a73e8;
}

.record-status {
	font-size: 12px;
	padding: 4px 8px;
	border-radius: 20px;
	font-weight: 500;
}

.record-time {
	color: #666;
	font-size: 13px;
	white-space: nowrap;
}

.record-content {
	margin: 12px 0;
}

.record-reason {
	line-height: 1.6;
	color: #333;
	margin: 0;
	display: -webkit-box;
	-webkit-line-clamp: 3;
	-webkit-box-orient: vertical;
	overflow: hidden;
}

.evidence-images {
	display: flex;
	gap: 8px;
	margin-top: 12px;
	flex-wrap: wrap;
}

.evidence-img {
	width: 80px;
	height: 80px;
	object-fit: cover;
	border-radius: 6px;
	border: 1px solid #eee;
}

.claim-reference {
	margin-top: 12px;
	padding-top: 12px;
	border-top: 1px dashed #ddd;
	color: #666;
	font-size: 14px;
}
</style>
