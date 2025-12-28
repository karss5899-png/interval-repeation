<template>
  <div class="login-container">
    <div class="login-card">
      <h2>登录</h2>
      <form @submit.prevent="handleLogin" class="login-form">
        <div class="form-group">
          <label class="form-label">用户名</label>
          <input 
            type="text" 
            class="form-input" 
            v-model="form.username" 
            placeholder="请输入用户名"
            required
          />
        </div>
        <div class="form-group">
          <label class="form-label">密码</label>
          <input 
            type="password" 
            class="form-input" 
            v-model="form.password" 
            placeholder="请输入密码"
            required
          />
        </div>
        <div class="form-actions">
          <button type="submit" class="btn btn-primary" :disabled="loading">
            {{ loading ? '登录中...' : '登录' }}
          </button>
          <button type="button" class="btn btn-secondary" @click="$router.push('/register')">
            去注册
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import UserService from '@/services/UserService';

export default {
  name: 'Login',
  data() {
    return {
      form: {
        username: '',
        password: ''
      },
      loading: false
    };
  },
  methods: {
    async handleLogin() {
      if (!this.form.username || !this.form.password) {
        this.$message.error('请填写用户名和密码');
        return;
      }

      this.loading = true;
      try {
        const user = await UserService.login(this.form);
        this.$message.success('登录成功');
        // 保存用户信息和token
        localStorage.setItem('user', JSON.stringify(user));
        localStorage.setItem('token', user.token);
        // 通知 App 组件更新用户信息
        window.dispatchEvent(new Event('user-login'));
        this.$router.push('/');
      } catch (error) {
        // 错误已在 request.js 中通过 alert 显示，这里不再重复显示
        console.error('Login error:', error);
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  width: 100vw;
  position: fixed;
  top: 0;
  left: 0;
  background: linear-gradient(135deg, #f5f7fa 0%, #e8f5e9 100%);
  margin: 0;
  padding: 0;
}

.login-card {
  width: 100%;
  max-width: 420px;
  padding: 50px 40px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  animation: slideUp 0.6s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

h2 {
  text-align: center;
  margin-bottom: 40px;
  font-size: 28px;
  color: #333;
  font-weight: 600;
}

.login-form {
  width: 100%;
}

.form-group {
  margin-bottom: 24px;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #444;
  margin-bottom: 8px;
}

.form-input {
  width: 100%;
  height: 48px;
  padding: 12px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 15px;
  transition: all 0.2s;
  background: #fafafa;
  box-sizing: border-box;
}

.form-input:focus {
  border-color: #00cc99;
  outline: none;
  box-shadow: 0 0 0 4px rgba(0,204,153,0.1);
  background: #fff;
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 32px;
}

.btn {
  flex: 1;
  height: 48px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-primary {
  background: #00cc99;
  color: #fff;
  box-shadow: 0 4px 12px rgba(0,204,153,0.3);
}

.btn-primary:hover:not(:disabled) {
  background: #00b386;
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(0,204,153,0.4);
}

.btn-secondary {
  background: #f5f5f5;
  color: #666;
}

.btn-secondary:hover {
  background: #e8e8e8;
}
</style>

