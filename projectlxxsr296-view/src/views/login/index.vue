<template>
  <div class="login-container">
    <div class="login-background"></div>
    <div class="login-wrapper">
      <div class="login-header">
        <h1 class="platform-title">基于AI图像识别的校园失物招领平台</h1>
      </div>
      <div class="login-content">
        <div class="login-card">
          <div class="card-icon">
            <i class="iconfont icon-key"></i>
          </div>
          <h2 class="card-title">管理员登录</h2>
          <form @submit.prevent="login" class="login-form">
            <div class="input-group">
              <label for="phone" class="input-label">手机号</label>
              <div class="input-wrapper">
                <i class="iconfont icon-phone input-icon"></i>
                <input
                  id="phone"
                  v-model="loginForm.phone"
                  type="tel"
                  placeholder="请输入手机号"
                  class="login-input"
                  required
                />
              </div>
            </div>
            <div class="input-group">
              <label for="password" class="input-label">密码</label>
              <div class="input-wrapper">
                <i class="iconfont icon-lock input-icon"></i>
                <input
                  id="password"
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  class="login-input"
                  required
                />
              </div>
            </div>
            <button type="submit" class="login-btn">
              <span class="btn-text">立即登录</span>
            </button>
          </form>
        </div>
        <div class="login-features">
          <div class="feature-item">
            <div class="feature-icon">
              <i class="iconfont icon-search"></i>
            </div>
            <h3>智能匹配</h3>
            <p>智能匹配失物与招领信息</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <i class="iconfont icon-security"></i>
            </div>
            <h3>安全可靠</h3>
            <p>保障师生信息安全</p>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <i class="iconfont icon-community"></i>
            </div>
            <h3>校园服务</h3>
            <p>便捷校园生活体验</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="login">
// 固定代码开发人员不要删除
import { ref, reactive, onMounted } from "vue";
import { useRouter } from "vue-router";
import { GlobalStore } from "@/stores";
import { AuthStore } from "@/stores/modules/auth.js";
import { getHomeUrl } from "@/utils/util.js"; // 获取登录后跳转的第一个菜单
import { request } from '@/http/index';
import { ElMessage, ElMessageBox } from 'element-plus'
import { initDynamicRouter } from "@/routers/modules/dynamicRouter";

const router = useRouter();
const globalStore = GlobalStore();
const authStore = AuthStore();

/**
全局组件可直接使用无需引入：
富文本编辑：<WangEditor height="400px" v-model:value="字段名称" />
单图（头像）上传：<UploadImg  v-model:imageUrl="字段名称" />
多图上传：<UploadManyImg  v-model:imageUrl="字段名称" />
文件上传： <UploadFile  v-model:fileUrl="字段名称" />
*/

const loginForm = reactive({ phone: "", password: "" });

const login = async () => {
    const data = await request('/signin', loginForm, 'post');
    globalStore.setToken(data.authToken);
    if (data.authToken) {
        // 获取用户信息
         /**
        用户信息返回部分字段
        {
          user_name:'',
          role_id:''
        }
        */
       const userInfo =  await globalStore.getWebSiteMsg()
   
       await initDynamicRouter();
       // 获取当前用户菜单，登录后跳转第一个菜单页面
        const userMenus = await authStore.authMenuList
        const HOME_URL = getHomeUrl(userMenus)

      router.push(HOME_URL);
    }
};
</script>

<style scoped>
.login-container {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FFEDBC 0%, #ED4264 100%);
  overflow: hidden;
}

.login-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: url('https://images.unsplash.com/photo-1519681393784-d120267933ba?ixlib=rb-4.0.3&auto=format&fit=crop&w=1950&q=80');
  background-size: cover;
  background-position: center;
  opacity: 0.3;
  z-index: 1;
}

.login-wrapper {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 1200px;
  padding: 2rem;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.login-header {
  text-align: center;
  margin-bottom: 3rem;
  width: 100%;
}

.platform-title {
  font-size: 2.5rem;
  color: white;
  font-weight: bold;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
  line-height: 1.3;
  margin: 0;
}

.login-content {
  display: flex;
  gap: 4rem;
  align-items: center;
  width: 100%;
  justify-content: center;
}

.login-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  padding: 3rem;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.card-icon {
  text-align: center;
  margin-bottom: 1.5rem;
}

.card-icon i {
  font-size: 3rem;
  color: #FFEDBC;
  background: linear-gradient(135deg, #FFEDBC, #ED4264);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.card-title {
  text-align: center;
  font-size: 1.5rem;
  color: #333;
  margin-bottom: 2rem;
  font-weight: 600;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.input-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.input-label {
  font-size: 0.9rem;
  color: #555;
  font-weight: 500;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 1rem;
  color: #FFEDBC;
  font-size: 1.1rem;
  z-index: 1;
}

.login-input {
  width: 100%;
  padding: 1rem 1rem 1rem 3rem;
  border: 2px solid #e1e5e9;
  border-radius: 10px;
  font-size: 1rem;
  transition: all 0.3s ease;
  outline: none;
}

.login-input:focus {
  border-color: #FFEDBC;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.login-btn {
  background: linear-gradient(135deg, #FFEDBC 0%, #ED4264 100%);
  color: white;
  border: none;
  padding: 1rem;
  border-radius: 10px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-top: 1rem;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.btn-text {
  display: block;
  width: 100%;
  text-align: center;
}

.login-features {
  display: flex;
  flex-direction: column;
  gap: 2rem;
  width: 100%;
  max-width: 500px;
}

.feature-item {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border-radius: 15px;
  padding: 2rem;
  text-align: center;
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.feature-item:hover {
  transform: translateY(-5px);
  background: rgba(255, 255, 255, 0.15);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.feature-icon {
  font-size: 2.5rem;
  margin-bottom: 1rem;
  background: linear-gradient(135deg, #fff, #f0f0f0);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.feature-item h3 {
  font-size: 1.3rem;
  margin: 0.5rem 0;
  font-weight: 600;
}

.feature-item p {
  font-size: 1rem;
  opacity: 0.9;
  margin: 0;
}

/* 图标字体样式 */
.iconfont {
  font-family: "iconfont" !important;
  font-style: normal;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

.icon-key::before {
  content: "\e600";
}

.icon-phone::before {
  content: "\e601";
}

.icon-lock::before {
  content: "\e602";
}

.icon-search::before {
  content: "\e603";
}

.icon-security::before {
  content: "\e604";
}

.icon-community::before {
  content: "\e605";
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-content {
    flex-direction: column;
    gap: 2rem;
  }
  
  .platform-title {
    font-size: 1.8rem;
  }
  
  .login-card {
    padding: 2rem;
    max-width: 100%;
  }
  
  .login-features {
    max-width: 100%;
  }
}
</style>