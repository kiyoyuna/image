<template>
	<div class="lost-item-list-container">
		<!-- 筛选面板 -->
		<div class="filter-panel">
			<div class="filter-section">
				<h3>物品分类</h3>
				<div class="category-tags">
					<span
						v-for="category in categories"
						:key="category.id"
						class="category-tag"
						:class="{ active: selectedCategory == category.id }"
						@click="handleCategorySelect(category.id)"
					>
						{{ category.xfcic_name }}
					</span>
				</div>
			</div>

			<div class="filter-section">
				<h3>丢失地点</h3>
				<input v-model="filters.li_lostplace" type="text" placeholder="请输入丢失地点" class="filter-input" />
			</div>

			<div class="filter-section">
				<h3>关键词搜索</h3>
				<input v-model="filters.iazli_title" type="text" placeholder="请输入物品名称关键词" class="filter-input" />
			</div>
		</div>

		<!-- 失物列表 -->
		<div class="lost-items-container">
			<div v-if="loading" class="loading">加载中...</div>
			<div v-else-if="lostItems.length == 0" class="no-data">暂无失物信息</div>
			<div v-else class="lost-items-grid">
				<div v-for="item in lostItems" :key="item.id" class="lost-item-card" @click="goToDetail(item.id)">
					<div class="card-image">
						<img v-if="item.li_cover" :src="item.li_cover" alt="物品图片" class="cover-img" />
						<div v-else class="placeholder-img">
							<img src="https://cdn-icons-png.flaticon.com/512/2972/2972184.png" alt="默认图标" />
						</div>
					</div>
					<div class="card-content">
						<h4 class="item-title">{{ item.iazli_title }}</h4>
						<div class="item-meta">
							<span class="category">{{ getCategoryName(item.li_categoryid) }}</span>
							<span class="li_lostplace">{{ item.li_lostplace }}</span>
							<span class="time">{{ item.li_losttime }}</span>
						</div>
						<p class="item-mark">{{ item.li_mark }}</p>
					</div>
				</div>
			</div>

			<!-- 分页 -->
			<div v-if="total > itemsPerPage" class="pagination">
				<button :disabled="currentPage == 1" @click="changePage(currentPage - 1)" class="page-btn">上一页</button>
				<span class="page-info">第 {{ currentPage }} 页 / 共 {{ Math.ceil(total / itemsPerPage) }} 页</span>
				<button :disabled="currentPage * itemsPerPage >= total" @click="changePage(currentPage + 1)" class="page-btn">
					下一页
				</button>
			</div>
		</div>
	</div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from "vue";

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 状态定义
const categories = ref([]);
const lostItems = ref([]);
const total = ref(0);
const loading = ref(false);

// 分页相关
const itemsPerPage = 12;
const currentPage = ref(1);

// 筛选条件
const filters = reactive({
	iazli_title: "",
	li_lostplace: "",
	li_categoryid: null,
});

const selectedCategory = ref(null);

// 获取分类数据
const fetchCategories = async () => {
	const res = await request(
		"/itemcategory/index",
		{
			limit: 999,
		},
		"get"
	);
	categories.value = res.data;
};

// 获取失物列表
const fetchLostItems = async () => {
	loading.value = true;

	const query = {
		limit: itemsPerPage,
		pg: currentPage.value,
		status: 3, // 只查询已发布的
	};

	if (filters.iazli_title) query.iazli_title = filters.iazli_title;
	if (filters.li_lostplace) query.li_lostplace = filters.li_lostplace;
	if (selectedCategory.value) query.li_categoryid = selectedCategory.value;

	const res = await request("/lostitem/index", query, "get");
	lostItems.value = res.data;
	total.value = res.total;
	loading.value = false;
};

// 跳转详情页
const goToDetail = (id) => {
	router.push({ path: "/lostitem/detail", query: { id } });
};

// 分类选择
const handleCategorySelect = (categoryId) => {
	selectedCategory.value = selectedCategory.value == categoryId ? null : categoryId;
};

// 获取分类名称
const getCategoryName = (categoryId) => {
	const category = categories.value.find((c) => c.id == categoryId);
	return category ? category.xfcic_name : "未知分类";
};

// 分页切换
const changePage = (page) => {
	currentPage.value = page;
};

