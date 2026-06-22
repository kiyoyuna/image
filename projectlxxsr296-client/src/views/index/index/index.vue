<template>
  <div class="home-container">
    <!-- 轮播图区域 -->
    <div class="carousel-section">
      <div class="carousel-wrapper">
        <div 
          v-for="(item, index) in carouselList" 
          :key="item.id"
          class="carousel-item"
          :class="{ active: currentIndex == index }"
        >
          <img 
            :src="item.ca_cover" 
            :alt="item.ca_title"
            @error="handleImageError"
          />
          <div class="carousel-overlay">
            <h2>{{ item.ca_title }}</h2>
            <p>{{ item.ca_excerpt }}</p>
          </div>
        </div>
        <!-- 指示器 -->
        <div class="carousel-indicators">
          <span
            v-for="(item, index) in carouselList"
            :key="item.id"
            class="indicator"
            :class="{ active: currentIndex == index }"
            @click="currentIndex = index"
          ></span>
        </div>
      </div>
    </div>

    <!-- 最新资讯区域 -->
    <div class="news-section">
      <h3 class="section-title">最新资讯</h3>
      <div class="news-grid">
        <div 
          v-for="news in newsList" 
          :key="news.id"
          class="news-card"
          @click="goToNewsDetail(news.id)"
        >
          <div class="news-image">
            <img 
              :src="news.ne_cover" 
              :alt="news.ne_title"
              @error="handleImageError"
            />
          </div>
          <div class="news-content">
            <h4 class="news-title">{{ news.ne_title }}</h4>
            <p class="news-excerpt">{{ news.ne_excerpt }}</p>
            <div class="news-meta">
              <span class="news-date">{{ news.cd }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 通知公告区域 -->
    <div class="notice-section">
      <h3 class="section-title">通知公告</h3>
      <div class="notice-roller">
        <div class="notice-list">
          <div 
            v-for="notice in noticeList" 
            :key="notice.id"
            class="notice-item"
            @click="goToNoticeDetail(notice.id)"
          >
            <div class="notice-content">
              <h4 class="notice-title">{{ notice.no_title }}</h4>
              <p class="notice-excerpt">{{ notice.no_excerpt }}</p>
            </div>
            <span class="notice-date">{{ notice.cd }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { 
  ref, 
  onMounted,
  onBeforeUnmount
} from 'vue';

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 轮播图相关
const carouselList = ref([]);
const currentIndex = ref(0);
let carouselInterval = null;

// 资讯和公告
const newsList = ref([]);
const noticeList = ref([]);

// 图片加载错误处理
const handleImageError = (e) => {
  e.target.src = 'https://cdn-icons-png.flaticon.com/512/2748/2748558.png';
};

// 跳转到资讯详情
const goToNewsDetail = (id) => {
  router.push({ path: '/news/detail', query: { id } });
};

// 跳转到公告详情
const goToNoticeDetail = (id) => {
  router.push({ path: '/notice/detail', query: { id } });
};

// 启动轮播
const startCarousel = () => {
  if (carouselList.value.length <= 1) return;
  
  carouselInterval = setInterval(() => {
    currentIndex.value = (currentIndex.value + 1) % carouselList.value.length;
  }, 4000);
};

// 停止轮播
const stopCarousel = () => {
  if (carouselInterval) {
    clearInterval(carouselInterval);
    carouselInterval = null;
  }
};

onMounted(async () => {
  // 获取轮播图
  const carouselRes = await request('/carousel/index', {}, 'get');
  carouselList.value = carouselRes.data;
  
  // 获取最新资讯
  const newsRes = await request('/news/index', { limit: 6 }, 'get');
  newsList.value = newsRes.data.filter(item => item.ne_status == 3); // 只显示已发布的
  
  // 获取通知公告
  const noticeRes = await request('/notice/index', { limit: 5 }, 'get');
  noticeList.value = noticeRes.data.filter(item => item.no_status == 3); // 只显示已发布的
  
  // 启动轮播
  startCarousel();
});

onBeforeUnmount(() => {
  stopCarousel();
});
</script>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

/* 轮播图样式 */
.carousel-section {
  margin-bottom: 40px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 8px 24px rgba(0, 100, 255, 0.15);
}

.carousel-wrapper {
  position: relative;
  height: 400px;
  background: #f8f9fa;
}

.carousel-item {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  transition: opacity 0.5s ease-in-out;
}

.carousel-item.active {
  opacity: 1;
}

.carousel-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.carousel-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.7), transparent);
  color: white;
  padding: 30px 20px 20px;
}

.carousel-overlay h2 {
  font-size: 24px;
  margin: 0 0 10px 0;
  font-weight: 600;
}

.carousel-overlay p {
  font-size: 16px;
  line-height: 1.5;
  margin: 0;
  opacity: 0.9;
}

.carousel-indicators {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
}

.indicator {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: all 0.3s ease;
}

.indicator.active {
  background: white;
  transform: scale(1.2);
}

/* 资讯区域 */
.news-section {
  margin-bottom: 40px;
}

.section-title {
  font-size: 28px;
  color: #1a73e8;
  margin-bottom: 24px;
  font-weight: 700;
  position: relative;
  padding-bottom: 8px;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 60px;
  height: 4px;
  background: #1a73e8;
  border-radius: 2px;
}

.news-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 24px;
}

.news-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  cursor: pointer;
}

.news-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.news-image {
  height: 200px;
  overflow: hidden;
}

.news-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.news-card:hover .news-image img {
  transform: scale(1.05);
}

.news-content {
  padding: 20px;
}

.news-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #333;
  line-height: 1.4;
}

.news-excerpt {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin: 0 0 16px 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.news-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.news-date {
  font-size: 12px;
  color: #999;
  background: #f0f7ff;
  padding: 4px 8px;
  border-radius: 4px;
}

/* 通知公告区域 */
.notice-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.notice-roller {
  height: 300px;
  overflow-y: auto;
  padding-right: 8px;
}

.notice-roller::-webkit-scrollbar {
  width: 6px;
}

.notice-roller::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.notice-roller::-webkit-scrollbar-thumb {
  background: #c1d5ff;
  border-radius: 3px;
}

.notice-roller::-webkit-scrollbar-thumb:hover {
  background: #1a73e8;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.notice-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px;
  background: #f9fbff;
  border-radius: 8px;
  transition: background 0.3s ease;
  cursor: pointer;
}

.notice-item:hover {
  background: #eef4ff;
}

.notice-content {
  flex: 1;
  margin-right: 16px;
}

.notice-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a73e8;
  margin: 0 0 8px 0;
  line-height: 1.4;
}

.notice-excerpt {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notice-date {
  font-size: 12px;
  color: #999;
  white-space: nowrap;
  background: #f0f7ff;
  padding: 4px 8px;
  border-radius: 4px;
  align-self: flex-start;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .home-container {
    padding: 15px;
  }
  
  .carousel-wrapper {
    height: 250px;
  }
  
  .carousel-overlay h2 {
    font-size: 20px;
  }
  
  .carousel-overlay p {
    font-size: 14px;
  }
  
  .news-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .news-image {
    height: 180px;
  }
  
  .section-title {
    font-size: 24px;
  }
  
  .notice-roller {
    height: 250px;
  }
}
</style>