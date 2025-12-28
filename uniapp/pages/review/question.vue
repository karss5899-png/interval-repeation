<template>
	<view class="question-component">
		
		<view class="progress-section">
			<view class="progress-track">
				<view class="progress-fill" :style="{ width: progressPercent + '%' }"></view>
			</view>
			<text class="progress-text">{{ currentIndex + 1 }} / {{ totalCards }}</text>
		</view>

		<view class="card-wrapper" v-if="currentCard">
			<view class="question-box">
				<view class="label-tag">Question</view>
				<text class="question-text">{{ currentCard.title }}</text>
			</view>

			<view v-if="isAnswerVisible" class="answer-box fade-in-up">
				<view class="divider"></view>
				<view class="label-tag answer-tag">Answer</view>
				<text class="answer-text">{{ currentCard.content }}</text>
			</view>
		</view>

		<view v-else class="empty-state">
			<uni-icons type="checkbox-filled" size="80" color="#00cc99" />
			<text class="finish-title">复习完成!</text>
			<text class="finish-sub">今天又是进步的一天</text>
		</view>
		
	</view>
</template>

<script>
	import CardService from '@/services/CardService.js';
	import BookService from '@/services/BookService.js';

	export default {
		name: 'question', // 命名组件
		props: {
			bookId: {
				type: Number,
				default: 1
			}
		},
		data() {
			return {
				allCards: [],
				currentCard: null,
				currentIndex: 0,
				totalCards: 0,
				isAnswerVisible: false,
			}
		},
		computed: {
			progressPercent() {
				if (this.totalCards === 0) return 0;
				return ((this.currentIndex + 1) / this.totalCards) * 100;
			}
		},
		async mounted() {
			// 组件加载时初始化数据
			await this.initData();
		},
		methods: {
			async initData() {
				try {
					const cards = await CardService.getCardsByBookId(this.bookId);
					this.allCards = cards;
					this.totalCards = cards.length;
					this.loadNextCard();
				} catch (e) {
					console.error("加载卡片失败", e);
				}
			},

			loadNextCard() {
				this.isAnswerVisible = false; 
				// 通知父组件答案隐藏了（用于改变按钮状态）
				this.$emit('status-change', { showAnswer: false, finished: false });

				if (this.currentIndex < this.totalCards) {
					this.currentCard = this.allCards[this.currentIndex];
				} else {
					this.currentCard = null;
					this.$emit('status-change', { showAnswer: false, finished: true });
				}
			},

			// --- 供父组件调用的方法 ---
			
			// 1. 显示答案
			showAnswer() {
				this.isAnswerVisible = true;
				this.$emit('status-change', { showAnswer: true, finished: false });
			},

			// 2. 处理打分并跳到下一张
			// score: 1(不认识/重来), 3(一般), 5(认识/简单)
			async handleScore(score) {
				console.log(`Card ID: ${this.currentCard.id}, Score: ${score}`);
				// TODO: 这里调用 CardService.updateStatus(...)
				
				this.currentIndex++;
				this.loadNextCard();
			}
		}
	}
</script>

<style scoped>
	.question-component {
		width: 100%;
	}

	/* 进度条 */
	.progress-section {
		padding: 10rpx 0;
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 20rpx;
	}
	.progress-track {
		flex: 1;
		height: 8rpx;
		background-color: #e0e0e0;
		border-radius: 4rpx;
		margin-right: 20rpx;
		overflow: hidden;
	}
	.progress-fill {
		height: 100%;
		background-color: #00cc99;
		border-radius: 4rpx;
		transition: width 0.3s ease;
	}
	.progress-text {
		font-size: 24rpx;
		color: #999;
		font-weight: 500;
	}

	/* 卡片容器 */
	.card-wrapper {
		background-color: #fff;
		padding: 50rpx 40rpx;
		border-radius: 30rpx;
		box-shadow: 0 8rpx 24rpx rgba(0,0,0,0.04);
		min-height: 50vh; /* 最小高度 */
		display: flex;
		flex-direction: column;
	}

	/* 标签与文本 */
	.label-tag {
		align-self: flex-start;
		font-size: 22rpx;
		color: #007aff;
		background-color: rgba(0, 122, 255, 0.1);
		padding: 6rpx 16rpx;
		border-radius: 8rpx;
		margin-bottom: 24rpx;
		font-weight: 600;
	}
	.answer-tag {
		color: #00cc99;
		background-color: rgba(0, 204, 153, 0.1);
	}
	.question-text {
		font-size: 44rpx;
		font-weight: bold;
		color: #333;
		line-height: 1.5;
		margin-bottom: 20rpx;
	}
	.divider {
		height: 2rpx;
		background-color: #f0f0f0;
		margin: 60rpx 0 40rpx 0;
	}
	.answer-text {
		font-size: 36rpx;
		color: #444;
		line-height: 1.6;
		text-align: justify;
	}

	/* 动画 */
	.fade-in-up {
		animation: fadeInUp 0.4s ease-out forwards;
	}
	@keyframes fadeInUp {
		from { opacity: 0; transform: translateY(20rpx); }
		to { opacity: 1; transform: translateY(0); }
	}

	/* 完成状态 */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding-top: 100rpx;
	}
	.finish-title {
		font-size: 36rpx;
		font-weight: bold;
		margin-top: 30rpx;
		color: #333;
	}
	.finish-sub {
		font-size: 28rpx;
		color: #999;
		margin-top: 10rpx;
	}
</style>