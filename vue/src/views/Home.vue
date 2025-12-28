<template>
	<div class="page-wrapper">
		<!-- 顶部统计区 - 横向排列 -->
		<div class="dashboard-header">
            <div class="checkin-card elevation">
                <div class="checkin-left">
                    <span class="checkin-label">已坚持打卡</span>
                    <div class="checkin-number-box">
                        <span class="checkin-count">99</span>
                        <span class="checkin-unit">天</span>
                    </div>
                    <span class="checkin-tips">击败了 82% 的考研人</span>
                </div>
                <uni-icons type="fire-filled" size="60" color="#e6fffa" class="bg-icon"/>
            </div>

            <div class="task-grid">
                <div class="task-item elevation">
                    <span class="task-value text-blue">5</span>
                    <span class="task-label">今日新词</span>
                </div>
                <div class="task-item elevation">
                    <span class="task-value text-green">20</span>
                    <span class="task-label">待复习</span>
                </div>
                <div class="task-item elevation">
                    <span class="task-value text-orange">12</span>
                    <span class="task-label">剩余天数</span>
                </div>
            </div>
        </div>

        <!-- 主要内容区：左右分栏 -->
        <div class="dashboard-content">
            <div class="left-col">
                <div class="section-title">当前学习计划</div>
                <div class="vocab-card elevation">
                    <div class="vocab-header">
                        <div class="vocab-info">
                            <span class="vocab-title">考研英语识记词汇(定制版)</span>
                            <div class="progress-section">
                                <div class="progress-info">
                                    <span class="progress-text">已学 <span class="highlight">0.8%</span></span>
                                    <span class="word-count">70 / 7811 词</span>
                                </div>
                                <div class="progress-track">
                                    <div class="progress-fill" :style="{ width: '15%' }"></div>
                                </div>
                            </div>
                        </div>
                        <button class="study-btn" @click="gotoStudy">开始学习</button>
                    </div>
                </div>

                 <div class="quick-actions">
                    <div class="action-card elevation" @click="gotoBooks">
                        <uni-icons type="more" size="32" color="#007aff" />
                        <span class="action-text">管理书架</span>
                        <span class="action-sub">添加或编辑书籍</span>
                    </div>
                     <!-- 更多功能预留 -->
                    <div class="action-card elevation" style="opacity: 0.5; cursor: default;">
                        <uni-icons type="search" size="32" color="#999" />
                        <span class="action-text">查词翻译</span>
                        <span class="action-sub">开发中...</span>
                    </div>
                </div>
            </div>
            
            <div class="right-col">
                <div class="section-title">学习日历 (Mock)</div>
                <div class="calendar-card elevation">
                    <!-- 简单的日历模拟 -->
                    <div class="calendar-grid">
                        <div v-for="i in 30" :key="i" class="cal-day" :class="{ active: [2,3,4,8,9,15].includes(i) }">
                            {{ i }}
                        </div>
                    </div>
                </div>
            </div>
        </div>

	</div>
</template>

<script>
	export default {
		methods: {
			gotoStudy() {
                // 跳到默认书架的复习页
				this.$router.push('/pages/page2/page1?bookId=1');
			},
            gotoBooks() {
                this.$router.push('/pages/test/book-list');
            }
		}
	}
</script>

<style scoped>
	.page-wrapper {
		width: 100%;
	}

    /* Utility */
    .elevation {
        background: #fff;
        border-radius: 12px;
        box-shadow: 0 4px 12px rgba(0,0,0,0.03);
        border: 1px solid #eaeaea;
    }
    .section-title {
        font-size: 18px;
        font-weight: bold;
        margin-bottom: 15px;
        color: #333;
    }

    /* Header Stats Area */
    .dashboard-header {
        display: grid;
        grid-template-columns: 300px 1fr;
        gap: 20px;
        margin-bottom: 30px;
    }
    
    @media (max-width: 768px) {
        .dashboard-header {
            grid-template-columns: 1fr;
        }
        .dashboard-content {
            grid-template-columns: 1fr;
        }
        .task-grid {
            grid-template-columns: repeat(3, 1fr);
        }
    }

    .checkin-card {
        padding: 25px;
        position: relative;
        overflow: hidden;
        display: flex;
        flex-direction: column;
        justify-content: center;
        height: 140px;
        background: linear-gradient(135deg, #fff 0%, #f9fffd 100%);
    }
    .bg-icon {
        position: absolute;
        right: -10px;
        bottom: -10px;
        opacity: 0.5;
    }
    .checkin-label { font-size: 14px; color: #666; margin-bottom: 5px; }
    .checkin-number-box { display: flex; align-items: baseline; margin-bottom: 5px; }
    .checkin-count { font-size: 48px; font-weight: 700; color: #333; line-height: 1; margin-right: 5px; }
    .checkin-unit { font-size: 14px; color: #666; }
    .checkin-tips { 
        font-size: 12px; 
        color: #00cc99; 
        background: rgba(0,204,153,0.1); 
        padding: 4px 10px; 
        border-radius: 20px; 
        width: fit-content;
    }

    .task-grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 20px;
        height: 140px;
    }
    .task-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
    }
    .task-value { font-size: 32px; font-weight: 700; margin-bottom: 5px; }
    .task-label { font-size: 14px; color: #888; }
    .text-blue { color: #4facfe; }
    .text-green { color: #00cc99; }
    .text-orange { color: #ff9a44; }

    /* Main Content Grid */
    .dashboard-content {
        display: grid;
        grid-template-columns: 2fr 1fr;
        gap: 30px;
    }

    /* Left Column */
    .vocab-card {
        padding: 30px;
        margin-bottom: 30px;
    }
    .vocab-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
    }
    .vocab-info { flex: 1; margin-right: 30px; }
    .vocab-title { font-size: 20px; font-weight: 600; color: #333; display: block; margin-bottom: 15px; }
    
    .progress-info { display: flex; justify-content: space-between; margin-bottom: 10px; font-size: 14px; color: #666; }
    .highlight { color: #00cc99; font-weight: bold; }
    .progress-track { height: 10px; background: #f0f2f5; border-radius: 5px; overflow: hidden; }
    .progress-fill { height: 100%; background: linear-gradient(90deg, #00cc99, #4fffc4); border-radius: 5px; }

    .study-btn {
        background: #00cc99;
        color: #fff;
        border: none;
        padding: 12px 30px;
        border-radius: 25px;
        font-size: 16px;
        box-shadow: 0 4px 12px rgba(0,204,153,0.3);
    }
    .study-btn:hover { background: #00b386; }

    /* Quick Actions */
    .quick-actions {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 20px;
    }
    .action-card {
        background: #fff;
        padding: 20px;
        display: flex;
        flex-direction: column;
        align-items: center;
        cursor: pointer;
        transition: transform 0.2s;
    }
    .action-card:hover { transform: translateY(-2px); }
    .action-text { font-size: 16px; font-weight: bold; margin-top: 10px; color: #333; }
    .action-sub { font-size: 12px; color: #999; margin-top: 5px; }

    /* Right Column - Calendar */
    .calendar-card {
        padding: 20px;
        background: #fff;
        min-height: 300px;
    }
    .calendar-grid {
        display: grid;
        grid-template-columns: repeat(7, 1fr);
        gap: 10px;
    }
    .cal-day {
        aspect-ratio: 1;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 14px;
        border-radius: 50%;
        color: #666;
    }
    .cal-day.active {
        background-color: #e6fffa;
        color: #00cc99;
        font-weight: bold;
    }
</style>
