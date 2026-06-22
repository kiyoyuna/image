<template>
  <div class="login-page">
    <!-- 左侧区域：品牌展示 -->
    <div class="left-panel">
      <div class="left-content">
        <h1 class="platform-title">基于AI图像识别的校园失物招领平台</h1>
        <p class="slogan">让遗失，重回温暖</p>
      </div>
      
      <!-- 校园记忆碎片装饰 -->
      <div class="memory-fragments">
        <div class="fragment fragment-key"></div>
        <div class="fragment fragment-glasses"></div>
        <div class="fragment fragment-cup"></div>
        <div class="fragment fragment-book"></div>
      </div>
    </div>

    <!-- 右侧区域：登录注册表单 -->
    <div class="right-panel">
      <div class="form-card">
        <!-- 标签页切换器 -->
        <div class="tab-switcher">
          <button 
            :class="{ active: currentTab == 'login' }"
            @click="currentTab = 'login'"
          >
            登录
          </button>
          <button 
            :class="{ active: currentTab == 'register' }"
            @click="currentTab = 'register'"
          >
            注册
          </button>
          <div class="tab-indicator" :class="currentTab"></div>
        </div>

        <!-- 表单内容区域 -->
        <div class="form-container">
          <!-- 登录表单 -->
          <div 
            v-show="currentTab == 'login'" 
            class="form-section login-section"
          >
            <el-form 
              ref="loginFormRef" 
              :model="loginForm" 
              :rules="loginRules" 
              label-position="top"
            >
              <el-form-item label="手机号" prop="phone">
                <el-input 
                  v-model="loginForm.phone" 
                  placeholder="请输入手机号"
                  prefix-icon="Phone"
                />
              </el-form-item>
              
              <el-form-item label="密码" prop="password">
                <el-input 
                  v-model="loginForm.password" 
                  type="password"
                  placeholder="请输入密码"
                  prefix-icon="Lock"
                />
              </el-form-item>
              
              <el-form-item>
                <el-button 
                  type="primary" 
                  class="submit-btn"
                  @click="handleLogin"
                >
                  登录
                </el-button>
              </el-form-item>
            </el-form>
            
            <div class="switch-hint">
              没有账号？
              <span class="link-btn" @click="currentTab = 'register'">快速注册</span>
            </div>
          </div>

          <!-- 注册表单 -->
          <div 
            v-show="currentTab == 'register'" 
            class="form-section register-section"
          >
            <el-form 
              ref="registerFormRef" 
              :model="registerForm" 
              :rules="registerRules" 
              label-position="top"
            >
              <el-form-item label="用户名" prop="user_name">
                <el-input 
                  v-model="registerForm.user_name" 
                  placeholder="请输入用户名"
                  prefix-icon="User"
                />
              </el-form-item>
              
              <el-form-item label="手机号" prop="phone">
                <el-input 
                  v-model="registerForm.phone" 
                  placeholder="请输入手机号"
                  prefix-icon="Phone"
                />
              </el-form-item>
              
              <el-form-item label="邮箱" prop="email">
                <el-input 
                  v-model="registerForm.email" 
                  placeholder="请输入邮箱"
                  prefix-icon="Mail"
                />
              </el-form-item>
              
              <el-form-item label="性别" prop="sex">
                <div class="sex-selector">
                  <label 
                    v-for="option in sexOptions" 
                    :key="option.value"
                    :class="{ active: registerForm.sex == option.value }"
                    @click="registerForm.sex = option.value"
                  >
                    <i :class="option.value == 1 ? 'icon-male' : 'icon-female'"></i>
                    {{ option.label }}
                  </label>
                </div>
              </el-form-item>
              
              <el-form-item label="密码" prop="password">
                <el-input 
                  v-model="registerForm.password" 
                  type="password"
                  placeholder="请输入密码"
                  prefix-icon="Lock"
                />
              </el-form-item>
              
              <el-form-item label="确认密码" prop="comfirmpassword">
                <el-input 
                  v-model="registerForm.comfirmpassword" 
                  type="password"
                  placeholder="请再次输入密码"
                  prefix-icon="Lock"
                />
              </el-form-item>
              
              <el-form-item>
                <el-button 
                  type="primary" 
                  class="submit-btn"
                  @click="handleRegister"
                >
                  注册
                </el-button>
              </el-form-item>
            </el-form>
            
            <div class="switch-hint">
              已有账号？
              <span class="link-btn" @click="currentTab = 'login'">立即登录</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="login">
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { GlobalStore } from "@/stores";
import { request } from '@/http/index';
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter();
const globalStore = GlobalStore();

const currentTab = ref('login');
const loginFormRef = ref();
const registerFormRef = ref();

