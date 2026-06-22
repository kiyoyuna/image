<template>
  <div class="campus-exchange-page">
    <!-- 搜索与发布区域 -->
    <div class="header-section">
      <div class="search-box">
        <input
          v-model="searchQuery"
          type="text"
          placeholder="请输入帖子标题关键词"
          class="search-input"
          @keyup.enter="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">
          <img src="https://cdn-icons-png.flaticon.com/512/545/545682.png" alt="搜索" class="icon" />
        </button>
      </div>
      <button class="publish-btn" @click="openPublishDialog">
        <img src="https://cdn-icons-png.flaticon.com/512/3917/3917091.png" alt="发布" class="icon" />
        发布帖子
      </button>
    </div>

    <!-- 帖子列表 -->
    <div class="post-list">
      <div
        v-for="post in postList"
        :key="post.id"
        class="post-card"
        @click="goToDetail(post.id)"
      >
        <div v-if="post.po_cover" class="post-cover">
          <img :src="post.po_cover" alt="封面" />
        </div>
        <div class="post-body">
          <div class="post-header">
            <div class="user-info">
              <img
                v-if="post.useravatar"
                :src="post.useravatar"
                alt="用户头像"
                class="avatar"
              />
              <div class="user-details">
                <span class="username">{{ post.username }}</span>
                <span class="create-time">{{ post.cd }}</span>
              </div>
            </div>
          </div>
          <h3 class="post-title">{{ post.hszpo_title }}</h3>
          <div class="post-summary" v-html="getPostSummary(post.po_content)"></div>
        </div>
      </div>
    </div>

    <!-- 发布帖子弹窗 -->
    <div v-if="showPublishDialog" class="publish-dialog-overlay" @click="closePublishDialog">
      <div class="publish-dialog" @click.stop>
        <div class="dialog-header">
          <h3>发布新帖</h3>
          <button class="close-btn" @click="closePublishDialog">
            <img src="https://cdn-icons-png.flaticon.com/512/1828/1828666.png" alt="关闭" class="icon" />
          </button>
        </div>
        <div class="dialog-body">
          <div class="form-group">
            <label>帖子标题</label>
            <input
              v-model="newPost.hszpo_title"
              type="text"
              placeholder="请输入帖子标题"
              class="form-input"
            />
          </div>
          <div class="form-group">
            <label>封面图片</label>
            <UploadImg v-model:imageUrl="newPost.po_cover" />
          </div>
          <div class="form-group">
            <label>帖子内容</label>
            <WangEditor height="300px" v-model:value="newPost.po_content" />
          </div>
        </div>
        <div class="dialog-footer">
          <button class="cancel-btn" @click="closePublishDialog">取消</button>
          <button class="submit-btn" @click="submitNewPost">发布</button>
        </div>
      </div>
    </div>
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
import { ElMessage } from 'element-plus'

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 数据
const postList = ref([]);
const searchQuery = ref('');
const showPublishDialog = ref(false);
const newPost = ref({
  hszpo_title: '',
  po_cover: '',
  po_content: '',
  po_status: 2 // 默认正常状态
});

// 获取帖子列表
const fetchPosts = async (title = '') => {
  const query = {};
  if (title) {
    query.hszpo_title = title;
  }
  query.po_status = 2; // 只查询正常状态的帖子

  const res = await request('/post/index', query, 'get');
  postList.value = res.data;
};

// 提取摘要（前100字符，去除HTML标签）
const getPostSummary = (content) => {
  if (!content) return '';
  const text = content.replace(/<[^>]+>/g, '');
  return text.length > 100 ? text.substring(0, 100) + '...' : text;
};

// 跳转详情
const goToDetail = (id) => {
  router.push({ path: '/post/detail', query: { id } });
};

// 搜索
const handleSearch = () => {
  fetchPosts(searchQuery.value);
};

// 打开发布弹窗
const openPublishDialog = () => {
  newPost.value = {
    hszpo_title: '',
    po_cover: '',
    po_content: '',
    po_status: 2
  };
  showPublishDialog.value = true;
};

