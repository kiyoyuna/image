<template>
  <div class="page-container">
    <!-- 数据表格区 -->
    <div class="table-area">
      <el-table
        :data="tableData"
        border
        stripe
        style="width: 100%"
        class="custom-table"
      >
        <el-table-column prop="kyufi_title" label="物品名称" min-width="150" />
        <el-table-column prop="fi_foundplace" label="拾获地点" min-width="120" />
        <el-table-column prop="fi_foundtime" label="拾获时间" width="160" />
        <el-table-column prop="fi_contact" label="联系方式" width="120" />
        <el-table-column prop="fi_color" label="颜色特征" min-width="100" />
        <el-table-column prop="fi_brand" label="品牌特征" min-width="100" />
        <el-table-column prop="cd" label="提交时间" width="160" />
        <el-table-column label="操作" width="220" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <el-button size="small" class="view-btn" @click="handleView(row)">查看</el-button>
            <el-button size="small" type="success" class="pass-btn" @click="handlePass(row)">通过</el-button>
            <el-button size="small" type="danger" class="reject-btn" @click="handleReject(row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-area">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          :page-sizes="[10, 20, 30, 50]"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          class="custom-pagination"
        />
      </div>
    </div>

    <!-- 招领详情 Dialog -->
    <el-dialog
      title="招领详情"
      v-model="dialogVisible"
      width="800px"
      class="found-detail-dialog"
      @close="resetForm"
    >
      <div v-if="currentRow" class="detail-content">
        <div class="detail-section">
          <h3>基本信息</h3>
          <div class="detail-row">
            <div class="detail-item">
              <span class="label">物品名称：</span>
              <span class="value">{{ currentRow.kyufi_title }}</span>
            </div>
            <div class="detail-item">
              <span class="label">拾获地点：</span>
              <span class="value">{{ currentRow.fi_foundplace }}</span>
            </div>
            <div class="detail-item">
              <span class="label">拾获时间：</span>
              <span class="value">{{ currentRow.fi_foundtime }}</span>
            </div>
            <div class="detail-item">
              <span class="label">联系方式：</span>
              <span class="value">{{ currentRow.fi_contact }}</span>
            </div>
            <div class="detail-item">
              <span class="label">颜色特征：</span>
              <span class="value">{{ currentRow.fi_color }}</span>
            </div>
            <div class="detail-item">
              <span class="label">品牌特征：</span>
              <span class="value">{{ currentRow.fi_brand }}</span>
            </div>
            <div class="detail-item">
              <span class="label">特殊标记：</span>
              <span class="value">{{ currentRow.fi_mark }}</span>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h3>物品图片</h3>
          <div class="image-preview">
            <div class="cover-image">
              <h4>封面图片</h4>
              <img :src="currentRow.fi_cover" alt="封面图片" class="preview-img" />
            </div>
            <div class="gallery-images" v-if="currentRow.fi_imgs && currentRow.fi_imgs.length > 0">
              <h4>物品图集</h4>
              <div class="img-list">
                <img 
                  v-for="(img, index) in currentRow.fi_imgs" 
                  :key="index" 
                  :src="img.url" 
                  :alt="`图片${index + 1}`" 
                  class="preview-img gallery-img"
                />
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
// 固定代码只能新增不能修改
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

import { ElMessage, ElMessageBox } from 'element-plus'
import { request } from '@/http/index'; // 请求数据直接用这个
import { GlobalStore } from '@/stores';
const globalStore = GlobalStore();
import * as echarts from "echarts"; // echarts图表 需要时直接使用


/**
* 当前登录用户信息数据，包含用户的角色数据比如教练、商家等
* 使用方法：
- 获取用户基本信息 
const userInfo = globalStore.userInfo
返回值：{
    id:'用户id',
    user_name:'用户名称',
    avatar:'头像',
    role_id:'角色id',
}

*/

const userInfo = globalStore.userInfo

/**
以下属于全局组件可直接使用不要引入：
富文本编辑：<WangEditor height="400px" v-model:value="字段名称" />
单图上传：<UploadImg  v-model:imageUrl="字段名称" />
多图上传：<UploadManyImg  v-model:imageUrl="字段名称" />
文件上传： <UploadFile  v-model:fileUrl="字段名称" />
*/
// 固定代码只能新增不能修改

// 响应式数据
const tableData = ref([]);
const dialogVisible = ref(false);
const currentRow = ref(null);

// 分页数据
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 搜索表单
const searchForm = reactive({
  kyufi_title: '',
  fi_foundplace: '',
  fi_foundtime: '',
  fi_status: ''
});

// 页面加载
onMounted(() => {
  fetchData();
});

