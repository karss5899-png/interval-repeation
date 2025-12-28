<template>
	<view class="page-wrapper">
		<view class="custom-header">
			<view class="status-bar"></view>
			<view class="nav-box">
				<view class="nav-back" @click="goBack">
					<uni-icons type="back" size="30" color="#333" />
				</view>
				<view class="nav-icons">
					<uni-icons type="more" size="26" color="#333" />
				</view>
			</view>
		</view>

		<view class="content-area">
			<view class="md-wrapper">
				<question 
					ref="reviewCard" 
					:bookId="bookId" 
					@status-change="onStatusChange"
				></question>
			</view>
		</view>

		<view class="footer-area" v-if="!isFinished">
			<view class="btn-group">
				<button class="action-btn unknow-btn" @click="handleUnknow">
					{{ isAnswerShown ? '不认识 (Next)' : '不认识' }}
				</button>
				
				<button class="action-btn know-btn" @click="handleKnow">
					{{ isAnswerShown ? '下一个 (Next)' : '我认识 (Show)' }}
				</button>
			</view>
		</view>
	</view>
</template>

<script>
	// 引入修改后的组件
	import question from '../review/question.vue';
	
	export default {
		components: {
			question
		},
		data() {
			return {
				bookId: 1, // 可以从 onLoad options 获取
				isAnswerShown: false, // 答案是否已显示
				isFinished: false // 是否全部复习完
			}
		},
		onLoad(options) {
			if(options.bookId) {
				this.bookId = parseInt(options.bookId);
			}
		},
		methods: {
			goBack() {
				uni.navigateBack({ delta: 1 });
			},

			// 监听子组件的状态变化
			onStatusChange(status) {
				this.isAnswerShown = status.showAnswer;
				this.isFinished = status.finished;
			},

			// 点击“不认识”
			handleUnknow() {
				if (!this.isAnswerShown) {
					this.$refs.reviewCard.showAnswer();
				} else {
					// 调用子组件：打分 1 (Again)，直接跳下一张
					this.$refs.reviewCard.handleScore(1);
				}
			},

			// 点击“我认识”
			handleKnow() {
				// 逻辑判断：
				// 如果答案还没显示 -> 显示答案
				// 如果答案已经显示 -> 打分 5 (Easy) -> 跳下一张
				if (!this.isAnswerShown) {
					this.$refs.reviewCard.showAnswer();
				} else {
					this.$refs.reviewCard.handleScore(5);
				}
			}
		}
	};
</script>

<style scoped>
	/* 1. 页面整体容器 */
	.page-wrapper {
		display: flex;
		flex-direction: column;
		height: 100vh;
		overflow: hidden;
		background-color: #f8f9fa;
	}

	/* 2. 顶部导航栏 */
	.custom-header {
		background-color: #f8f9fa;
		z-index: 999;
	}
	.status-bar {
		height: var(--status-bar-height);
		width: 100%;
	}
	.nav-box {
		height: 44px;
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 0 20rpx;
	}
	.nav-back {
		width: 60rpx;
		height: 100%;
		display: flex;
		align-items: center;
	}
	.nav-icons { display: flex; align-items: center; }

	/* 3. 中间内容区域 */
	.content-area {
		flex: 1;
		overflow-y: scroll;
		-webkit-overflow-scrolling: touch;
		position: relative;
	}
	.md-wrapper {
		padding: 20rpx 30rpx;
		padding-bottom: 40rpx;
	}

	/* 4. 底部按钮区域 */
	.footer-area {
		background-color: #f8f9fa;
		padding-top: 10rpx;
		padding-bottom: calc(20rpx + constant(safe-area-inset-bottom));
		padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
	}
	.btn-group {
		display: flex;
		justify-content: space-around;
		padding: 0 20rpx;
		height: 100rpx;
		align-items: center;
	}
	.action-btn {
		width: 45%;
		height: 80rpx;
		line-height: 80rpx;
		border-radius: 40rpx;
		font-size: 32rpx;
		border: none;
	}
	.action-btn::after { border: none; }

	.unknow-btn {
		background-color: #fff;
		color: #ff7d45;
		border: 1px solid #ff7d45;
	}
	/* 按钮点击态 */
	.unknow-btn:active { background-color: #fff5f0; }

	.know-btn {
		background-color: #fff;
		color: #00cc99;
		border: 1px solid #00cc99;
	}
	.know-btn:active { background-color: #e6fffa; }
</style>