<template>
  <div class="feedback-container">
    <div class="form-section">
      <h2 class="section-title">提交反馈</h2>
      <el-form
        ref="feedbackFormRef"
        :model="feedbackForm"
        label-width="100px"
        class="feedback-form"
        :rules="rules"
      >
        <el-form-item label="反馈内容" prop="fb_content">
          <el-input
            v-model="feedbackForm.fb_content"
            type="textarea"
            :rows="4"
            placeholder="请输入您的宝贵意见或问题..."
          />
        </el-form-item>
        <el-form-item label="联系方式" prop="fb_contact">
          <el-input
            v-model="feedbackForm.fb_contact"
            placeholder="请输入邮箱或手机号，便于我们联系您"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            @click="submitFeedback"
            :loading="submitting"
            class="submit-btn"
          >
            提交反馈
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="history-section">
      <h2 class="section-title">我的反馈记录</h2>
      <div v-if="feedbackList.length == 0" class="empty-state">
        <img
          src="https://cdn-icons-png.flaticon.com/512/3096/3096673.png"
          alt="无反馈"
          class="empty-icon"
        />
        <p>暂无反馈记录</p>
      </div>
      <div v-else class="feedback-list">
        <div
          v-for="item in feedbackList"
          :key="item.id"
          class="feedback-item"
        >
          <div class="feedback-header">
            <span class="status-badge" :class="getStatusClass(item.fb_status)">
              {{ getStatusText(item.fb_status) }}
            </span>
            <span class="time">{{ item.cd }}</span>
          </div>
          <div class="feedback-content">
            {{ item.fb_content }}
          </div>
          <div v-if="item.fb_reply" class="feedback-reply">
            <div class="reply-header">管理员回复：</div>
            <div class="reply-content">{{ item.fb_reply }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  ref,
  reactive,
  onMounted,
} from 'vue';

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 表单数据
const feedbackForm = reactive({
  fb_content: '',
  fb_contact: '',
  fb_status: 2, // 默认未处理
  fb_reply: '' // 提交时为空
});

// 表单验证规则
const rules = {
  fb_content: [
    { required: true, message: '请输入反馈内容', trigger: 'blur' }
  ],
  fb_contact: [
    { required: true, message: '请输入联系方式', trigger: 'blur' }
  ]
};

const feedbackFormRef = ref(null);
const submitting = ref(false);
const feedbackList = ref([]);

// 获取状态文本
const getStatusText = (status) => {
  return status == 2 ? '未处理' : '已处理';
};

// 获取状态样式类
const getStatusClass = (status) => {
  return status == 2 ? 'status-unhandled' : 'status-handled';
};

// 提交反馈
const submitFeedback = async () => {
  if (!feedbackFormRef.value) return;
  
  await feedbackFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true;
      try {
        // 设置用户ID
        const dataToSubmit = {
          ...feedbackForm,
          userid: userInfo.id
        };
        
        const res = await request('/feedback/store', dataToSubmit, 'post');
        ElMessage.success('反馈已提交');
        
        // 重置表单
        feedbackForm.fb_content = '';
        feedbackForm.fb_contact = '';
        
        // 刷新列表
        await loadFeedbackList();
      } catch (error) {
        ElMessage.error('提交失败，请稍后重试');
      } finally {
        submitting.value = false;
      }
    }
  });
};

// 加载反馈列表
const loadFeedbackList = async () => {
  const res = await request('/feedback/index', {
    userid: userInfo.id
  }, 'get');
  feedbackList.value = res.data;
};

onMounted(async () => {
  await loadFeedbackList();
});
</script>

<style scoped>
.feedback-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 24px;
  padding-bottom: 12px;
  border-bottom: 2px solid #f0f0f0;
}

.form-section {
  margin-bottom: 40px;
}

.feedback-form {
  padding: 0 20px;
}

.submit-btn {
  width: 120px;
  height: 40px;
  border-radius: 20px;
  font-weight: 500;
}

.history-section {
  margin-top: 40px;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
}

.empty-icon {
  width: 80px;
  height: 80px;
  margin-bottom: 16px;
  opacity: 0.6;
}

.empty-state p {
  color: #666;
  font-size: 16px;
}

.feedback-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feedback-item {
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  background: #fafafa;
  transition: all 0.3s ease;
}

.feedback-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  text-transform: uppercase;
}

.status-unhandled {
  background: #fff7e6;
  color: #fa8c16;
  border: 1px solid #ffd591;
}

.status-handled {
  background: #f6ffed;
  color: #52c41a;
  border: 1px solid #b7eb8f;
}

.time {
  color: #888;
  font-size: 12px;
}

.feedback-content {
  color: #333;
  line-height: 1.6;
  margin-bottom: 12px;
  word-break: break-word;
}

.feedback-reply {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px dashed #d9d9d9;
}

.reply-header {
  font-weight: 600;
  color: #1890ff;
  margin-bottom: 4px;
  font-size: 14px;
}

.reply-content {
  color: #555;
  line-height: 1.5;
  word-break: break-word;
}

/* 长文本隐藏 - 超过3行 */
.feedback-content,
.reply-content {
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 详情页不需要隐藏，但这里都是列表项，所以应用隐藏 */
</style>