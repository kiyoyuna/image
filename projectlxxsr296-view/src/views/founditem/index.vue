<template>
  <div class="page-container">
    <!-- 筛选区 -->
    <div class="search-area">
      <el-form :model="searchForm" label-width="80px" class="custom-form">
        <el-row :gutter="24">
          <el-col :span="6">
            <el-form-item label="物品名称">
              <el-input v-model="searchForm.kyufi_title" placeholder="请输入物品名称" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="拾获地点">
              <el-input v-model="searchForm.fi_foundplace" placeholder="请输入拾获地点" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="状态">
              <el-select v-model="searchForm.fi_status" placeholder="请选择状态" clearable>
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
      <el-button type="primary" class="add-btn" @click="handleAdd">新增招领信息</el-button>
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
        <el-table-column prop="kyufi_title" label="物品名称" min-width="150" />
        <el-table-column prop="xfcic_name" label="物品分类" min-width="100" />
        <el-table-column prop="fi_foundplace" label="拾获地点" min-width="150" />
        <el-table-column prop="fi_foundtime" label="拾获时间" width="160" />
        <el-table-column prop="fi_color" label="颜色特征" min-width="100" />
        <el-table-column prop="fi_brand" label="品牌特征" min-width="100" />
        <el-table-column prop="fi_status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.fi_status)">
              {{ getStatusText(row.fi_status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="fi_aiextracted" label="AI提取状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.fi_aiextracted == 2 ? 'success' : 'info'">
              {{ row.fi_aiextracted == 2 ? '是' : '否' }}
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

    <!-- 招领信息表单 Dialog -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="800px"
      class="found-item-dialog"
      @close="resetForm"
    >
      <el-form :model="foundItemForm" :rules="rules" ref="foundItemFormRef" label-width="100px" class="dialog-form">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="物品名称" prop="kyufi_title">
              <el-input v-model="foundItemForm.kyufi_title" placeholder="请输入物品名称" :disabled="isViewMode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="物品分类" prop="fi_categoryid">
              <el-select v-model="foundItemForm.fi_categoryid" placeholder="请选择物品分类" :disabled="isViewMode" style="width: 100%">
                <el-option 
                  v-for="item in categoryOptions" 
                  :key="item.id" 
                  :label="item.xfcic_name" 
                  :value="item.id" 
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="拾获地点" prop="fi_foundplace">
              <el-input v-model="foundItemForm.fi_foundplace" placeholder="请输入拾获地点" :disabled="isViewMode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="拾获时间" prop="fi_foundtime">
              <el-input v-model="foundItemForm.fi_foundtime" placeholder="请输入拾获时间" :disabled="isViewMode" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="颜色特征" prop="fi_color">
              <el-input v-model="foundItemForm.fi_color" placeholder="请输入颜色特征" :disabled="isViewMode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌特征" prop="fi_brand">
              <el-input v-model="foundItemForm.fi_brand" placeholder="请输入品牌特征" :disabled="isViewMode" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系方式" prop="fi_contact">
              <el-input v-model="foundItemForm.fi_contact" placeholder="请输入联系方式" :disabled="isViewMode" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="fi_status">
              <el-select v-model="foundItemForm.fi_status" placeholder="请选择状态" :disabled="isViewMode" style="width: 100%" v-if="!isViewMode">
                <el-option label="待审核" :value="2" />
                <el-option label="已发布" :value="3" />
                <el-option label="已认领" :value="4" />
                <el-option label="已关闭" :value="5" />
              </el-select>
              <el-tag v-else :type="getStatusTagType(foundItemForm.fi_status)">
                {{ getStatusText(foundItemForm.fi_status) }}
              </el-tag>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="AI提取状态" prop="fi_aiextracted">
              <el-select v-model="foundItemForm.fi_aiextracted" placeholder="请选择AI提取状态" :disabled="isViewMode" style="width: 100%" v-if="!isViewMode">
                <el-option label="否" :value="1" />
                <el-option label="是" :value="2" />
              </el-select>
              <el-tag v-else :type="foundItemForm.fi_aiextracted == 2 ? 'success' : 'info'">
                {{ foundItemForm.fi_aiextracted == 2 ? '是' : '否' }}
              </el-tag>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="物品图片" prop="fi_cover">
              <UploadImg v-model:imageUrl="foundItemForm.fi_cover" v-if="!isViewMode" />
              <el-image v-else :src="foundItemForm.fi_cover" fit="cover" style="width: 100px; height: 100px;" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="特殊标记" prop="fi_mark">
          <el-input 
            v-model="foundItemForm.fi_mark" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入特殊标记" 
            :disabled="isViewMode" 
          />
        </el-form-item>
        
        <el-form-item label="物品图集" prop="fi_imgs">
          <UploadManyImg v-model:imageUrl="foundItemForm.fi_imgs" v-if="!isViewMode" />
          <div v-else class="image-preview">
            <el-image 
              v-for="(img, index) in foundItemForm.fi_imgs" 
              :key="index" 
              :src="img.url" 
              fit="cover" 
              style="width: 100px; height: 100px; margin-right: 10px;" 
            />
          </div>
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

// 搜索表单
const searchForm = reactive({
  kyufi_title: '',
  fi_foundplace: '',
  fi_status: ''
});

// 分页信息
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
});

// 表格数据
const tableData = ref([]);

// 类别选项
const categoryOptions = ref([]);

// 对话框控制
const dialogVisible = ref(false);
const dialogTitle = ref('');
const isViewMode = ref(false);

// 招领信息表单
const foundItemForm = reactive({
  kyufi_title: '',
  fi_categoryid: null,
  fi_cover: '',
  fi_imgs: [],
  fi_color: '',
  fi_brand: '',
  fi_mark: '',
  fi_foundplace: '',
  fi_foundtime: '',
  fi_contact: '',
  fi_status: 2,
  fi_aiextracted: 1,
  xfcic_name: ''
});

// 表单验证规则
const rules = {
  kyufi_title: [{ required: true, message: '请输入物品名称', trigger: 'blur' }],
  fi_categoryid: [{ required: true, message: '请选择物品分类', trigger: 'change' }],
  fi_cover: [{ required: true, message: '请上传物品图片', trigger: 'blur' }],
  fi_color: [{ required: true, message: '请输入颜色特征', trigger: 'blur' }],
  fi_brand: [{ required: true, message: '请输入品牌特征', trigger: 'blur' }],
  fi_foundplace: [{ required: true, message: '请输入拾获地点', trigger: 'blur' }],
  fi_foundtime: [{ required: true, message: '请输入拾获时间', trigger: 'blur' }],
  fi_contact: [{ required: true, message: '请输入联系方式', trigger: 'blur' }],
  fi_status: [{ required: true, message: '请选择状态', trigger: 'change' }]
};

// 表单引用
const foundItemFormRef = ref();

// 获取招领信息列表
const getFoundItemList = async () => {
  const params = {
    limit: pagination.size,
    pg: pagination.current
  };
  
  // 添加搜索条件
  if (searchForm.kyufi_title) params.kyufi_title = searchForm.kyufi_title;
  if (searchForm.fi_foundplace) params.fi_foundplace = searchForm.fi_foundplace;
  if (searchForm.fi_status != '') params.fi_status = searchForm.fi_status;

  const res = await request('/founditem/index', params, 'get');
  tableData.value = res.data;
  pagination.total = res.total;
};

// 获取类别选项
const getCategoryOptions = async () => {
  const res = await request('/itemcategory/index', { limit: 999 }, 'get');
  categoryOptions.value = res.data;
};

// 搜索
const handleSearch = () => {
  pagination.current = 1;
  getFoundItemList();
};

// 重置搜索
const resetSearch = () => {
  searchForm.kyufi_title = '';
  searchForm.fi_foundplace = '';
  searchForm.fi_status = '';
  pagination.current = 1;
  getFoundItemList();
};

// 分页大小改变
const handleSizeChange = (val) => {
  pagination.size = val;
  pagination.current = 1;
  getFoundItemList();
};

// 当前页改变
const handleCurrentChange = (val) => {
  pagination.current = val;
  getFoundItemList();
};

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增招领信息';
  isViewMode.value = false;
  Object.assign(foundItemForm, {
    kyufi_title: '',
    fi_categoryid: null,
    fi_cover: '',
    fi_imgs: [],
    fi_color: '',
    fi_brand: '',
    fi_mark: '',
    fi_foundplace: '',
    fi_foundtime: '',
    fi_contact: '',
    fi_status: 2,
    fi_aiextracted: 1,
    xfcic_name: ''
  });
  dialogVisible.value = true;
};

