<template>
	<div class="found-detail-container">
		<!-- 招领详情 -->
		<div class="found-item-card">
			<div class="item-header">
				<h1>{{ foundItem.kyufi_title }}</h1>
				<div class="status-tag" :class="getStatusClass(foundItem.fi_status)">
					{{ getStatusText(foundItem.fi_status) }}
				</div>
			</div>

			<div class="item-main">
				<div class="cover-section">
					<img :src="foundItem.fi_cover" alt="物品封面" class="cover-img" />
				</div>

				<div class="info-section">
					<div class="info-row">
						<span class="label">拾获地点：</span>
						<span class="value">{{ foundItem.fi_foundplace }}</span>
					</div>
					<div class="info-row">
						<span class="label">拾获时间：</span>
						<span class="value">{{ foundItem.fi_foundtime }}</span>
					</div>
					<div class="info-row">
						<span class="label">物品分类：</span>
						<span class="value">{{ foundItem.xfcic_name }}</span>
					</div>
					<div class="info-row">
						<span class="label">颜色特征：</span>
						<span class="value">{{ foundItem.fi_color }}</span>
					</div>
					<div class="info-row">
						<span class="label">品牌特征：</span>
						<span class="value">{{ foundItem.fi_brand }}</span>
					</div>
					<div class="info-row full-width">
						<span class="label">特殊标记：</span>
						<span class="value">{{ foundItem.fi_mark }}</span>
					</div>
					<div class="info-row full-width">
						<span class="label">联系方式：</span>
						<span class="value">{{ foundItem.fi_contact }}</span>
					</div>
				</div>
			</div>

			<div class="gallery-section" v-if="foundItem.fi_imgs && foundItem.fi_imgs.length > 0">
				<h3>物品图集</h3>
				<div class="image-grid">
					<img
						v-for="(img, index) in foundItem.fi_imgs"
						:key="index"
						:src="img.url"
						:alt="'物品图 ' + (index + 1)"
						class="gallery-img"
					/>
				</div>
			</div>

			<div class="action-buttons">
				<el-button type="primary" @click="openClaimDialog" :disabled="foundItem.fi_status != 3"> 申请认领 </el-button>
				<el-button type="success" @click="goToChat"> 联系发布者 </el-button>
			</div>
		</div>

		<!-- 认领申请弹窗 -->
		<el-dialog v-model="claimDialogVisible" title="提交认领申请" width="500px">
			<el-form :model="claimForm" label-width="80px">
				<el-form-item label="认领理由">
					<el-input
						v-model="claimForm.dihca_reason"
						type="textarea"
						:rows="4"
						placeholder="请详细说明您认领该物品的理由，例如物品特征、丢失时间地点等"
						required
					/>
				</el-form-item>
				<el-form-item label="证明材料">
					<UploadManyImg v-model:imageUrl="claimForm.ca_evidence" />
				</el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="claimDialogVisible = false">取消</el-button>
				<el-button type="primary" @click="submitClaim" :loading="claimLoading">提交申请</el-button>
			</template>
		</el-dialog>

		<!-- 评论区 -->
		<div class="comments-section">
			<h2>评论区 ({{ comments.length }})</h2>
			<div class="comment-list">
				<div v-for="comment in comments" :key="comment.id" class="comment-item">
					<div class="comment-header">
						<img :src="comment.useravatar || 'https://cdn-icons-png.flaticon.com/512/149/149071.png'" alt="头像" class="avatar" />
						<div class="user-info">
							<span class="username">{{ comment.username }}</span>
							<span class="time">{{ comment.cd }}</span>
						</div>
					</div>
					<div class="comment-content">
						{{ comment.fc_content }}
					</div>
				</div>
			</div>

			<div class="add-comment">
				<h3>发表评论</h3>
				<el-input v-model="newComment" type="textarea" :rows="3" placeholder="请输入您的评论..." maxlength="500" />
				<div class="comment-actions">
					<el-button type="primary" @click="submitComment" :disabled="!newComment"> 发表评论 </el-button>
				</div>
			</div>
		</div>

		<!-- 私信区域 -->
		<div class="message-section">
			<h2>发送私信</h2>
			<el-form :model="messageForm" label-width="80px">
				<el-form-item label="消息内容">
					<el-input v-model="messageForm.pm_content" type="textarea" :rows="3" placeholder="请输入您要发送的消息内容" required />
				</el-form-item>
				<el-form-item label="附加图片">
					<UploadManyImg v-model:imageUrl="messageForm.pm_imgs" />
				</el-form-item>
			</el-form>
			<div class="message-actions">
				<el-button type="primary" @click="sendMessage" :loading="messageLoading"> 发送私信 </el-button>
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

