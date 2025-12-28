<template>
  <div class="user-manage-container">
    <div class="manage-card">
      <div class="page-header">
        <h1>用户管理</h1>
        <button class="btn-secondary" @click="loadUserList" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>刷新</span>
        </button>
      </div>

      <!-- 搜索和筛选区域 -->
      <div class="search-section">
        <div class="search-box">
          <input 
            v-model="searchKeyword" 
            type="text" 
            placeholder="搜索用户名..." 
            class="search-input"
            @keyup.enter="handleSearch"
          />
        </div>
        <div class="filter-box">
          <select v-model="filterAdmin" class="filter-select">
            <option value="">全部</option>
            <option value="true">管理员</option>
            <option value="false">普通用户</option>
          </select>
        </div>
        <button class="btn-search" @click="handleSearch" :disabled="loading">
          搜索
        </button>
        <button class="btn-reset" @click="handleReset" :disabled="loading">
          重置
        </button>
      </div>

      <!-- 用户列表 -->
      <div v-if="userList && userList.length > 0" class="user-list">
        <table class="user-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>用户名</th>
              <th>昵称</th>
              <th>头像</th>
              <th>管理员</th>
              <th>创建时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in userList" :key="user.id">
              <td>{{ user.id }}</td>
              <td>{{ user.username }}</td>
              <td>{{ user.nickname || '-' }}</td>
              <td>
                <img 
                  v-if="user.avatar" 
                  :src="user.avatar" 
                  alt="头像" 
                  class="avatar-img"
                />
                <span v-else>-</span>
              </td>
              <td>
                <span v-if="user.isAdmin === 1" class="admin-badge">是</span>
                <span v-else class="user-badge">否</span>
              </td>
              <td>{{ formatDate(user.createTime) }}</td>
              <td>
                <div class="action-buttons">
                  <button class="btn-edit" @click="showEditModal(user)">编辑</button>
                  <button 
                    v-if="user.isAdmin !== 1" 
                    class="btn-admin" 
                    @click="handleToggleAdmin(user, true)"
                    title="设为管理员"
                  >
                    设为管理员
                  </button>
                  <button 
                    v-else 
                    class="btn-remove-admin" 
                    @click="handleToggleAdmin(user, false)"
                    title="移除管理员"
                  >
                    移除管理员
                  </button>
                  <button 
                    v-if="user.isAdmin !== 1" 
                    class="btn-delete" 
                    @click="handleDelete(user.id)"
                  >
                    删除
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 空状态 -->
      <div v-else-if="!loading" class="empty-state">
        <p>{{ hasSearchCondition ? '未找到匹配的用户' : '暂无用户' }}</p>
      </div>

      <!-- 分页组件 -->
      <div v-if="pageData && pageData.total > 0" class="pagination-wrapper">
        <div class="pagination-info">
          共 {{ pageData.total }} 条，每页 {{ pageData.size }} 条，第 {{ pageData.current }} / {{ pageData.pages }} 页
        </div>
        <div class="pagination">
          <button 
            class="page-btn" 
            :disabled="pageData.current <= 1 || loading"
            @click="changePage(pageData.current - 1)"
          >
            上一页
          </button>
          <span class="page-info">{{ pageData.current }} / {{ pageData.pages }}</span>
          <button 
            class="page-btn" 
            :disabled="pageData.current >= pageData.pages || loading"
            @click="changePage(pageData.current + 1)"
          >
            下一页
          </button>
        </div>
      </div>
    </div>

    <!-- 编辑用户对话框 -->
    <div v-if="showEdit" class="modal-overlay" @click="closeEditModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h2>编辑用户</h2>
          <button class="close-btn" @click="closeEditModal">×</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>用户名：</label>
            <input v-model="editForm.username" type="text" disabled class="form-input" />
          </div>
          <div class="form-group">
            <label>昵称：</label>
            <input v-model="editForm.nickname" type="text" placeholder="请输入昵称" class="form-input" />
          </div>
          <div class="form-group">
            <label>头像URL：</label>
            <input v-model="editForm.avatar" type="text" placeholder="请输入头像URL（可选）" class="form-input" />
          </div>
          <div class="form-group">
            <label>新密码：</label>
            <input 
              v-model="editForm.password" 
              type="password" 
              placeholder="留空则不修改密码" 
              class="form-input" 
            />
            <p class="form-hint">留空则不修改密码</p>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn-secondary" @click="closeEditModal">取消</button>
          <button class="btn-primary" @click="handleUpdate" :disabled="saving">
            <span v-if="saving">保存中...</span>
            <span v-else>保存</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import UserService from '@/services/UserService';
