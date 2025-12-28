<template>
  <div class="form-container">
    <div class="form-card">
      <h2 class="form-title">{{ isEdit ? '编辑书籍' : '新建书籍' }}</h2>
      
      <div class="form-group">
        <label class="label">书籍名称 <span class="required">*</span></label>
        <input class="input" v-model="form.bookName" placeholder="例如：考研英语核心词汇" />
      </div>
      
      <div class="form-group">
        <label class="label">作者</label>
        <input class="input" v-model="form.bookAuthor" placeholder="例如：俞敏洪" />
      </div>
      
      <div class="form-group">
        <label class="label">书籍描述</label>
        <textarea class="textarea" v-model="form.bookDescription" placeholder="请输入书籍描述..."></textarea>
      </div>

      <div class="form-actions">
        <button class="btn cancel" @click="$router.back()">取消</button>
        <button class="btn save" @click="handleSave">保存</button>
      </div>
    </div>
  </div>
</template>

<script>
import BookService from '@/services/BookService.js';

export default {
  data() {
    return {
      isEdit: false,
      form: {
        id: null,
        bookName: '',
        bookAuthor: '',
        bookDescription: ''
      }
    }
  },
  async mounted() {
    // 检查管理员权限
    const userStr = localStorage.getItem('user');
    let isAdmin = false;
    if (userStr) {
      try {
        const user = JSON.parse(userStr);
        isAdmin = user.isAdmin === 1;
      } catch (e) {
        console.error('Failed to parse user info:', e);
      }
    }
    
    if (!isAdmin) {
      // 非管理员不能访问创建/编辑书籍页面
      this.$message.error('只有管理员可以创建或编辑书籍');
      this.$router.push('/pages/test/book-list');
      return;
    }
    
    const options = this.$route.query;
    if (options.id) {
      this.isEdit = true;
      // 确保表单中有 id（避免后续更新缺少 id）
      this.form.id = options.id;
      // 获取书籍数据：如果是管理员，获取所有书籍；否则获取当前用户的书籍
      let books;
      if (isAdmin) {
        books = await BookService.getAllBooks();
      } else {
        books = await BookService.getBooks();
      }
      const book = books.find(b => b.id == options.id);
      if(book) {
        this.form = { ...book };
      }
    }
  },
  methods: {
    async handleSave() {
      if (!this.form.bookName || this.form.bookName.trim() === '') {
        this.$message.error('书名不能为空');
        return;
      }

      try {
        if (this.isEdit) {
          // 双重保险：如果未带上 id，则从路由补回
          if (!this.form.id && this.$route.query.id) {
            this.form.id = this.$route.query.id;
          }
          await BookService.updateBook(this.form);
        } else {
          await BookService.addBook(this.form);
        }
        console.log('保存成功');
        // 如果有返回路径，则返回到指定路径，否则返回上一页
        const returnPath = this.$route.query.returnPath;
        if (returnPath) {
          this.$router.push(returnPath);
        } else {
          this.$router.back();
        }
      } catch (e) {
        // 错误已在 request.js 中通过 alert 显示，这里不再重复显示
        console.error('操作失败:', e);
      }
    }
  }
}
</script>

<style scoped>
.form-container {
    display: flex;
    justify-content: center;
    padding: 40px 20px;
}

.form-card {
    width: 100%;
    max-width: 700px;
    background: #fff;
    padding: 50px 40px;
    border-radius: 16px;
    box-shadow: 0 4px 24px rgba(0,0,0,0.08);
    animation: slideUp 0.3s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.form-title {
    margin-top: 0;
    margin-bottom: 40px;
    font-size: 28px;
    color: #333;
    text-align: center;
    font-weight: 600;
}

.form-group { 
    margin-bottom: 28px; 
}

.label { 
    display: block; 
    font-size: 15px; 
    font-weight: 600; 
    color: #444; 
    margin-bottom: 10px; 
}

.required { 
    color: #ff4d4f; 
    margin-left: 2px;
}

.input, .textarea {
    width: 100%;
    border: 2px solid #e0e0e0;
    border-radius: 8px;
    padding: 12px 16px;
    font-size: 15px;
    transition: all 0.2s;
    font-family: inherit;
    background: #fafafa;
}

.input:focus, .textarea:focus {
    border-color: #00cc99;
    outline: none;
    box-shadow: 0 0 0 4px rgba(0,204,153,0.1);
    background: #fff;
}

.input { 
    height: 48px; 
}

.textarea { 
    height: 140px; 
    resize: vertical; 
    line-height: 1.6;
}

.form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 15px;
    margin-top: 50px;
    padding-top: 30px;
    border-top: 1px solid #eee;
}

.btn {
    padding: 12px 32px;
    border-radius: 8px;
    border: none;
    font-size: 15px;
    cursor: pointer;
    font-weight: 500;
    transition: all 0.2s;
}

.btn.cancel { 
    background: #f5f5f5; 
    color: #666; 
}

.btn.cancel:hover { 
    background: #e8e8e8; 
    transform: translateY(-1px);
}

.btn.save { 
    background: #00cc99; 
    color: #fff; 
    box-shadow: 0 4px 12px rgba(0,204,153,0.3);
}

.btn.save:hover { 
    background: #00b386; 
    transform: translateY(-1px);
    box-shadow: 0 6px 16px rgba(0,204,153,0.4);
}
</style>
