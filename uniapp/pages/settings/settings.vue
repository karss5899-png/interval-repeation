<template>
	<view class="container">
		<uni-section title="同步设置" type="line">
			<uni-list>
				<uni-list-item title="自动同步" note="启动应用时自动同步">
					<template v-slot:footer>
						<switch :checked="settings.autoSync" @change="e => updateSetting('autoSync', e.detail.value)" />
					</template>
				</uni-list-item>
				<uni-list-item title="仅Wi-Fi同步" note="仅在Wi-Fi环境下自动同步">
					<template v-slot:footer>
						<switch :checked="settings.wifiOnly" @change="e => updateSetting('wifiOnly', e.detail.value)" />
					</template>
				</uni-list-item>
			</uni-list>
		</uni-section>

		<view class="btn-box">
			<button type="primary" :loading="syncing" @click="manualSync">立即同步</button>
		</view>
        
        <view class="status-box">
            <text class="status-text">{{ lastSyncTime ? '上次同步: ' + lastSyncTime : '从未同步' }}</text>
        </view>
	</view>
</template>

<script>
	import SyncService from '@/services/SyncService.js';
	
	export default {
		data() {
			return {
				settings: {
					autoSync: true,
					wifiOnly: false
				},
				syncing: false,
                lastSyncTime: ''
			}
		},
		onShow() {
			this.settings = SyncService.loadSettings();
            this.lastSyncTime = uni.getStorageSync('last_sync_time');
		},
		methods: {
			updateSetting(key, value) {
				this.settings[key] = value;
				SyncService.saveSettings(this.settings);
			},
			async manualSync() {
				this.syncing = true;
				try {
					const res = await SyncService.sync();
					uni.showToast({
						title: `同步成功, 更新${res.count}条`,
						icon: 'success'
					});
                    this.lastSyncTime = uni.getStorageSync('last_sync_time');
				} catch (e) {
					uni.showToast({
						title: '同步失败',
						icon: 'none'
					});
				} finally {
					this.syncing = false;
				}
			}
		}
	}
</script>

<style lang="scss">
	.container {
		padding: 20px 0;
        background-color: #f5f5f5;
        min-height: 100vh;
	}
	.btn-box {
		padding: 20px;
        margin-top: 20px;
	}
    .status-box {
        text-align: center;
        margin-top: 10px;
        .status-text {
            color: #999;
            font-size: 12px;
        }
    }
</style>