// 关闭发布弹窗
const closePublishDialog = () => {
  showPublishDialog.value = false;
};

// 提交新帖
const submitNewPost = async () => {
  const { hszpo_title, po_cover, po_content } = newPost.value;
  if (!hszpo_title) {
    ElMessage.warning('请输入帖子标题');
    return;
  }
  if (!po_content) {
    ElMessage.warning('请输入帖子内容');
    return;
  }

  try {
    await request('/post/store', {
      hszpo_title: hszpo_title,
      po_cover,
      po_content,
      po_status: 2
    }, 'post');
    ElMessage.success('发布成功！');
    closePublishDialog();
    fetchPosts(searchQuery.value);
  } catch (error) {
    ElMessage.error('发布失败，请重试');
  }
};

onMounted(() => {
  fetchPosts();
});
</script>

<style scoped>
.campus-exchange-page {
  padding: 24px;
  background-color: #f8f9fa;
  min-height: 100vh;
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 16px;
}

.search-box {
  display: flex;
  align-items: center;
  background: white;
  border-radius: 30px;
  padding: 8px 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  width: 320px;
}

.search-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 16px;
  padding: 8px 0;
  background: transparent;
}

.search-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
}

.icon {
  width: 20px;
  height: 20px;
  display: block;
}

.publish-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #409eff;
  color: white;
  border: none;
  border-radius: 24px;
  padding: 10px 20px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.3s;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.publish-btn:hover {
  background: #66b1ff;
}

/* 三列卡片网格布局 */
.post-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.post-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  transition: transform 0.3s, box-shadow 0.3s;
  cursor: pointer;
  display: flex;
  flex-direction: column;
}

.post-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 24px rgba(0,0,0,0.12);
}

.post-cover {
  width: 100%;
  height: 180px;
  overflow: hidden;
}

.post-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.post-body {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.post-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  background: #eee;
  flex-shrink: 0;
}

.user-details .username {
  font-weight: 600;
  color: #333;
  font-size: 14px;
}

.user-details .create-time {
  color: #888;
  font-size: 12px;
  margin-top: 2px;
  display: block;
}

.post-title {
  font-size: 16px;
  font-weight: 700;
  color: #222;
  margin: 0 0 10px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-summary {
  color: #555;
  font-size: 14px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
}

/* 发布弹窗 */
.publish-dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0,0,0,0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.publish-dialog {
  background: white;
  border-radius: 16px;
  width: 90%;
  max-width: 700px;
  max-height: 90vh;
  overflow: auto;
  box-shadow: 0 10px 40px rgba(0,0,0,0.2);
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #eee;
}

.dialog-header h3 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
}

.dialog-body {
  padding: 24px;
}

.form-group {
  margin-bottom: 24px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #444;
}

.form-input {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #ddd;
  border-radius: 8px;
  font-size: 16px;
  outline: none;
  transition: border 0.3s;
}

.form-input:focus {
  border-color: #409eff;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 0 24px 24px;
}

.cancel-btn,
.submit-btn {
  padding: 10px 24px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  font-weight: 500;
}

.cancel-btn {
  background: #f0f0f0;
  color: #666;
}

.cancel-btn:hover {
  background: #e0e0e0;
}

.submit-btn {
  background: #409eff;
  color: white;
}

.submit-btn:hover {
  background: #66b1ff;
}

/* 响应式：平板 2 列 */
@media (max-width: 1024px) {
  .post-list {
    grid-template-columns: repeat(2, 1fr);
  }
}

/* 响应式：手机 1 列 */
@media (max-width: 640px) {
  .campus-exchange-page {
    padding: 16px;
  }

  .header-section {
    flex-direction: column;
    align-items: stretch;
  }

  .search-box {
    width: 100%;
  }

  .post-list {
    grid-template-columns: 1fr;
  }

  .post-title {
    font-size: 16px;
  }
}
</style>