import AdminService from '@/services/AdminService';
import message from '@/utils/message';

export default {
  name: 'UserManage',
  data() {
    return {
      userList: [],
      loading: false,
      showEdit: false,
      saving: false,
      searchKeyword: '',
      filterAdmin: '',
      pageData: {
        current: 1,
        size: 10,
        total: 0,
        pages: 0
      },
      editForm: {
        id: null,
        username: '',
        nickname: '',
        avatar: '',
        password: ''
      }
    };
  },
  computed: {
    hasSearchCondition() {
      return (this.searchKeyword && this.searchKeyword.trim()) || this.filterAdmin !== '';
    }
  },
  mounted() {
    this.loadUserList();
  },
  methods: {
    async loadUserList() {
      this.loading = true;
      try {
        // 构建查询参数
        const params = {
          current: this.pageData.current,
          size: this.pageData.size
        };
        if (this.searchKeyword && this.searchKeyword.trim()) {
          params.username = this.searchKeyword.trim();
        }
        if (this.filterAdmin !== '') {
          params.isAdmin = this.filterAdmin === 'true';
        }
        
        const result = await UserService.getUserListPage(params);
        this.userList = result.records || [];
        this.pageData = {
          current: result.current || 1,
          size: result.size || 10,
          total: result.total || 0,
          pages: result.pages || 0
        };
      } catch (error) {
        message.error('加载用户列表失败: ' + (error.message || '未知错误'));
      } finally {
        this.loading = false;
      }
    },
    handleSearch() {
      this.pageData.current = 1;
      this.loadUserList();
    },
    handleReset() {
      this.searchKeyword = '';
      this.filterAdmin = '';
      this.pageData.current = 1;
      this.loadUserList();
    },
    changePage(page) {
      if (page < 1 || page > this.pageData.pages) return;
      this.pageData.current = page;
      this.loadUserList();
    },
    async handleToggleAdmin(user, makeAdmin) {
      const action = makeAdmin ? '设为管理员' : '移除管理员';
      const confirmMsg = `确定要将用户 "${user.username}" ${action}吗？`;
      
      if (!confirm(confirmMsg)) {
        return;
      }
      
      try {
        if (makeAdmin) {
          await AdminService.addAdmin({ userId: user.id });
          message.success(`已将 "${user.username}" 设为管理员`);
        } else {
          await AdminService.removeAdmin(user.id);
          message.success(`已移除 "${user.username}" 的管理员权限`);
        }
        // 重新加载用户列表
        await this.loadUserList();
      } catch (error) {
        message.error(`${action}失败: ` + (error.message || '未知错误'));
      }
    },
    showEditModal(user) {
      this.editForm = {
        id: user.id,
        username: user.username,
        nickname: user.nickname || '',
        avatar: user.avatar || '',
        password: ''
      };
      this.showEdit = true;
    },
    closeEditModal() {
      this.showEdit = false;
      this.editForm = {
        id: null,
        username: '',
        nickname: '',
        avatar: '',
        password: ''
      };
    },
    async handleUpdate() {
      if (!this.editForm.id) {
        message.error('用户ID不能为空');
        return;
      }

      this.saving = true;
      try {
        // 如果密码为空，则不传递密码字段
        const updateData = {
          id: this.editForm.id,
          nickname: this.editForm.nickname,
          avatar: this.editForm.avatar
        };
        if (this.editForm.password && this.editForm.password.trim() !== '') {
          updateData.password = this.editForm.password;
        }

        await UserService.updateUser(updateData);
        message.success('更新成功');
        this.closeEditModal();
        this.loadUserList();
      } catch (error) {
        message.error('更新失败: ' + (error.message || '未知错误'));
      } finally {
        this.saving = false;
      }
    },
    async handleDelete(userId) {
      if (!confirm('确定要删除该用户吗？此操作不可恢复！')) {
        return;
      }

      try {
        await UserService.deleteUser(userId);
        message.success('删除成功');
        this.loadUserList();
      } catch (error) {
        message.error('删除失败: ' + (error.message || '未知错误'));
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return '-';
      const date = new Date(dateStr);
      return date.toLocaleString('zh-CN');
    }
  }
};
</script>

<style scoped>
.user-manage-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.manage-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 40px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 28px;
  color: #333;
  margin: 0;
}

