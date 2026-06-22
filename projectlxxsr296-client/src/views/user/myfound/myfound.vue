<template>
  <div class="my-found-container">
    <div class="header">
      <h2>我的招领信息</h2>
      <p>共 {{ foundItems.length }} 条招领记录</p>
    </div>

    <div v-if="foundItems.length == 0" class="empty-state">
      <img src="https://cdn-icons-png.flaticon.com/512/2296/2296837.png" alt="empty" />
      <p>暂无发布的招领信息</p>
      <el-button type="primary" @click="goToPublish">去发布招领</el-button>
    </div>

    <div v-else class="found-list">
      <div
        v-for="item in foundItems"
        :key="item.id"
        class="found-card"
        @click="viewDetail(item.id)"
      >
        <div class="card-left">
          <img
            v-if="item.fi_cover"
            :src="item.fi_cover"
            alt="物品图片"
            class="cover-img"
          />
          <div v-else class="cover-placeholder">
            <img src="https://cdn-icons-png.flaticon.com/512/3069/3069477.png" alt="no image" />
          </div>
        </div>
        <div class="card-right">
          <div class="title">{{ item.kyufi_title }}</div>
          <div class="category">分类：{{ item.xfcic_name }}</div>
          <div class="place-time">
            <span>地点：{{ item.fi_foundplace }}</span>
            <span>时间：{{ item.fi_foundtime }}</span>
          </div>
          <div class="mark">
            {{ item.fi_mark }}
          </div>
          <div class="status-tag" :class="getStatusClass(item.fi_status)">
            {{ getStatusText(item.fi_status) }}
          </div>
          <div class="actions">
            <el-button size="small" @click.stop="editItem(item.id)">编辑</el-button>
            <el-button size="small" type="danger" @click.stop="deleteItem(item.id)">删除</el-button>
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

const userInfo = globalStore.userInfo

const foundItems = ref([]);

const go = () => {
  router.push({ path: '', query: {} })
}

const viewDetail = (id) => {
  router.push({ path: '/founditem/detail', query: { id } })
}

const editItem = (id) => {
  router.push({ path: '/founditem/edit', query: { id } })
}

const deleteItem = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条招领信息吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request('/founditem/destroy', { id }, 'delete');
    ElMessage.success('删除成功');
    fetchData();
  } catch (error) {
    if (error != 'cancel') {
      ElMessage.error('删除失败');
    }
  }
}

const goToPublish = () => {
  router.push({ path: '/founditem/publish' })
}

const getStatusText = (status) => {
  const map = {
    2: '待审核',
    3: '已发布',
    4: '已认领',
    5: '已关闭'
  };
  return map[status] || '未知状态';
};

const getStatusClass = (status) => {
  return {
    'status-pending': status == 2,
    'status-published': status == 3,
    'status-claimed': status == 4,
    'status-closed': status == 5
  };
};

const fetchData = async () => {
  const res = await request('/founditem/index', {
    userid: userInfo.id
  }, 'get');
  foundItems.value = res.data;
};

onMounted(async () => {
  await fetchData();
});
</script>

<style scoped>
.my-found-container {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.header {
  margin-bottom: 32px;
  text-align: center;
}

.header h2 {
  font-size: 28px;
  color: #2c3e50;
  margin-bottom: 8px;
  font-weight: 600;
}

.header p {
  color: #7f8c8d;
  font-size: 16px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: #f8f9fa;
  border-radius: 12px;
  margin-top: 20px;
}

.empty-state img {
  width: 120px;
  height: 120px;
  margin-bottom: 24px;
  opacity: 0.7;
}

.empty-state p {
  font-size: 18px;
  color: #6c757d;
  margin-bottom: 24px;
}

.found-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.found-card {
  display: flex;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.found-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

.card-left {
  width: 160px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f8f9fa;
  padding: 16px;
}

.cover-img {
  width: 100%;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
}

.cover-placeholder {
  width: 100%;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #e9ecef;
  border-radius: 8px;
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
  font-size: 20px;
  font-weight: 600;
  color: #2c3e50;
  line-height: 1.4;
}

.category {
  color: #6c757d;
  font-size: 14px;
}

.place-time {
  display: flex;
  gap: 20px;
  color: #495057;
  font-size: 14px;
}

.mark {
  color: #495057;
  font-size: 14px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.status-tag {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  width: fit-content;
}

.status-pending {
  background-color: #fff3cd;
  color: #856404;
}

.status-published {
  background-color: #d4edda;
  color: #155724;
}

.status-claimed {
  background-color: #cce7ff;
  color: #004085;
}

.status-closed {
  background-color: #f8d7da;
  color: #721c24;
}

.actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
  justify-content: flex-end;
}

.actions .el-button {
  padding: 6px 12px;
  font-size: 13px;
}

@media (max-width: 768px) {
  .my-found-container {
    padding: 16px;
  }
  
  .found-card {
    flex-direction: column;
  }
  
  .card-left {
    width: 100%;
    height: 160px;
  }
  
  .cover-img, .cover-placeholder {
    height: 140px;
  }
  
  .place-time {
    flex-direction: column;
    gap: 8px;
  }
}
</style>