<template>
  <view class="container">
    <view class="header">
      <text class="subtitle">所属书籍: {{ bookName }}</text>
      <button class="add-btn" size="mini" @click="goAddCard">+ 添加卡片</button>
    </view>

    <view class="list">
      <view v-if="cards.length === 0" class="empty-state">这本书还是空的</view>

      <view v-for="(card, index) in cards" :key="card.id" class="card-item">
        <view class="card-content">
          <text class="card-title">{{ card.cardTitle }}</text>
          <text class="card-detail">{{ card.cardContent }}</text>
        </view>
        <view class="card-actions">
          <uni-icons type="compose" size="24" color="#007aff" @click="goEditCard(card)" />
          <uni-icons type="trash" size="24" color="#ff4d4f" style="margin-left: 30rpx;" @click="handleDelete(card)" />
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import CardService from '@/services/CardService.js';

export default {
  data() {
    return {
      bookId: null,
      bookName: '',
      cards: []
    }
  },
  onLoad(options) {
    this.bookId = options.bookId;
    this.bookName = options.bookName || '未知书籍';
  },
  onShow() {
    this.loadData();
  },
  methods: {
    async loadData() {
      if (this.bookId) {
        this.cards = await CardService.getCardsByBookId(this.bookId);
      }
    },
    goAddCard() {
      uni.navigateTo({
        url: `/pages/test/card-form?bookId=${this.bookId}`
      });
    },
    goEditCard(card) {
      // 需要把对象转成字符串传递，防止特殊字符报错，最好用 encodeURIComponent
      // 为了简单，这里只演示再次查库或简单传递
      uni.navigateTo({
        url: `/pages/test/card-form?id=${card.id}&bookId=${this.bookId}`
      });
    },
    async handleDelete(card) {
      const res = await uni.showModal({
        title: '删除',
        content: '确定删除这张卡片吗？'
      });
      
      if (res.confirm) {
        try {
          await CardService.deleteCard(card.id);
          this.loadData();
          uni.showToast({ title: '已删除' });
        } catch (error) {
          console.error('删除失败:', error);
          uni.showToast({ title: '删除失败', icon: 'none' });
        }
      }
    }
  }
}
</script>

<style scoped>
.container { padding: 20rpx; background: #f9f9f9; min-height: 100vh; }
.header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx; }
.subtitle { font-size: 28rpx; color: #666; font-weight: bold; }
.add-btn { background: #007aff; color: #fff; }
.card-item { background: #fff; padding: 20rpx; border-radius: 10rpx; margin-bottom: 20rpx; display: flex; justify-content: space-between; align-items: flex-start; }
.card-content { flex: 1; margin-right: 20rpx; }
.card-title { font-size: 32rpx; font-weight: bold; color: #333; display: block; margin-bottom: 8rpx; }
.card-detail { font-size: 26rpx; color: #666; display: block; display: -webkit-box; -webkit-box-orient: vertical; -webkit-line-clamp: 2; overflow: hidden; }
.empty-state { text-align: center; color: #ccc; margin-top: 50rpx; }
</style>