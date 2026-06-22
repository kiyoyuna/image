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
        <el-table-column prop="username" label="申请人" min-width="100" />
        <el-table-column prop="iazli_title" label="失物名称" min-width="120" />
        <el-table-column prop="kyufi_title" label="招领物品名称" min-width="120" />
        <el-table-column prop="li_lostplace" label="丢失地点" min-width="120" />
        <el-table-column prop="fi_foundplace" label="拾获地点" min-width="120" />
        <el-table-column prop="dihca_reason" label="认领理由" min-width="150" show-overflow-tooltip />
        <el-table-column prop="ca_status" label="申请状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.ca_status)">
              {{ getStatusText(row.ca_status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cd" label="申请时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <el-button size="small" class="view-btn" @click="handleView(row)">查看</el-button>
            <el-button size="small" type="primary" class="edit-btn" @click="handleApprove(row)">审核</el-button>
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

    <!-- 审核对话框 -->
    <el-dialog
      title="审核认领申请"
      v-model="dialogVisible"
      width="600px"
      class="review-dialog"
      @close="resetForm"
    >
      <el-form :model="reviewForm" :rules="rules" ref="reviewFormRef" label-width="100px" class="dialog-form">
        <el-form-item label="申请人">
          <el-input v-model="currentRow.username" disabled />
        </el-form-item>
        <el-form-item label="失物名称">
          <el-input v-model="currentRow.iazli_title" disabled />
        </el-form-item>
        <el-form-item label="招领物品名称">
          <el-input v-model="currentRow.kyufi_title" disabled />
        </el-form-item>
        <el-form-item label="认领理由">
          <el-input v-model="currentRow.dihca_reason" type="textarea" :rows="3" disabled />
        </el-form-item>
        <el-form-item label="审核结果" prop="ca_status">
          <el-radio-group v-model="reviewForm.ca_status">
            <el-radio :label="3">通过</el-radio>
            <el-radio :label="4">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核反馈" prop="ca_feedback">
          <el-input v-model="reviewForm.ca_feedback" type="textarea" :rows="4" placeholder="请输入审核反馈意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitReview">确认审核</el-button>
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

const tableData = ref([]);
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

const dialogVisible = ref(false);
const reviewFormRef = ref();
const currentRow = ref({});

const reviewForm = reactive({
  ca_status: 3,
  ca_feedback: ''
});

const rules = {
  ca_status: [
    { required: true, message: '请选择审核结果', trigger: 'change' }
  ],
  ca_feedback: [
    { required: true, message: '请输入审核反馈', trigger: 'blur' }
  ]
};

const getStatusText = (status) => {
  const statusMap = {
    2: '待审核',
    3: '审核通过',
    4: '审核拒绝'
  };
  return statusMap[status] || '未知';
};

const getStatusTagType = (status) => {
  const typeMap = {
    2: 'warning',
    3: 'success',
    4: 'danger'
  };
  return typeMap[status];
};

const fetchData = async () => {
  try {
    const res = await request('/claimapply/index', {
      ca_status: 2,
      limit: pagination.size,
      pg: pagination.current
    }, 'get');
    
    tableData.value = res.data;
    pagination.total = res.total;
  } catch (error) {
    console.error('获取数据失败:', error);
  }
};

const handleCurrentChange = (page) => {
  pagination.current = page;
  fetchData();
};

const handleSizeChange = (size) => {
  pagination.size = size;
  pagination.current = 1;
  fetchData();
};

const handleView = async (row) => {
  try {
    const res = await request('/claimapply/show', { id: row.id });
    currentRow.value = res;
    dialogVisible.value = true;
  } catch (error) {
    console.error('获取详情失败:', error);
  }
};

const handleApprove = (row) => {
  currentRow.value = { ...row };
  reviewForm.ca_status = 3;
  reviewForm.ca_feedback = '';
  dialogVisible.value = true;
};

const submitReview = async () => {
  try {
    await reviewFormRef.value.validate();
    
    const params = {
      id: currentRow.value.id,
      ca_status: reviewForm.ca_status,
      ca_feedback: reviewForm.ca_feedback
    };
    
    await request('/claimapply/update', params, 'put');
    
    ElMessage.success('审核成功');
    dialogVisible.value = false;
    fetchData();
  } catch (error) {
    console.error('审核失败:', error);
  }
};

const resetForm = () => {
  reviewForm.ca_status = 3;
  reviewForm.ca_feedback = '';
};

onMounted(() => {
  fetchData();
});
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

.edit-btn {
  background: #dbeafe;
  color: #1d4ed8;
  border: 1px solid #bfdbfe;
}

.edit-btn:hover {
  background: #bfdbfe;
  color: #1e40af;
  transform: translateY(-1px);
}

.delete-btn {
  background: #fee2e2;
  color: #dc2626;
  border: 1px solid #fecaca;
}

.delete-btn:hover {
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
.review-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.review-dialog :deep(.el-dialog__body) {
  padding: 0 24px 24px;
}

.dialog-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #475569;
}

.dialog-form :deep(.el-input__inner) {
  border-radius: 8px;
}

.dialog-form :deep(.el-radio__label) {
  font-weight: 500;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 0 24px 24px;
}
</style>