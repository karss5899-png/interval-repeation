<template>
  <div class="form-container">
    <div class="form-card">
      <h2 class="form-title">{{ isEdit ? '编辑卡片' : '新建卡片' }}</h2>
      
      <div class="form-group">
        <label class="label">标题 (问题/正面) <span class="required">*</span></label>
        <input class="input" v-model="form.title" placeholder="例如: Abandon" />
      </div>
      
      <div class="form-group">
        <label class="label">内容 (答案/背面)</label>
        <textarea class="textarea" v-model="form.content" placeholder="例如: v. 放弃，遗弃"></textarea>
      </div>

      <div class="form-actions">
        <button class="btn cancel" @click="$router.back()">取消</button>
        <button class="btn save" @click="handleSave">保存卡片</button>
      </div>
    </div>
  </div>
</template>

<script>
import CardService from '@/services/CardService.js';

export default {
  data() {
    return {
      isEdit: false,
      form: {
        id: null,
        bookId: null,
        title: '',
        content: ''
      }
    }
  },
  async mounted() {
    const options = this.$route.query;
    this.form.bookId = parseInt(options.bookId);

    if (options.id) {
      this.isEdit = true;
      this.form.id = parseInt(options.id);
      const card = await CardService.getCardById(this.form.id);
      if (card) {
        this.form.title = card.cardTitle;
        this.form.content = card.cardContent;
      }
    }
  },
  methods: {
    async handleSave() {
      if (!this.form.title || this.form.title.trim() === '') {
        this.$message.error('标题不能为空');
        return;
      }

      try {
        let success = false;
        if (this.isEdit) {
          success = await CardService.updateCard({
            id: this.form.id,
            title: this.form.title,
            content: this.form.content
          });
        } else {
          success = await CardService.addCard({
            bookId: this.form.bookId,
            title: this.form.title,
            content: this.form.content
          });
        }

        if (success) {
          console.log('保存成功');
          // 如果有返回路径，则返回到指定路径，否则返回上一页
          const returnPath = this.$route.query.returnPath;
          if (returnPath) {
            this.$router.push(returnPath);
          } else {
            this.$router.back();
          }
        } else {
          this.$message.error('保存失败：操作未成功');
        }
      } catch (e) {
        // 错误已在 request.js 中通过 alert 显示，这里不再重复显示
        console.error('保存失败:', e.message || e);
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
    border-color: #007aff;
    outline: none;
    box-shadow: 0 0 0 4px rgba(0,122,255,0.1);
    background: #fff;
}

.input { 
    height: 48px; 
}

.textarea { 
    height: 180px; 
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
    background: #007aff; 
    color: #fff; 
    box-shadow: 0 4px 12px rgba(0,122,255,0.3);
}

.btn.save:hover { 
    background: #0069d9; 
    transform: translateY(-1px);
    box-shadow: 0 6px 16px rgba(0,122,255,0.4);
}
</style>
