<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="80px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="帖子标题">
              <el-input v-model="searchForm.hszpo_title" placeholder="请输入帖子标题" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.po_status" placeholder="请选择状态" clearable>
                <el-option label="正常" :value="2" />
                <el-option label="已删除" :value="3" />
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
        <el-table-column prop="hszpo_title" label="帖子标题" min-width="200" />
        <el-table-column prop="username" label="发布用户" width="120" />
        <el-table-column prop="po_cover" label="封面" width="120">
          <template #default="{ row }">
            <el-image
              v-if="row.po_cover"
              :src="row.po_cover"
              :preview-src-list="[row.po_cover]"
              fit="cover"
              style="width: 80px; height: 60px;"
              preview-teleported
            />
            <span v-else>暂无封面</span>
          </template>
        </el-table-column>
        <el-table-column prop="po_status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.po_status == 2 ? 'success' : 'danger'" size="small">
              {{ row.po_status == 2 ? '正常' : '已删除' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cd" label="创建时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <el-button size="small" class="view-btn" @click="handleView(row)">查看</el-button>
            <el-button size="small" type="primary" class="edit-btn" @click="handleEdit(row)">编辑</el-button>
            <el-button 
              size="small" 
              :type="row.po_status == 2 ? 'warning' : 'success'" 
              class="status-btn" 
              @click="toggleStatus(row)"
            >
              {{ row.po_status == 2 ? '禁用' : '启用' }}
            </el-button>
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

    <!-- 帖子表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="800px"
      class="post-dialog"
      @close="resetForm"
    >
      <el-form :model="postForm" :rules="rules" ref="postFormRef" label-width="80px" class="dialog-form">
        <el-form-item label="帖子标题" prop="hszpo_title">
          <el-input v-model="postForm.hszpo_title" placeholder="请输入帖子标题" :disabled="isViewMode" />
        </el-form-item>
        <el-form-item label="帖子封面" prop="po_cover">
          <UploadImg v-model:imageUrl="postForm.po_cover" v-if="!isViewMode" />
          <div v-else>
            <el-image
              v-if="postForm.po_cover"
              :src="postForm.po_cover"
              :preview-src-list="[postForm.po_cover]"
              fit="cover"
              style="width: 200px; height: 150px;"
              preview-teleported
            />
          </div>
        </el-form-item>
        <el-form-item label="帖子内容" prop="po_content">
          <WangEditor height="400px" v-model:value="postForm.po_content" v-if="!isViewMode" />
          <div v-else v-html="postForm.po_content" class="content-view"></div>
        </el-form-item>
        <el-form-item label="状态" prop="po_status" v-if="!isViewMode">
          <el-select v-model="postForm.po_status" placeholder="请选择状态">
            <el-option label="正常" :value="2" />
            <el-option label="已删除" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" v-else>
          <el-tag :type="postForm.po_status == 2 ? 'success' : 'danger'">
            {{ postForm.po_status == 2 ? '正常' : '已删除' }}
          </el-tag>
        </el-form-item>
      </el-form>
      <template #footer v-if="!isViewMode">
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

// 响应式数据
const searchForm = reactive({
  hszpo_title: '',
  po_status: ''
});

const tableData = ref([]);
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

const dialogVisible = ref(false);
const dialogTitle = ref('');
const isViewMode = ref(false);
const postFormRef = ref();

// 帖子表单数据
const postForm = reactive({
  id: null,
  hszpo_title: '',
  po_cover: '',
  po_content: '',
  po_status: 2
});

// 表单验证规则
const rules = {
  hszpo_title: [
    { required: true, message: '请输入帖子标题', trigger: 'blur' }
  ],
  po_cover: [
    { required: true, message: '请上传帖子封面', trigger: 'change' }
  ],
  po_content: [
    { required: true, message: '请输入帖子内容', trigger: 'blur' }
  ],
  po_status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
};

// 初始化数据
onMounted(() => {
  fetchPostList();
});

// 获取帖子列表
const fetchPostList = async () => {
  const params = {
    limit: pagination.size,
    pg: pagination.current
  };
  
  // 添加搜索条件
  if (searchForm.hszpo_title) {
    params.hszpo_title = searchForm.hszpo_title;
  }
  if (searchForm.po_status != '') {
    params.po_status = searchForm.po_status;
  }
  
  const res = await request('/post/index', params, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

// 处理搜索
const handleSearch = () => {
  pagination.current = 1;
  fetchPostList();
};

// 重置搜索
const resetSearch = () => {
  searchForm.hszpo_title = '';
  searchForm.po_status = '';
  pagination.current = 1;
  fetchPostList();
};

// 分页大小改变
const handleSizeChange = (val) => {
  pagination.size = val;
  pagination.current = 1;
  fetchPostList();
};

// 当前页改变
const handleCurrentChange = (val) => {
  pagination.current = val;
  fetchPostList();
};

// 查看帖子
const handleView = (row) => {
  Object.assign(postForm, row);
  dialogTitle.value = '查看帖子';
  isViewMode.value = true;
  dialogVisible.value = true;
};

// 编辑帖子
const handleEdit = (row) => {
  Object.assign(postForm, row);
  dialogTitle.value = '编辑帖子';
  isViewMode.value = false;
  dialogVisible.value = true;
};

// 新增帖子
const handleAdd = () => {
  resetForm();
  dialogTitle.value = '新增帖子';
  isViewMode.value = false;
  dialogVisible.value = true;
};

// 删除帖子
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除帖子 "${row.hszpo_title}" 吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request(`/post/destroy?id=${row.id}`, {}, 'delete');
    ElMessage.success('删除成功');
    fetchPostList();
  } catch (error) {
    console.error('删除失败:', error);
  }
};

// 切换状态
const toggleStatus = async (row) => {
  try {
    await request(`/post/update?id=${row.id}`, {
      po_status: row.po_status == 2 ? 3 : 2
    }, 'put');
    ElMessage.success('操作成功');
    fetchPostList();
  } catch (error) {
    console.error('更新状态失败:', error);
  }
};

// 提交表单
const submitForm = async () => {
  try {
    await postFormRef.value.validate();
    
    if (postForm.id) {
      // 更新
      await request(`/post/update?id=${postForm.id}`, {
        hszpo_title: postForm.hszpo_title,
        po_cover: postForm.po_cover,
        po_content: postForm.po_content,
        po_status: postForm.po_status
      }, 'put');
      ElMessage.success('更新成功');
    } else {
      // 新增
      await request('/post/store', {
        hszpo_title: postForm.hszpo_title,
        po_cover: postForm.po_cover,
        po_content: postForm.po_content,
        po_status: postForm.po_status
      }, 'post');
      ElMessage.success('新增成功');
    }
    
    dialogVisible.value = false;
    fetchPostList();
  } catch (error) {
    console.error('提交失败:', error);
  }
};

// 重置表单
const resetForm = () => {
  postForm.id = null;
  postForm.hszpo_title = '';
  postForm.po_cover = '';
  postForm.po_content = '';
  postForm.po_status = 2;
};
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

.status-btn {
  background: #fef3c7;
  color: #d97706;
  border: 1px solid #fbbf24;
}

.status-btn:hover {
  background: #fde68a;
  color: #b45309;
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
.post-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.post-dialog :deep(.el-dialog__body) {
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

.content-view {
  padding: 15px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: #f8fafc;
  min-height: 100px;
}
</style>