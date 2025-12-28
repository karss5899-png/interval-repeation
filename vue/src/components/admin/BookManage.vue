<template>
  <div class="book-manage">
    <div class="book-header">
      <h2>书籍管理</h2>
      <div class="header-actions">
        <button class="btn-primary" @click="goAddBook">
          创建书籍
        </button>
      </div>
    </div>

    <!-- 搜索条件区域 -->
    <div class="search-section">
      <div class="search-box">
        <input 
          v-model="searchKeyword" 
          type="text" 
          placeholder="搜索书名、描述或作者..." 
          class="search-input"
          @keyup.enter="handleSearch"
        />
      </div>
      <button class="btn-search" @click="handleSearch" :disabled="loading">
        查询
      </button>
      <button class="btn-reset" @click="handleReset" :disabled="loading">
        重置
      </button>
    </div>

    <!-- 书籍列表 -->
    <div v-if="bookList && bookList.length > 0" class="book-list">
      <table class="book-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>书名</th>
            <th>描述</th>
            <th>作者</th>
            <th>卡片数</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="book in bookList" :key="book.id">
            <td>{{ book.id }}</td>
            <td>{{ book.bookName }}</td>
            <td>{{ book.bookDescription || '-' }}</td>
            <td>{{ book.bookAuthor || '-' }}</td>
            <td>{{ book.cardCount || 0 }}</td>
            <td>{{ formatDate(book.createTime) }}</td>
            <td>
              <div class="action-buttons">
                <button class="btn-edit" @click="goEditBook(book)">编辑</button>
                <button class="btn-delete" @click="handleDelete(book)">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 空状态 -->
    <div v-else-if="!loading" class="empty-state">
      <p>{{ searchKeyword ? '未找到匹配的书籍' : '暂无书籍' }}</p>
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
</template>

<script>
import BookService from '@/services/BookService'
import message from '@/utils/message'

export default {
  name: 'BookManage',
  data() {
    return {
      bookList: [],
      loading: false,
      searchKeyword: '',
      pageData: {
        current: 1,
        size: 10,
        total: 0,
        pages: 0
      }
    }
  },
  mounted() {
    this.loadBookList()
  },
  methods: {
    async loadBookList() {
      this.loading = true
      try {
        // 分页查询书籍（管理员）
        const params = {
          current: this.pageData.current,
          size: this.pageData.size
        }
        if (this.searchKeyword && this.searchKeyword.trim()) {
          params.keyword = this.searchKeyword.trim()
        }
        
        const result = await BookService.getBooksPage(params)
        this.bookList = result.records || []
        this.pageData = {
          current: result.current || 1,
          size: result.size || 10,
          total: result.total || 0,
          pages: result.pages || 0
        }
      } catch (error) {
        message.error('加载书籍列表失败: ' + (error.message || '未知错误'))
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.pageData.current = 1
      this.loadBookList()
    },
    handleReset() {
      this.searchKeyword = ''
      this.pageData.current = 1
      this.loadBookList()
    },
    changePage(page) {
      if (page < 1 || page > this.pageData.pages) return
      this.pageData.current = page
      this.loadBookList()
    },
    goAddBook() {
      this.$router.push('/pages/test/book-form?returnPath=/admin/manage')
    },
    goEditBook(book) {
      this.$router.push(`/pages/test/book-form?id=${book.id}&returnPath=/admin/manage`)
    },
    async handleDelete(book) {
      const confirm = await this.$confirm({
        title: '确认删除',
        content: `确定删除《${book.bookName}》吗？此操作将永久删除书籍及其所有卡片！`,
        confirmText: '删除',
        cancelText: '取消'
      })
      
      if (confirm) {
        try {
          await BookService.deleteBook(book.id)
          message.success('删除成功')
          this.loadBookList()
        } catch (e) {
          console.error('删除失败:', e)
          message.error('删除失败: ' + (e.message || '未知错误'))
        }
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    }
  }
}
</script>

<style scoped>
.book-manage {
  padding: 12px 0;
}

.book-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.header-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.btn-primary {
  background: #00cc99;
  color: white;
  border: none;
  padding: 6px 14px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-primary:hover {
  background: #00b386;
}

.book-header h2 {
  font-size: 16px;
  color: #333;
  margin: 0;
  font-weight: 600;
}

.book-list {
  overflow-x: auto;
}

.book-table {
  width: 100%;
  border-collapse: collapse;
}

.book-table thead {
  background: #f8f9fa;
}

.book-table th {
  padding: 8px 10px;
  text-align: left;
  font-weight: 600;
  color: #333;
  border-bottom: 1px solid #e0e0e0;
  white-space: nowrap;
  font-size: 13px;
}

.book-table td {
  padding: 8px 10px;
  border-bottom: 1px solid #f0f0f0;
  color: #666;
  font-size: 13px;
}

.book-table tbody tr:hover {
  background: #f8f9fa;
}

.action-buttons {
  display: flex;
  gap: 6px;
}

.btn-edit {
  background: #00cc99;
  color: white;
  border: none;
  padding: 4px 10px;
  border-radius: 3px;
  font-size: 12px;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-edit:hover {
  background: #00b386;
}

.btn-delete {
  background: #ff4757;
  color: white;
  border: none;
  padding: 4px 10px;
  border-radius: 3px;
  font-size: 12px;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-delete:hover {
  background: #ee5a6f;
}

.btn-secondary {
  background: #f5f5f5;
  color: #666;
  border: none;
  padding: 6px 14px;
  border-radius: 4px;
  font-size: 13px;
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

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #999;
  font-size: 13px;
}

.search-section {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
  align-items: center;
}

.search-box {
  flex: 1;
  max-width: 400px;
}

.search-input {
  width: 100%;
  padding: 6px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 13px;
  box-sizing: border-box;
  transition: border-color 0.2s;
}

.search-input:focus {
  outline: none;
  border-color: #00cc99;
}

.btn-search {
  background: #00cc99;
  color: white;
  border: none;
  padding: 6px 14px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
  min-width: 70px;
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
  padding: 6px 14px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
  min-width: 70px;
}

.btn-reset:hover:not(:disabled) {
  background: #e0e0e0;
}

.btn-reset:disabled {
  background: #f5f5f5;
  color: #ccc;
  cursor: not-allowed;
}

.pagination-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid #e0e0e0;
}

.pagination-info {
  font-size: 13px;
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
  padding: 6px 14px;
  border-radius: 4px;
  font-size: 13px;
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
  font-size: 13px;
  color: #666;
  min-width: 60px;
  text-align: center;
}
</style>

