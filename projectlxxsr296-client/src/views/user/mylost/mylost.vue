<template>
  <div class="my-lost-container">
    <div class="header">
      <h1>我的失物</h1>
      <p>您发布的所有失物信息</p>
    </div>

    <div v-if="lostItems.length == 0" class="empty-state">
      <img src="https://cdn-icons-png.flaticon.com/512/3096/3096673.png" alt="空状态图标" />
      <p>暂无失物信息</p>
      <el-button type="primary" @click="goToPublish">发布失物</el-button>
    </div>

    <div v-else class="lost-list">
      <div 
        v-for="item in lostItems" 
        :key="item.id" 
        class="lost-card"
        @click="viewDetail(item.id)"
      >
        <div class="card-left">
          <img 
            v-if="item.li_cover" 
            :src="item.li_cover" 
            alt="物品图片" 
            class="cover-img"
          />
          <div v-else class="cover-placeholder">
            <img src="https://cdn-icons-png.flaticon.com/512/2972/2972204.png" alt="默认图片" />
          </div>
        </div>
        <div class="card-right">
          <div class="title">{{ item.iazli_title }}</div>
          <div class="meta">
            <span class="status" :class="getStatusClass(item.li_status)">
              {{ getStatusText(item.li_status) }}
            </span>
            <span class="time">{{ item.cd }}</span>
          </div>
          <div class="location">丢失地点：{{ item.li_lostplace }}</div>
          <div class="description">{{ item.li_mark }}</div>
          <div class="actions">
            <el-button 
              size="small" 
              type="danger" 
              @click.stop="deleteItem(item.id)"
            >
              删除
            </el-button>
          </div>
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
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;
const lostItems = ref([]);

const go = () => {
  router.push({ path: '', query: {} });
};

const goToPublish = () => {
  router.push({ path: '/lostitem/add' });
};

const viewDetail = (id) => {
  router.push({ path: '/lostitem/detail', query: { id } });
};

const getStatusText = (status) => {
  const statusMap = {
    2: '待审核',
    3: '已发布',
    4: '已认领',
    5: '已关闭'
  };
  return statusMap[status] || '未知状态';
};

const getStatusClass = (status) => {
  const classMap = {
    2: 'status-pending',
    3: 'status-published',
    4: 'status-claimed',
    5: 'status-closed'
  };
  return classMap[status] || '';
};

const deleteItem = async (id) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条失物信息吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );
    
    await request('/lostitem/destroy', { id }, 'delete');
    ElMessage.success('删除成功');
    // 重新加载数据
    const res = await request('/lostitem/index', {
      userid: userInfo.id
    }, 'get');
    lostItems.value = res.data;
  } catch (error) {
    if (error != 'cancel') {
      ElMessage.error('删除失败');
    }
  }
};

onMounted(async () => {
  const res = await request('/lostitem/index', {
    userid: userInfo.id
  }, 'get');
  lostItems.value = res.data;
});
</script>

<style scoped>
.my-lost-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.header {
  text-align: center;
  margin-bottom: 32px;
}

.header h1 {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 8px;
}

.header p {
  color: #666;
  font-size: 16px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: #f9f9f9;
  border-radius: 12px;
  margin-top: 20px;
}

.empty-state img {
  width: 80px;
  height: 80px;
  margin-bottom: 20px;
  opacity: 0.7;
}

.empty-state p {
  font-size: 18px;
  color: #888;
  margin-bottom: 24px;
}

.lost-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.lost-card {
  display: flex;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.lost-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

.card-left {
  width: 120px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}

.cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
}

.cover-placeholder img {
  width: 60px;
  height: 60px;
  opacity: 0.5;
}

.card-right {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.meta {
  display: flex;
  gap: 16px;
  align-items: center;
}

.status {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-pending {
  background: #fff7e6;
  color: #fa8c16;
}

.status-published {
  background: #f6ffed;
  color: #52c41a;
}

.status-claimed {
  background: #e6f7ff;
  color: #1890ff;
}

.status-closed {
  background: #f5f5f5;
  color: #8c8c8c;
}

.time {
  color: #8c8c8c;
  font-size: 13px;
}

.location {
  color: #595959;
  font-size: 14px;
}

.description {
  color: #666;
  font-size: 14px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 8px;
}

@media (max-width: 768px) {
  .my-lost-container {
    padding: 16px;
  }
  
  .lost-card {
    flex-direction: column;
  }
  
  .card-left {
    width: 100%;
    height: 180px;
  }
  
  .card-right {
    padding: 16px;
  }
}
</style>