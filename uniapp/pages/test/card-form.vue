<template>
  <view class="container">
    <view class="form-group">
      <view class="form-item">
        <text class="label">标题 (问题/正面)</text>
        <input class="input" v-model="form.cardTitle" placeholder="例如: Abandon" />
      </view>
      <view class="form-item">
        <text class="label">内容 (答案/背面)</text>
        <textarea class="textarea" v-model="form.cardContent" placeholder="例如: v. 放弃，遗弃" />
      </view>
    </view>

    <button class="save-btn" @click="handleSave">保存卡片</button>
  </view>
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
        cardTitle: '',
        cardContent: ''
      }
    }
  },
  async onLoad(options) {
    this.form.bookId = options.bookId;

    if (options.id) {
      this.isEdit = true;
      this.form.id = options.id;
      uni.setNavigationBarTitle({ title: '编辑卡片' });

      // 获取详情
      const card = await CardService.getCardById(this.form.id);
      if (card) {
        this.form.cardTitle = card.cardTitle;
        this.form.cardContent = card.cardContent;
      }
    } else {
      uni.setNavigationBarTitle({ title: '新建卡片' });
    }
  },
  methods: {
    async handleSave() {
      if (!this.form.cardTitle) return uni.showToast({ title: '标题不能为空', icon: 'none' });

      try {
        if (this.isEdit) {
          // 编辑模式下，确保 id 存在
          if (!this.form.id) {
            const pages = getCurrentPages();
            const currentPage = pages[pages.length - 1];
            const options = currentPage.options;
            if (options.id) {
              this.form.id = options.id;
            } else {
              return uni.showToast({ title: '缺少卡片ID', icon: 'none' });
            }
          }
          await CardService.updateCard({
            id: this.form.id,
            cardTitle: this.form.cardTitle,
            cardContent: this.form.cardContent
          });
        } else {
          await CardService.addCard({
            bookId: this.form.bookId,
            cardTitle: this.form.cardTitle,
            cardContent: this.form.cardContent
          });
        }
        uni.showToast({ title: '保存成功' });
        setTimeout(() => uni.navigateBack(), 800);
      } catch (e) {
        console.error(e);
        uni.showToast({ title: '保存失败', icon: 'none' });
      }
    }
  }
}
</script>

<style scoped>
.container { padding: 30rpx; }
.form-group { background: #fff; border-radius: 20rpx; padding: 0 20rpx; }
.form-item { padding: 30rpx 0; border-bottom: 1px solid #eee; }
.label { font-size: 28rpx; color: #333; margin-bottom: 15rpx; display: block; font-weight: bold; }
.input { font-size: 30rpx; height: 60rpx; }
.textarea { font-size: 30rpx; width: 100%; height: 200rpx; }
.save-btn { background-color: #007aff; color: #fff; border-radius: 50rpx; margin-top: 50rpx; }
</style>
