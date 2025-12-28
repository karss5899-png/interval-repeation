<template>
	<view class="container">
		<view class="header-bar">
			<text class="title">我的书架</text>
			<view class="header-actions">
				<button class="select-btn" size="mini" @click="goSelectBook">选择书籍</button>
				<button v-if="isAdmin" class="add-btn" size="mini" @click="goAddBook">+ 创建书籍</button>
			</view>
		</view>

		<view class="list-content">
			<view v-if="books.length === 0" class="empty-state">
				暂无书籍，快去创建一本吧！
			</view>

			<view v-for="(book, index) in books" :key="book.id" class="book-item" @click="goCardList(book)">
				<view class="book-main">
					<view class="book-title-row">
						<text class="book-name">{{ book.bookName }}</text>
						<text class="book-count">{{ book.cardCount || 0 }}张卡片</text>
					</view>
					<text class="book-desc">{{ book.bookDescription || '暂无描述' }}</text>
					<text class="book-author">作者: {{ book.bookAuthor }}</text>
				</view>
				
				<view class="book-actions">
					<button size="mini" class="edit-btn" @click.stop="goEditBook(book)">编辑</button>
					<button size="mini" class="del-btn" @click.stop="handleDelete(book)">删除</button>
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
				books: [],
				isAdmin: false
			}
		},
		onLoad() {
			this.checkAdmin();
		},
		onShow() {
			// 每次页面显示时刷新数据（比如从表单页回来）
			this.loadData();
		},
		methods: {
			checkAdmin() {
				// 从本地存储获取用户信息，检查是否是管理员
				const userStr = uni.getStorageSync('user');
				if (userStr) {
					try {
						const user = typeof userStr === 'string' ? JSON.parse(userStr) : userStr;
						this.isAdmin = user.isAdmin === true;
					} catch (e) {
						console.error('Failed to parse user info:', e);
						this.isAdmin = false;
					}
				}
			},
			async loadData() {
				// 调用后端 API 获取当前用户的书籍
				this.books = await BookService.getBooks();
			},
			goAddBook() {
				uni.navigateTo({ url: '/pages/test/book-form' });
			},
			goSelectBook() {
				uni.navigateTo({ url: '/pages/test/book-select' });
			},
			goEditBook(book) {
				// 传递书籍对象字符串，或者只传ID
				uni.navigateTo({ 
					url: `/pages/test/book-form?id=${book.id}` 
				});
			},
			goCardList(book) {
				uni.navigateTo({
					url: `/pages/test/card-list?bookId=${book.id}&bookName=${book.bookName}`
				});
			},
			handleDelete(book) {
				uni.showModal({
					title: '确认删除',
					content: `确定删除《${book.bookName}》及其所有卡片吗？`,
					success: async (res) => {
						if (res.confirm) {
							await BookService.deleteBook(book.id);
							this.loadData();
							uni.showToast({ title: '删除成功' });
						}
					}
				})
			}
		}
	}
</script>

<style scoped>
	.container { background-color: #f5f7fa; min-height: 100vh; padding: 20rpx; }
	.header-bar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30rpx; }
	.title { font-size: 36rpx; font-weight: bold; color: #333; }
	.header-actions {
		display: flex;
		gap: 20rpx;
		align-items: center;
	}
	.add-btn { background-color: #00cc99; color: #fff; border-radius: 30rpx; }
	.select-btn { background-color: #007aff; color: #fff; border-radius: 30rpx; }
	
	.book-item { background: #fff; padding: 30rpx; border-radius: 20rpx; margin-bottom: 20rpx; box-shadow: 0 4rpx 12rpx rgba(0,0,0,0.05); }
	.book-title-row { display: flex; justify-content: space-between; margin-bottom: 10rpx; }
	.book-name { font-size: 34rpx; font-weight: bold; color: #333; }
	.book-count { font-size: 24rpx; color: #00cc99; background: #e6fffa; padding: 4rpx 12rpx; border-radius: 8rpx; }
	.book-desc { font-size: 28rpx; color: #666; display: block; margin-bottom: 10rpx; }
	.book-author { font-size: 24rpx; color: #999; }
	
	.book-actions { display: flex; justify-content: flex-end; margin-top: 20rpx; border-top: 1px solid #eee; padding-top: 20rpx; }
	.book-actions button { margin-left: 20rpx; font-size: 24rpx; }
	.del-btn { color: #ff4d4f; background: #fff0f0; }
	.empty-state { text-align: center; color: #999; margin-top: 100rpx; }
</style>