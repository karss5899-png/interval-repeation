<template>
	<view class="page-wrapper">
		<view class="custom-header">
			<view class="status-bar"></view>
			<view class="search-container">
				<view class="search-box">
					<uni-icons type="search" size="22" color="#999" class="search-icon" />
					<input class="search-input" placeholder="输入中英文 | 查词、翻译..." placeholder-class="placeholder-style" />
				</view>
				<view class="bell-box">
					<uni-icons type="bell" size="28" color="#333" />
					<view class="notification-dot"></view>
				</view>
			</view>
		</view>

		<scroll-view scroll-y class="content-area">
			<view class="content-padding">
				
				<view class="checkin-section">
					<text class="checkin-label">已坚持打卡</text>
					<view class="checkin-number-box">
						<text class="checkin-count">99</text>
						<text class="checkin-unit">天</text>
					</view>
					<text class="checkin-tips">击败了 82% 的考研人</text>
				</view>

				<view class="vocab-card elevation">
					<view class="vocab-header">
						<view class="vocab-info">
							<text class="vocab-tag">当前计划</text>
							<text class="vocab-title">考研英语识记词汇(定制版)</text>
						</view>
						<view class="vocab-btn">切换</view>
					</view>
					
					<view class="progress-section">
						<view class="progress-info">
							<text class="progress-text">已学 <text class="highlight">0.8%</text></text>
							<text class="word-count">70 / 7811 词</text>
						</view>
						<view class="progress-track">
							<view class="progress-fill" :style="{ width: '15%' }"></view>
						</view>
					</view>
				</view>

				<view class="task-grid">
					<view class="task-item elevation">
						<text class="task-value text-blue">5</text>
						<text class="task-label">今日新词</text>
					</view>
					<view class="task-item elevation">
						<text class="task-value text-green">20</text>
						<text class="task-label">待复习</text>
					</view>
					<view class="task-item elevation">
						<text class="task-value text-orange">12</text>
						<text class="task-label">剩余天数</text>
					</view>
				</view>
				
				<view class="btn-container">
					<button class="start-btn" hover-class="btn-hover" @click="gotoStudy">
						<uni-icons type="fire-filled" size="24" color="#fff" class="btn-icon" />
						<text class="btn-text">开始今日学习</text>
					</button>
				</view>
				
				<view class="safe-spacer"></view>

			</view>
		</scroll-view>
	</view>
</template>

<script>
	export default {
		data() {
			return {}
		},
		methods: {
			gotoStudy() {
				uni.navigateTo({
					url: '/pages/page2/page1'
				})
			}
		}
	}
</script>