// 获取数据
const fetchData = async () => {
  try {
    const query = {
      fi_status: 2, // 只查询待审核的
      limit: pagination.size,
      pg: pagination.current
    };
    
    // 添加搜索条件
    if (searchForm.kyufi_title) query.kyufi_title = searchForm.kyufi_title;
    if (searchForm.fi_foundplace) query.fi_foundplace = searchForm.fi_foundplace;
    if (searchForm.fi_foundtime) query.fi_foundtime = searchForm.fi_foundtime;
    if (searchForm.fi_status) query.fi_status = searchForm.fi_status;

    const res = await request('/founditem/index', query, 'get');
    tableData.value = res.data;
    pagination.total = res.total;
  } catch (error) {
    console.error('获取数据失败:', error);
  }
};

// 分页大小改变
const handleSizeChange = (val) => {
  pagination.size = val;
  fetchData();
};

// 当前页改变
const handleCurrentChange = (val) => {
  pagination.current = val;
  fetchData();
};

// 查看详情
const handleView = (row) => {
  currentRow.value = { ...row };
  dialogVisible.value = true;
};

// 审核通过
const handlePass = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要通过该招领信息吗？`,
      '审核确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }
    );
    
    await request(`/founditem/update?id=${row.id}`, { fi_status: 3 }, 'put');
    ElMessage.success('审核通过成功');
    fetchData(); // 刷新数据
  } catch (error) {
    if (error != 'cancel') {
      console.error('审核通过失败:', error);
      ElMessage.error('审核通过失败');
    }
  }
};

// 审核拒绝
const handleReject = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要拒绝该招领信息吗？`,
      '审核确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );
    
    await request(`/founditem/update?id=${row.id}`, { fi_status: 5 }, 'put');
    ElMessage.success('审核拒绝成功');
    fetchData(); // 刷新数据
  } catch (error) {
    if (error != 'cancel') {
      console.error('审核拒绝失败:', error);
      ElMessage.error('审核拒绝失败');
    }
  }
};

// 重置表单
const resetForm = () => {
  currentRow.value = null;
};

// 搜索
const handleSearch = () => {
  pagination.current = 1;
  fetchData();
};

// 重置搜索
const resetSearch = () => {
  searchForm.kyufi_title = '';
  searchForm.fi_foundplace = '';
  searchForm.fi_foundtime = '';
  searchForm.fi_status = '';
  pagination.current = 1;
  fetchData();
};
</script>

<style scoped>
.page-container {
  padding: 24px;
  background: #f8fafc;
  min-height: 100vh;
}

/* 表格区域 */
.table-area {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.custom-table {
  border: none;
}

.custom-table :deep(.el-table__header th) {
  background: #f1f5f9;
  font-weight: 600;
  color: #334155;
}

.custom-table :deep(.el-table__body td) {
  color: #475569;
}

/* 操作按钮样式 */
.action-column :deep(.el-button) {
  margin-right: 8px;
  border-radius: 6px;
  padding: 6px 12px;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.view-btn {
  background: #f1f5f9;
  color: #64748b;
  border: 1px solid #e2e8f0;
}

.view-btn:hover {
  background: #e2e8f0;
  color: #475569;
}

.pass-btn {
  background: #dcfce7;
  color: #16a34a;
  border: 1px solid #bbf7d0;
}

.pass-btn:hover {
  background: #bbf7d0;
  color: #15803d;
  transform: translateY(-1px);
}

.reject-btn {
  background: #fee2e2;
  color: #dc2626;
  border: 1px solid #fecaca;
}

.reject-btn:hover {
  background: #fecaca;
  color: #b91c1c;
  transform: translateY(-1px);
}

/* 分页区域 */
.pagination-area {
  padding: 20px 24px;
  border-top: 1px solid #e2e8f0;
  display: flex;
  justify-content: flex-end;
}

.custom-pagination :deep(.el-pagination__total) {
  margin-right: 20px;
  color: #64748b;
}

.custom-pagination :deep(.el-pagination .el-input__inner) {
  border-radius: 6px;
}

/* Dialog 样式 */
.found-detail-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.found-detail-dialog :deep(.el-dialog__body) {
  padding: 0 24px 24px;
}

.detail-content {
  max-height: 600px;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 24px;
}

.detail-section h3 {
  margin: 0 0 16px 0;
  color: #334155;
  font-size: 16px;
  font-weight: 600;
  border-bottom: 1px solid #e2e8f0;
  padding-bottom: 8px;
}

.detail-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  margin-bottom: 12px;
}

.detail-item .label {
  font-weight: 600;
  color: #64748b;
  font-size: 14px;
  margin-bottom: 4px;
}

.detail-item .value {
  color: #334155;
  word-break: break-all;
}

.image-preview {
  margin-top: 16px;
}

.image-preview h4 {
  margin: 0 0 12px 0;
  color: #475569;
  font-size: 14px;
  font-weight: 600;
}

.preview-img {
  max-width: 200px;
  max-height: 200px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  object-fit: cover;
}

.img-list {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.gallery-img {
  width: 120px;
  height: 120px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 0 24px 24px;
}
</style>