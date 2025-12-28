<template>
	<div class="container">
		<div class="page-header">
			<h2 class="page-title">我的书架</h2>
			<div class="header-actions">
				<button class="select-btn" @click="goSelectBook">
					<uni-icons type="plus" size="16" color="#fff" style="margin-right: 5px;"/> 选择书籍
				</button>
			</div>
		</div>

		<!-- Loading State -->
		<div v-if="loading" class="loading-container">
			<div class="loading-spinner"></div>
			<p class="loading-text">加载中...</p>
		</div>

		<div v-else class="book-grid">
            <!-- Empty State -->
			<div v-if="books.length === 0" class="empty-state">
                <uni-icons type="compose" size="48" color="#ddd" />
				<p>暂无书籍，快去创建一本吧！</p>
			</div>

            <!-- Book Cards -->
			<div v-for="(book, index) in books" :key="book.id" class="book-card" @click="goCardList(book)">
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
					<button class="icon-btn edit" @click.stop="goEditBook(book)" title="编辑">
                        <uni-icons type="compose" size="16" color="#666"/>
                    </button>
					<button class="icon-btn del" @click.stop="handleDelete(book)" title="删除">
                        <uni-icons type="trash" size="16" color="#ff4d4f"/>
                    </button>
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
				books: [],
				loading: false,
				isAdmin: false
			}
		},
        mounted() {
            this.checkAdmin();
            this.loadData();
        },
		methods: {
			checkAdmin() {
				// 从 localStorage 获取用户信息，检查是否是管理员
				const userStr = localStorage.getItem('user');
				if (userStr) {
					try {
						const user = JSON.parse(userStr);
						this.isAdmin = user.isAdmin === 1;
					} catch (e) {
						console.error('Failed to parse user info:', e);
						this.isAdmin = false;
					}
				}
			},
			async loadData() {
				this.loading = true;
				try {
					// Vue 项目不需要初始化本地数据库表，直接调用后端 API
					this.books = await BookService.getBooks();
				} catch (error) {
					console.error('加载书籍失败:', error);
				} finally {
					this.loading = false;
				}
			},
			goSelectBook() {
				this.$router.push('/pages/test/book-select');
			},
			goEditBook(book) {
				this.$router.push(`/pages/test/book-form?id=${book.id}`);
			},
			goCardList(book) {
				this.$router.push({
                    path: '/pages/test/card-list',
                    query: { bookId: book.id, bookName: book.bookName }
                });
			},
			async handleDelete(book) {
                const confirm = await this.$confirm({
                    title: '确认删除',
                    content: this.isAdmin 
                        ? `确定删除《${book.bookName}》吗？此操作将永久删除书籍及其所有卡片！`
                        : `确定从书架中移除《${book.bookName}》吗？`,
                    confirmText: '删除',
                    cancelText: '取消'
                });
                
                if (confirm) {
                    try {
                        if (this.isAdmin) {
                            // 管理员：真正删除书籍本身
                            await BookService.deleteBook(book.id);
                        } else {
                            // 普通用户：只从书架中移除
                            await BookService.removeBookFromUser(book.id);
                        }
                        this.$message.success('删除成功');
                        this.loadData();
                    } catch (e) {
                        console.error('删除失败:', e);
                        this.$message.error('删除失败: ' + (e.message || '未知错误'));
                    }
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
    .page-title { font-size: 24px; color: #333; margin: 0; }
    
    .header-actions {
        display: flex;
        gap: 12px;
        align-items: center;
    }
    
	.add-btn { 
        background-color: #00cc99; 
        color: #fff; 
        border-radius: 6px; 
        padding: 8px 20px; 
        border: none; 
        font-size: 14px; 
        display: flex; 
        align-items: center;
    }
    .add-btn:hover { background-color: #00b386; }
    
    .select-btn {
        background-color: #007aff;
        color: #fff;
        border-radius: 6px;
        padding: 8px 20px;
        border: none;
        font-size: 14px;
        display: flex;
        align-items: center;
    }
    .select-btn:hover {
        background-color: #0069d9;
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
        cursor: pointer; 
        border: 1px solid transparent;
        transition: all 0.2s;
        display: flex;
        flex-direction: column;
        height: 200px; /* Fixed height for uniform look */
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
        flex: 1; /* Push footer down */
        overflow: hidden;
        display: -webkit-box;
        -webkit-line-clamp: 3;
        line-clamp: 3;
        -webkit-box-orient: vertical;
        margin-bottom: 15px;
    }

	.book-footer { display: flex; justify-content: flex-end; gap: 10px; border-top: 1px solid #f5f5f5; padding-top: 15px; }
	.icon-btn { 
        background: none; 
        border: 1px solid #eaeaea; 
        border-radius: 4px; 
        width: 32px; 
        height: 32px; 
        display: flex; 
        align-items: center; 
        justify-content: center;
        color: #666;
    }
    .icon-btn:hover { background: #f9f9f9; border-color: #ddd; }
	.icon-btn.del:hover { background: #fff0f0; border-color: #ffcccc; color: #ff4d4f; }
    .icon-btn.del:hover :deep(i) { color: #ff4d4f !important; } /* Force icon color change */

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
</style>
