<template>
  <div class="main-page">
    <div class="user-card">
      <div class="avatar-section">
        <div class="avatar-wrapper">
          <UploadImg v-model:imageUrl="msgForm.avatar" :uploadStyle="{ width: '100px', height: '100px' }" />
        </div>
        <h3>{{ msgForm.user_name || '用户' }}</h3>
        <p class="subtitle">校园失物招领平台 · 个人信息</p>
      </div>

      <el-form
        ref="userFormRef"
        :model="msgForm"
        :rules="rules"
        label-position="left"
        label-width="80px"
        class="user-form"
      >
        <el-form-item label="用户名" prop="user_name">
          <el-input v-model="msgForm.user_name" placeholder="请输入您的用户名" />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="msgForm.phone" placeholder="请输入您的手机号" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="msgForm.email" placeholder="请输入您的邮箱地址" />
        </el-form-item>

        <el-form-item label="性别" prop="sex">
          <el-radio-group v-model="msgForm.sex">
            <el-radio
              v-for="item in sexOptions"
              :key="item.value"
              :label="item.value"
              border
            >
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitUserInfo" class="submit-btn">
            保存信息
          </el-button>
        </el-form-item>
      </el-form>

      <div class="password-section">
        <h4>修改密码</h4>
        <el-form
          ref="passwordFormRef"
          :model="passwordForm"
          :rules="rules"
          label-position="left"
          label-width="100px"
          class="password-form"
        >
          <el-form-item label="新密码" prop="password">
            <el-input
              v-model="passwordForm.password"
              type="password"
              placeholder="请输入新密码"
              show-password
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="passwordForm.confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
              show-password
            />
          </el-form-item>

          <el-form-item>
            <el-button type="danger" @click="submitPassword" class="submit-btn">
              修改密码
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from "vue";
import { request } from "@/http/index";
import { GlobalStore } from "@/stores";
import { ElMessage } from "element-plus";

const globalStore = GlobalStore();
const userFormRef = ref();
const passwordFormRef = ref();

/**
头像上传全局组件无需引入直接使用：<UploadImg  v-model:imageUrl="字段名称" />
*/

const userInfo = globalStore.userInfo;

// 密码修改表单
const passwordForm = reactive({
  password: "",
  confirmPassword: "",
  userId: userInfo.id,
  id: userInfo.id,
});

// 用户信息表单
const msgForm = reactive({
  user_name: userInfo.user_name,
  phone: userInfo.phone,
  email: userInfo.email,
  avatar: userInfo.avatar,
  sex: userInfo.sex, // 性别字段：1-男，2-女
  id: globalStore.userInfo.id,
});

// 性别选项
const sexOptions = [
  { label: "男", value: 1 },
  { label: "女", value: 2 },
];

// 密码确认验证函数
const validatePassword = (rule, value, callback) => {
  if (value != passwordForm.password) {
    callback(new Error("两次输入密码不一致"));
  } else {
    callback();
  }
};

// 表单验证规则 - 必须包含完整的验证规则
const rules = {
  user_name: [
    { required: true, message: "请输入用户名", trigger: "blur" },
    { min: 2, max: 20, message: "用户名长度在 2 到 20 个字符", trigger: "blur" },
  ],
  phone: [
    { required: true, message: "请输入手机号", trigger: "blur" },
    { pattern: /^1[3-9]\d{9}$/, message: "请输入正确的手机号码", trigger: "blur" },
  ],
  email: [
    { required: true, message: "请输入邮箱", trigger: "blur" },
    { type: "email", message: "请输入正确的邮箱地址", trigger: "blur" },
  ],
  sex: [{ required: true, message: "请选择性别", trigger: "change" }],
  password: [
    { required: true, message: "请输入密码", trigger: "blur" },
    { min: 6, max: 20, message: "密码长度在 6 到 20 个字符", trigger: "blur" },
  ],
  confirmPassword: [
    { required: true, message: "请确认密码", trigger: "blur" },
    { validator: validatePassword, trigger: "blur" },
  ],
};

// 提交用户信息
const submitUserInfo = () => {
  userFormRef.value.validate((valid) => {
    if (valid) {
      doUpdateUser();
    }
  });
};

// 提交密码修改
const submitPassword = () => {
  passwordFormRef.value.validate((valid) => {
    if (valid) {
      sure();
    }
  });
};

// 固定代码无需修改
const sure = () => {
  if (passwordForm.password != passwordForm.confirmPassword) {
    ElMessage({ message: "两次密码不一致", type: "warning" });
  } else {
    request("/user/updatepassword?id=" + passwordForm.id, passwordForm, "put").then(
      (res) => {
        ElMessage({ message: "密码修改成功", type: "success" });
        // 清空密码表单
        passwordForm.password = "";
        passwordForm.confirmPassword = "";
      }
    );
  }
};

// 固定代码无需修改
const doUpdateUser = () => {
  request("/user/update?id=" + msgForm.id, msgForm, "put").then((res) => {
    globalStore.setUserInfo(msgForm);
    ElMessage({ message: "更新成功", type: "success" });
    window.location.reload();
  });
};
</script>

<style scoped>
.main-page {
  display: flex;
  justify-content: center;
  padding: 40px 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf9 100%);
  min-height: 100vh;
}

.user-card {
  width: 100%;
  max-width: 600px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  padding: 32px;
}

.avatar-section {
  text-align: center;
  margin-bottom: 32px;
}

.avatar-wrapper {
  display: inline-block;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid #409eff;
  margin-bottom: 16px;
  background: #f0f5ff;
}

.avatar-wrapper :deep(img) {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-section h3 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px;
}

.subtitle {
  color: #666;
  font-size: 14px;
  margin: 0;
}

.user-form,
.password-form {
  margin-top: 20px;
}

.user-form .el-form-item,
.password-form .el-form-item {
  margin-bottom: 24px;
}

.el-form-item__label {
  font-weight: 600;
  color: #444;
}

.submit-btn {
  width: 100%;
  padding: 12px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 8px;
}

.password-section {
  margin-top: 40px;
  padding-top: 30px;
  border-top: 1px dashed #e0e0e0;
}

.password-section h4 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 20px;
  text-align: center;
}

:deep(.el-radio__input.is-checked + .el-radio__label) {
  color: #409eff;
}

:deep(.el-radio.is-bordered) {
  margin-right: 16px;
  padding: 8px 16px;
  border-radius: 6px;
}

:deep(.el-radio.is-bordered.is-checked) {
  border-color: #409eff;
}

@media (max-width: 600px) {
  .user-card {
    padding: 24px 16px;
  }

  .avatar-wrapper {
    width: 80px;
    height: 80px;
  }

  .avatar-section h3 {
    font-size: 20px;
  }
}
</style>