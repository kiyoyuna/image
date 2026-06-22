<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="100px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="关联失物">
              <el-select v-model="searchForm.ca_lostitemid" placeholder="请选择关联失物" clearable>
                <el-option 
                  v-for="item in lostItemList" 
                  :key="item.id" 
                  :label="item.iazli_title" 
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="关联招领">
              <el-select v-model="searchForm.ca_founditemid" placeholder="请选择关联招领" clearable>
                <el-option 
                  v-for="item in foundItemList" 
                  :key="item.id" 
                  :label="item.kyufi_title" 
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="申请状态">
              <el-select v-model="searchForm.ca_status" placeholder="请选择状态" clearable>
                <el-option label="待审核" :value="2" />
                <el-option label="审核通过" :value="3" />
                <el-option label="审核拒绝" :value="4" />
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
      <el-button type="primary" class="add-btn" @click="handleAdd">新增认领申请</el-button>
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
        <el-table-column prop="username" label="申请人" min-width="100" />
        <el-table-column prop="iazli_title" label="关联失物" min-width="120" />
        <el-table-column prop="kyufi_title" label="关联招领" min-width="120" />
        <el-table-column prop="dihca_reason" label="认领理由" min-width="150" />
        <el-table-column prop="ca_status" label="申请状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.ca_status)" size="small">
              {{ getStatusText(row.ca_status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cd" label="申请时间" width="160" />
        <el-table-column label="操作" width="220" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <el-button size="small" class="view-btn" @click="handleView(row)">查看</el-button>
            <el-button size="small" type="primary" class="edit-btn" @click="handleEdit(row)">审核</el-button>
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

    <!-- 认领申请表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
      class="claim-dialog"
      @close="resetForm"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" class="dialog-form">
        <el-form-item label="关联失物" prop="ca_lostitemid">
          <el-select v-model="form.ca_lostitemid" placeholder="请选择关联失物" :disabled="isViewMode">
            <el-option 
              v-for="item in lostItemList" 
              :key="item.id" 
              :label="item.iazli_title" 
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="关联招领" prop="ca_founditemid">
          <el-select v-model="form.ca_founditemid" placeholder="请选择关联招领" :disabled="isViewMode">
            <el-option 
              v-for="item in foundItemList" 
              :key="item.id" 
              :label="item.kyufi_title" 
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="认领理由" prop="dihca_reason">
          <el-input 
            v-model="form.dihca_reason" 
            type="textarea" 
            placeholder="请输入认领理由" 
            :rows="4"
            :disabled="isViewMode"
          />
        </el-form-item>
        <el-form-item label="证明材料" prop="ca_evidence">
          <UploadManyImg v-model:imageUrl="form.ca_evidence" v-if="!isViewMode" />
          <div v-else>
            <el-image 
              v-for="(img, index) in form.ca_evidence || []" 
              :key="index" 
              :src="img.url" 
              fit="cover" 
              style="width: 100px; height: 100px; margin-right: 10px;"
              :preview-src-list="(form.ca_evidence || []).map(item => item.url)"
              preview-teleported
            />
          </div>
        </el-form-item>
        <el-form-item label="申请状态" prop="ca_status">
          <el-select v-model="form.ca_status" placeholder="请选择状态" :disabled="isViewMode">
            <el-option label="待审核" :value="2" />
            <el-option label="审核通过" :value="3" />
            <el-option label="审核拒绝" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="审核反馈" prop="ca_feedback" v-if="!isViewMode">
          <el-input 
            v-model="form.ca_feedback" 
            type="textarea" 
            placeholder="请输入审核反馈" 
            :rows="4"
          />
        </el-form-item>
        <el-form-item label="审核反馈" v-else>
          <el-input 
            v-model="form.ca_feedback" 
            type="textarea" 
            :rows="4"
            readonly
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
文件上传： <UploadFile  v-model:fileUrl="字段名称" />
*/
// 固定代码只能新增不能修改

// 状态映射
const statusMap = {
  2: { text: '待审核', type: 'warning' },
  3: { text: '审核通过', type: 'success' },
  4: { text: '审核拒绝', type: 'danger' }
};

const getStatusText = (status) => {
  return statusMap[status].text || '';
};

const getStatusTagType = (status) => {
  return statusMap[status].type || 'info';
};

// 响应式数据
const tableData = ref([]);
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});
const searchForm = reactive({});
const dialogVisible = ref(false);
const dialogTitle = ref('');
const isViewMode = ref(false);
const formRef = ref();

// 表单数据
const form = reactive({
  ca_lostitemid: null,
  ca_founditemid: null,
  ca_evidence: [],
  ca_status: 2,
  ca_feedback: '',
  dihca_reason: ''
});

// 外键数据
const lostItemList = ref([]);
const foundItemList = ref([]);

// 表单验证规则
const rules = {
  ca_lostitemid: [{ required: true, message: '请选择关联失物', trigger: 'change' }],
  ca_founditemid: [{ required: true, message: '请选择关联招领', trigger: 'change' }],
  dihca_reason: [{ required: true, message: '请输入认领理由', trigger: 'blur' }],
  ca_status: [{ required: true, message: '请选择申请状态', trigger: 'change' }]
};

// 获取数据列表
const getList = async () => {
  const params = {
    limit: pagination.size,
    pg: pagination.current,
    ...searchForm
  };
  
  const res = await request('/claimapply/index', params, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

// 获取外键数据
const getForeignData = async () => {
  // 获取已发布的失物
  const lostRes = await request('/lostitem/index', { limit: 999, li_status: 3 }, 'get');
  lostItemList.value = lostRes.data;
  
  // 获取已发布的招领
  const foundRes = await request('/founditem/index', { limit: 999, fi_status: 3 }, 'get');
  foundItemList.value = foundRes.data;
};

// 搜索
const handleSearch = () => {
  pagination.current = 1;
  getList();
};

// 重置搜索
const resetSearch = () => {
  Object.keys(searchForm).forEach(key => {
    searchForm[key] = null;
  });
  pagination.current = 1;
  getList();
};

// 分页变化
const handleSizeChange = (val) => {
  pagination.size = val;
  getList();
};

const handleCurrentChange = (val) => {
  pagination.current = val;
  getList();
};

// 操作按钮
const handleAdd = () => {
  dialogTitle.value = '新增认领申请';
  isViewMode.value = false;
  resetForm();
  dialogVisible.value = true;
};

const handleView = (row) => {
  dialogTitle.value = '查看认领申请';
  isViewMode.value = true;
  Object.assign(form, row);
  dialogVisible.value = true;
};

const handleEdit = (row) => {
  dialogTitle.value = '审核认领申请';
  isViewMode.value = false;
  Object.assign(form, row);
  dialogVisible.value = true;
};

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除这条认领申请吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request('/claimapply/destroy', { id: row.id }, 'delete');
    ElMessage.success('删除成功');
    getList();
  } catch (error) {
    console.log('取消删除');
  }
};

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return;
  
  try {
    await formRef.value.validate();
    
    let res;
    if (form.id) {
      res = await request('/claimapply/update', { id: form.id, ...form }, 'put');
    } else {
      res = await request('/claimapply/store', form, 'post');
    }
    
    ElMessage.success('操作成功');
    dialogVisible.value = false;
    getList();
  } catch (error) {
    console.error('提交失败:', error);
  }
};

// 重置表单
const resetForm = () => {
  Object.keys(form).forEach(key => {
    if (key == 'ca_evidence') {
      form[key] = [];
    } else if (key == 'ca_status') {
      form[key] = 2;
    } else {
      form[key] = null;
    }
  });
};

// 初始化
onMounted(() => {
  getForeignData();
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
.claim-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.claim-dialog :deep(.el-dialog__body) {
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