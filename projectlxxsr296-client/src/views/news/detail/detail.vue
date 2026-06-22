<template>
  <div class="news-detail-container">
    <div class="news-header">
      <h1 class="news-title">{{ news.ne_title }}</h1>
      <div class="news-meta">
        <span class="author">作者：{{ news.username }}</span>
        <span class="date">{{ news.cd }}</span>
      </div>
    </div>

    <div v-if="news.ne_cover" class="news-cover">
      <img :src="news.ne_cover" alt="资讯封面" />
    </div>

    <div class="news-content" v-html="news.ne_content"></div>
  </div>
</template>

<script setup lang="ts">
import { 
  ref, 
  onMounted 
} from 'vue';

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const news = ref({
  ne_title: '',
  ne_excerpt: '',
  ne_cover: '',
  ne_content: '',
  ne_status: null,
  userid: '',
  cd: '',
  md: '',
  username: '',
  useravatar: ''
});

onMounted(async () => {
  const id = route.query.id;
  if (!id) {
    router.push({ path: '/news' });
    return;
  }

  const res = await request('/news/show', {
    id: id
  }, 'get');
  
  news.value = res;
});
</script>

<style scoped>
.news-detail-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  font-family: 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.news-header {
  margin-bottom: 24px;
  text-align: center;
}

.news-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  line-height: 1.4;
  margin-bottom: 16px;
}

.news-meta {
  display: flex;
  justify-content: center;
  gap: 20px;
  color: #666;
  font-size: 14px;
}

.news-cover {
  margin-bottom: 24px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.news-cover img {
  width: 100%;
  height: auto;
  display: block;
  object-fit: cover;
}

.news-content {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  word-wrap: break-word;
}

.news-content :deep(p) {
  margin: 16px 0;
  text-align: justify;
}

.news-content :deep(img) {
  max-width: 100%;
  height: auto;
  display: block;
  margin: 16px auto;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.news-content :deep(h2),
.news-content :deep(h3),
.news-content :deep(h4) {
  margin: 24px 0 16px;
  color: #1a1a1a;
  font-weight: 600;
}

.news-content :deep(ul),
.news-content :deep(ol) {
  margin: 16px 0;
  padding-left: 24px;
}

.news-content :deep(li) {
  margin: 8px 0;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .news-detail-container {
    padding: 16px;
    margin: 0;
    border-radius: 0;
    box-shadow: none;
  }

  .news-title {
    font-size: 22px;
  }

  .news-meta {
    flex-direction: column;
    gap: 8px;
  }

  .news-content {
    font-size: 15px;
  }
}
</style>