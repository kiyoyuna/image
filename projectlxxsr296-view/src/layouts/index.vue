<template>
  <el-container style="height: 100vh; background-color: #f8f5f0; font-family: 'Source Han Serif', serif;">
    <!-- 左侧导航栏 -->
    <el-aside
      :width="isCollapse ? '64px' : '240px'"
      style="
        background-color: #2D3A4B;
        transition: width 0.3s ease;
        overflow: hidden;
        position: relative;
        padding-top: 20px;
        box-sizing: border-box;
      "
    >
      <!-- 书卷轴顶部标题 -->
      <div
        style="
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 0 16px 16px;
          margin-bottom: 16px;
          border-bottom: 1px solid rgba(255, 255, 255, 0.1);
        "
      >
        <span
          v-if="!isCollapse"
          style="
            font-size: 1.4em;
            font-weight: 700;
            color: #fff;
            letter-spacing: 1px;
            text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
            white-space: nowrap;
          "
        >
      校园失物招领平台
        </span>
        <el-button
          @click="toggleCollapse"
          size="small"
          :icon="isCollapse ? 'el-icon-arrow-right' : 'el-icon-arrow-left'"
          style="
            background: transparent;
            border: none;
            color: #6ECEDA;
            font-size: 18px;
            cursor: pointer;
            transition: transform 0.3s ease;
            transform: rotate(0deg);
            padding: 6px;
          "
          circle
        />
      </div>

      <!-- 菜单容器 -->
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        :router="true"
        style="
          background-color: transparent;
          border: none;
          height: calc(100vh - 120px);
          overflow-y: auto;
          padding: 0;
          --el-menu-bg-color: transparent;
          --el-menu-hover-bg-color: rgba(74, 144, 226, 0.15);
          --el-menu-item-color: #e0e5ec;
          --el-menu-item-hover-color: #ffffff;
          --el-menu-item-active-color: #4A90E2;
          --el-menu-item-height: 48px;
          --el-menu-item-border-radius: 8px;
          --el-menu-sub-menu-bg-color: transparent;
          --el-menu-sub-menu-border-radius: 8px;
        "
        @select="handleSelect"
      >
        <!-- 递归渲染菜单 -->
        <template v-for="item in menuList" :key="item.id">
          <el-sub-menu
            v-if="item.children && item.children.length > 0"
            :index="item.path || item.id.toString()"
            style="
              margin-bottom: 4px;
              --el-menu-sub-menu-bg-color: transparent;
              --el-menu-sub-menu-hover-bg-color: rgba(74, 144, 226, 0.1);
            "
          >
            <template #title>
              <span
                style="
                  font-size: 0.95em;
                  font-weight: 500;
                  color: #e0e5ec;
                  letter-spacing: 0.5px;
                  line-height: 1.6;
                "
              >
                {{ item.name }}
              </span>
            </template>
            <el-menu-item
              v-for="child in item.children"
              :key="child.path"
              :index="child.path"
              style="
                padding-left: 40px !important;
                font-size: 0.9em;
                color: #c0c8d4;
                transition: all 0.2s ease;
                border-radius: 6px;
                margin-bottom: 2px;
                height: 38px;
                line-height: 38px;
                background-color: transparent;
              "
              :class="{ 'is-active': activeMenu == child.path }"
            >
              <span>{{ child.name }}</span>
            </el-menu-item>
          </el-sub-menu>

          <el-menu-item
            v-else
            :index="item.path"
            style="
              font-size: 0.95em;
              padding: 0 20px;
              height: 48px;
              line-height: 48px;
              border-radius: 8px;
              margin-bottom: 4px;
              transition: all 0.2s ease;
              color: #e0e5ec;
              background-color: transparent;
              --el-menu-item-active-color: #4A90E2;
              --el-menu-item-hover-bg-color: rgba(74, 144, 226, 0.15);
            "
            :class="{ 'is-active': activeMenu == item.path }"
          >
            <span>{{ item.name }}</span>
          </el-menu-item>
        </template>
      </el-menu>

      <!-- 底部用户区 -->
      <div
        style="
          position: absolute;
          bottom: 20px;
          left: 16px;
          right: 16px;
          display: flex;
          align-items: center;
          gap: 10px;
          opacity: 0.9;
          transition: opacity 0.3s ease;
        "
      >
        <el-avatar
          :size="36"
          :src="userInfo.avatar || 'https://cube.elemecdn.com/3/7c/0a031a140b4b8313778c71739158e5.png'"
          style="background: #6ECEDA; border: 2px solid #ffffff;"
        />
        <div
          v-if="!isCollapse"
          style="
            font-size: 0.85em;
            color: #ffffff;
            font-weight: 500;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
            max-width: 120px;
          "
        >
          {{ userInfo.user_name || '管理员' }}
        </div>
        <el-dropdown
          trigger="click"
          style="margin-left: auto; color: #ffffff; font-size: 14px;"
        >
          <span style="cursor: pointer; font-size: 16px;">▼</span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="toEdit">个人信息</el-dropdown-item>
              <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-aside>

    <!-- 主内容区 -->
    <el-main
      style="
        background: linear-gradient(
          to bottom,
          rgba(248, 245, 240, 0.8) 0%,
          rgba(248, 245, 240, 0.5) 50%,
          rgba(248, 245, 240, 0.3) 100%
        );
        background-size: cover;
        background-attachment: fixed;
        background-position: center top;
        padding: 0;
        overflow-x: hidden;
        overflow-y: auto;
        position: relative;
      "
    >
      <!-- 玻璃态卡片背景纹理 -->
      <div
        style="
          position: absolute;
          top: 0;
          left: 0;
          width: 100%;
          height: 100%;
          background-image: url('data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI2MDAiIGhlaWdodD0iNDAwIj48cmVjdCB3aWR0aD0iNjAwIiBoZWlnaHQ9IjQwMCIgZmlsbD0iIzRBNjkxRTIiLz48c3BhbyBmaWxsPSJub25lIiBjbGlwLXJ1bGU9Im5vbmUiIGZpbGwtc3RyZXRjaD0ibm9uZSI+PHN0cm9rZSBzdHJva2U9IiM0QTkxRTIiIHN0cm9rZS13aWR0aD0iMSIgc3Ryb2tlLWxpbmUtd2lkdGg9IjEiIHN0cm9rZS1vcGFjaXR5PSIwLjQiIHN0cm9rZS10aXRsZT0iIiB4MT0iMCIgeTE9IjAiIHgyPSI2MDAiIHkyPSI0MDAiIC8+PC9zcGFvPjwvc3ZnPg==');
          background-repeat: no-repeat;
          background-position: center top;
          background-size: 100% 100%;
          opacity: 0.1;
          pointer-events: none;
          z-index: 1;
        "
      />

      <!-- 内容主区域 -->
      <div
        style="
          position: relative;
          z-index: 2;
          padding: 20px 30px;
          min-height: 100vh;
          box-sizing: border-box;
        "
      >
        <Main />
      </div>
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { GlobalStore } from "@/stores";
import { AuthStore } from "@/stores/modules/auth";
import Main from "@/layouts/components/Main/index.vue";

