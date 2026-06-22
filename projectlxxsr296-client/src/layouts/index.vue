<template>
	<div class="top-nav-layout">
		<!-- 顶部导航栏 -->
		<header class="navbar">
			<!-- Logo 区域 -->
			<div class="logo" @click="go('/index/index')">
				<div class="logo-text">
					<div class="logo-line1"></div>
					<div class="logo-line2">基于AI图像识别的校园失物招领平台</div>
				</div>
				<!-- 极简“手递物品”图标 -->
				<svg width="24" height="24" viewBox="0 0 24 24" class="logo-icon">
					<path
						d="M8 16c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm8-4c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm-8-4c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z"
						fill="none"
						stroke="#2E8B57"
						stroke-width="1.5"
						stroke-linecap="round"
						stroke-linejoin="round"
					/>
					<path d="M6 10l2-2 2 2M18 14l-2 2-2-2" stroke="#2E8B57" stroke-width="1.5" fill="none" stroke-linecap="round" />
				</svg>
			</div>

			<!-- 主菜单 -->
			<nav class="main-menu">
				<a
					v-for="(item, index) in mainMenuItems"
					:key="index"
					:href="item.path"
					@click.prevent="go(item.path)"
					class="menu-item"
					:class="{ active: currentPath == item.path }"
				>
					{{ item.name }}
				</a>
			</nav>

			<!-- 用户下拉菜单 -->
			<div class="user-dropdown">
				<el-dropdown trigger="click" @command="handleCommand">
					<div class="user-trigger">
						<div
							class="avatar"
							:style="{
								backgroundColor: userInfo.avatar ? 'transparent' : '#E8F5E9',
								backgroundImage: userInfo.avatar ? `url(${userInfo.avatar})` : 'none',
							}"
						>
							<span v-if="!userInfo.avatar">{{ userInfo.user_name.charAt(0) || "U" }}</span>
						</div>
						<span class="username">{{ userInfo.user_name || "游客" }}</span>
						<svg width="12" height="12" viewBox="0 0 12 12" class="dropdown-arrow">
							<path d="M3 4.5L6 7.5L9 4.5" stroke="#666666" stroke-width="1.5" fill="none" stroke-linecap="round" />
						</svg>
					</div>

					<template #dropdown>
						<el-dropdown-menu>
							<el-dropdown-item command="/user/myclaim">
								<span>🤝</span>
								<span class="menu-text">我的认领</span>
							</el-dropdown-item>
							<el-dropdown-item command="/user/arbitration">
								<span>⚖️</span>
								<span class="menu-text">仲裁申请</span>
							</el-dropdown-item>
							<el-dropdown-item command="/message/center">
								<span>✉️</span>
								<span class="menu-text">消息中心</span>
							</el-dropdown-item>
							<el-dropdown-item command="/user/feedback">
								<span>📝</span>
								<span class="menu-text">留言反馈</span>
							</el-dropdown-item>
							<el-dropdown-item divided command="/syschat/tenant">
								<span>💬</span>
								<span class="menu-text">私信消息</span>
							</el-dropdown-item>
							<el-dropdown-item command="/user/mylost">
								<span>📱</span>
								<span class="menu-text">我的失物</span>
							</el-dropdown-item>
							<el-dropdown-item command="/user/myfound">
								<span>🔍</span>
								<span class="menu-text">我的招领</span>
							</el-dropdown-item>
							<el-dropdown-item command="/user/edit">
								<span>👤</span>
								<span class="menu-text">个人信息</span>
							</el-dropdown-item>
							<el-dropdown-item divided command="logout">
								<span>🚪</span>
								<span class="menu-text">退出登录</span>
							</el-dropdown-item>
						</el-dropdown-menu>
					</template>
				</el-dropdown>
			</div>
		</header>

		<!-- 主内容区 -->
		<Main style="margin-top: 44px" />
	</div>
</template>

<script setup lang="ts">
import { GlobalStore } from "@/stores";
import { useRouter } from "vue-router";
import { LOGIN_URL } from "@/config/config";
import { computed } from "vue";

import Main from "@/layouts/components/Main/index.vue";

const globalStore = GlobalStore();
const router = useRouter();
const userInfo = globalStore.userInfo;

const go = (url) => {
	router.push({ path: url });
};

const logout = () => {
	router.replace(LOGIN_URL);
	globalStore.setToken("");
	globalStore.userInfo = {};
};

// 主菜单数据（硬编码）
const mainMenuItems = [
	{ name: "首页", path: "/index/index" },
	{ name: "失物发布", path: "/lostitem/publish" },
	{ name: "招领发布", path: "/founditem/publish" },
	{ name: "失物列表", path: "/lostitem/list" },
	{ name: "招领列表", path: "/founditem/list" },
	{ name: "我的认领", path: "/user/myclaim" },
	{ name: "仲裁申请", path: "/user/arbitration" },
	{ name: "校园资讯", path: "/news/list" },
	{ name: "消息中心", path: "/message/center" },
	{ name: "留言反馈", path: "/user/feedback" },
	{ name: "校园交流", path: "/post/list" },
];