// 数据模型
const foundItem = ref({});
const comments = ref([]);
const newComment = ref("");
const claimDialogVisible = ref(false);
const claimLoading = ref(false);
const messageLoading = ref(false);

// 表单数据
const claimForm = ref({
	ca_lostitemid: null,
	ca_founditemid: null,
	ca_evidence: [],
	ca_status: 2, // 待审核
	ca_feedback: "",
	dihca_reason: "",
});

const messageForm = ref({
	pm_receiverid: null,
	pm_itemid: null,
	pm_itemtype: 3, // 招领类型
	pm_content: "",
	pm_imgs: [],
	pm_readstatus: 1, // 未读
});

// 获取ID
const id = route.query.id;

// 状态映射
const getStatusText = (status) => {
	const map = {
		2: "待审核",
		3: "已发布",
		4: "已认领",
		5: "已关闭",
	};
	return map[status] || "未知";
};

const getStatusClass = (status) => {
	const map = {
		2: "status-pending",
		3: "status-active",
		4: "status-claimed",
		5: "status-closed",
	};
	return map[status] || "";
};

// 获取招领详情
const fetchFoundItem = async () => {
	const res = await request(
		"/founditem/show",
		{
			id: id,
		},
		"get"
	);
	foundItem.value = res;
};

// 获取评论列表
const fetchComments = async () => {
	const res = await request(
		"/foundcomment/index",
		{
			fc_foundid: id,
		},
		"get"
	);
	comments.value = res.data;
};

// 提交评论
const submitComment = async () => {
	if (!newComment.value) return;

	await request(
		"/foundcomment/store",
		{
			fc_foundid: id,
			fc_content: newComment.value,
			fc_status: 2,
		},
		"post"
	);

	ElMessage.success("评论成功");
	newComment.value = "";
	fetchComments(); // 刷新评论
};

// 打开认领弹窗
const openClaimDialog = () => {
	claimForm.value = {
		ca_lostitemid: foundItem.value.data.fi_categoryid,
		ca_founditemid: parseInt(id),
		ca_evidence: [],
		ca_status: 2,
		ca_feedback: "",
		dihca_reason: "",
	};
	console.log(foundItem.value.data);

	claimDialogVisible.value = true;
};

// 提交认领申请
const submitClaim = async () => {
	if (!claimForm.value.dihca_reason) {
		ElMessage.warning("请填写认领理由");
		return;
	}

	claimLoading.value = true;
	try {
		await request(
			"/claimapply/store",
			{
				...claimForm.value,
				userid: userInfo.id,
			},
			"post"
		);

		ElMessage.success("申请已提交");
		claimDialogVisible.value = false;
		router.push({ path: "/user/myclaim" });
	} catch (error) {
		ElMessage.error("提交失败，请重试");
	} finally {
		claimLoading.value = false;
	}
};

// 跳转私信聊天
const goToChat = () => {
	router.push({
		path: "/syschat/detail",
		query: { target_id: foundItem.value.userid },
	});
};

// 发送私信
const sendMessage = async () => {
	if (!messageForm.value.pm_content) {
		ElMessage.warning("请输入消息内容");
		return;
	}

	messageLoading.value = true;
	try {
		await request(
			"/privatemessage/store",
			{
				pm_receiverid: foundItem.value.userid,
				pm_itemid: parseInt(id),
				pm_itemtype: 3,
				pm_content: messageForm.value.pm_content,
				pm_imgs: messageForm.value.pm_imgs,
				pm_readstatus: 1,
				userid: userInfo.id,
			},
			"post"
		);

		ElMessage.success("私信发送成功");
		messageForm.value.pm_content = "";
		messageForm.value.pm_imgs = [];
	} catch (error) {
		ElMessage.error("发送失败，请重试");
	} finally {
		messageLoading.value = false;
	}
};