const loginForm = reactive({ phone: "", password: "" });
const registerForm = reactive({
    user_name: "",
    phone: "", 
    sex: 1, // 1 男 2 女
    email: "",
    password:"",
    comfirmpassword:"",
})

// 密码确认验证函数
const validateConfirmPassword = (rule, value, callback) => {
  if (value != registerForm.password) {
    callback(new Error('两次输入密码不一致'));
  } else {
    callback();
  }
};

// 注册表单验证规则
const registerRules = {
  user_name: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  sex: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  comfirmpassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
};

// 登录表单验证规则
const loginRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
};

// 性别选项
const sexOptions = [
  { label: '女', value: 0 },
  { label: '男', value: 1 }
];

const handleLogin = () => {
  loginFormRef.value.validate((valid) => {
    if (valid) {
      login();
    }
  });
};

const handleRegister = () => {
  registerFormRef.value.validate((valid) => {
    if (valid) {
      doRegister();
    }
  });
};

const login = async () => {
    const data = await request('/signin', loginForm, 'post');
    globalStore.setToken(data.authToken);
    if (data.authToken) {
        // 获取网站信息
        await globalStore.getWebSiteMsg()
        // 4.跳转到首页
        router.push('/');
    }
};

// 检查手机号是否存在固定函数不要修改
const checkPhoneDuplicate = async (phone, excludeId = null) => {
  try {
    // 1. 获取用户列表
    const { data: userList } = await request('/user/index',{phone:phone});
    return userList.length > 0
  } catch (error) {
    console.error('检查手机号重复时出错:', error);
    // 如果请求失败，默认返回false，避免阻塞用户操作
    return false;
  }
};

const doRegister = async () => {
    const isDuplicate = await checkPhoneDuplicate(registerForm.phone);
    if (isDuplicate) {
      ElMessage.error('该手机号已被注册');
      return;
    } 
    request('/register', registerForm, 'post').then(res => {
        ElMessage({ message: '注册成功，请重新登录', type: 'success' })
    })
}
</script>

<style lang="scss">
.login-page {
  display: flex;
  min-height: 100vh;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  
  // 页面背景纹理 - 使用网络图片策略
  &::before {
    content: '';
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: url('https://images.unsplash.com/photo-1503376780353-7c6a8b4dc0d0?ixlib=rb-4.0.3&auto=format&fit=crop&w=200&q=20') center/cover no-repeat;
    opacity: 0.03;
    z-index: -1;
  }
}

// 左侧面板样式
.left-panel {
  flex: 0 0 40%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 2rem;
  position: relative;
  overflow: hidden;
  
  .left-content {
    text-align: center;
    z-index: 2;
    
    .platform-title {
      font-size: 1.8rem;
      font-weight: 700;
      color: #1a365d;
      line-height: 1.4;
      margin-bottom: 1.5rem;
      text-shadow: 0 1px 2px rgba(0,0,0,0.1);
    }
    
    .slogan {
      font-size: 1.1rem;
      color: #4a5568;
      font-weight: 500;
      letter-spacing: 1px;
    }
  }
  
  // 校园记忆碎片装饰
  .memory-fragments {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    pointer-events: none;
    
    .fragment {
      position: absolute;
      opacity: 0.08;
      color: #1a365d;
      
      &::before {
        content: '';
        display: block;
        width: 24px;
        height: 24px;
        background-size: contain;
        background-repeat: no-repeat;
      }
      
      &.fragment-key::before {
        background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%231a365d' stroke-width='1.5'%3E%3Cpath d='M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6Z'/%3E%3Cpath d='M2 12h2m4 0h10a4 4 0 0 1 4 4v2a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-2a4 4 0 0 1 4-4h2'/%3E%3C/svg%3E");
        top: 15%;
        left: 20%;
      }
      
      &.fragment-glasses::before {
        background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%231a365d' stroke-width='1.5'%3E%3Cpath d='M2 12h2m4 0h10a4 4 0 0 1 4 4v2a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-2a4 4 0 0 1 4-4h2'/%3E%3Ccircle cx='8' cy='12' r='3'/%3E%3Ccircle cx='16' cy='12' r='3'/%3E%3C/svg%3E");
        top: 70%;
        right: 15%;
      }
      
      &.fragment-cup::before {
        background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%231a365d' stroke-width='1.5'%3E%3Cpath d='M5 2h14a2 2 0 0 1 2 2v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2Z'/%3E%3Cpath d='M8 10v10a2 2 0 0 0 2 2h4a2 2 0 0 0 2-2V10'/%3E%3C/svg%3E");
        bottom: 20%;
        left: 10%;
      }
      
      &.fragment-book::before {
        background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%231a365d' stroke-width='1.5'%3E%3Cpath d='M4 19.5v-15A2.5 2.5 0 0 1 6.5 2H20v20H6.5a2.5 2.5 0 0 1 0-5H20'/%3E%3C/svg%3E");
        top: 40%;
        right: 25%;
      }
    }
  }
}

