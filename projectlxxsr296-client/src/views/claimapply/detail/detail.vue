<template>
  <div class="claim-apply-detail">
    <div class="header">
      <h1>认领申请详情</h1>
      <div class="back-btn" @click="goBack">
        <img src="https://cdn-icons-png.flaticon.com/512/2223/2223615.png" alt="返回" />
        返回
      </div>
    </div>

    <!-- 认领申请信息 -->
    <div class="section">
      <h2>申请信息</h2>
      <div class="info-grid">
        <div class="info-item">
          <label>申请人：</label>
          <span>{{ claimApply.username }}</span>
        </div>
        <div class="info-item">
          <label>申请时间：</label>
          <span>{{ claimApply.cd }}</span>
        </div>
        <div class="info-item">
          <label>当前状态：</label>
          <span :class="getStatusClass(claimApply.ca_status)">{{ getStatusText(claimApply.ca_status) }}</span>
        </div>
        <div class="info-item full-width">
          <label>认领理由：</label>
          <p>{{ claimApply.dihca_reason }}</p>
        </div>
        <div class="info-item full-width" v-if="claimApply.ca_feedback">
          <label>审核反馈：</label>
          <p>{{ claimApply.ca_feedback }}</p>
        </div>
        <div class="info-item full-width" v-if="claimApply.ca_evidence && claimApply.ca_evidence.length">
          <label>证明材料：</label>
          <div class="evidence-images">
            <img 
              v-for="(item, index) in claimApply.ca_evidence" 
              :key="index" 
              :src="item.url" 
              alt="证明材料"
              @click="previewImage(item.url)"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 关联招领物品信息 -->
    <div class="section" v-if="foundItem">
      <h2>关联招领物品</h2>
      <div class="found-item-card" @click="goToFoundItemDetail">
        <div class="item-cover">
          <img :src="foundItem.fi_cover" alt="物品封面" v-if="foundItem.fi_cover" />
          <div class="no-image" v-else>无图片</div>
        </div>
        <div class="item-info">
          <h3>{{ foundItem.kyufi_title }}</h3>
          <div class="item-details">
            <div class="detail-row">
              <span>拾获地点：{{ foundItem.fi_foundplace }}</span>
              <span>拾获时间：{{ foundItem.fi_foundtime }}</span>
            </div>
            <div class="detail-row">
              <span>物品分类：{{ foundItem.xfcic_name }}</span>
              <span>颜色特征：{{ foundItem.fi_color }}</span>
            </div>
            <div class="detail-row">
              <span>品牌特征：{{ foundItem.fi_brand }}</span>
              <span>特殊标记：{{ foundItem.fi_mark }}</span>
            </div>
          </div>
        </div>
        <div class="arrow-icon">
          <img src="https://cdn-icons-png.flaticon.com/512/271/271228.png" alt="跳转" />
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

const claimApply = ref({});
const foundItem = ref(null);

const goBack = () => {
  router.go(-1);
};

const goToFoundItemDetail = () => {
  if (foundItem.value && foundItem.value.id) {
    router.push({ 
      path: '/founditem/detail', 
      query: { id: foundItem.value.id } 
    });
  }
};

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

const previewImage = (url) => {
  window.open(url, '_blank');
};

onMounted(async () => {
  const id = route.query.id;
  if (!id) {
    ElMessage.error('缺少申请ID');
    router.go(-1);
    return;
  }

  try {
    // 获取认领申请详情
    const claimRes = await request('/claimapply/show', { id: id }, 'get');
    claimApply.value = claimRes;

    // 获取关联的招领物品详情
    if (claimRes.ca_founditemid) {
      const foundRes = await request('/founditem/show', { id: claimRes.ca_founditemid }, 'get');
      foundItem.value = foundRes;
    }
  } catch (error) {
    ElMessage.error('加载数据失败');
    console.error(error);
  }
});
</script>

<style scoped>
.claim-apply-detail {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.header h1 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #666;
  cursor: pointer;
  font-size: 14px;
  transition: color 0.2s;
}

.back-btn:hover {
  color: #409eff;
}

.back-btn img {
  width: 16px;
  height: 16px;
}

.section {
  margin-bottom: 30px;
}

.section h2 {
  font-size: 20px;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #f0f0f0;
  color: #444;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.info-item label {
  font-weight: 600;
  color: #555;
  margin-bottom: 6px;
  font-size: 14px;
}

.info-item span,
.info-item p {
  color: #333;
  line-height: 1.6;
  word-break: break-word;
}

.status-pending {
  color: #e6a23c;
  font-weight: 500;
}

.status-approved {
  color: #67c23a;
  font-weight: 500;
}

.status-rejected {
  color: #f56c6c;
  font-weight: 500;
}

.evidence-images {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 8px;
}

.evidence-images img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid #eee;
  transition: transform 0.2s;
}

.evidence-images img:hover {
  transform: scale(1.05);
}

.found-item-card {
  display: flex;
  gap: 20px;
  padding: 20px;
  background: #f9f9f9;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #eee;
}

.found-item-card:hover {
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.item-cover {
  flex-shrink: 0;
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  background: #f0f0f0;
}

.item-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-image {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 14px;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-info h3 {
  font-size: 18px;
  margin-bottom: 12px;
  color: #333;
  font-weight: 600;
}

.item-details {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  font-size: 14px;
  color: #666;
}

.arrow-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  flex-shrink: 0;
}

.arrow-icon img {
  width: 20px;
  height: 20px;
  opacity: 0.7;
}

@media (max-width: 768px) {
  .claim-apply-detail {
    padding: 15px;
  }
  
  .header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .found-item-card {
    flex-direction: column;
  }
  
  .item-cover {
    width: 100%;
    height: 150px;
  }
  
  .arrow-icon {
    align-self: flex-end;
    margin-top: 10px;
  }
  
  .detail-row {
    flex-direction: column;
    gap: 4px;
  }
}
</style>