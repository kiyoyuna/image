<template>
    <div class="container">
        <div class="profile-header">
            <h1 class="title">个人中心</h1>
            <p class="subtitle">管理您的账户信息，让失物招领更便捷</p>
        </div>
        
        <div class="profile-card">
            <div class="avatar-section">
                <div class="avatar-wrapper">
                    <UploadImg v-model:imageUrl="msgForm.avatar" :uploadStyle="{ width: '120px', height: '120px' }" />
                    <div class="avatar-overlay">
                        <span>点击更换头像</span>
                    </div>
                </div>
                <h3 class="username">{{ msgForm.user_name }}</h3>
                <p class="role">校园用户</p>
            </div>
            
            <div class="info-section">
                <div class="form-group">
                    <label>用户名</label>
                    <el-input v-model="msgForm.user_name" placeholder="请输入用户名" />
                </div>
                
                <div class="form-group">
                    <label>手机号</label>
                    <el-input v-model="msgForm.phone" placeholder="请输入手机号" />
                </div>
                
                <div class="form-group">
                    <label>邮箱</label>
                    <el-input v-model="msgForm.email" placeholder="请输入邮箱地址" />
                </div>
                
                <div class="btn-group">
                    <el-button type="primary" @click="doUpdateUser" class="save-btn">
                        保存信息
                    </el-button>
                </div>
            </div>
        </div>
        
        <div class="password-section">
            <h3 class="section-title">修改密码</h3>
            <div class="password-form">
                <div class="form-group">
                    <label>新密码</label>
                    <el-input v-model="passwordForm.password" type="password" placeholder="请输入新密码" show-password />
                </div>
                
                <div class="form-group">
                    <label>确认密码</label>
                    <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
                </div>
                
                <el-button type="warning" @click="sure" class="change-password-btn">
                    修改密码
                </el-button>
            </div>
        </div>
        
        <div class="tips-section">
            <h3 class="section-title">使用小贴士</h3>
            <div class="tips-content">
                <div class="tip-item">
                    <div class="tip-icon">🔍</div>
                    <div class="tip-text">
                        <h4>快速寻物</h4>
                        <p>完善个人信息有助于他人联系您找回失物</p>
                    </div>
                </div>
                <div class="tip-item">
                    <div class="tip-icon">🎁</div>
                    <div class="tip-text">
                        <h4>物品归还</h4>
                        <p>及时更新联系方式，确保拾得者能顺利联系到您</p>
                    </div>
                </div>
                <div class="tip-item">
                    <div class="tip-icon">🔒</div>
                    <div class="tip-text">
                        <h4>账户安全</h4>
                        <p>定期更换密码，保护您的账户信息安全</p>
                    </div>
                </div>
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

/**
头像上传全局组件无需引入直接使用：<UploadImg  v-model:imageUrl="字段名称" />
*/

const userInfo = globalStore.userInfo;

// 密码修改表单
const passwordForm = reactive({
    password: '',
    confirmPassword: '',
    userId: userInfo.id,
    id: userInfo.id,
});

// 用户信息表单
const msgForm = reactive({
    user_name: userInfo.user_name,
    phone: userInfo.phone, 
    email: userInfo.email,
    avatar: userInfo.avatar,
    id: globalStore.userInfo.id,
});

// 固定代码无需修改
const sure = () => {
    if (passwordForm.password != passwordForm.confirmPassword) {
        ElMessage({ message: '两次密码不一致', type: 'warning' });
    } else {
        request('/user/updatepassword?id=' + passwordForm.id, passwordForm, 'put').then(res => {
            // 无需判断返回值，直接修改成功
            ElMessage({ message: '密码修改成功', type: 'success' });
        });
    }
};

// 固定代码无需修改
const doUpdateUser = () => {
    request("/user/update?id=" + msgForm.id, msgForm, "put");
    // 请求发送直接提示成功无需await 和判断
    globalStore.setUserInfo(msgForm);
    ElMessage({ message: "更新成功", type: "success" });
};
</script>

<style scoped>
.container {
    max-width: 800px;
    margin: 0 auto;
    padding: 20px;
    background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    min-height: 100vh;
}

.profile-header {
    text-align: center;
    margin-bottom: 30px;
}

.title {
    font-size: 28px;
    color: #2c3e50;
    margin-bottom: 10px;
    font-weight: bold;
}

.subtitle {
    color: #7f8c8d;
    font-size: 16px;
}

.profile-card {
    background: white;
    border-radius: 15px;
    padding: 30px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
    margin-bottom: 30px;
    display: flex;
    align-items: center;
    gap: 40px;
}

.avatar-section {
    text-align: center;
    flex-shrink: 0;
}

    .avatar-wrapper {
        position: relative;
        width: 120px;
        height: 120px;
        margin: 0 auto 20px;
        cursor: pointer;
        border-radius: 50%;
        overflow: hidden;
    }

    .avatar-wrapper :deep(.upload-image) {
        width: 100%;
        height: 100%;
        object-fit: cover;
    }

.avatar-wrapper:hover .avatar-overlay {
    opacity: 1;
}

.avatar-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.5);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 12px;
    opacity: 0;
    transition: opacity 0.3s ease;
}

.username {
    font-size: 20px;
    color: #2c3e50;
    margin: 10px 0;
    font-weight: bold;
}

.role {
    color: #3498db;
    font-size: 14px;
    background: #ecf0f1;
    padding: 4px 12px;
    border-radius: 15px;
    display: inline-block;
}

.info-section {
    flex: 1;
}

.form-group {
    margin-bottom: 20px;
}

.form-group label {
    display: block;
    margin-bottom: 8px;
    color: #2c3e50;
    font-weight: 500;
}

.btn-group {
    text-align: center;
    margin-top: 20px;
}

.save-btn {
    background: linear-gradient(135deg, #3498db, #2980b9);
    border: none;
    padding: 12px 30px;
    font-size: 16px;
}

.password-section {
    background: white;
    border-radius: 15px;
    padding: 30px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
    margin-bottom: 30px;
}

.section-title {
    color: #2c3e50;
    margin-bottom: 20px;
    font-size: 20px;
    font-weight: bold;
    border-bottom: 2px solid #3498db;
    padding-bottom: 10px;
}

.password-form {
    max-width: 400px;
}

.change-password-btn {
    background: linear-gradient(135deg, #f39c12, #e67e22);
    border: none;
    padding: 12px 30px;
    font-size: 16px;
    margin-top: 20px;
    width: 100%;
}

.tips-section {
    background: white;
    border-radius: 15px;
    padding: 30px;
    box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.tips-content {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 20px;
    margin-top: 20px;
}

.tip-item {
    display: flex;
    align-items: flex-start;
    gap: 15px;
    padding: 15px;
    background: #f8f9fa;
    border-radius: 10px;
    transition: transform 0.3s ease;
}

.tip-item:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.tip-icon {
    font-size: 24px;
    flex-shrink: 0;
}

.tip-text h4 {
    color: #2c3e50;
    margin: 0 0 5px 0;
    font-size: 16px;
}

.tip-text p {
    color: #7f8c8d;
    margin: 0;
    font-size: 14px;
    line-height: 1.4;
}

@media (max-width: 768px) {
    .profile-card {
        flex-direction: column;
        text-align: center;
    }
    
    .container {
        padding: 15px;
    }
    
    .profile-card {
        padding: 20px;
    }
    
    .password-section, .tips-section {
        padding: 20px;
    }
}
</style>