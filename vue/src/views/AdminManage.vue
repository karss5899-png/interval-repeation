<template>
  <div class="admin-manage-container">
    <div class="manage-card">
      <!-- 标签页切换 -->
      <div class="tabs">
        <button 
          class="tab-btn" 
          :class="{ active: activeTab === 'book' }"
          @click="activeTab = 'book'"
        >
          书籍管理
        </button>
        <button 
          class="tab-btn" 
          :class="{ active: activeTab === 'card' }"
          @click="activeTab = 'card'"
        >
          卡片管理
        </button>
        <button 
          class="tab-btn" 
          :class="{ active: activeTab === 'file' }"
          @click="activeTab = 'file'"
        >
          文件管理
        </button>
        <button 
          class="tab-btn" 
          :class="{ active: activeTab === 'user' }"
          @click="activeTab = 'user'"
        >
          用户管理
        </button>
      </div>

      <!-- 内容区域 -->
      <div class="tab-content">
        <BookManage v-if="activeTab === 'book'" />
        <CardManage v-if="activeTab === 'card'" />
        <FileManage v-if="activeTab === 'file'" />
        <UserManageComponent v-if="activeTab === 'user'" />
      </div>
    </div>
  </div>
</template>

<script>
import BookManage from '@/components/admin/BookManage.vue';
import CardManage from '@/components/admin/CardManage.vue';
import FileManage from '@/components/admin/FileManage.vue';
import UserManageComponent from '@/components/admin/UserManageComponent.vue';

export default {
  name: 'AdminManage',
  components: {
    BookManage,
    CardManage,
    FileManage,
    UserManageComponent
  },
  data() {
    return {
      activeTab: 'book'
    };
  }
};
</script>

<style scoped>
.admin-manage-container {
  max-width: 1400px;
  margin: -30px auto 0;
  padding: 0;
}

.manage-card {
  background: white;
  border-radius: 0;
  box-shadow: none;
  padding: 16px 20px;
}

/* 标签页样式 */
.tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 16px;
  border-bottom: 1px solid #e0e0e0;
}

.tab-btn {
  background: none;
  border: none;
  padding: 8px 16px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  margin-bottom: -1px;
  transition: all 0.2s;
}

.tab-btn:hover {
  color: #00cc99;
}

.tab-btn.active {
  color: #00cc99;
  border-bottom-color: #00cc99;
  font-weight: 500;
}

.tab-content {
  min-height: 400px;
}
</style>