onMounted(async () => {
	if (!id) {
		ElMessage.error("缺少招领ID");
		router.back();
		return;
	}

	await fetchFoundItem();
	await fetchComments();
});
</script>

<style scoped>
.found-detail-container {
	max-width: 1200px;
	margin: 0 auto;
	padding: 20px;
	background: #f8f9fa;
	min-height: 100vh;
}

.found-item-card {
	background: white;
	border-radius: 16px;
	box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
	padding: 32px;
	margin-bottom: 32px;
}

.item-header {
	display: flex;
	justify-content: space-between;
	align-items: flex-start;
	margin-bottom: 24px;
}

.item-header h1 {
	font-size: 28px;
	font-weight: 700;
	color: #1a1a1a;
	margin: 0;
}

.status-tag {
	padding: 6px 16px;
	border-radius: 20px;
	font-size: 14px;
	font-weight: 600;
	text-transform: uppercase;
}

.status-pending {
	background: #fff3cd;
	color: #856404;
}

.status-active {
	background: #d4edda;
	color: #155724;
}

.status-claimed {
	background: #cce5ff;
	color: #004085;
}

.status-closed {
	background: #f8d7da;
	color: #721c24;
}

.item-main {
	display: flex;
	gap: 32px;
	margin-bottom: 24px;
}

.cover-section {
	flex: 0 0 300px;
}

.cover-img {
	width: 100%;
	height: 300px;
	object-fit: cover;
	border-radius: 12px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.info-section {
	flex: 1;
}

.info-row {
	display: flex;
	margin-bottom: 16px;
	align-items: flex-start;
}

.info-row.full-width {
	flex-direction: column;
	align-items: flex-start;
}

.label {
	font-weight: 600;
	color: #495057;
	min-width: 100px;
	margin-right: 16px;
}

.value {
	color: #212529;
	line-height: 1.5;
}

.gallery-section {
	margin-top: 24px;
	padding-top: 24px;
	border-top: 1px solid #e9ecef;
}

.gallery-section h3 {
	margin-bottom: 16px;
	color: #1a1a1a;
	font-size: 20px;
}

.image-grid {
	display: grid;
	grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
	gap: 12px;
}

.gallery-img {
	width: 100%;
	height: 120px;
	object-fit: cover;
	border-radius: 8px;
	cursor: pointer;
	transition: transform 0.2s;
}

.gallery-img:hover {
	transform: scale(1.05);
}

.action-buttons {
	display: flex;
	gap: 16px;
	margin-top: 24px;
	padding-top: 24px;
	border-top: 1px solid #e9ecef;
}

.comments-section,
.message-section {
	background: white;
	border-radius: 16px;
	box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
	padding: 32px;
	margin-bottom: 32px;
}

.comments-section h2,
.message-section h2 {
	font-size: 24px;
	color: #1a1a1a;
	margin-bottom: 24px;
	font-weight: 700;
}

.comment-list {
	margin-bottom: 24px;
}

.comment-item {
	padding: 16px 0;
	border-bottom: 1px solid #e9ecef;
}

.comment-item:last-child {
	border-bottom: none;
}

.comment-header {
	display: flex;
	align-items: center;
	margin-bottom: 12px;
}

.avatar {
	width: 40px;
	height: 40px;
	border-radius: 50%;
	object-fit: cover;
	margin-right: 12px;
}

.user-info {
	display: flex;
	flex-direction: column;
}

.username {
	font-weight: 600;
	color: #212529;
	margin-bottom: 4px;
}

.time {
	font-size: 12px;
	color: #6c757d;
}

.comment-content {
	color: #495057;
	line-height: 1.6;
}

.add-comment h3 {
	margin-bottom: 16px;
	font-size: 20px;
	color: #1a1a1a;
}

.comment-actions {
	margin-top: 16px;
	text-align: right;
}

.message-actions {
	text-align: right;
	margin-top: 24px;
}

@media (max-width: 768px) {
	.item-main {
		flex-direction: column;
	}

	.cover-section {
		flex: none;
	}

	.info-row {
		flex-direction: column;
		align-items: flex-start;
	}

	.label {
		margin-bottom: 4px;
	}

	.action-buttons {
		flex-direction: column;
	}
}
</style>
