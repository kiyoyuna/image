<template>
	<div class="post-detail-container">
		<!-- 帖子详情区域 -->
		<div class="post-card">
			<div class="post-header">
				<img v-if="post.useravatar" :src="post.useravatar" alt="用户头像" class="user-avatar" />
				<div class="user-info">
					<h3>{{ post.username }}</h3>
					<span class="post-time">{{ post.cd }}</span>
				</div>
			</div>

			<h1 class="post-title">{{ post.hszpo_title }}</h1>

			<div v-if="post.po_cover" class="post-cover">
				<img :src="post.po_cover" alt="帖子封面" />
			</div>

			<div class="post-content" v-html="post.po_content"></div>
		</div>

		<!-- 评论区 -->
		<div class="comments-section">
			<h2 class="section-title">评论 ({{ comments.length }})</h2>

			<!-- 评论列表 -->
			<div class="comment-list">
				<div v-for="comment in comments" :key="comment.id" class="comment-item">
					<div class="comment-header">
						<img v-if="comment.useravatar" :src="comment.useravatar" alt="评论者头像" class="comment-avatar" />
						<div class="comment-user-info">
							<span class="comment-username">{{ comment.username }}</span>
							<span class="comment-time">{{ comment.cd }}</span>
						</div>
					</div>
					<p class="comment-content">{{ comment.pc_content }}</p>
				</div>
			</div>

			<!-- 发表评论 -->
			<div class="comment-form">
				<h3 class="form-title">发表评论</h3>
				<el-input v-model="newCommentContent" type="textarea" :rows="4" placeholder="请输入您的评论..." class="comment-input" />
				<el-button type="primary" @click="submitComment" class="submit-btn"> 提交评论 </el-button>
			</div>
		</div>
	</div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 帖子数据
const post = ref({
	id: "",
	hszpo_title: "",
	po_content: "",
	po_cover: "",
	username: "",
	useravatar: "",
	cd: "",
	userid: "",
});

// 评论数据
const comments = ref([]);

// 新评论内容
const newCommentContent = ref("");

// 获取帖子ID
const id = route.query.id;

// 获取帖子详情
const fetchPostDetail = async () => {
	const res = await request(
		"/post/show",
		{
			id: id,
		},
		"get"
	);
	post.value = res;
};

// 获取评论列表
const fetchComments = async () => {
	const res = await request(
		"/postcomment/index",
		{
			pc_postid: id,
		},
		"get"
	);
	comments.value = res.data;
};

// 提交评论
const submitComment = async () => {
	if (!newCommentContent.value) {
		ElMessage.warning("评论内容不能为空");
		return;
	}

	const commentData = {
		pc_postid: parseInt(id),
		pc_content: newCommentContent.value,
		pc_status: 2, // 正常状态
	};

	await request("/postcomment/store", commentData, "post");

	ElMessage.success("评论提交成功");
	newCommentContent.value = "";
	await fetchComments(); // 刷新评论列表
};

onMounted(async () => {
	if (!id) {
		ElMessage.error("缺少帖子ID");
		router.push({ path: "/post/list" });
		return;
	}

	await fetchPostDetail();
	await fetchComments();
});
</script>

<style scoped>
.post-detail-container {
	max-width: 900px;
	margin: 0 auto;
	padding: 20px;
	background: #fff;
	border-radius: 12px;
	box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.post-card {
	margin-bottom: 40px;
}

.post-header {
	display: flex;
	align-items: center;
	margin-bottom: 20px;
	padding-bottom: 15px;
	border-bottom: 1px solid #eee;
}

.user-avatar {
	width: 50px;
	height: 50px;
	border-radius: 50%;
	object-fit: cover;
	margin-right: 15px;
	border: 2px solid #f0f0f0;
}

.user-info h3 {
	font-size: 18px;
	font-weight: 600;
	color: #333;
	margin: 0;
}

.post-time {
	font-size: 14px;
	color: #888;
	display: block;
	margin-top: 4px;
}

.post-title {
	font-size: 28px;
	font-weight: 700;
	color: #222;
	margin: 20px 0 25px;
	line-height: 1.4;
}

.post-cover {
	margin: 20px 0;
	border-radius: 8px;
	overflow: hidden;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.post-cover img {
	width: 100%;
	height: auto;
	display: block;
}

.post-content {
	font-size: 16px;
	line-height: 1.8;
	color: #444;
	word-wrap: break-word;
}

.post-content :deep(img) {
	max-width: 100%;
	height: auto;
	margin: 15px 0;
	border-radius: 8px;
}

.post-content :deep(p) {
	margin: 15px 0;
}

.comments-section {
	border-top: 1px solid #eee;
	padding-top: 30px;
}

.section-title {
	font-size: 22px;
	font-weight: 600;
	color: #333;
	margin-bottom: 25px;
	padding-bottom: 10px;
	border-bottom: 2px solid #f5f5f5;
}

.comment-list {
	margin-bottom: 30px;
}

.comment-item {
	padding: 15px 0;
	border-bottom: 1px solid #f5f5f5;
}

.comment-item:last-child {
	border-bottom: none;
}

.comment-header {
	display: flex;
	align-items: center;
	margin-bottom: 10px;
}

.comment-avatar {
	width: 36px;
	height: 36px;
	border-radius: 50%;
	object-fit: cover;
	margin-right: 12px;
	border: 1px solid #eee;
}

.comment-user-info {
	display: flex;
	flex-direction: column;
}

.comment-username {
	font-weight: 600;
	color: #333;
	font-size: 14px;
}

.comment-time {
	font-size: 12px;
	color: #888;
	margin-top: 2px;
}

.comment-content {
	font-size: 15px;
	line-height: 1.6;
	color: #555;
	margin: 0;
	word-break: break-word;
}

.comment-form {
	background: #f9f9f9;
	padding: 20px;
	border-radius: 10px;
}

.form-title {
	font-size: 18px;
	font-weight: 600;
	color: #333;
	margin-bottom: 15px;
}

.comment-input {
	margin-bottom: 15px;
}

.submit-btn {
	width: 120px;
	height: 40px;
	border-radius: 20px;
	font-weight: 600;
}
</style>
