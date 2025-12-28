<template>
  <div class="container">
    <div class="page-header">
        <div class="header-left">
             <button class="back-btn" @click="$router.back()">
                <uni-icons type="back" size="18" />
            </button>
            <div class="header-info">
                 <h2 class="page-title">{{ bookName }}</h2>
                 <span class="sub-title">卡片列表</span>
            </div>
        </div>
     
      <button class="add-btn" @click="goAddCard">
         <uni-icons type="plus" size="14" color="#fff" style="margin-right: 5px;"/> 添加卡片
      </button>
    </div>

    <!-- Card Layout: Table style for PC might be better, but Grid is also fine. Let's stick to Grid. -->
    <div class="card-grid">
      <div v-if="cards.length === 0" class="empty-state">
        <p>这本书还是空的</p>
      </div>

      <div v-for="(card, index) in cards" :key="card.id" class="card-item">
        <div class="card-body">
          <span class="card-label">Q:</span>
          <span class="card-title">{{ card.cardTitle }}</span>
          <div class="card-divider"></div>
          <span class="card-label answer">A:</span>
          <span class="card-detail">{{ card.cardContent }}</span>
        </div>
        
        <div class="card-actions">
           <button class="action-link" @click="goEditCard(card)">编辑</button>
           <button class="action-link delete" @click="handleDelete(card)">删除</button>
        </div>
      </div>
    </div>
  </div>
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
  mounted() {
    const options = this.$route.query;
    this.bookId = parseInt(options.bookId);
    this.bookName = options.bookName || '未知书籍';
    this.loadData();
  },
  methods: {
    async loadData() {
      if (this.bookId) {
        this.cards = await CardService.getCardsByBookId(this.bookId);
      }
    },
    goAddCard() {
      this.$router.push({ path: '/pages/test/card-form', query: { bookId: this.bookId } });
    },
    goEditCard(card) {
        this.$router.push({ path: '/pages/test/card-form', query: { id: card.id, bookId: this.bookId } });
    },
    async handleDelete(card) {
      const confirm = await this.$confirm({
        title: '确认删除',
        content: '确定删除这张卡片吗？',
        confirmText: '删除',
        cancelText: '取消'
      });
      
      if (confirm) {
        CardService.deleteCard(card.id).then(() => {
          this.$message.success('删除成功');
          this.loadData();
        }).catch(e => {
          console.error('删除失败:', e);
        });
      }
    }
  }
}
</script>

<style scoped>
.page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;
    background: #fff;
    padding: 15px 20px;
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.03);
}
.header-left { display: flex; align-items: center; gap: 15px; }
.back-btn { background: #f5f7fa; border: none; width: 36px; height: 36px; border-radius: 50%; display: flex; align-items: center; justify-content: center; cursor: pointer; }
.back-btn:hover { background: #e0e0e0; }
.header-info { display: flex; flex-direction: column; }
.page-title { font-size: 18px; font-weight: bold; margin: 0; color: #333; }
.sub-title { font-size: 12px; color: #888; margin-top: 2px; }

.add-btn { background: #007aff; color: #fff; border: none; border-radius: 6px; padding: 8px 16px; cursor: pointer; display: flex; align-items: center; }
.add-btn:hover { background: #0069d9; }

/* Card Grid */
.card-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 20px;
}

@media (max-width: 768px) {
    .card-grid {
        grid-template-columns: 1fr;
    }
    .page-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 15px;
    }
}

.card-item {
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 1px 3px rgba(0,0,0,0.1);
    display: flex;
    flex-direction: column;
    border: 1px solid #eee;
    transition: box-shadow 0.2s;
}
.card-item:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.08); }

.card-body { padding: 20px; flex: 1; }
.card-label { font-size: 12px; font-weight: bold; color: #007aff; margin-bottom: 4px; display: block; }
.card-label.answer { color: #00cc99; }

.card-title { font-size: 16px; font-weight: bold; color: #333; display: block; margin-bottom: 10px; }
.card-divider { height: 1px; background: #f5f5f5; margin: 10px 0; }
.card-detail { font-size: 14px; color: #555; line-height: 1.5; }

.card-actions {
    border-top: 1px solid #f9f9f9;
    padding: 10px 20px;
    display: flex;
    justify-content: flex-end;
    gap: 15px;
    background: #fafafa;
    border-bottom-left-radius: 8px;
    border-bottom-right-radius: 8px;
}
.action-link {
    background: none;
    border: none;
    font-size: 12px;
    color: #666;
    cursor: pointer;
    padding: 0;
}
.action-link:hover { color: #007aff; text-decoration: underline; }
.action-link.delete:hover { color: #ff4d4f; }

.empty-state { grid-column: 1 / -1; text-align: center; padding: 40px; color: #999; }
</style>
