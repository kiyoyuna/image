<template>
  <div class="news-list-container">
    <!-- 搜索区域 -->
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="请输入资讯标题关键词"
        clearable
        @keyup.enter="fetchNewsList"
        style="width: 320px"
      />
      <el-button type="primary" @click="fetchNewsList" style="margin-left: 12px">搜索</el-button>
    </div>

    <!-- 资讯列表 -->
    <div class="news-grid">
      <div
        v-for="item in newsList"
        :key="item.id"
        class="news-card"
        @click="goToDetail(item.id)"
      >
        <div class="card-cover">
          <img :src="item.ne_cover" alt="封面图" v-if="item.ne_cover" />
          <div class="cover-placeholder" v-else>
            <img src="https://cdn-icons-png.flaticon.com/512/2521/2521847.png" alt="默认封面" />
          </div>
        </div>
        <div class="card-content">
          <h3 class="news-title">{{ item.ne_title }}</h3>
          <p class="news-excerpt">{{ item.ne_excerpt }}</p>
          <div class="news-meta">
            <span class="publish-time">{{ item.cd }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination-wrapper" v-if="total > limit">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="limit"
        v-model:current-page="currentPage"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  ref,
  onMounted,
} from 'vue';

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from 'element-plus'

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 分页与搜索参数
const searchKeyword = ref('');
const currentPage = ref(1);
const limit = 10;
const total = ref(0);
const newsList = ref([]);

const fetchNewsList = async () => {
  const query = {
    ne_status: 3, // 只查询已发布的资讯
    pg: currentPage.value,
    limit: limit
  };

  if (searchKeyword.value) {
    query.ne_title = searchKeyword.value;
  }

  const res = await request('/news/index', query, 'get');
  newsList.value = res.data;
  total.value = res.total;
};

const goToDetail = (id) => {
  router.push({ path: '/news/detail', query: { id } });
};

const handlePageChange = (page) => {
  currentPage.value = page;
  fetchNewsList();
};

onMounted(() => {
  fetchNewsList();
});
</script>

<style scoped>
.news-list-container {
  padding: 24px;
  background-color: #f9fafb;
  min-height: 100vh;
}

.search-bar {
  display: flex;
  justify-content: flex-start;
  margin-bottom: 28px;
  padding: 0 8px;
}

.news-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
  padding: 0 8px;
}

.news-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.news-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
}

.card-cover {
  width: 100%;
  height: 180px;
  overflow: hidden;
  position: relative;
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.news-card:hover .card-cover img {
  transform: scale(1.05);
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f3f4f6;
}

.cover-placeholder img {
  width: 60px;
  opacity: 0.6;
}

.card-content {
  padding: 18px;
  flex-grow: 1;
  display: flex;
  flex-direction: column;
}

.news-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 12px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.news-excerpt {
  font-size: 14px;
  color: #4b5563;
  line-height: 1.6;
  flex-grow: 1;
  margin: 0 0 14px 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.news-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #6b7280;
}

.publish-time {
  display: flex;
  align-items: center;
}

.pagination-wrapper {
  margin-top: 32px;
  display: flex;
  justify-content: center;
}
</style>