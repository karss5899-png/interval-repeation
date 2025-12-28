<template>
	<view class="page-wrapper">
		<view class="custom-header">
			<view class="status-bar"></view>
			<view class="nav-box">
				<view class="nav-back" @click="goBack">
					<uni-icons type="back" size="30" color="#333" />
				</view>
				<view class="nav-icons">
					<uni-icons type="brush" size="26" color="#333" />
					<uni-icons type="search" size="26" color="#333" class="icon-margin" />
					<uni-icons type="star" size="26" color="#333" class="icon-margin" />
					<uni-icons type="more" size="26" color="#333" class="icon-margin" />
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
					{{ isAnswerShown ? '我认识 (Next)' : '我认识' }}
				</button>
			</view>
		</view>
	</view>
</template>

<script>
	import question from '../review/question.vue';
	// 这里假设你已经定义了 bookId
	
	export default {
		data() {
			return {
				isAnswerShown: false, // 答案是否已显示
				isFinished: false, // 是否全部复习完
				bookId: 1, // 示例ID，应从onLoad获取
			}
		},
		 components:{
		    'question':question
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

			// 点击“不认识” (打分 1)
			handleUnknow() {
				if (!this.isAnswerShown) {
					// 答案未显示：先显示答案
					this.$refs.reviewCard.showAnswer();
				} else {
					// 答案已显示：打分 1 (不认识) -> 跳下一张
					this.$refs.reviewCard.handleScore(1);
				}
			},

			// 点击“我认识” (打分 5)
			handleKnow() {
				if (!this.isAnswerShown) {
					// 答案未显示：先显示答案
					this.$refs.reviewCard.showAnswer();
				} else {
					// 答案已显示：打分 5 (认识) -> 跳下一张
					this.$refs.reviewCard.handleScore(5);
				}
			}
			// showHint 已被移除，因为卡片组件已包含答案
		}
	};
</script>

<style scoped>
	/* ... Style 保持不变 ... */
	/* 移除 content/data 字段，因为数据现在由子组件从 CardService 加载 */
</style>