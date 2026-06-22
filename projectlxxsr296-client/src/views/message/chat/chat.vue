<template>
  <div class="chat-container">
    <!-- 顶部用户信息 -->
    <div class="chat-header">
      <div class="user-info">
        <img 
          :src="targetUser.useravatar || 'https://cdn-icons-png.flaticon.com/512/149/149071.png'" 
          alt="头像" 
          class="avatar"
        />
        <div class="user-details">
          <h3>{{ targetUser.username || '未知用户' }}</h3>
          <p>在线</p>
        </div>
      </div>
    </div>

    <!-- 消息区域 -->
    <div class="messages-container" ref="messagesContainer">
      <div 
        v-for="msg in messages" 
        :key="msg.id" 
        class="message-bubble"
        :class="{ 'sent': msg.userid == userInfo.id, 'received': msg.userid != userInfo.id }"
      >
        <!-- 用户头像（仅接收消息显示） -->
        <img 
          v-if="msg.userid != userInfo.id"
          :src="msg.useravatar || 'https://cdn-icons-png.flaticon.com/512/149/149071.png'" 
          alt="头像" 
          class="msg-avatar"
        />
        
        <div class="msg-content">
          <!-- 文本内容 -->
          <div class="text-content" v-if="msg.pm_content">
            {{ msg.pm_content }}
          </div>

          <!-- 图片预览 -->
          <div class="image-preview" v-if="msg.pm_imgs && msg.pm_imgs.length">
            <img 
              v-for="(img, index) in msg.pm_imgs" 
              :key="index" 
              :src="img.url" 
              @click="openImage(img.url)"
              class="preview-img"
            />
          </div>

          <!-- 附件预览 -->
          <div class="attachment-preview" v-if="msg.attachments && msg.attachments.length">
            <div 
              v-for="(file, index) in msg.attachments" 
              :key="index" 
              class="attachment-item"
              @click="downloadFile(file.url)"
            >
              <img 
                src="https://cdn-icons-png.flaticon.com/512/3917/3917086.png" 
                alt="文件图标" 
                class="file-icon"
              />
              <span class="filename">{{ file.name }}</span>
              <span class="filesize">{{ file.size }}</span>
            </div>
          </div>

          <!-- 时间戳 -->
          <div class="timestamp">{{ msg.cd }}</div>
        </div>
      </div>
    </div>

    <!-- 输入区域 -->
    <div class="input-area">
      <UploadManyImg v-model:imageUrl="newMessage.pm_imgs" />
      
      <div class="input-controls">
        <el-input
          v-model="newMessage.pm_content"
          placeholder="输入消息..."
          type="textarea"
          :rows="2"
          @keyup.enter.exact.prevent="sendMessage"
        />
        <div class="action-buttons">
          <UploadFile 
            v-model:fileUrl="attachmentFiles" 
            @change="handleFileUpload"
          />
          <el-button 
            type="primary" 
            @click="sendMessage"
            :disabled="!canSend"
          >
            发送
          </el-button>
        </div>
      </div>
    </div>

    <!-- 图片预览遮罩 -->
    <div 
      v-if="previewImage" 
      class="image-overlay" 
      @click="closeImagePreview"
    >
      <img :src="previewImage" class="full-image" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { 
  ref, 
  reactive, 
  onMounted, 
  nextTick,
  computed
} from 'vue';

import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from 'element-plus'

const router = useRouter();
const route = useRoute();
const globalStore = GlobalStore();

const userInfo = globalStore.userInfo;

// 路由参数
const target_userid = route.query.target_userid;

// 目标用户信息
const targetUser = ref({
  username: '',
  useravatar: ''
});

// 消息列表
const messages = ref([]);

// 新消息对象
const newMessage = reactive({
  pm_receiverid: target_userid,
  pm_itemid: null, // 暂时不关联物品
  pm_itemtype: 2, // 默认失物类型
  pm_content: '',
  pm_imgs: [],
  pm_readstatus: 1 // 未读
});

// 附件相关
const attachmentFiles = ref([]);
let pendingAttachments = []; // 临时存储待上传的附件

// 图片预览
const previewImage = ref('');

// DOM引用
const messagesContainer = ref(null);

// 计算属性：是否可以发送消息
const canSend = computed(() => {
  return newMessage.pm_content || 
         (newMessage.pm_imgs && newMessage.pm_imgs.length > 0) ||
         attachmentFiles.value.length > 0;
});

// 获取目标用户信息（简化处理，实际应通过接口）
const fetchTargetUserInfo = async () => {
  if (!target_userid) return;
  
  try {
    const res = await request('/sysuser/show', { id: target_userid });
    targetUser.value = res;
  } catch (error) {
    console.error('获取用户信息失败:', error);
    targetUser.value = {
      username: '用户' + target_userid,
      useravatar: ''
    };
  }
};

// 获取聊天记录
const fetchMessages = async () => {
  if (!target_userid) return;

  try {
    const res = await request('/privatemessage/index', {
      pm_receiverid: target_userid,
      pm_itemtype: 2 // 失物类型
    }, 'get');

    messages.value = res.data || [];

    // 获取每条消息的附件
    for (let msg of messages.value) {
      try {
        const attachRes = await request('/chatattachment/index', {
          ca_messageid: msg.id,
          ca_messagetype: 2
        }, 'get');
        msg.attachments = attachRes.data || [];
      } catch (err) {
        msg.attachments = [];
      }
    }

    // 标记已读
    const unreadMsgs = messages.value.filter(m => m.pm_readstatus == 1 && m.userid != userInfo.id);
    for (let msg of unreadMsgs) {
      await request(`/privatemessage/update?id=${msg.id}`, {
        pm_readstatus: 2
      }, 'put');
    }

    // 滚动到底部
    await nextTick();
    scrollToBottom();
  } catch (error) {
    console.error('获取消息失败:', error);
    messages.value = [];
  }
};

