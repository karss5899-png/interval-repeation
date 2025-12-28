<template>
  <div class="container">
    <div class="page-header">
      <h2 class="page-title">选择书籍</h2>
      <button class="back-btn" @click="$router.back()">
        <uni-icons type="back" size="18" />
        返回
      </button>
    </div>

    <!-- Loading State -->
    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <p class="loading-text">加载中...</p>
    </div>

    <div v-else class="book-grid">
      <!-- Empty State -->
      <div v-if="allBooks.length === 0" class="empty-state">
        <uni-icons type="compose" size="48" color="#ddd" />
        <p>暂无书籍</p>
      </div>

      <!-- Book Cards -->
      <div v-for="book in allBooks" :key="book.id" class="book-card">
        <div class="book-top">
          <div class="book-icon-placeholder">{{ book.bookName ? book.bookName.charAt(0) : '?' }}</div>
          <div class="book-info">
            <div class="book-header-row">
              <span class="book-name" :title="book.bookName">{{ book.bookName }}</span>
              <span class="book-count">{{ book.cardCount || 0 }} 词</span>
            </div>
            <span class="book-author">{{ book.bookAuthor || '未知作者' }}</span>
          </div>
        </div>
        <div class="book-desc">{{ book.bookDescription || '暂无描述...' }}</div>
        
        <div class="book-footer">
          <button 
            v-if="!isSelected(book.id)" 
            class="btn-select" 
            @click="handleSelect(book)"
            :disabled="selecting"
          >
            <uni-icons type="plus" size="16" color="#fff" style="margin-right: 5px;"/>
            选择
          </button>
          <span v-else class="selected-badge">
            <uni-icons type="checkmarkempty" size="16" color="#00cc99" style="margin-right: 5px;"/>
            已选择
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import BookService from '@/services/BookService.js';

export default {
  data() {
    return {
      allBooks: [],
      myBookIds: new Set(), // 已选择的书籍ID集合
      loading: false,
      selecting: false
    }
  },
  mounted() {
    this.loadData();
  },
  methods: {
    async loadData() {
      this.loading = true;
      try {
        // 并行加载所有书籍和我的书籍
        const [allBooks, myBooks] = await Promise.all([
          BookService.getAllBooks(),
          BookService.getBooks()
        ]);
        
        this.allBooks = allBooks;
        // 将我的书籍ID存入Set，用于快速判断
        this.myBookIds = new Set(myBooks.map(book => book.id));
      } catch (error) {
        console.error('加载失败:', error);
      } finally {
        this.loading = false;
      }
    },
    isSelected(bookId) {
      return this.myBookIds.has(bookId);
    },
    async handleSelect(book) {
      if (this.selecting) return;
      
      this.selecting = true;
      try {
        await BookService.selectBook(book.id);
        // 添加到已选择集合
        this.myBookIds.add(book.id);
        this.$message.success(`已选择《${book.bookName}》`);
      } catch (error) {
        console.error('选择失败:', error);
      } finally {
        this.selecting = false;
      }
    }
  }
}
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}
.page-title { 
  font-size: 24px; 
  color: #333; 
  margin: 0; 
}

.back-btn {
  background: #f5f5f5;
  border: none;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
  color: #666;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 5px;
  transition: all 0.2s;
}
.back-btn:hover {
  background: #e8e8e8;
}

/* Loading State */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  min-height: 400px;
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #00cc99;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  color: #666;
  font-size: 15px;
  margin: 0;
}

/* Grid Layout */
.book-grid { 
  display: grid; 
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); 
  gap: 25px; 
}

@media (max-width: 768px) {
  .book-grid {
    grid-template-columns: 1fr;
  }
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
}

.book-card { 
  background: #fff; 
  padding: 20px; 
  border-radius: 12px; 
  box-shadow: 0 2px 8px rgba(0,0,0,0.04); 
  border: 1px solid transparent;
  transition: all 0.2s;
  display: flex;
  flex-direction: column;
  height: 200px;
}
.book-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.08);
  border-color: #e0e0e0;
}

.book-top { display: flex; align-items: flex-start; margin-bottom: 15px; }

.book-icon-placeholder {
  width: 48px;
  height: 48px;
  background: #e6fffa;
  color: #00cc99;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
  margin-right: 15px;
  flex-shrink: 0;
}

.book-info { flex: 1; overflow: hidden; }
.book-header-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px; }
.book-name { font-size: 16px; font-weight: bold; color: #333; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.book-count { font-size: 12px; color: #00cc99; background: #f0fcf9; padding: 2px 6px; border-radius: 4px; flex-shrink: 0; margin-left: 8px;}
.book-author { font-size: 13px; color: #999; display: block; }

.book-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
  flex: 1;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  line-clamp: 3;
  -webkit-box-orient: vertical;
  margin-bottom: 15px;
}

.book-footer { 
  display: flex; 
  justify-content: flex-end; 
  gap: 10px; 
  border-top: 1px solid #f5f5f5; 
  padding-top: 15px; 
}

.btn-select {
  background-color: #00cc99;
  color: #fff;
  border: none;
  border-radius: 6px;
  padding: 8px 16px;
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
  transition: all 0.2s;
}
.btn-select:hover:not(:disabled) {
  background-color: #00b386;
}
.btn-select:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.selected-badge {
  display: flex;
  align-items: center;
  color: #00cc99;
  font-size: 14px;
  font-weight: 500;
}

.empty-state { 
  grid-column: 1 / -1; 
  text-align: center; 
  padding: 60px; 
  background: #fff; 
  border-radius: 12px; 
  color: #999; 
  display: flex; 
  flex-direction: column; 
  align-items: center; 
  gap: 15px;
}
</style>