.btn-secondary {
  background: #f5f5f5;
  color: #666;
  border: none;
  padding: 10px 20px;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-secondary:hover:not(:disabled) {
  background: #e0e0e0;
}

.btn-secondary:disabled {
  background: #f5f5f5;
  color: #ccc;
  cursor: not-allowed;
}

.user-list {
  overflow-x: auto;
}

.user-table {
  width: 100%;
  border-collapse: collapse;
}

.user-table thead {
  background: #f8f9fa;
}

.user-table th {
  padding: 12px;
  text-align: left;
  font-weight: 600;
  color: #333;
  border-bottom: 2px solid #e0e0e0;
  white-space: nowrap;
}

.user-table td {
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  color: #666;
}

.user-table tbody tr:hover {
  background: #f8f9fa;
}

.avatar-img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.admin-badge {
  display: inline-block;
  padding: 4px 8px;
  background: #ff4757;
  color: white;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.user-badge {
  display: inline-block;
  padding: 4px 8px;
  background: #e0e0e0;
  color: #666;
  border-radius: 4px;
  font-size: 12px;
}

.btn-edit {
  background: #00cc99;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  margin-right: 8px;
  transition: background 0.2s;
}

.btn-edit:hover {
  background: #00b386;
}

.btn-delete {
  background: #ff4757;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-delete:hover {
  background: #ee5a6f;
}

.btn-admin {
  background: #007aff;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  margin-right: 8px;
  transition: background 0.2s;
}

.btn-admin:hover {
  background: #0069d9;
}

.btn-remove-admin {
  background: #ff9500;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  margin-right: 8px;
  transition: background 0.2s;
}

.btn-remove-admin:hover {
  background: #e6850e;
}

.action-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  align-items: center;
}

.search-section {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  align-items: center;
}

.search-box {
  flex: 1;
  max-width: 400px;
}

.search-input {
  width: 100%;
  padding: 10px 15px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
  transition: border-color 0.2s;
}

.search-input:focus {
  outline: none;
  border-color: #00cc99;
}

.filter-box {
  min-width: 150px;
}

.filter-select {
  width: 100%;
  padding: 10px 15px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 14px;
  background: white;
  cursor: pointer;
  transition: border-color 0.2s;
}

.filter-select:focus {
  outline: none;
  border-color: #00cc99;
}

.btn-search {
  background: #00cc99;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
  min-width: 80px;
}

.btn-search:hover:not(:disabled) {
  background: #00b386;
}

.btn-search:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.btn-reset {
  background: #f5f5f5;
  color: #666;
  border: none;
  padding: 10px 20px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
  min-width: 80px;
}

.btn-reset:hover:not(:disabled) {
  background: #e0e0e0;
}

.btn-reset:disabled {
  background: #f5f5f5;
  color: #ccc;
  cursor: not-allowed;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

/* 模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e0e0e0;
}

.modal-header h2 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  color: #999;
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: background 0.2s;
}

.close-btn:hover {
  background: #f5f5f5;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #333;
}

.form-input {
  width: 100%;
  padding: 10px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-input:focus {
  outline: none;
  border-color: #00cc99;
}

.form-input:disabled {
  background: #f5f5f5;
  cursor: not-allowed;
}

.form-hint {
  margin: 4px 0 0 0;
  font-size: 12px;
  color: #999;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 20px;
  border-top: 1px solid #e0e0e0;
}

.btn-primary {
  background: #00cc99;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
  min-width: 80px;
}

.btn-primary:hover:not(:disabled) {
  background: #00b386;
}

.btn-primary:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.pagination-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e0e0e0;
}

.pagination-info {
  font-size: 14px;
  color: #666;
}

.pagination {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-btn {
  background: #f5f5f5;
  color: #666;
  border: none;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: #e0e0e0;
}

.page-btn:disabled {
  background: #f5f5f5;
  color: #ccc;
  cursor: not-allowed;
}

.page-info {
  font-size: 14px;
  color: #666;
  min-width: 80px;
  text-align: center;
}
</style>

