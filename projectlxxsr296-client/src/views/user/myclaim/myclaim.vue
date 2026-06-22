<template>
  <div class="my-claim-page">
    <div class="header">
      <h1>我的认领申请</h1>
      <p>查看您提交的所有失物认领申请记录</p>
    </div>

    <div class="claim-list">
      <div 
        v-for="claim in claimList" 
        :key="claim.id" 
        class="claim-card"
        @click="goToDetail(claim.id)"
      >
        <div class="claim-content">
          <div class="item-image">
            <img 
              v-if="claim.founditem && claim.founditem.fi_cover" 
              :src="claim.founditem.fi_cover" 
              alt="物品图片"
            />
            <div v-else class="no-image">
              <img src="https://cdn-icons-png.flaticon.com/512/2972/2972408.png" alt="无图" />
            </div>
          </div>
          <div class="item-info">
            <h3 class="item-title">{{ claim.founditem.kyufi_title || '未命名物品' }}</h3>
            <div class="item-meta">
              <span class="time">申请时间：{{ claim.cd }}</span>
              <span 
                class="status" 
                :class="getStatusClass(claim.ca_status)"
              >
                {{ getStatusText(claim.ca_status) }}
              </span>
            </div>
            <div class="item-desc">
              {{ claim.dihca_reason || '未填写认领理由' }}
            </div>
          </div>
        </div>
      </div>

      <div v-if="claimList.length == 0" class="empty-state">
        <img src="https://cdn-icons-png.flaticon.com/512/2291/2291927.png" alt="空状态" />
        <p>暂无认领申请记录</p>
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

const claimList = ref([]);

const getStatusText = (status) => {
  const statusMap = {
    2: '待审核',
    3: '审核通过',
    4: '审核拒绝'
  };
  return statusMap[status] || '未知状态';
};

const getStatusClass = (status) => {
  return {
    'status-pending': status == 2,
    'status-approved': status == 3,
    'status-rejected': status == 4
  };
};

const goToDetail = (id) => {
  router.push({ 
    path: '/claimapply/detail', 
    query: { id: id.toString() } 
  });
};

onMounted(async () => {
  // 获取用户的认领申请记录
  const res = await request('/claimapply/index', {
    userid: userInfo.id
  }, 'get');
  
  // 直接赋值，不需要额外判断
  claimList.value = res.data || [];
  
  // 为每个认领申请获取关联的招领信息
  for (const claim of claimList.value) {
    if (claim.ca_founditemid) {
      const foundItemRes = await request('/founditem/show', {
        id: claim.ca_founditemid
      }, 'get');
      claim.founditem = foundItemRes;
    }
  }
  
  // 按时间倒序排列（最新在前）
  claimList.value.sort((a, b) => new Date(b.cd) - new Date(a.cd));
});
</script>

<style scoped>
.my-claim-page {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.header {
  margin-bottom: 32px;
  text-align: center;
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

.claim-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.claim-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.claim-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

.claim-content {
  display: flex;
  padding: 20px;
  gap: 20px;
}

.item-image {
  width: 100px;
  height: 100px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  background: #f8f9fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-image img {
  width: 40px;
  height: 40px;
  opacity: 0.6;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-title {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 12px 0;
  line-height: 1.4;
}

.item-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.time {
  color: #666;
  font-size: 14px;
}

.status {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-pending {
  background: #fff7e6;
  color: #fa8c16;
}

.status-approved {
  background: #f6ffed;
  color: #52c41a;
}

.status-rejected {
  background: #fff2f0;
  color: #ff4d4f;
}

.item-desc {
  color: #444;
  font-size: 14px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-state img {
  width: 80px;
  height: 80px;
  opacity: 0.6;
  margin-bottom: 16px;
}

.empty-state p {
  color: #666;
  font-size: 16px;
}

@media (max-width: 768px) {
  .my-claim-page {
    padding: 16px;
  }
  
  .claim-content {
    flex-direction: column;
    padding: 16px;
  }
  
  .item-image {
    width: 80px;
    height: 80px;
    align-self: flex-start;
  }
  
  .item-meta {
    gap: 12px;
  }
}
</style>