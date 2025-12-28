<template>
  <view class="container">
    <view class="form-group">
      <view class="form-item">
        <text class="label">书籍名称</text>
        <input class="input" v-model="form.bookName" placeholder="请输入书籍名称 (必填)" />
      </view>
      <view class="form-item">
        <text class="label">作者</text>
        <input class="input" v-model="form.bookAuthor" placeholder="请输入作者" />
      </view>
      <view class="form-item">
        <text class="label">描述</text>
        <textarea class="textarea" v-model="form.bookDescription" placeholder="请输入书籍描述" />
      </view>
    </view>

    <button class="save-btn" @click="handleSave">保存</button>
  </view>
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
  async onLoad(options) {
    // 检查管理员权限
    const userStr = uni.getStorageSync('user');
    let isAdmin = false;
    if (userStr) {
      try {
        const user = typeof userStr === 'string' ? JSON.parse(userStr) : userStr;
        isAdmin = user.isAdmin === true;
      } catch (e) {
        console.error('Failed to parse user info:', e);
      }
    }
    
    if (!isAdmin) {
      // 非管理员不能访问创建/编辑书籍页面
      uni.showToast({
        title: '只有管理员可以创建或编辑书籍',
        icon: 'none'
      });
      setTimeout(() => {
        uni.navigateBack();
      }, 1500);
      return;
    }
    
    // 确保 id 从路由参数中获取
    if (options.id) {
      this.isEdit = true;
      this.form.id = options.id;
      uni.setNavigationBarTitle({ title: '编辑书籍' });
      // 获取原数据
      const books = await BookService.getBooks();
      const book = books.find(b => String(b.id) === String(options.id));
      if(book) {
        this.form = { ...book };
      }
    } else {
      uni.setNavigationBarTitle({ title: '新建书籍' });
    }
  },
  methods: {
    async handleSave() {
      if (!this.form.bookName) return uni.showToast({ title: '书名不能为空', icon: 'none' });

      try {
        // 编辑模式下，确保 id 存在
        if (this.isEdit) {
          if (!this.form.id) {
            // 如果表单中没有 id，从路由参数获取
            const pages = getCurrentPages();
            const currentPage = pages[pages.length - 1];
            const options = currentPage.options;
            if (options.id) {
              this.form.id = options.id;
            } else {
              return uni.showToast({ title: '缺少书籍ID', icon: 'none' });
            }
          }
          await BookService.updateBook(this.form);
        } else {
          await BookService.addBook(this.form);
        }
        uni.showToast({ title: '保存成功' });
        setTimeout(() => uni.navigateBack(), 800);
      } catch (e) {
        uni.showToast({ title: '操作失败', icon: 'none' });
        console.error(e);
      }
    }
  }
}
</script>

<style scoped>
.container { padding: 30rpx; }
.form-group { background: #fff; border-radius: 20rpx; padding: 0 20rpx; margin-bottom: 40rpx; }
.form-item { padding: 30rpx 0; border-bottom: 1px solid #eee; }
.form-item:last-child { border-bottom: none; }
.label { font-size: 28rpx; color: #333; margin-bottom: 15rpx; display: block; font-weight: bold; }
.input { font-size: 30rpx; color: #333; height: 60rpx; }
.textarea { font-size: 30rpx; color: #333; width: 100%; height: 160rpx; }
.save-btn { background-color: #00cc99; color: #fff; border-radius: 50rpx; margin-top: 50rpx; }
</style>
