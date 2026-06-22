<template>
	<div class="lost-item-detail">
		<!-- 失物详情顶部 -->
		<div class="item-header">
			<div class="carousel-container">
				<div v-if="lostitem.li_imgs && lostitem.li_imgs.length > 0" class="image-carousel">
					<img
						v-for="(img, index) in lostitem.li_imgs"
						:key="index"
						:src="img.url"
						:alt="'失物图片 ' + (index + 1)"
						class="carousel-image"
					/>
				</div>
				<img v-else :src="lostitem.li_cover" alt="失物封面图" class="cover-image" />
			</div>

			<div class="item-info">
				<h1 class="item-title">{{ lostitem.iazli_title }}</h1>
				<div class="info-row">
					<span class="category">分类：{{ lostitem.xfcic_name }}</span>
					<span class="status-badge" :class="getStatusClass(lostitem.li_status)">
						{{ getStatusText(lostitem.li_status) }}
					</span>
				</div>
				<div class="info-row">
					<span>丢失地点：{{ lostitem.li_lostplace }}</span>
				</div>
				<div class="info-row">
					<span>丢失时间：{{ lostitem.li_losttime }}</span>
				</div>
				<div class="features">
					<p><strong>颜色特征：</strong>{{ lostitem.li_color }}</p>
					<p><strong>品牌特征：</strong>{{ lostitem.li_brand }}</p>
					<p><strong>特殊标记：</strong>{{ lostitem.li_mark }}</p>
				</div>
				<div class="contact-info">
					<p><strong>联系方式：</strong>{{ lostitem.li_contact }}</p>
				</div>
			</div>
		</div>

		<!-- 评论区 -->
		<div class="comments-section">
			<h2 class="section-title">评论区</h2>

			<!-- 发表评论 -->
			<div class="comment-form">
				<el-input v-model="newComment.content" type="textarea" :rows="3" placeholder="请输入您的评论..." class="comment-input" />
				<el-button type="primary" @click="submitComment" :loading="submitting" class="submit-btn"> 提交评论 </el-button>
			</div>

			<!-- 评论列表 -->
			<div class="comment-list">
				<div v-for="comment in comments" :key="comment.id" class="comment-item">
					<img
						:src="comment.useravatar || 'https://cdn-icons-png.flaticon.com/512/149/149071.png'"
						alt="用户头像"
						class="user-avatar"
					/>
					<div class="comment-content">
						<div class="comment-header">
							<span class="username">{{ comment.username }}</span>
							<span class="comment-time">{{ comment.cd }}</span>
						</div>
						<p class="comment-text">{{ comment.lc_content }}</p>
					</div>
				</div>
			</div>
		</div>

		<!-- 底部操作按钮 -->
		<div class="action-footer">
			<el-button type="primary" size="large" @click="contactOwner" class="contact-btn"> 联系发布者 </el-button>
		</div>
	</div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from "vue";

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 失物详情数据
const lostitem = reactive({
	id: "",
	li_categoryid: null,
	li_cover: "",
	li_imgs: [],
	li_color: "",
	li_brand: "",
	li_mark: "",
	li_lostplace: "",
	li_losttime: "",
	li_contact: "",
	li_status: 3,
	li_aiextracted: 1,
	iazli_title: "",
	userid: "",
	cd: "",
	md: "",
	username: "",
	useravatar: "",
	xfcic_name: "",
});

// 评论相关
const comments = ref([]);
const newComment = reactive({
	content: "",
});
const submitting = ref(false);

// 获取路由参数
const id = route.query.id;

// 状态映射
const getStatusText = (status) => {
	const statusMap = {
		2: "待审核",
		3: "已发布",
		4: "已认领",
		5: "已关闭",
	};
	return statusMap[status] || "未知状态";
};

const getStatusClass = (status) => {
	const classMap = {
		2: "status-pending",
		3: "status-published",
		4: "status-claimed",
		5: "status-closed",
	};
	return classMap[status] || "status-unknown";
};

// 获取失物详情
const fetchLostItem = async () => {
	const res = await request(
		"/lostitem/show",
		{
			id: id,
		},
		"get"
	);
	Object.assign(lostitem, res);
};

// 获取评论列表
const fetchComments = async () => {
	const res = await request(
		"/lostcomment/index",
		{
			lc_lostid: id,
		},
		"get"
	);
	comments.value = res.data;
};

// 提交评论
const submitComment = async () => {
	if (!newComment.content) {
		ElMessage.warning("评论内容不能为空");
		return;
	}

	submitting.value = true;
	try {
		await request(
			"/lostcomment/store",
			{
				lc_lostid: id,
				lc_content: newComment.content,
				lc_status: 2, // 正常状态
			},
			"post"
		);

		ElMessage.success("评论提交成功");
		newComment.content = "";
		await fetchComments(); // 刷新评论列表
	} catch (error) {
		ElMessage.error("评论提交失败");
	} finally {
		submitting.value = false;
	}
};

