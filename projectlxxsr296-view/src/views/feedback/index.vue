<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="80px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="处理状态">
              <el-select v-model="searchForm.fb_status" placeholder="请选择处理状态" clearable>
                <el-option label="未处理" :value="2" />
                <el-option label="已处理" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6" class="search-buttons">
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <!-- 数据表格区 -->
    <div class="table-area">
      <el-table
        :data="tableData"
        border
        stripe
        style="width: 100%"
        class="custom-table"
      >
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="fb_content" label="反馈内容" min-width="200" />
        <el-table-column prop="fb_contact" label="联系方式" min-width="150" />
        <el-table-column prop="fb_status" label="处理状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.fb_status == 3 ? 'success' : 'warning'" size="small">
              {{ row.fb_status == 3 ? '已处理' : '未处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cd" label="创建时间" width="160" />
        <el-table-column label="操作" width="180" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <el-button size="small" type="primary" class="edit-btn" @click="handleEdit(row)">处理</el-button>
            <el-button size="small" type="danger" class="delete-btn" @click="handleDelete(row)">删除</el-button>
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

    <!-- 处理反馈 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
      class="feedback-dialog"
      @close="resetForm"
    >
      <el-form :model="feedbackForm" :rules="rules" ref="feedbackFormRef" label-width="80px" class="dialog-form">
        <el-form-item label="用户名">
          <el-input v-model="feedbackForm.username" disabled />
        </el-form-item>
        <el-form-item label="反馈内容">
          <el-input v-model="feedbackForm.fb_content" type="textarea" :rows="4" disabled />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="feedbackForm.fb_contact" disabled />
        </el-form-item>
        <el-form-item label="处理状态" prop="fb_status">
          <el-select v-model="feedbackForm.fb_status" placeholder="请选择处理状态">
            <el-option label="未处理" :value="2" />
            <el-option label="已处理" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="回复内容" prop="fb_reply">
          <el-input v-model="feedbackForm.fb_reply" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">保存</el-button>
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

// 状态定义
const tableData = ref([]);
const dialogVisible = ref(false);
const dialogTitle = ref('');
const isViewMode = ref(false);

// 表单数据
const feedbackForm = ref({
  id: '',
  username: '',
  fb_content: '',
  fb_contact: '',
  fb_status: 2,
  fb_reply: ''
});

// 搜索表单
const searchForm = ref({
  fb_status: ''
});

// 分页配置
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 表单验证规则
const rules = {
  fb_status: [
    { required: true, message: '请选择处理状态', trigger: 'change' }
  ],
  fb_reply: [
    { required: true, message: '请输入回复内容', trigger: 'blur' }
  ]
};

// 获取列表数据
const getList = async () => {
  const params = {
    limit: pagination.size,
    pg: pagination.current,
    ...searchForm.value
  };
  const res = await request('/feedback/index', params, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

// 搜索
const handleSearch = () => {
  pagination.current = 1;
  getList();
};

// 重置搜索
const resetSearch = () => {
  searchForm.value = {
    fb_status: ''
  };
  pagination.current = 1;
  getList();
};

// 编辑
const handleEdit = async (row) => {
  const res = await request('/feedback/show', { id: row.id }, 'get');
  Object.assign(feedbackForm.value, row, res);
  dialogTitle.value = '处理反馈';
  isViewMode.value = false;
  dialogVisible.value = true;
};

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条反馈吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request('/feedback/destroy', { id: row.id }, 'delete');
    ElMessage.success('删除成功');
    getList();
  } catch (error) {
    console.log('取消删除');
  }
};

// 提交表单
const submitForm = async () => {
  try {
    await request('/feedback/update', {
      id: feedbackForm.value.id,
      fb_status: feedbackForm.value.fb_status,
      fb_reply: feedbackForm.value.fb_reply
    }, 'put');
    
    ElMessage.success('处理成功');
    dialogVisible.value = false;
    getList();
  } catch (error) {
    console.error('提交失败:', error);
  }
};

// 重置表单
const resetForm = () => {
  feedbackForm.value = {
    id: '',
    username: '',
    fb_content: '',
    fb_contact: '',
    fb_status: 2,
    fb_reply: ''
  };
};

// 分页大小改变
const handleSizeChange = (val) => {
  pagination.size = val;
  getList();
};

// 当前页改变
const handleCurrentChange = (val) => {
  pagination.current = val;
  getList();
};

onMounted(() => {
  getList();
});
</script>

<style scoped>
.page-container {
  padding: 24px;
  background: #f8fafc;
  min-height: 100vh;
}

/* 搜索区域样式 */
.search-area {
  background: white;
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin-bottom: 20px;
}

.custom-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #475569;
}

.custom-form :deep(.el-input__inner),
.custom-form :deep(.el-select .el-input__inner) {
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}

.custom-form :deep(.el-input__inner):focus,
.custom-form :deep(.el-select .el-input__inner:focus) {
  border-color: #4f46e5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

.search-buttons {
  display: flex;
  align-items: flex-end;
  justify-content: flex-end;
  gap: 12px;
}

/* 操作按钮区域 */
.action-area {
  margin-bottom: 20px;
  display: flex;
  justify-content: flex-end;
}

.add-btn {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  border: none;
  border-radius: 8px;
  padding: 10px 24px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.3);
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
.feedback-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.feedback-dialog :deep(.el-dialog__body) {
  padding: 0 24px 24px;
}

.dialog-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #475569;
}

.dialog-form :deep(.el-input__inner) {
  border-radius: 8px;
}

.dialog-form :deep(.el-textarea__inner) {
  border-radius: 8px;
  border: 1px solid #e2e8f0;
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
