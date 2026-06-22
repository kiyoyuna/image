<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="80px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="物品名称">
              <el-input v-model="searchForm.iazli_title" placeholder="请输入物品名称" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="丢失地点">
              <el-input v-model="searchForm.li_lostplace" placeholder="请输入丢失地点" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="丢失时间">
              <el-input v-model="searchForm.li_losttime" placeholder="请输入丢失时间" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.li_status" placeholder="请选择状态" clearable>
                <el-option label="待审核" :value="2" />
                <el-option label="已发布" :value="3" />
                <el-option label="已认领" :value="4" />
                <el-option label="已关闭" :value="5" />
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
      <el-button type="primary" class="add-btn" @click="handleAdd">新增失物信息</el-button>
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
        <el-table-column prop="iazli_title" label="物品名称" min-width="120" />
        <el-table-column prop="xfcic_name" label="物品分类" min-width="100" />
        <el-table-column prop="li_lostplace" label="丢失地点" min-width="120" />
        <el-table-column prop="li_losttime" label="丢失时间" min-width="120" />
        <el-table-column prop="li_status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.li_status)" size="small">
              {{ getStatusText(row.li_status) }}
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

    <!-- 失物信息表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="800px"
      class="item-dialog"
      modal-class="item-dialog-overlay"
      @close="resetForm"
    >
      <el-form :model="itemForm" :rules="rules" ref="itemFormRef" label-width="100px" class="dialog-form">
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="物品分类" prop="li_categoryid">
              <el-select v-model="itemForm.li_categoryid" placeholder="请选择物品分类" :disabled="isViewMode">
                <el-option
                  v-for="item in categoryOptions"
                  :key="item.id"
                  :label="item.xfcic_name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="物品名称" prop="iazli_title">
              <el-input v-model="itemForm.iazli_title" placeholder="请输入物品名称" :disabled="isViewMode" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="颜色特征" prop="li_color">
              <el-input v-model="itemForm.li_color" placeholder="请输入颜色特征" :disabled="isViewMode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌特征" prop="li_brand">
              <el-input v-model="itemForm.li_brand" placeholder="请输入品牌特征" :disabled="isViewMode" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="丢失地点" prop="li_lostplace">
              <el-input v-model="itemForm.li_lostplace" placeholder="请输入丢失地点" :disabled="isViewMode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="丢失时间" prop="li_losttime">
              <el-input v-model="itemForm.li_losttime" placeholder="请输入丢失时间" :disabled="isViewMode" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="联系方式" prop="li_contact">
              <el-input v-model="itemForm.li_contact" placeholder="请输入联系方式" :disabled="isViewMode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="li_status" v-if="!isViewMode">
              <el-select v-model="itemForm.li_status" placeholder="请选择状态">
                <el-option label="待审核" :value="2" />
                <el-option label="已发布" :value="3" />
                <el-option label="已认领" :value="4" />
                <el-option label="已关闭" :value="5" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态" v-else>
              <el-tag :type="getStatusType(itemForm.li_status)">
                {{ getStatusText(itemForm.li_status) }}
              </el-tag>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="AI提取状态" prop="li_aiextracted" v-if="!isViewMode">
              <el-select v-model="itemForm.li_aiextracted" placeholder="请选择AI提取状态">
                <el-option label="否" :value="1" />
                <el-option label="是" :value="2" />
              </el-select>
            </el-form-item>
            <el-form-item label="AI提取状态" v-else>
              <el-tag :type="itemForm.li_aiextracted == 2 ? 'success' : 'info'">
                {{ itemForm.li_aiextracted == 2 ? '是' : '否' }}
              </el-tag>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="物品图片" prop="li_cover">
          <UploadImg v-model:imageUrl="itemForm.li_cover" :disabled="isViewMode" />
        </el-form-item>
        
        <el-form-item label="物品图集" prop="li_imgs">
          <UploadManyImg v-model:imageUrl="itemForm.li_imgs" :disabled="isViewMode" />
        </el-form-item>
        
        <el-form-item label="特殊标记" prop="li_mark">
          <el-input
            v-model="itemForm.li_mark"
            type="textarea"
            :rows="4"
            placeholder="请输入特殊标记"
            :disabled="isViewMode"
          />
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
文件上传： <UploadFile  v-model:fileUrl="字段Names" />
*/
// 固定代码只能新增不能修改

// 搜索表单
const searchForm = reactive({
  iazli_title: '',
  li_lostplace: '',
  li_losttime: '',
  li_status: ''
});

// 分页信息
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 表格数据
const tableData = ref([]);

// 分类选项
const categoryOptions = ref([]);

// 弹窗控制
const dialogVisible = ref(false);
const dialogTitle = ref('');
const isViewMode = ref(false);

// 表单数据
const itemForm = reactive({
  li_categoryid: '',
  li_cover: '',
  li_imgs: [],
  li_color: '',
  li_brand: '',
  li_mark: '',
  li_lostplace: '',
  li_losttime: '',
  li_contact: '',
  li_status: 2,
  li_aiextracted: 1,
  iazli_title: ''
});

