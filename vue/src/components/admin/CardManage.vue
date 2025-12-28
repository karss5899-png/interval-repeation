<template>
  <div class="card-manage">
    <div class="card-header">
      <h2>卡片管理</h2>
      <div class="header-actions">
        <button class="btn-primary" @click="showBookSelectDialog = true">
          创建卡片
        </button>
      </div>
    </div>

    <!-- 搜索条件区域 -->
    <div class="search-section">
      <div class="search-box">
        <input 
          v-model="searchKeyword" 
          type="text" 
          placeholder="搜索卡片标题或内容..." 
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

    <!-- 卡片列表 -->
    <div v-if="cardList && cardList.length > 0" class="card-list">
      <table class="card-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>标题</th>
            <th>内容</th>
            <th>所属书籍</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="card in cardList" :key="card.id">
            <td>{{ card.id }}</td>
            <td>{{ card.cardTitle || '-' }}</td>
            <td class="content-cell">{{ (card.cardContent || '-').substring(0, 50) }}{{ (card.cardContent && card.cardContent.length > 50) ? '...' : '' }}</td>
            <td>{{ card.bookName || '-' }}</td>
            <td>{{ formatDate(card.createTime) }}</td>
            <td>
              <div class="action-buttons">
                <button class="btn-edit" @click="goEditCard(card)">编辑</button>
                <button class="btn-delete" @click="handleDelete(card)">删除</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 空状态 -->
    <div v-else-if="!loading" class="empty-state">
      <p>{{ searchKeyword ? '未找到匹配的卡片' : '暂无卡片' }}</p>
    </div>

    <!-- 书籍选择对话框 -->
    <div v-if="showBookSelectDialog" class="modal-overlay" @click="showBookSelectDialog = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>选择书籍</h3>
          <button class="modal-close" @click="showBookSelectDialog = false">×</button>
        </div>
        <div class="modal-body">
          <div v-if="loadingBooks" class="loading-text">加载中...</div>
          <div v-else-if="bookList.length === 0" class="empty-text">暂无书籍</div>
          <div v-else class="book-select-list">
            <div 
              v-for="book in bookList" 
              :key="book.id" 
              class="book-select-item"
              @click="handleSelectBook(book)"
            >
              <div class="book-info">
                <div class="book-name">{{ book.bookName }}</div>
                <div class="book-meta">
                  <span v-if="book.bookAuthor">作者: {{ book.bookAuthor }}</span>
                  <span v-if="book.cardCount !== undefined"> | {{ book.cardCount }} 词</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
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
import CardService from '@/services/CardService'
import BookService from '@/services/BookService'
import message from '@/utils/message'

export default {
  name: 'CardManage',
  data() {
    return {
      cardList: [],
      loading: false,
      searchKeyword: '',
      pageData: {
        current: 1,
        size: 10,
        total: 0,
        pages: 0
      },
      showBookSelectDialog: false,
      bookList: [],
      loadingBooks: false
    }
  },
  mounted() {
    this.loadCardList()
  },
  methods: {
    async loadCardList() {
      this.loading = true
      try {
        // 分页查询卡片（管理员）
        const params = {
          current: this.pageData.current,
          size: this.pageData.size
        }
        if (this.searchKeyword && this.searchKeyword.trim()) {
          params.keyword = this.searchKeyword.trim()
        }
        
        const result = await CardService.getCardsPage(params)
        this.cardList = result.records || []
        this.pageData = {
          current: result.current || 1,
          size: result.size || 10,
          total: result.total || 0,
          pages: result.pages || 0
        }
      } catch (error) {
        message.error('加载卡片列表失败: ' + (error.message || '未知错误'))
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.pageData.current = 1
      this.loadCardList()
    },
    handleReset() {
      this.searchKeyword = ''
      this.pageData.current = 1
      this.loadCardList()
    },
    changePage(page) {
      if (page < 1 || page > this.pageData.pages) return
      this.pageData.current = page
      this.loadCardList()
    },
    goEditCard(card) {
      // 需要 bookId，从卡片信息中获取
      if (card.bookId) {
        this.$router.push({ 
          path: '/pages/test/card-form', 
          query: { id: card.id, bookId: card.bookId, returnPath: '/admin/manage' } 
        })
      } else {
        message.error('无法获取书籍ID，无法编辑')
      }
    },
    async handleDelete(card) {
      const confirm = await this.$confirm({
        title: '确认删除',
        content: `确定删除卡片"${card.cardTitle || '无标题'}"吗？`,
        confirmText: '删除',
        cancelText: '取消'
      })
      
      if (confirm) {
        try {
          await CardService.deleteCard(card.id)
          message.success('删除成功')
          this.loadCardList()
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
    },
    async loadBookList() {
      this.loadingBooks = true
      try {
        const books = await BookService.getAllBooks()
        this.bookList = books || []
      } catch (error) {
        message.error('加载书籍列表失败: ' + (error.message || '未知错误'))
      } finally {
        this.loadingBooks = false
      }
    },
    handleSelectBook(book) {
      if (!book || !book.id) {
        message.error('书籍信息无效')
        return
      }
      this.showBookSelectDialog = false
      // 跳转到卡片创建页面，传递 bookId 和 returnPath
      this.$router.push({
        path: '/pages/test/card-form',
        query: {
          bookId: book.id,
          returnPath: '/admin/manage'
        }
      })
    }
  },
  watch: {
    showBookSelectDialog(newVal) {
      if (newVal) {
        this.loadBookList()
      }
    }
  }
}
</script>

<style scoped>
.card-manage {
  padding: 12px 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.card-header h2 {
  font-size: 16px;
  color: #333;
  margin: 0;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 10px;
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

.card-list {
  overflow-x: auto;
}

.card-table {
  width: 100%;
  border-collapse: collapse;
}

.card-table thead {
  background: #f8f9fa;
}

.card-table th {
  padding: 8px 10px;
  text-align: left;
  font-weight: 600;
  color: #333;
  border-bottom: 1px solid #e0e0e0;
  white-space: nowrap;
  font-size: 13px;
}

.card-table td {
  padding: 8px 10px;
  border-bottom: 1px solid #f0f0f0;
  color: #666;
  font-size: 13px;
}

.content-cell {
  max-width: 300px;
  word-break: break-word;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-table tbody tr:hover {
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

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #999;
  font-size: 13px;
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

/* 书籍选择对话框样式 */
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
  max-width: 600px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #e0e0e0;
}

.modal-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.modal-close {
  background: none;
  border: none;
  font-size: 24px;
  color: #999;
  cursor: pointer;
  padding: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: color 0.2s;
}

.modal-close:hover {
  color: #333;
}

.modal-body {
  padding: 20px;
  overflow-y: auto;
  flex: 1;
}

.loading-text,
.empty-text {
  text-align: center;
  padding: 40px 20px;
  color: #999;
  font-size: 13px;
}

.book-select-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.book-select-item {
  padding: 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.book-select-item:hover {
  background: #f8f9fa;
  border-color: #00cc99;
}

.book-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.book-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.book-meta {
  font-size: 12px;
  color: #999;
}
</style>

