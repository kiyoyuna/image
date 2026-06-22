<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="80px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="资讯标题">
              <el-input v-model="searchForm.ne_title" placeholder="请输入资讯标题" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.ne_status" placeholder="请选择状态" clearable>
                <el-option label="草稿" :value="2" />
                <el-option label="已发布" :value="3" />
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

    <!-- 操作按钮区 -->
    <div class="action-area">
      <el-button type="primary" class="add-btn" @click="handleAdd">发布资讯</el-button>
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
        <el-table-column prop="ne_title" label="资讯标题" min-width="200" />
        <el-table-column prop="ne_excerpt" label="资讯摘要" min-width="250" show-overflow-tooltip />
        <el-table-column prop="ne_status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.ne_status == 3 ? 'success' : 'warning'" size="small">
              {{ row.ne_status == 3 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cd" label="创建时间" width="160" />
        <el-table-column label="操作" width="220" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <el-button size="small" class="view-btn" @click="handleView(row)">查看</el-button>
            <el-button size="small" type="primary" class="edit-btn" @click="handleEdit(row)">编辑</el-button>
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

    <!-- 资讯表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="800px"
      class="news-dialog"
      @close="resetForm"
    >
      <el-form :model="newsForm" :rules="rules" ref="newsFormRef" label-width="80px" class="dialog-form">
        <el-form-item label="资讯标题" prop="ne_title">
          <el-input v-model="newsForm.ne_title" placeholder="请输入资讯标题" :disabled="isViewMode" />
        </el-form-item>
        <el-form-item label="资讯摘要" prop="ne_excerpt">
          <el-input 
            v-model="newsForm.ne_excerpt" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入资讯摘要" 
            :disabled="isViewMode" 
          />
        </el-form-item>
        <el-form-item label="资讯封面" prop="ne_cover">
          <UploadImg v-model:imageUrl="newsForm.ne_cover" v-if="!isViewMode" />
          <div v-else>
            <img :src="newsForm.ne_cover" alt="资讯封面" style="max-width: 200px; max-height: 150px;" />
          </div>
        </el-form-item>
        <el-form-item label="资讯内容" prop="ne_content" v-if="!isViewMode">
          <WangEditor height="400px" v-model:value="newsForm.ne_content" />
        </el-form-item>
        <el-form-item label="资讯内容" v-else>
          <div v-html="newsForm.ne_content" class="content-view"></div>
        </el-form-item>
        <el-form-item label="状态" prop="ne_status" v-if="!isViewMode">
          <el-radio-group v-model="newsForm.ne_status">
            <el-radio :label="2">草稿</el-radio>
            <el-radio :label="3">已发布</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态" v-else>
          <el-tag :type="newsForm.ne_status == 3 ? 'success' : 'warning'">
            {{ newsForm.ne_status == 3 ? '已发布' : '草稿' }}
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
  ne_title: '',
  ne_status: ''
})

const tableData = ref([])
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const dialogVisible = ref(false)
const isViewMode = ref(false)
const dialogTitle = ref('')

const newsForm = reactive({
  ne_title: '',
  ne_excerpt: '',
  ne_cover: '',
  ne_content: '',
  ne_status: 2
})

const rules = {
  ne_title: [
    { required: true, message: '请输入资讯标题', trigger: 'blur' }
  ],
  ne_excerpt: [
    { required: true, message: '请输入资讯摘要', trigger: 'blur' }
  ],
  ne_cover: [
    { required: true, message: '请上传资讯封面', trigger: 'change' }
  ],
  ne_content: [
    { required: true, message: '请输入资讯内容', trigger: 'blur' }
  ]
}

// 方法定义
const fetchData = async () => {
  const params = {
    ...searchForm,
    page: pagination.current,
    limit: pagination.size
  }
  const res = await request('/news/index', params)
  tableData.value = res.data
  pagination.total = res.total
}

const handleSearch = () => {
  pagination.current = 1
  fetchData()
}

const resetSearch = () => {
  searchForm.ne_title = ''
  searchForm.ne_status = ''
  pagination.current = 1
  fetchData()
}

const handleAdd = () => {
  dialogTitle.value = '发布资讯'
  isViewMode.value = false
  Object.assign(newsForm, {
    ne_title: '',
    ne_excerpt: '',
    ne_cover: '',
    ne_content: '',
    ne_status: 2
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  dialogTitle.value = '查看资讯'
  isViewMode.value = true
  Object.assign(newsForm, JSON.parse(JSON.stringify(row)))
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑资讯'
  isViewMode.value = false
  Object.assign(newsForm, JSON.parse(JSON.stringify(row)))
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条资讯吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await request(`/news/destroy?id=${row.id}`, {}, 'delete')
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    console.log('取消删除')
  }
}

const handleSizeChange = (val) => {
  pagination.size = val
  fetchData()
}

const handleCurrentChange = (val) => {
  pagination.current = val
  fetchData()
}

const submitForm = async () => {
  const formRef = ref(null)
  // 手动获取form实例
  const formInstance = document.querySelector('.dialog-form').__vueParentComponent.refs.newsFormRef
  
  if (!formInstance) return
  
  try {
    await formInstance.validate()
    
    if (newsForm.id) {
      // 更新
      await request(`/news/update?id=${newsForm.id}`, newsForm, 'put')
      ElMessage.success('更新成功')
    } else {
      // 新增
      await request('/news/store', newsForm, 'post')
      ElMessage.success('发布成功')
    }
    
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

const resetForm = () => {
  Object.assign(newsForm, {
    ne_title: '',
    ne_excerpt: '',
    ne_cover: '',
    ne_content: '',
    ne_status: 2
  })
}

onMounted(() => {
  fetchData()
})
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
.news-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.news-dialog :deep(.el-dialog__body) {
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
  min-height: 200px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 12px;
  background: #f8fafc;
  line-height: 1.6;
}
</style>