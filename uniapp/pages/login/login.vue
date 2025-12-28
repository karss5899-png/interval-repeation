<template>
	<view class="container">
		<view class="logo-box">
			<image class="logo" src="/static/logo.png" mode="aspectFit"></image>
			<text class="title">间隔重复</text>
		</view>
		
		<view class="form-box">
			<uni-forms ref="form" :modelValue="formData" :rules="rules">
				<uni-forms-item name="username">
					<uni-easyinput type="text" v-model="formData.username" placeholder="请输入用户名" />
				</uni-forms-item>
				<uni-forms-item name="password">
					<uni-easyinput type="password" v-model="formData.password" placeholder="请输入密码" />
				</uni-forms-item>
			</uni-forms>
			
			<button type="primary" class="btn" @click="submit" :loading="loading">登录</button>
			<view class="link-box">
				<text class="link" @click="toRegister">没有账号？去注册</text>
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
					password: ''
				},
				rules: {
					username: {
						rules: [{ required: true, errorMessage: '请输入用户名' }]
					},
					password: {
						rules: [{ required: true, errorMessage: '请输入密码' }]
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
						const user = await UserService.login(this.formData);
						uni.showToast({ title: '登录成功' });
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
			toRegister() {
				uni.navigateTo({
					url: '/pages/register/register'
				});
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
	
	.logo-box {
		display: flex;
		flex-direction: column;
		align-items: center;
		margin-bottom: 50px;
		
		.logo {
			width: 80px;
			height: 80px;
			margin-bottom: 10px;
		}
		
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