// 表单验证规则
const rules = {
  li_categoryid: [{ required: true, message: '请选择物品分类', trigger: 'change' }],
  iazli_title: [{ required: true, message: '请输入物品名称', trigger: 'blur' }],
  li_lostplace: [{ required: true, message: '请输入丢失地点', trigger: 'blur' }],
  li_losttime: [{ required: true, message: '请输入丢失时间', trigger: 'blur' }],
  li_contact: [{ required: true, message: '请输入联系方式', trigger: 'blur' }]
};

// 表单引用
const itemFormRef = ref();

// 获取状态类型
const getStatusType = (status) => {
  switch (status) {
    case 2: return 'warning';
    case 3: return 'success';
    case 4: return 'primary';
    case 5: return 'info';
    default: return 'info';
  }
};

// 获取状态文本
const getStatusText = (status) => {
  switch (status) {
    case 2: return '待审核';
    case 3: return '已发布';
    case 4: return '已认领';
    case 5: return '已关闭';
    default: return '未知';
  }
};

// 获取数据列表
const fetchData = async () => {
  const query = {
    limit: pagination.size,
    pg: pagination.current
  };
  
  // 添加查询条件
  if (searchForm.iazli_title) query.iazli_title = searchForm.iazli_title;
  if (searchForm.li_lostplace) query.li_lostplace = searchForm.li_lostplace;
  if (searchForm.li_losttime) query.li_losttime = searchForm.li_losttime;
  if (searchForm.li_status != '') query.li_status = searchForm.li_status;

  const res = await request('/lostitem/index', query, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

// 获取分类选项
const fetchCategoryOptions = async () => {
  const res = await request('/itemcategory/index', { limit: 999 }, 'get');
  categoryOptions.value = res.data;
};

// 搜索
const handleSearch = () => {
  pagination.current = 1;
  fetchData();
};

// 重置搜索
const resetSearch = () => {
  searchForm.iazli_title = '';
  searchForm.li_lostplace = '';
  searchForm.li_losttime = '';
  searchForm.li_status = '';
  pagination.current = 1;
  fetchData();
};

// 分页大小改变
const handleSizeChange = (size) => {
  pagination.size = size;
  fetchData();
};

// 页码改变
const handleCurrentChange = (current) => {
  pagination.current = current;
  fetchData();
};

// 打开新增弹窗
const handleAdd = () => {
  dialogTitle.value = '新增失物信息';
  isViewMode.value = false;
  Object.assign(itemForm, {
    li_categoryid: '',
    li_cover: '',
    li_imgs: [],
    li_color: '',
    li_brand: '',
    li_mark: '',
    li_lostplace: '',
    li_losttime: '',
    li_contact: '',
    li_status: 2,
    li_aiextracted: 1,
    iazli_title: ''
  });
  nextTick(() => {
    if (itemFormRef.value) {
      itemFormRef.value.clearValidate();
    }
  });
  dialogVisible.value = true;
};

// 打开编辑弹窗
const handleEdit = (row) => {
  dialogTitle.value = '编辑失物信息';
  isViewMode.value = false;
  Object.assign(itemForm, { ...row });
  // 如果li_imgs不是数组，转换为数组
  if (!Array.isArray(itemForm.li_imgs)) {
    try {
      itemForm.li_imgs = JSON.parse(itemForm.li_imgs || '[]');
    } catch {
      itemForm.li_imgs = [];
    }
  }
  nextTick(() => {
    if (itemFormRef.value) {
      itemFormRef.value.clearValidate();
    }
  });
  dialogVisible.value = true;
};

// 打开查看弹窗
const handleView = (row) => {
  dialogTitle.value = '查看失物信息';
  isViewMode.value = true;
  Object.assign(itemForm, { ...row });
  // 如果li_imgs不是数组，转换为数组
  if (!Array.isArray(itemForm.li_imgs)) {
    try {
      itemForm.li_imgs = JSON.parse(itemForm.li_imgs || '[]');
    } catch {
      itemForm.li_imgs = [];
    }
  }
  dialogVisible.value = true;
};

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除这条失物信息吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request('/lostitem/destroy', { id: row.id }, 'delete');
    ElMessage.success('删除成功');
    fetchData();
  } catch (error) {
    console.log('取消删除');
  }
};

// 提交表单
const submitForm = async () => {
  try {
    await itemFormRef.value.validate();
    
    const formData = { ...itemForm };
    // 如果是数组，转为JSON字符串
    if (Array.isArray(formData.li_imgs)) {
      formData.li_imgs = JSON.stringify(formData.li_imgs);
    }
    
    if (dialogTitle.value == '新增失物信息') {
      await request('/lostitem/store', formData, 'post');
      ElMessage.success('新增成功');
    } else {
      await request('/lostitem/update', { ...formData, id: itemForm.id }, 'put');
      ElMessage.success('更新成功');
    }
    
    dialogVisible.value = false;
    fetchData();
  } catch (error) {
    console.log('表单验证失败或提交错误:', error);
  }
};

// 重置表单
const resetForm = () => {
  if (itemFormRef.value) {
    itemFormRef.value.clearValidate();
  }
};

// 初始化
onMounted(() => {
  fetchData();
  fetchCategoryOptions();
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
.item-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.item-dialog :deep(.el-dialog__body) {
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

<style>
/* Dialog 遮罩层透明 — 非 scoped 才能命中 body 下的 overlay */
.item-dialog-overlay {
  background-color: transparent !important;
}
</style>
