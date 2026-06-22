<template>
	<div class="found-list-container">
		<!-- 筛选区域 -->
		<div class="filter-section">
			<div class="search-box">
				<input
					v-model="searchParams.kyufi_title"
					type="text"
					placeholder="请输入物品名称关键词"
					class="search-input"
					@keyup.enter="fetchFoundItems"
				/>
				<button class="search-btn" @click="fetchFoundItems">
					<img src="https://cdn-icons-png.flaticon.com/512/622/622021.png" alt="搜索" class="icon" />
				</button>
			</div>

			<div class="category-filter">
				<div
					v-for="category in categories"
					:key="category.id"
					class="category-item"
					:class="{ active: searchParams.fi_categoryid == category.id }"
					@click="selectCategory(category.id)"
				>
					{{ category.xfcic_name }}
				</div>
				<div class="category-item" :class="{ active: !searchParams.fi_categoryid }" @click="selectCategory(null)">全部</div>
			</div>

			<div class="location-filter">
				<input
					v-model="searchParams.fi_foundplace"
					type="text"
					placeholder="拾取地点（可选）"
					class="location-input"
					@keyup.enter="fetchFoundItems"
				/>
			</div>
		</div>

		<!-- 招领列表 -->
		<div class="found-items-grid">
			<div v-for="item in foundItems" :key="item.id" class="found-item-card" @click="goToDetail(item.id)">
				<div class="card-image">
					<img v-if="item.fi_cover" :src="item.fi_cover" alt="物品图片" class="cover-img" />
					<div v-else class="no-image">
						<img src="https://cdn-icons-png.flaticon.com/512/3096/3096673.png" alt="无图" class="placeholder-icon" />
					</div>
				</div>
				<div class="card-content">
					<h3 class="item-title">{{ item.kyufi_title }}</h3>
					<p class="item-category">{{ item.xfcic_name }}</p>
					<p class="item-location">
						<img src="https://cdn-icons-png.flaticon.com/512/1828/1828884.png" alt="地点" class="location-icon" />
						{{ item.fi_foundplace }}
					</p>
					<p class="item-time">
						<img src="https://cdn-icons-png.flaticon.com/512/724/724662.png" alt="时间" class="time-icon" />
						{{ item.fi_foundtime }}
					</p>
					<div class="item-description">
						{{ item.fi_mark || "暂无详细描述" }}
					</div>
				</div>
			</div>
		</div>

		<!-- 空状态 -->
		<div v-if="foundItems.length == 0" class="empty-state">
			<img src="https://cdn-icons-png.flaticon.com/512/2291/2291927.png" alt="空" class="empty-icon" />
			<p>暂无招领信息</p>
		</div>
	</div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 招领列表数据
const foundItems = ref([]);

// 分类数据
const categories = ref([]);

// 搜索参数
const searchParams = reactive({
	kyufi_title: "",
	fi_categoryid: null,
	fi_foundplace: "",
});

// 获取分类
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

// 获取招领列表
const fetchFoundItems = async () => {
	const params = {};
	if (searchParams.kyufi_title) params.kyufi_title = searchParams.kyufi_title;
	if (searchParams.fi_categoryid) params.fi_categoryid = searchParams.fi_categoryid;
	if (searchParams.fi_foundplace) params.fi_foundplace = searchParams.fi_foundplace;

	// 只查询已发布的招领信息（状态为3）
	params.fi_status = 3;

	const res = await request("/founditem/index", params, "get");
	foundItems.value = res.data;
};

// 选择分类
const selectCategory = (id) => {
	searchParams.fi_categoryid = id;
	fetchFoundItems();
};

// 跳转详情
const goToDetail = (id) => {
	router.push({ path: "/founditem/detail", query: { id } });
};

onMounted(async () => {
	await fetchCategories();
	await fetchFoundItems();
});
</script>

<style scoped>
.found-list-container {
	padding: 24px;
	max-width: 1400px;
	margin: 0 auto;
	background: #f9fafb;
	min-height: calc(100vh - 120px);
}

/* 筛选区域 */
.filter-section {
	background: white;
	border-radius: 16px;
	padding: 24px;
	box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
	margin-bottom: 32px;
}

.search-box {
	display: flex;
	gap: 12px;
	margin-bottom: 20px;
	max-width: 600px;
}

.search-input {
	flex: 1;
	padding: 12px 16px;
	border: 2px solid #e5e7eb;
	border-radius: 12px;
	font-size: 16px;
	outline: none;
	transition: border-color 0.3s;
}

.search-input:focus {
	border-color: #4f46e5;
}

.search-btn {
	width: 48px;
	height: 48px;
	border-radius: 12px;
	background: #4f46e5;
	border: none;
	cursor: pointer;
	display: flex;
	align-items: center;
	justify-content: center;
	transition: background 0.3s;
}

.search-btn:hover {
	background: #4338ca;
}

.icon {
	width: 20px;
	height: 20px;
	filter: invert(1);
}

/* 分类筛选 */
.category-filter {
	display: flex;
	flex-wrap: wrap;
	gap: 12px;
	margin-bottom: 20px;
}

.category-item {
	padding: 8px 16px;
	background: #f3f4f6;
	border-radius: 20px;
	font-size: 14px;
	font-weight: 500;
	color: #4b5563;
	cursor: pointer;
	transition: all 0.2s;
}

.category-item:hover {
	background: #e5e7eb;
}

.category-item.active {
	background: #4f46e5;
	color: white;
}

/* 地点筛选 */
.location-input {
	padding: 12px 16px;
	border: 2px solid #e5e7eb;
	border-radius: 12px;
	font-size: 16px;
	outline: none;
	width: 100%;
	max-width: 400px;
}

.location-input:focus {
	border-color: #4f46e5;
}

/* 招领列表 */
.found-items-grid {
	display: grid;
	grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
	gap: 24px;
}

.found-item-card {
	background: white;
	border-radius: 16px;
	overflow: hidden;
	box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
	cursor: pointer;
	transition: transform 0.2s, box-shadow 0.2s;
}

.found-item-card:hover {
	transform: translateY(-4px);
	box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

.card-image {
	height: 180px;
	overflow: hidden;
}

.cover-img {
	width: 100%;
	height: 100%;
	object-fit: cover;
}

.no-image {
	width: 100%;
	height: 100%;
	background: #f9fafb;
	display: flex;
	align-items: center;
	justify-content: center;
}

.placeholder-icon {
	width: 60px;
	height: 60px;
	opacity: 0.4;
}

.card-content {
	padding: 16px;
}

.item-title {
	font-size: 18px;
	font-weight: 600;
	color: #1f2937;
	margin: 0 0 8px 0;
	line-height: 1.4;
}

.item-category {
	font-size: 14px;
	color: #6b7280;
	margin: 0 0 12px 0;
}

.item-location,
.item-time {
	display: flex;
	align-items: center;
	gap: 6px;
	font-size: 14px;
	color: #4b5563;
	margin: 0 0 10px 0;
}

.location-icon,
.time-icon {
	width: 16px;
	height: 16px;
	opacity: 0.8;
}

.item-description {
	font-size: 14px;
	color: #6b7280;
	line-height: 1.5;
	display: -webkit-box;
	-webkit-line-clamp: 3;
	-webkit-box-orient: vertical;
	overflow: hidden;
}

/* 空状态 */
.empty-state {
	text-align: center;
	padding: 60px 20px;
}

.empty-icon {
	width: 80px;
	height: 80px;
	opacity: 0.6;
	margin-bottom: 16px;
}

.empty-state p {
	font-size: 18px;
	color: #6b7280;
}
</style>
