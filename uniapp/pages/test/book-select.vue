<template>
  <view class="container">
    <view class="header-bar">
      <text class="title">选择书籍</text>
      <button class="back-btn" size="mini" @click="goBack">返回</button>
    </view>

    <!-- Loading State -->
    <view v-if="loading" class="loading-container">
      <uni-load-more status="loading"></uni-load-more>
    </view>

    <view v-else class="list-content">
      <!-- Empty State -->
      <view v-if="allBooks.length === 0" class="empty-state">
        暂无书籍
      </view>

      <!-- Book Cards -->
      <view v-for="book in allBooks" :key="book.id" class="book-item">
        <view class="book-main">
          <view class="book-title-row">
            <text class="book-name">{{ book.bookName }}</text>
            <text class="book-count">{{ book.cardCount || 0 }}词</text>
          </view>
          <text class="book-desc">{{ book.bookDescription || '暂无描述' }}</text>
          <text class="book-author">作者: {{ book.bookAuthor || '未知作者' }}</text>
        </view>
        
        <view class="book-actions">
          <button 
            v-if="!isSelected(book.id)" 
            size="mini" 
            class="select-btn" 
            @click="handleSelect(book)"
            :disabled="selecting"
          >
            选择
          </button>
          <text v-else class="selected-badge">✓ 已选择</text>
        </view>
      </view>
    </view>
  </view>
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
  onLoad() {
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
        this.myBookIds = new Set(myBooks.map(book => String(book.id)));
      } catch (error) {
        console.error('加载失败:', error);
        uni.showToast({
          title: '加载失败',
          icon: 'none'
        });
      } finally {
        this.loading = false;
      }
    },
    isSelected(bookId) {
      return this.myBookIds.has(String(bookId));
    },
    async handleSelect(book) {
      if (this.selecting) return;
      
      this.selecting = true;
      try {
        await BookService.selectBook(book.id);
        // 添加到已选择集合
        this.myBookIds.add(String(book.id));
        uni.showToast({
          title: `已选择《${book.bookName}》`,
          icon: 'success'
        });
      } catch (error) {
        console.error('选择失败:', error);
        uni.showToast({
          title: '选择失败',
          icon: 'none'
        });
      } finally {
        this.selecting = false;
      }
    },
    goBack() {
      uni.navigateBack();
    }
  }
}
</script>

<style scoped>
.container { 
  background-color: #f5f7fa; 
  min-height: 100vh; 
  padding: 20rpx; 
}

.header-bar { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  margin-bottom: 30rpx; 
}

.title { 
  font-size: 36rpx; 
  font-weight: bold; 
  color: #333; 
}

.back-btn {
  background-color: #f5f5f5;
  color: #666;
  border-radius: 30rpx;
}

.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 100rpx 0;
}

.book-item { 
  background: #fff; 
  padding: 30rpx; 
  border-radius: 20rpx; 
  margin-bottom: 20rpx; 
  box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.05); 
}

.book-title-row { 
  display: flex; 
  justify-content: space-between; 
  margin-bottom: 10rpx; 
}

.book-name { 
  font-size: 34rpx; 
  font-weight: bold; 
  color: #333; 
}

.book-count { 
  font-size: 24rpx; 
  color: #00cc99; 
  background: #e6fffa; 
  padding: 4rpx 12rpx; 
  border-radius: 8rpx; 
}

.book-desc { 
  font-size: 28rpx; 
  color: #666; 
  display: block; 
  margin-bottom: 10rpx; 
}

.book-author { 
  font-size: 24rpx; 
  color: #999; 
}

.book-actions { 
  display: flex; 
  justify-content: flex-end; 
  margin-top: 20rpx; 
  border-top: 1px solid #eee; 
  padding-top: 20rpx; 
}

.select-btn {
  background-color: #00cc99;
  color: #fff;
  border-radius: 30rpx;
}

.select-btn:disabled {
  opacity: 0.6;
}

.selected-badge {
  color: #00cc99;
  font-size: 28rpx;
  font-weight: 500;
}

.empty-state { 
  text-align: center; 
  color: #999; 
  margin-top: 100rpx; 
}
</style>

