<template>
	<div class="question-component">
		
		<div class="progress-section">
			<div class="progress-track">
				<div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
			</div>
			<span class="progress-text">{{ currentIndex + 1 }} / {{ totalCards }}</span>
		</div>

		<div class="card-wrapper" v-if="currentCard">
			<div class="question-box">
				<div class="label-tag">Question</div>
				<span class="question-text">{{ currentCard.title }}</span>
			</div>

			<div v-if="isAnswerVisible" class="answer-box fade-in-up">
				<div class="divider"></div>
				<div class="label-tag answer-tag">Answer</div>
				<span class="answer-text">{{ currentCard.content }}</span>
			</div>
		</div>

		<div v-else class="empty-state">
			<uni-icons type="checkbox-filled" size="40" color="#00cc99" />
			<span class="finish-title">复习完成!</span>
			<span class="finish-sub">今天又是进步的一天</span>
		</div>
		
	</div>
</template>

<script>
	import CardService from '@/services/CardService.js';

	export default {
		name: 'Question',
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
				this.$emit('status-change', { showAnswer: false, finished: false });

				if (this.currentIndex < this.totalCards) {
					this.currentCard = this.allCards[this.currentIndex];
				} else {
					this.currentCard = null;
					this.$emit('status-change', { showAnswer: false, finished: true });
				}
			},

			// --- Public methods called by parent ---
			
			showAnswer() {
				this.isAnswerVisible = true;
				this.$emit('status-change', { showAnswer: true, finished: false });
			},

			async handleScore(score) {
				console.log(`Card ID: ${this.currentCard.id}, Score: ${score}`);
				// TODO: Implement spaced repetition algorithm here later
				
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
		padding: 5px 0;
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 10px;
	}
	.progress-track {
		flex: 1;
		height: 4px;
		background-color: #e0e0e0;
		border-radius: 2px;
		margin-right: 10px;
		overflow: hidden;
	}
	.progress-fill {
		height: 100%;
		background-color: #00cc99;
		border-radius: 2px;
		transition: width 0.3s ease;
	}
	.progress-text {
		font-size: 12px;
		color: #999;
		font-weight: 500;
	}

	/* 卡片容器 */
	.card-wrapper {
		background-color: #fff;
		padding: 25px 20px;
		border-radius: 15px;
		box-shadow: 0 4px 12px rgba(0,0,0,0.04);
		min-height: 50vh; /* 最小高度 */
		display: flex;
		flex-direction: column;
	}

	/* 标签与文本 */
	.label-tag {
		align-self: flex-start;
		font-size: 11px;
		color: #007aff;
		background-color: rgba(0, 122, 255, 0.1);
		padding: 3px 8px;
		border-radius: 4px;
		margin-bottom: 12px;
		font-weight: 600;
        display: inline-block;
	}
	.answer-tag {
		color: #00cc99;
		background-color: rgba(0, 204, 153, 0.1);
	}
	.question-text {
		font-size: 22px;
		font-weight: bold;
		color: #333;
		line-height: 1.5;
		margin-bottom: 10px;
        display: block;
	}
	.divider {
		height: 1px;
		background-color: #f0f0f0;
		margin: 30px 0 20px 0;
	}
	.answer-text {
		font-size: 18px;
		color: #444;
		line-height: 1.6;
		text-align: justify;
        display: block;
	}

	/* 动画 */
	.fade-in-up {
		animation: fadeInUp 0.4s ease-out forwards;
	}
	@keyframes fadeInUp {
		from { opacity: 0; transform: translateY(10px); }
		to { opacity: 1; transform: translateY(0); }
	}

	/* 完成状态 */
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding-top: 50px;
	}
	.finish-title {
		font-size: 18px;
		font-weight: bold;
		margin-top: 15px;
		color: #333;
	}
	.finish-sub {
		font-size: 14px;
		color: #999;
		margin-top: 5px;
	}
</style>

