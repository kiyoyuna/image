<template>
  <div class="notice-detail-container">
    <div class="notice-header">
      <h1 class="notice-title">{{ notice.no_title }}</h1>
      <div class="notice-meta">
        <span class="author">发布人：{{ notice.username }}</span>
        <span class="time">发布时间：{{ notice.cd }}</span>
      </div>
    </div>

    <div class="notice-content" v-html="notice.no_content"></div>
  </div>
</template>

<script setup lang="ts">
// 固定引入只能增加不能减少
import { 
  ref, 
  reactive, 
  onMounted, 
  onUpdated, 
  onBeforeUnmount, 
  computed, 
  watch, 
  watchEffect, 
  provide, 
  inject, 
  nextTick 
} from 'vue';

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute,useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from "echarts"; // echarts图表 需要时直接使用
import "@/utils/echarts-wordcloud.min.js" // 词云图组件，有词云图组件在引入
  
const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

/**
全局组件可直接使用：
富文本编辑：<WangEditor height="400px" v-model:value="字段名称" />
单图上传：<UploadImg  v-model:imageUrl="字段名称" />
多图上传：<UploadManyImg  v-model:imageUrl="字段名称" />
文件上传： <UploadFile  v-model:fileUrl="字段名称" />
*/

/**
 * 
  {
    id:'',
    user_name:''
  }
 */
const userInfo = globalStore.userInfo

const go = () => {
  router.push({path:'',query:{}})
}

const notice = reactive({
  no_title: '',
  no_excerpt: '',
  no_content: '',
  no_status: null,
  userid: '',
  cd: '',
  md: '',
  username: '',
  useravatar: ''
})

onMounted(async () => {
  const id = route.query.id;
  if (!id) {
    ElMessage.error('公告ID缺失');
    router.back();
    return;
  }

  const res = await request('/notice/show', {
    id: id
  }, 'get');
  
  Object.assign(notice, res);
});
</script>

<style scoped>
.notice-detail-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 30px 20px;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);
  font-family: 'Segoe UI', 'Microsoft YaHei', sans-serif;
}

.notice-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.notice-title {
  font-size: 28px;
  font-weight: 700;
  color: #2c3e50;
  line-height: 1.4;
  margin: 0 0 16px 0;
}

.notice-meta {
  display: flex;
  gap: 24px;
  color: #7f8c8d;
  font-size: 14px;
}

.notice-meta span {
  display: flex;
  align-items: center;
}

.notice-meta span::before {
  content: '';
  display: inline-block;
  width: 4px;
  height: 4px;
  background-color: #3498db;
  border-radius: 50%;
  margin-right: 8px;
}

.notice-content {
  font-size: 16px;
  line-height: 1.8;
  color: #34495e;
  word-wrap: break-word;
}

.notice-content img {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 16px 0;
}

.notice-content p {
  margin: 16px 0;
}

.notice-content h2,
.notice-content h3,
.notice-content h4 {
  color: #2c3e50;
  margin: 24px 0 16px 0;
}

.notice-content ul,
.notice-content ol {
  padding-left: 24px;
  margin: 16px 0;
}

.notice-content li {
  margin: 8px 0;
}
</style>