// 联系发布者
const contactOwner = () => {
	if (!lostitem.userid) {
		ElMessage.warning("无法获取发布者信息");
		return;
	}
	router.push({
		path: "/syschat/detail",
		query: { target_id: lostitem.userid },
	});
};

onMounted(async () => {
	if (!id) {
		ElMessage.error("缺少失物ID");
		router.push("/lostitem/list");
		return;
	}
	await Promise.all([fetchLostItem(), fetchComments()]);
});
</script>

<style scoped>
.lost-item-detail {
	max-width: 1200px;
	margin: 0 auto;
	padding: 20px;
	background: #fff;
	border-radius: 12px;
	box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

/* 顶部物品信息 */
.item-header {
	display: flex;
	gap: 30px;
	margin-bottom: 40px;
}

.carousel-container {
	flex: 0 0 400px;
}

.image-carousel,
.cover-image {
	width: 100%;
	height: 300px;
	object-fit: cover;
	border-radius: 12px;
	box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.image-carousel {
	display: flex;
	flex-direction: column;
	gap: 10px;
}

.carousel-image {
	width: 100%;
	height: 140px;
	object-fit: cover;
	border-radius: 8px;
}

.item-info {
	flex: 1;
}

.item-title {
	font-size: 28px;
	font-weight: 700;
	color: #1a1a1a;
	margin-bottom: 16px;
	line-height: 1.3;
}

.info-row {
	display: flex;
	align-items: center;
	gap: 16px;
	margin-bottom: 12px;
	font-size: 16px;
	color: #444;
}

.category {
	background: #f0f7ff;
	padding: 4px 12px;
	border-radius: 20px;
	font-size: 14px;
}

.status-badge {
	padding: 4px 12px;
	border-radius: 20px;
	font-size: 14px;
	font-weight: 600;
	color: white;
}

.status-published {
	background: #409eff;
}
.status-claimed {
	background: #67c23a;
}
.status-closed {
	background: #909399;
}
.status-pending {
	background: #e6a23c;
}

.features,
.contact-info {
	margin-top: 20px;
	padding: 16px;
	background: #f9f9f9;
	border-radius: 10px;
}

.features p,
.contact-info p {
	margin: 8px 0;
	font-size: 15px;
	color: #333;
}

/* 评论区 */
.comments-section {
	margin-bottom: 40px;
}

.section-title {
	font-size: 22px;
	font-weight: 600;
	color: #1a1a1a;
	margin-bottom: 24px;
	padding-bottom: 12px;
	border-bottom: 2px solid #eee;
}

.comment-form {
	margin-bottom: 30px;
	padding: 20px;
	background: #f8f9fa;
	border-radius: 12px;
}

.comment-input {
	margin-bottom: 16px;
}

.submit-btn {
	width: 120px;
}

.comment-list {
	display: flex;
	flex-direction: column;
	gap: 20px;
}

.comment-item {
	display: flex;
	gap: 16px;
	padding: 16px;
	background: #fafafa;
	border-radius: 12px;
	border-left: 4px solid #409eff;
}

.user-avatar {
	width: 48px;
	height: 48px;
	border-radius: 50%;
	object-fit: cover;
	border: 2px solid #ddd;
}

.comment-content {
	flex: 1;
}

.comment-header {
	display: flex;
	justify-content: space-between;
	margin-bottom: 8px;
}

.username {
	font-weight: 600;
	color: #2c3e50;
}

.comment-time {
	color: #888;
	font-size: 13px;
}

.comment-text {
	color: #333;
	line-height: 1.6;
	margin: 0;
}

/* 底部操作按钮 */
.action-footer {
	text-align: center;
	padding: 20px 0;
}

.contact-btn {
	padding: 12px 40px;
	font-size: 18px;
	border-radius: 30px;
	background: linear-gradient(135deg, #409eff, #1890ff);
	border: none;
	box-shadow: 0 4px 15px rgba(64, 158, 255, 0.3);
	transition: all 0.3s ease;
}

.contact-btn:hover {
	transform: translateY(-2px);
	box-shadow: 0 6px 20px rgba(64, 158, 255, 0.4);
}

/* 响应式设计 */
@media (max-width: 768px) {
	.lost-item-detail {
		padding: 15px;
	}

	.item-header {
		flex-direction: column;
		gap: 20px;
	}

	.carousel-container {
		flex: none;
	}

	.item-title {
		font-size: 22px;
	}

	.info-row {
		flex-wrap: wrap;
	}

	.contact-btn {
		width: 100%;
		padding: 14px;
	}
}
</style>