const route = useRoute();
const router = useRouter();
const authStore = AuthStore();
const globalStore = GlobalStore();

// 折叠状态
const isCollapse = ref(false);

// 展开的菜单项（用于控制子菜单展开）
const openMenus = ref([]);

// 当前激活的菜单路径
const activeMenu = computed(() => route.path);

// 用户信息
const userInfo = computed(() => globalStore.userInfo);

// 菜单数据
const menuList = computed(() => authStore.showMenuListGet);

// 跳转到个人信息页
const toEdit = () => {
  router.push('/user/edit');
};

// 退出登录
const logout = () => {
  globalStore.setToken("");
  localStorage.removeItem("menuData");
  globalStore.userInfo = {};
  router.replace('/login');
};

// 切换折叠状态
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value;
};

// 处理菜单选择
const handleSelect = (path) => {
  // 可选：处理点击事件逻辑
};

// 检查是否为当前激活路由
const isActive = (path) => {
  return route.path == path;
};

// 检查子菜单是否展开
const isMenuOpen = (menuId) => {
  return openMenus.value.includes(menuId);
};

// 切换子菜单展开状态
const toggleMenu = (menuId) => {
  const index = openMenus.value.indexOf(menuId);
  if (index > -1) {
    openMenus.value.splice(index, 1);
  } else {
    openMenus.value.push(menuId);
  }
};
</script>

<style lang="scss" scoped>
.el-menu-item.is-active,
.el-sub-menu .el-menu-item.is-active {
  background-color: rgba(74, 144, 226, 0.3) !important;
  color: #4A90E2 !important;
  font-weight: 600;
}

.el-menu-item:hover,
.el-sub-menu__title:hover {
  background-color: rgba(74, 144, 226, 0.2) !important;
  color: #ffffff !important;
  transform: translateX(2px);
  transition: all 0.2s ease;
}

.el-menu-item:focus,
.el-sub-menu__title:focus {
  outline: none;
}

.el-menu--collapse .el-menu-item span,
.el-menu--collapse .el-sub-menu__title span {
  display: none;
}

.el-menu-item,
.el-sub-menu__title {
  font-family: 'YouShe Future', sans-serif;
  font-weight: 400;
  letter-spacing: 0.5px;
  transition: all 0.2s ease;
}

.el-menu-item::before,
.el-sub-menu__title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 2px;
  height: 20px;
  background: linear-gradient(to bottom, #4A90E2, #6ECEDA);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.el-menu-item:hover::before,
.el-sub-menu__title:hover::before {
  opacity: 1;
}

.el-menu-item.is-active::before {
  opacity: 1;
  background: linear-gradient(to bottom, #FF6B6B, #FF8C6B);
}

.el-dropdown-link {
  cursor: pointer;
  color: #ffffff;
}

.el-dropdown-menu {
  font-family: 'YouShe Future', sans-serif;
  font-size: 14px;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
  background: rgba(45, 58, 75, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.el-dropdown-menu__item {
  color: #e0e5ec;
  padding: 12px 20px;
  transition: all 0.2s ease;
}

.el-dropdown-menu__item:hover {
  background-color: rgba(74, 144, 226, 0.2);
  color: #ffffff;
}

.el-dropdown-menu__item.divided {
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}
</style>