<style scoped>
	/* --- 全局容器布局 --- */
	.page-wrapper {
		display: flex;
		flex-direction: column;
		height: 100vh;
		background-color: #f2fdfb; 
		overflow: hidden;
	}

	/* --- 顶部导航栏 --- */
	.custom-header {
		background-color: #f2fdfb;
		z-index: 100;
		padding-bottom: 10rpx;
	}

	.status-bar {
		height: var(--status-bar-height);
		width: 100%;
	}

	.search-container {
		display: flex;
		align-items: center;
		padding: 10rpx 30rpx;
		height: 80rpx;
	}

	.search-box {
		flex: 1;
		height: 72rpx;
		background-color: #fff;
		border-radius: 36rpx;
		display: flex;
		align-items: center;
		padding: 0 24rpx;
		box-shadow: 0 4rpx 12rpx rgba(0, 204, 153, 0.08);
	}

	.search-input {
		flex: 1;
		font-size: 28rpx;
		color: #333;
		margin-left: 10rpx;
	}
	
	.placeholder-style { color: #bbb; }

	.bell-box {
		margin-left: 30rpx;
		position: relative;
	}
	
	.notification-dot {
		position: absolute;
		top: 0; right: 0; width: 16rpx; height: 16rpx;
		background-color: #ff5a5f; border-radius: 50%; border: 2rpx solid #f2fdfb;
	}

	/* --- 中间内容区域 --- */
	.content-area {
		flex: 1;
		height: 0;
	}
	
	.content-padding {
		padding: 20rpx 30rpx;
	}

	/* 打卡区 */
	.checkin-section {
		display: flex;
		flex-direction: column;
		align-items: center;
		margin: 20rpx 0 40rpx;
	}
	.checkin-label { font-size: 28rpx; color: #666; opacity: 0.8; }
	.checkin-number-box { display: flex; align-items: baseline; margin: 10rpx 0; }
	.checkin-count { font-size: 100rpx; font-weight: 700; color: #333; line-height: 1; font-family: Arial, sans-serif; }
	.checkin-unit { font-size: 28rpx; color: #666; margin-left: 10rpx; font-weight: 500; }
	.checkin-tips { font-size: 24rpx; color: #00cc99; background-color: rgba(0, 204, 153, 0.1); padding: 6rpx 20rpx; border-radius: 20rpx; }

	/* 通用阴影 */
	.elevation {
		background: #fff;
		border-radius: 32rpx;
		box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.03);
	}

	/* 词汇卡片 */
	.vocab-card { padding: 40rpx 30rpx; margin-bottom: 30rpx; }
	.vocab-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 40rpx; }
	.vocab-info { display: flex; flex-direction: column; }
	.vocab-tag { font-size: 22rpx; color: #fff; background: linear-gradient(90deg, #00cc99, #00e6ac); padding: 4rpx 12rpx; border-radius: 8rpx; align-self: flex-start; margin-bottom: 12rpx; }
	.vocab-title { font-size: 34rpx; font-weight: 600; color: #333; }
	.vocab-btn { font-size: 24rpx; color: #999; background-color: #f5f5f5; padding: 10rpx 24rpx; border-radius: 24rpx; }
	.progress-info { display: flex; justify-content: space-between; margin-bottom: 16rpx; font-size: 26rpx; color: #888; }
	.progress-info .highlight { color: #00cc99; font-weight: 600; margin-left: 8rpx; }
	.progress-track { height: 16rpx; background: #f0f2f5; border-radius: 10rpx; overflow: hidden; }
	.progress-fill { height: 100%; background: linear-gradient(90deg, #00cc99, #4fffc4); border-radius: 10rpx; }

	/* 任务统计 Grid */
	.task-grid { display: flex; justify-content: space-between; margin-bottom: 60rpx; /* 增加底部间距 */ }
	.task-item { width: 31%; padding: 30rpx 0; display: flex; flex-direction: column; align-items: center; justify-content: center; }
	.task-value { font-size: 40rpx; font-weight: 700; margin-bottom: 8rpx; }
	.task-label { font-size: 24rpx; color: #999; }
	.text-blue { color: #4facfe; }
	.text-green { color: #00cc99; }
	.text-orange { color: #ff9a44; }

	/* --- 按钮区域 (新) --- */
	.btn-container {
		width: 100%;
		display: flex;
		justify-content: center;
		margin-bottom: 20rpx;
	}

	.start-btn {
		width: 90%; /* 宽度自适应 */
		background: #00cc99;
		color: #fff;
		border: none;
		border-radius: 100rpx;
		font-size: 34rpx;
		height: 100rpx;
		line-height: 100rpx;
		display: flex;
		justify-content: center;
		align-items: center;
		box-shadow: 0 10rpx 25rpx rgba(0, 204, 153, 0.4); /* 更强的阴影，突出按钮 */
	}
	
	.btn-hover { transform: scale(0.98); opacity: 0.9; }
	.btn-icon { margin-right: 16rpx; }

	/* --- 底部垫片 --- */
	.safe-spacer {
		/* 预留足够的高度，确保按钮下面还有空间，不被TabBar遮挡 */
		height: 100rpx; 
		width: 100%;
	}
</style>