// 右侧面板样式
.right-panel {
  flex: 0 0 60%;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 2rem;
  
  .form-card {
    width: 100%;
    max-width: 420px;
    background: white;
    border-radius: 16px;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
    padding: 2.5rem;
    position: relative;
    
    // 标签页切换器
    .tab-switcher {
      display: flex;
      position: relative;
      margin-bottom: 2rem;
      
      button {
        flex: 1;
        background: none;
        border: none;
        padding: 0.75rem 0;
        font-size: 1.1rem;
        font-weight: 500;
        color: #6c757d;
        cursor: pointer;
        position: relative;
        transition: all 0.3s ease;
        
        &.active {
          color: #2563eb;
          font-weight: 600;
        }
      }
      
      .tab-indicator {
        position: absolute;
        bottom: 0;
        height: 3px;
        background: #2563eb;
        border-radius: 3px 3px 0 0;
        transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        
        &.login {
          width: 50%;
          left: 0;
        }
        
        &.register {
          width: 50%;
          left: 50%;
        }
      }
    }
    
    // 表单容器
    .form-container {
      .form-section {
        transition: opacity 0.3s ease, transform 0.3s ease;
        
        &.login-section,
        &.register-section {
          opacity: 1;
          transform: translateY(0);
        }
      }
      
      // 性别选择器
      .sex-selector {
        display: flex;
        gap: 1rem;
        
        label {
          flex: 1;
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          padding: 0.75rem;
          border: 2px solid #e2e8f0;
          border-radius: 12px;
          cursor: pointer;
          transition: all 0.2s ease;
          background: #f8fafc;
          
          i {
            font-size: 1.2rem;
            margin-bottom: 0.5rem;
            color: #64748b;
          }
          
          &.active {
            border-color: #2563eb;
            background: #eff6ff;
            
            i,
            span {
              color: #2563eb;
            }
          }
        }
        
        .icon-male::before {
          content: "♂";
        }
        
        .icon-female::before {
          content: "♀";
        }
      }
      
      // 提交按钮
      .submit-btn {
        width: 100%;
        padding: 0.75rem;
        font-size: 1.1rem;
        font-weight: 600;
        background: #2563eb;
        border: none;
        border-radius: 12px;
        color: white;
        cursor: pointer;
        transition: all 0.2s ease;
        
        &:hover {
          background: #1d4ed8;
          transform: translateY(-1px);
          box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
        }
        
        &:active {
          transform: translateY(0);
        }
      }
      
      // 切换提示
      .switch-hint {
        text-align: center;
        margin-top: 1.5rem;
        color: #64748b;
        font-size: 0.95rem;
        
        .link-btn {
          color: #2563eb;
          font-weight: 600;
          cursor: pointer;
          margin-left: 0.5rem;
          text-decoration: none;
          transition: color 0.2s ease;
          
          &:hover {
            color: #1d4ed8;
            text-decoration: underline;
          }
        }
      }
    }
  }
}

// Element Plus 样式覆盖
.el-form-item {
  margin-bottom: 1.25rem;
  
  .el-form-item__label {
    font-weight: 600;
    color: #1e293b;
    margin-bottom: 0.5rem;
  }
  
  .el-input {
    .el-input__wrapper {
      border-radius: 12px;
      border: 2px solid #e2e8f0;
      background: #f8fafc;
      
      &:hover {
        border-color: #cbd5e1;
      }
      
      &.is-focus {
        border-color: #2563eb !important;
        box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1) !important;
      }
      
      .el-input__prefix {
        .el-input__icon {
          color: #64748b;
        }
      }
    }
  }
}

// 响应式设计
@media (max-width: 1024px) {
  .login-page {
    flex-direction: column;
    
    .left-panel {
      flex: none;
      padding: 1.5rem;
      order: 2;
      
      .platform-title {
        font-size: 1.5rem;
      }
      
      .slogan {
        font-size: 1rem;
      }
    }
    
    .right-panel {
      flex: none;
      padding: 1.5rem;
      order: 1;
      
      .form-card {
        max-width: 100%;
        margin: 0 auto;
      }
    }
  }
}

// 错误状态样式
.el-form-item.is-error {
  .el-input__wrapper {
    border-color: #f87171 !important;
    
    &.is-focus {
      box-shadow: 0 0 0 3px rgba(248, 113, 113, 0.1) !important;
    }
  }
}

// 成功状态样式
.el-form-item.is-success {
  .el-input__wrapper {
    border-color: #4ade80 !important;
  }
}
</style>