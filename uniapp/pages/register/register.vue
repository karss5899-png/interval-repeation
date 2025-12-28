<template>
	<view class="container">
		<view class="header">
			<text class="title">注册新账号</text>
		</view>
		
		<view class="form-box">
			<uni-forms ref="form" :modelValue="formData" :rules="rules">
				<uni-forms-item name="username">
					<uni-easyinput type="text" v-model="formData.username" placeholder="请输入用户名" />
				</uni-forms-item>
				<uni-forms-item name="nickname">
					<uni-easyinput type="text" v-model="formData.nickname" placeholder="请输入昵称" />
				</uni-forms-item>
				<uni-forms-item name="password">
					<uni-easyinput type="password" v-model="formData.password" placeholder="请输入密码" />
				</uni-forms-item>
				<uni-forms-item name="confirmPassword">
					<uni-easyinput type="password" v-model="formData.confirmPassword" placeholder="请再次输入密码" />
				</uni-forms-item>
			</uni-forms>
			
			<button type="primary" class="btn" @click="submit" :loading="loading">注册</button>
			<view class="link-box">
				<text class="link" @click="toLogin">已有账号？去登录</text>
			</view>
		</view>
	</view>
</template>

<script>
	import UserService from '@/services/UserService.js';
	
	export default {
		data() {
			return {
				formData: {
					username: '',
					nickname: '',
					password: '',
					confirmPassword: ''
				},
				rules: {
					username: {
						rules: [{ required: true, errorMessage: '请输入用户名' }]
					},
					nickname: {
						rules: [{ required: true, errorMessage: '请输入昵称' }]
					},
					password: {
						rules: [{ required: true, errorMessage: '请输入密码' }]
					},
					confirmPassword: {
						rules: [
							{ required: true, errorMessage: '请再次输入密码' },
							{ 
								validateFunction: (rule, value, data, callback) => {
									if (value !== this.formData.password) {
										callback('两次输入密码不一致')
									}
									return true
								}
							}
						]
					}
				},
				loading: false
			}
		},
		methods: {
			submit() {
				this.$refs.form.validate().then(async res => {
					this.loading = true;
					try {
						const user = await UserService.register(this.formData);
						uni.showToast({ title: '注册成功' });
						uni.setStorageSync('user', user);
						uni.setStorageSync('token', user.token);
						
						// 跳转到首页
						uni.switchTab({
							url: '/pages/index/index'
						});
					} catch (e) {
						// 错误已在 request.js 中处理
					} finally {
						this.loading = false;
					}
				}).catch(err => {
					console.log('表单错误信息：', err);
				})
			},
			toLogin() {
				uni.navigateBack();
			}
		}
	}
</script>

<style lang="scss">
	.container {
		padding: 40px 20px;
		min-height: 100vh;
		background-color: #fff;
	}
	
	.header {
		margin-bottom: 40px;
		text-align: center;
		
		.title {
			font-size: 24px;
			font-weight: bold;
			color: #333;
		}
	}
	
	.btn {
		margin-top: 20px;
		background-color: #007aff;
	}
	
	.link-box {
		margin-top: 20px;
		text-align: center;
		
		.link {
			color: #007aff;
			font-size: 14px;
		}
	}
</style>

