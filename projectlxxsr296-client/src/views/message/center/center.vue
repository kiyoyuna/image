<template>
  <div class="message-center">
    <div class="header">
      <h1>消息中心</h1>
    </div>

    <div class="message-list">
      <div class="messages">
        <div 
          v-for="item in businessMessages" 
          :key="item.id"
          class="message-item"
          @click="handleBusinessMessageClick(item)"
        >
          <div class="message-header">
            <h3 class="title">{{ item.mstitle }}</h3>
            <span class="time">{{ item.cd }}</span>
          </div>
          <p class="content">{{ item.mscontent }}</p>
        </div>
        <div v-if="businessMessages.length == 0" class="empty">暂无消息</div>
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

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

const businessMessages = ref([]);

const handleBusinessMessageClick = (item) => {
  // 目前点击消息不跳转，仅预留扩展点
};

onMounted(async () => {
  const userId = userInfo.id ? userInfo.id.toString() : '';
  const res = await request('/messagepushrecord/index', {
    mp_targetids: userId,
    limit: 999
  }, 'get');
  const list = res.data || [];
  businessMessages.value = list.map(item => ({
    id: item.id,
    mstitle: item.mp_title,
    mscontent: item.mp_content,
    cd: item.cd
  }));
});
</script>

<style scoped>
.message-center {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  background: #f8f9fa;
  min-height: calc(100vh - 120px);
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  padding-bottom: 16px;
  border-bottom: 2px solid #e9ecef;
}

.header h1 {
  font-size: 28px;
  font-weight: 700;
  color: #2c3e50;
  margin: 0;
}

.tabs {
  display: flex;
  gap: 16px;
}

.tabs button {
  padding: 10px 24px;
  font-size: 16px;
  font-weight: 600;
  border: none;
  border-radius: 30px;
  background: #e9ecef;
  color: #6c757d;
  cursor: pointer;
  transition: all 0.3s ease;
  outline: none;
}

.tabs button.active {
  background: #3498db;
  color: white;
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.3);
}

.message-list {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.messages {
  padding: 24px;
}

.message-item {
  padding: 20px;
  border-bottom: 1px solid #f1f3f5;
  cursor: pointer;
  transition: background-color 0.2s ease;
  border-radius: 12px;
  margin-bottom: 16px;
  background: #fafafa;
}

.message-item:hover {
  background: #f8f9fa;
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.message-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
  margin: 0;
  line-height: 1.4;
}

.time {
  font-size: 13px;
  color: #95a5a6;
  white-space: nowrap;
  background: #ecf0f1;
  padding: 4px 10px;
  border-radius: 20px;
}

.content {
  font-size: 15px;
  color: #34495e;
  line-height: 1.6;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.empty {
  text-align: center;
  padding: 40px 20px;
  color: #95a5a6;
  font-size: 16px;
}

@media (max-width: 768px) {
  .message-center {
    padding: 16px;
  }
  
  .header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .tabs {
    width: 100%;
    justify-content: center;
  }
  
  .tabs button {
    flex: 1;
    max-width: 160px;
  }
  
  .message-item {
    padding: 16px;
  }
  
  .title {
    font-size: 16px;
  }
  
  .content {
    font-size: 14px;
  }
}
</style>