// 当前路径计算
const currentPath = computed(() => router.currentRoute.value.path);

// 下拉菜单命令处理
const handleCommand = (command) => {
	if (command == "logout") {
		logout();
	} else {
		go(command);
	}
};
</script>

<style scoped>
/* 整体布局 */
.top-nav-layout {
	min-width: 1200px;
	display: flex;
	flex-direction: column;
	min-height: 100vh;
}

/* 顶部导航栏 */
.navbar {
	position: fixed;
	top: 0;
	left: 0;
	right: 0;
	height: 64px;
	background-color: #f8f9fa;
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 0 32px;
	box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
	z-index: 1000;
}

/* Logo 样式 */
.logo {
	display: flex;
	align-items: center;
	cursor: pointer;
	gap: 12px;
}

.logo-text {
	display: flex;
	flex-direction: column;
}

.logo-line1 {
	font-size: 16px;
	color: #666666;
	font-weight: 500;
	font-family: "HarmonyOS Sans SC", "PingFang SC", sans-serif;
}

.logo-line2 {
	font-size: 20px;
	color: #2e8b57;
	font-weight: 600;
	font-family: "HarmonyOS Sans SC", "PingFang SC", sans-serif;
}

.logo-icon {
	margin-left: 8px;
}

/* 主菜单 */
.main-menu {
	display: flex;
	gap: 0;
}

.menu-item {
	position: relative;
	padding: 12px 16px;
	color: #333333;
	text-decoration: none;
	font-size: 14px;
	font-weight: 500;
	transition: all 0.3s cubic-bezier(0.25, 0.46, 0.45, 0.94);
	cursor: pointer;
}

.menu-item:hover {
	color: #2e8b57;
	background-color: #f0f5f2;
}

.menu-item:hover::after {
	opacity: 1;
	transform: scaleX(1);
}

.menu-item.active {
	color: #2e8b57;
}

.menu-item.active::after {
	content: "";
	position: absolute;
	bottom: 0;
	left: 50%;
	transform: translateX(-50%);
	width: calc(100% - 32px);
	height: 2px;
	background-color: #2e8b57;
	border-radius: 1px;
}

/* 悬停下划线动画 */
.menu-item::after {
	content: "";
	position: absolute;
	bottom: 0;
	left: 50%;
	transform: translateX(-50%) scaleX(0);
	width: calc(100% - 32px);
	height: 2px;
	background-color: #3cb371;
	border-radius: 1px;
	opacity: 0;
	transition: transform 0.2s ease, opacity 0.2s ease;
}

/* 用户下拉触发器 */
.user-trigger {
	display: flex;
	align-items: center;
	gap: 8px;
	padding: 8px 12px;
	border-radius: 6px;
	cursor: pointer;
	transition: background-color 0.2s ease;
}

.user-trigger:hover {
	background-color: #f0f5f2;
}

.avatar {
	width: 40px;
	height: 40px;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	font-weight: 600;
	color: #2e8b57;
	background-size: cover;
	background-position: center;
	background-repeat: no-repeat;
}

.username {
	color: #333333;
	font-size: 14px;
	font-weight: 500;
}

.dropdown-arrow {
	transition: transform 0.2s ease;
}

/* 自定义下拉菜单容器 */
:deep(.el-dropdown-menu) {
	background-color: #ffffff;
	border: 1px solid #e0e0e0;
	border-radius: 8px;
	box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
	min-width: 220px;
	max-height: 400px;
	overflow-y: auto;
	padding: 8px 0;
	animation: dropdownSlide 0.2s cubic-bezier(0.25, 0.46, 0.45, 0.94) forwards;
}

@keyframes dropdownSlide {
	from {
		opacity: 0;
		transform: scaleY(0.9);
	}
	to {
		opacity: 1;
		transform: scaleY(1);
	}
}

/* 自定义下拉菜单项 */
:deep(.el-dropdown-menu__item) {
	display: flex;
	align-items: center;
	gap: 12px;
	padding: 12px 16px !important;
	color: #333333;
	font-size: 14px;
	line-height: 24px;
	cursor: pointer;
	transition: all 0.2s ease;
}

:deep(.el-dropdown-menu__item:hover) {
	background-color: #f0f5f2 !important;
	color: #2e8b57 !important;
}

:deep(.el-dropdown-menu__item:hover span) {
	color: #2e8b57;
}

/* 自定义分隔线 */
:deep(.el-dropdown-menu__item--divided) {
	border-top: 1px solid #e0e0e0 !important;
	margin-top: 8px !important;
	padding-top: 8px !important;
}

/* 菜单项文本样式 */
:deep(.menu-text) {
	display: inline-block;
}

/* 点击反馈效果 */
:deep(.el-dropdown-menu__item:active) {
	background-color: #e8f5e9 !important;
}

/* 主内容区定位 */
:deep(.main-content) {
	margin-top: 64px;
}
</style>
