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
        <el-table-column prop="id" label="ID" width="80" sortable />
        <el-table-column prop="username" label="申请人" min-width="100" />
        <el-table-column prop="dihca_reason" label="认领理由" min-width="150" />
        <el-table-column prop="ar_reason" label="仲裁理由" min-width="150" />
        <el-table-column prop="ar_status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.ar_status)">
              {{ getStatusText(row.ar_status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="cd" label="申请时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right" class-name="action-column">
          <template #default="{ row }">
            <el-button size="small" type="primary" class="edit-btn" @click="handleJudge(row)">处理</el-button>
            <el-button size="small" class="view-btn" @click="handleView(row)">查看</el-button>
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

    <!-- 仲裁判定 Dialog -->
    <el-dialog
      title="仲裁判定"
      v-model="dialogVisible"
      width="600px"
      class="judge-dialog"
      @close="resetForm"
    >
      <el-form :model="judgeForm" :rules="rules" ref="judgeFormRef" label-width="100px" class="dialog-form">
        <el-form-item label="申请人">
          <el-input v-model="judgeForm.username" disabled />
        </el-form-item>
        <el-form-item label="认领理由">
          <el-input v-model="judgeForm.dihca_reason" type="textarea" :rows="3" disabled />
        </el-form-item>
        <el-form-item label="仲裁理由">
          <el-input v-model="judgeForm.ar_reason" type="textarea" :rows="3" disabled />
        </el-form-item>
        <el-form-item label="关联认领申请" prop="ar_claimid">
          <el-select v-model="judgeForm.ar_claimid" placeholder="请选择认领申请" style="width: 100%">
            <el-option
              v-for="item in claimApplyOptions"
              :key="item.id"
              :label="`申请${item.id} - ${item.dihca_reason}`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="仲裁结果" prop="ar_result">
          <el-input v-model="judgeForm.ar_result" type="textarea" :rows="4" placeholder="请输入仲裁结果" />
        </el-form-item>
        <el-form-item label="处理结果" prop="ar_status">
          <el-radio-group v-model="judgeForm.ar_status">
            <el-radio :label="3">认定归还失主</el-radio>
            <el-radio :label="4">驳回申请</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确认处理</el-button>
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

// 状态转换函数
const getStatusText = (status) => {
  switch (status) {
    case 2: return '待处理';
    case 3: return '已处理';
    case 4: return '已驳回';
    default: return '未知';
  }
};

const getStatusTagType = (status) => {
  switch (status) {
    case 2: return 'warning';
    case 3: return 'success';
    case 4: return 'danger';
    default: return 'info';
  }
};

// 响应式数据
const tableData = ref([]);
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

const dialogVisible = ref(false);
const judgeFormRef = ref(null);
const judgeForm = reactive({
  id: null,
  ar_claimid: '',
  ar_reason: '',
  ar_result: '',
  ar_status: 3,
  username: '',
  dihca_reason: ''
});

const claimApplyOptions = ref([]);

const rules = {
  ar_claimid: [
    { required: true, message: '请选择关联认领申请', trigger: 'change' }
  ],
  ar_result: [
    { required: true, message: '请输入仲裁结果', trigger: 'blur' }
  ],
  ar_status: [
    { required: true, message: '请选择处理结果', trigger: 'change' }
  ]
};

// 初始化数据
onMounted(() => {
  fetchData();
  fetchClaimApplyOptions();
});

// 获取仲裁申请数据
const fetchData = async () => {
  try {
    const res = await request('/arbitration/index', {
      ar_status: 2, // 只获取待处理的仲裁申请
      limit: pagination.size,
      pg: pagination.current
    }, 'get');
    
    tableData.value = res.data;
    pagination.total = res.total || 0;
  } catch (error) {
    console.error('获取数据失败:', error);
    ElMessage.error('获取数据失败');
  }
};

// 获取认领申请选项
const fetchClaimApplyOptions = async () => {
  try {
    const res = await request('/claimapply/index', {
      limit: 999
    }, 'get');
    
    claimApplyOptions.value = res.data;
  } catch (error) {
    console.error('获取认领申请选项失败:', error);
    ElMessage.error('获取认领申请选项失败');
  }
};

// 分页处理
const handleSizeChange = (val) => {
  pagination.size = val;
  fetchData();
};

const handleCurrentChange = (val) => {
  pagination.current = val;
  fetchData();
};

// 处理仲裁
const handleJudge = (row) => {
  Object.assign(judgeForm, {
    id: row.id,
    ar_claimid: row.ar_claimid || '',
    ar_reason: row.ar_reason,
    ar_result: '',
    ar_status: 3,
    username: row.username,
    dihca_reason: row.dihca_reason
  });
  dialogVisible.value = true;
};

// 查看详情
const handleView = (row) => {
  Object.assign(judgeForm, {
    id: row.id,
    ar_claimid: row.ar_claimid || '',
    ar_reason: row.ar_reason,
    ar_result: row.ar_result,
    ar_status: row.ar_status,
    username: row.username,
    dihca_reason: row.dihca_reason
  });
  
  ElMessageBox.alert(`
    <div><strong>申请人：</strong>${row.username}</div>
    <div><strong>认领理由：</strong>${row.dihca_reason}</div>
    <div><strong>仲裁理由：</strong>${row.ar_reason}</div>
    <div><strong>仲裁结果：</strong>${row.ar_result}</div>
    <div><strong>状态：</strong>${getStatusText(row.ar_status)}</div>
    <div><strong>申请时间：</strong>${row.cd}</div>
  `, '仲裁详情', {
    dangerouslyUseHTMLString: true,
    confirmButtonText: '确定'
  });
};

// 提交表单
const submitForm = async () => {
  if (!judgeFormRef.value) return;
  
  try {
    await judgeFormRef.value.validate();
    
    const res = await request('/arbitration/update', {
      id: judgeForm.id,
      ar_claimid: judgeForm.ar_claimid,
      ar_result: judgeForm.ar_result,
      ar_status: judgeForm.ar_status
    }, 'put');
    
    ElMessage.success('处理成功');
    dialogVisible.value = false;
    fetchData(); // 刷新数据
  } catch (error) {
    console.error('处理失败:', error);
    ElMessage.error('处理失败');
  }
};

// 重置表单
const resetForm = () => {
  Object.assign(judgeForm, {
    id: null,
    ar_claimid: '',
    ar_reason: '',
    ar_result: '',
    ar_status: 3,
    username: '',
    dihca_reason: ''
  });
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
.judge-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.judge-dialog :deep(.el-dialog__body) {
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