// 发送消息
const sendMessage = async () => {
  if (!canSend.value) return;

  try {
    // 创建消息
    const msgData = {
      pm_receiverid: parseInt(target_userid),
      pm_itemid: newMessage.pm_itemid,
      pm_itemtype: newMessage.pm_itemtype,
      pm_content: newMessage.pm_content,
      pm_imgs: newMessage.pm_imgs,
      pm_readstatus: 1
    };

    const msgRes = await request('/privatemessage/store', msgData, 'post');
    
    // 添加到消息列表
    messages.value.push({
      ...msgRes,
      attachments: []
    });

    // 清空输入
    newMessage.pm_content = '';
    newMessage.pm_imgs = [];
    attachmentFiles.value = [];
    pendingAttachments = [];

    // 如果有附件，上传附件
    if (pendingAttachments.length > 0) {
      for (let file of pendingAttachments) {
        const attachData = {
          ca_messageid: msgRes.id,
          ca_messagetype: 2,
          ca_fileurl: [{ name: file.name, url: file.url }],
          ca_filetype: file.type,
          ca_filename: file.name,
          ca_filesize: file.size
        };
        const attachRes = await request('/chatattachment/store', attachData, 'post');
        // 更新消息附件
        const msgIndex = messages.value.findIndex(m => m.id == msgRes.id);
        if (msgIndex != -1) {
          messages.value[msgIndex].attachments.push({
            name: file.name,
            url: file.url,
            size: file.size
          });
        }
      }
    }

    // 滚动到底部
    await nextTick();
    scrollToBottom();
  } catch (error) {
    ElMessage.error('发送消息失败');
    console.error('发送消息失败:', error);
  }
};

// 处理文件上传
const handleFileUpload = async () => {
  if (!attachmentFiles.value.length) return;

  const newFile = attachmentFiles.value[attachmentFiles.value.length - 1];
  pendingAttachments.push({
    name: newFile.name,
    url: newFile.url,
    type: newFile.type || 'unknown',
    size: newFile.size || '0 B'
  });
};

// 滚动到底部
const scrollToBottom = () => {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight;
  }
};

// 打开图片预览
const openImage = (url) => {
  previewImage.value = url;
};

// 关闭图片预览
const closeImagePreview = () => {
  previewImage.value = '';
};

// 下载文件
const downloadFile = (url) => {
  const a = document.createElement('a');
  a.href = url;
  a.download = '';
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
};

onMounted(async () => {
  if (!target_userid) {
    ElMessage.warning('缺少目标用户ID');
    router.push({ path: '/message' });
    return;
  }

  await fetchTargetUserInfo();
  await fetchMessages();
});
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  max-width: 800px;
  margin: 0 auto;
  background: #f5f7fa;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

/* 顶部用户信息 */
.chat-header {
  background: white;
  padding: 16px 20px;
  border-bottom: 1px solid #eaeef5;
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #409eff;
}

.user-details h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.user-details p {
  margin: 4px 0 0;
  font-size: 12px;
  color: #67c23a;
}

/* 消息区域 */
.messages-container {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background: url('https://cdn-icons-png.flaticon.com/512/1029/1029243.png') center/200px repeat;
}

.message-bubble {
  display: flex;
  margin-bottom: 16px;
  max-width: 80%;
}

.message-bubble.received {
  flex-direction: row;
}

.message-bubble.sent {
  flex-direction: row-reverse;
  margin-left: auto;
}

.msg-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  margin-right: 12px;
}

.message-bubble.sent .msg-avatar {
  margin-right: 0;
  margin-left: 12px;
}

.msg-content {
  max-width: 100%;
}

.text-content {
  background: white;
  padding: 12px 16px;
  border-radius: 18px;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
  box-shadow: 0 1px 2px rgba(0,0,0,0.1);
}

.message-bubble.sent .text-content {
  background: #409eff;
  color: white;
  border-bottom-right-radius: 4px;
}

.message-bubble.received .text-content {
  border-bottom-left-radius: 4px;
}

/* 图片预览 */
.image-preview {
  display: flex;
  gap: 8px;
  margin-top: 8px;
  flex-wrap: wrap;
}

.preview-img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid #ebeef5;
  transition: transform 0.2s;
}

.preview-img:hover {
  transform: scale(1.05);
}

/* 附件预览 */
.attachment-preview {
  margin-top: 8px;
}

.attachment-item {
  display: flex;
  align-items: center;
  padding: 8px 12px;
  background: white;
  border-radius: 8px;
  cursor: pointer;
  border: 1px solid #ebeef5;
  transition: all 0.2s;
  max-width: 300px;
}

.attachment-item:hover {
  background: #f5f7fa;
  border-color: #409eff;
}

.file-icon {
  width: 24px;
  height: 24px;
  margin-right: 10px;
}

.filename {
  flex: 1;
  font-size: 13px;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.filesize {
  font-size: 11px;
  color: #909399;
  margin-left: 8px;
}

/* 时间戳 */
.timestamp {
  font-size: 10px;
  color: #909399;
  margin-top: 4px;
  text-align: right;
}

.message-bubble.received .timestamp {
  text-align: left;
}

/* 输入区域 */
.input-area {
  background: white;
  padding: 16px;
  border-top: 1px solid #eaeef5;
}

.input-controls {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.action-buttons {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 图片预览遮罩 */
.image-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.9);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.full-image {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
  border-radius: 8px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .chat-container {
    height: 100vh;
    border-radius: 0;
    margin: 0;
  }
  
  .message-bubble {
    max-width: 90%;
  }
}
</style>