// 编辑
const handleEdit = (row) => {
  dialogTitle.value = '编辑招领信息';
  isViewMode.value = false;
  Object.assign(foundItemForm, { ...row });
  dialogVisible.value = true;
};

// 查看
const handleView = (row) => {
  dialogTitle.value = '查看招领信息';
  isViewMode.value = true;
  Object.assign(foundItemForm, { ...row });
  dialogVisible.value = true;
};

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除招领信息 "${row.kyufi_title}" 吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await request('/founditem/destroy', { id: row.id }, 'delete');
    ElMessage.success('删除成功');
    getFoundItemList();
  } catch (error) {
    console.log('取消删除');
  }
};

// 提交表单
const submitForm = async () => {
  try {
    await foundItemFormRef.value.validate();
    
    if (dialogTitle.value == '新增招领信息') {
      await request('/founditem/store', foundItemForm, 'post');
    } else {
      await request('/founditem/update', { ...foundItemForm, id: foundItemForm.id }, 'put');
    }
    
    ElMessage.success('操作成功');
    dialogVisible.value = false;
    getFoundItemList();
  } catch (error) {
    console.error('表单验证失败或提交错误:', error);
  }
};

// 重置表单
const resetForm = () => {
  foundItemFormRef.value.clearValidate();
};

// 获取状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case 2:
      return 'warning';
    case 3:
      return 'success';
    case 4:
      return 'info';
    case 5:
      return 'danger';
    default:
      return 'info';
  }
};

// 获取状态文本
const getStatusText = (status) => {
  switch (status) {
    case 2:
      return '待审核';
    case 3:
      return '已发布';
    case 4:
      return '已认领';
    case 5:
      return '已关闭';
    default:
      return '未知';
  }
};

// 初始化数据
onMounted(() => {
  getFoundItemList();
  getCategoryOptions();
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
.found-item-dialog :deep(.el-dialog__header) {
  padding: 24px 24px 0;
}

.found-item-dialog :deep(.el-dialog__body) {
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

.image-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
</style>