// 监听筛选条件变化
watch(
	() => [filters.iazli_title, filters.li_lostplace, selectedCategory.value],
	() => {
		currentPage.value = 1;
		fetchLostItems();
	},
	{ deep: true }
);

// 监听分页变化
watch(currentPage, fetchLostItems);

// 初始化
onMounted(async () => {
	await fetchCategories();
	await fetchLostItems();
});
</script>

<style scoped>
.lost-item-list-container {
	display: flex;
	gap: 30px;
	padding: 30px;
	max-width: 1600px;
	margin: 0 auto;
	font-family: "Segoe UI", "Microsoft YaHei", sans-serif;
}

.filter-panel {
	width: 280px;
	background: #f8f9fa;
	border-radius: 16px;
	padding: 24px;
	box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
	flex-shrink: 0;
}

.filter-section {
	margin-bottom: 28px;
}

.filter-section h3 {
	font-size: 16px;
	font-weight: 600;
	color: #333;
	margin-bottom: 16px;
	padding-bottom: 8px;
	border-bottom: 1px solid #eee;
}

.category-tags {
	display: flex;
	flex-wrap: wrap;
	gap: 10px;
}

.category-tag {
	padding: 6px 14px;
	background: #e9ecef;
	border-radius: 20px;
	font-size: 13px;
	cursor: pointer;
	transition: all 0.2s ease;
	user-select: none;
}

.category-tag:hover {
	background: #0d6efd;
	color: white;
}

.category-tag.active {
	background: #0d6efd;
	color: white;
}

.filter-input {
	width: 100%;
	padding: 10px 14px;
	border: 1px solid #ddd;
	border-radius: 8px;
	font-size: 14px;
	outline: none;
	transition: border-color 0.2s;
}

.filter-input:focus {
	border-color: #0d6efd;
	box-shadow: 0 0 0 3px rgba(13, 110, 253, 0.15);
}

.lost-items-container {
	flex: 1;
}

.loading,
.no-data {
	text-align: center;
	padding: 40px;
	font-size: 18px;
	color: #666;
}

.lost-items-grid {
	display: grid;
	grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
	gap: 24px;
}

.lost-item-card {
	background: white;
	border-radius: 16px;
	overflow: hidden;
	box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
	cursor: pointer;
	transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.lost-item-card:hover {
	transform: translateY(-8px);
	box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.card-image {
	height: 180px;
	overflow: hidden;
	display: flex;
	align-items: center;
	justify-content: center;
	background: #f8f9fa;
}

.cover-img {
	width: 100%;
	height: 100%;
	object-fit: cover;
}

.placeholder-img img {
	width: 80px;
	height: 80px;
	opacity: 0.6;
}

.card-content {
	padding: 18px;
}

.item-title {
	font-size: 18px;
	font-weight: 600;
	color: #222;
	margin: 0 0 12px 0;
	line-height: 1.4;
}

.item-meta {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	margin-bottom: 12px;
}

.item-meta span {
	font-size: 13px;
	color: #666;
	background: #f1f3f5;
	padding: 4px 10px;
	border-radius: 12px;
}

.item-mark {
	font-size: 14px;
	color: #555;
	line-height: 1.5;
	display: -webkit-box;
	-webkit-line-clamp: 3;
	-webkit-box-orient: vertical;
	overflow: hidden;
	margin: 0;
}

.pagination {
	display: flex;
	justify-content: center;
	align-items: center;
	gap: 20px;
	margin-top: 30px;
	padding: 20px 0;
}

.page-btn {
	padding: 8px 20px;
	background: #0d6efd;
	color: white;
	border: none;
	border-radius: 6px;
	cursor: pointer;
	font-size: 14px;
	transition: background 0.2s;
}

.page-btn:hover:not(:disabled) {
	background: #0b5ed7;
}

.page-btn:disabled {
	background: #6c757d;
	cursor: not-allowed;
}

.page-info {
	font-size: 14px;
	color: #666;
}

/* 响应式设计 */
@media (max-width: 900px) {
	.lost-item-list-container {
		flex-direction: column;
		padding: 20px;
	}

	.filter-panel {
		width: 100%;
	}

	.lost-items-grid {
		grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
	}
}
</style>
