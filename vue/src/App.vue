<template>
  <div class="app-layout">
    <!-- Global PC Header - 登录/注册页面不显示 -->
    <transition name="header-fade">
      <header class="pc-header" v-if="showHeader" key="header">
      <div class="header-content">
        <div class="brand" @click="$router.push('/')">
          <uni-icons type="fire-filled" size="24" color="#00cc99" />
          <span class="brand-text">间隔重复 Spaced Repetition</span>
        </div>
        <nav class="pc-nav">
          <router-link to="/" class="nav-item" active-class="active">首页</router-link>
          <router-link to="/pages/test/book-list" class="nav-item" active-class="active">我的书架</router-link>
          <router-link v-if="user && user.isAdmin === 1" to="/admin/manage" class="nav-item" active-class="active">管理中心</router-link>
        </nav>
        <div class="user-info" v-if="user">
          <span class="username">{{ user.nickname || user.username }}</span>
          <button class="logout-btn" @click="handleLogout">退出</button>
        </div>
      </div>
    </header>
    </transition>

    <!-- Main Content Area -->
    <main class="main-content" :class="{ 'no-header': !showHeader }">
      <router-view></router-view>
    </main>
    
    <!-- 全局确认对话框 -->
    <ConfirmModal
      v-model:visible="confirmModal.visible"
      :title="confirmModal.title"
      :content="confirmModal.content"
      :confirm-text="confirmModal.confirmText"
      :cancel-text="confirmModal.cancelText"
      @confirm="handleConfirm"
      @cancel="handleCancel"
    />
  </div>
</template>

<script>
import ConfirmModal from '@/components/ConfirmModal.vue'
import { setConfirmModalInstance } from '@/utils/confirm.js'

export default {
  name: 'App',
  components: {
    ConfirmModal
  },
  data() {
    return {
      user: null,
      showHeader: false, // 初始为 false，避免刷新时闪烁
      confirmModal: {
        visible: false,
        title: '提示',
        content: '',
        confirmText: '确定',
        cancelText: '取消',
        resolve: null
      }
    }
  },
  watch: {
    '$route'(to) {
      // 监听路由变化，更新导航栏显示状态
      this.updateHeaderVisibility(to.path);
    }
  },
  mounted() {
    // 初始化时根据当前路由设置导航栏显示状态
    this.updateHeaderVisibility(this.$route.path);
    this.loadUser();
    // 监听登录事件
    window.addEventListener('user-login', this.loadUser);
    // 注册全局确认对话框实例
    setConfirmModalInstance(this);
  },
  beforeUnmount() {
    window.removeEventListener('user-login', this.loadUser);
  },
  methods: {
    updateHeaderVisibility(path) {
      // 登录和注册页面不显示导航栏
      this.showHeader = path !== '/login' && path !== '/register';
    },
    loadUser() {
      const userStr = localStorage.getItem('user');
      if (userStr) {
        try {
          this.user = JSON.parse(userStr);
        } catch (e) {
          console.error('Failed to parse user info:', e);
        }
      }
    },
    handleLogout() {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      this.user = null;
      this.$router.push('/login');
    },
    show(options) {
      return new Promise((resolve) => {
        this.confirmModal = {
          visible: true,
          title: options.title || '提示',
          content: options.content || '',
          confirmText: options.confirmText || '确定',
          cancelText: options.cancelText || '取消',
          resolve
        };
      });
    },
    handleConfirm() {
      if (this.confirmModal.resolve) {
        this.confirmModal.resolve(true);
      }
    },
    handleCancel() {
      if (this.confirmModal.resolve) {
        this.confirmModal.resolve(false);
      }
    }
  }
}
</script>

<style>
/* Global Reset & Base Styles */
* {
  box-sizing: border-box;
}

html, body {
  margin: 0;
  padding: 0;
  height: 100%;
  width: 100%;
  overflow-x: hidden;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
  color: #333;
  background-color: #f5f7fa;
}

a { text-decoration: none; color: inherit; }

/* PC Layout Wrapper */
.app-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* Header Styles */
.pc-header {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  position: sticky;
  top: 0;
  z-index: 1000;
}

/* Header 过渡动画 */
.header-fade-enter-active,
.header-fade-leave-active {
  transition: opacity 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94), 
              transform 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.header-fade-enter-from {
  opacity: 0;
  transform: translateY(-20px);
}

.header-fade-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.brand {
  display: flex;
  align-items: center;
  cursor: pointer;
  font-weight: bold;
  font-size: 20px;
  color: #333;
}

.brand-text {
  margin-left: 10px;
}

.pc-nav {
  display: flex;
  gap: 30px;
  flex: 1;
  justify-content: center;
}

.nav-item {
  font-size: 16px;
  color: #666;
  font-weight: 500;
  transition: color 0.2s;
  padding: 5px 0;
}

.nav-item:hover {
  color: #00cc99;
}

.nav-item.active {
  color: #00cc99;
  border-bottom: 2px solid #00cc99;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.username {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.logout-btn {
  background: #f5f5f5;
  border: none;
  padding: 6px 16px;
  border-radius: 6px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  transition: all 0.2s;
}

.logout-btn:hover {
  background: #e0e0e0;
  color: #333;
}

/* Main Content Centering */
.main-content {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 30px auto;
  padding: 0 20px;
}

.main-content.no-header {
  margin: 0;
  padding: 0;
  max-width: 100%;
  height: 100vh;
  overflow: hidden;
}

/* Helper Utility Classes */
.container {
  /* Override Uniapp-like full width */
  width: 100%;
}

/* Button Common Styles */
button {
  cursor: pointer;
  transition: all 0.2s;
}
button:active {
  transform: translateY(1px);
}

/* Scrollbar nicer style */
::-webkit-scrollbar {
  width: 8px;
}
::-webkit-scrollbar-track {
  background: #f1f1f1; 
}
::-webkit-scrollbar-thumb {
  background: #ccc; 
  border-radius: 4px;
}
::-webkit-scrollbar-thumb:hover {
  background: #aaa; 
}
</style>
