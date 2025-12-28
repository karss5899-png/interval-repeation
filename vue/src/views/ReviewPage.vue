<template>
  <div class="review-container" tabindex="0" @keydown="handleKeydown">
    <div class="review-header">
      <button class="back-btn" @click="$router.back()">
         <uni-icons type="back" size="18" color="#666" /> 退出复习
      </button>
      <div class="progress-info">
          <!-- Simple text progress if needed, or handled inside Question -->
      </div>
    </div>

    <div class="review-content">
      <Question 
        ref="reviewCard" 
        :bookId="bookId" 
        @status-change="onStatusChange"
      ></Question>
    </div>

    <div class="review-footer" v-if="!isFinished">
       <div class="pc-btn-group">
            <button class="action-btn unknow" @click="handleUnknow">
                {{ isAnswerShown ? '不认识 (1)' : '不认识' }}
            </button>
            <button class="action-btn know" @click="handleKnow">
                {{ isAnswerShown ? '下一个 (5)' : '我认识' }}
            </button>
       </div>
       <div class="keyboard-tips">提示: 也可以使用键盘 ← (不认识) / → (认识/下一个)</div>
    </div>
  </div>
</template>

<script>
import Question from '@/components/Question.vue';

export default {
  components: {
    Question
  },
  data() {
    return {
      bookId: 1,
      isAnswerShown: false,
      isFinished: false
    }
  },
  mounted() {
    const options = this.$route.query;
    if(options.bookId) {
      this.bookId = parseInt(options.bookId);
    }
    // Global listener is fine, but let's make sure it doesn't conflict with inputs if any
    window.addEventListener('keydown', this.handleKeydownGlobal);
  },
  beforeUnmount() {
    window.removeEventListener('keydown', this.handleKeydownGlobal);
  },
  methods: {
    onStatusChange(status) {
      this.isAnswerShown = status.showAnswer;
      this.isFinished = status.finished;
    },
    handleUnknow() {
      if (!this.isAnswerShown) {
        this.$refs.reviewCard.showAnswer();
      } else {
        this.$refs.reviewCard.handleScore(1);
      }
    },
    handleKnow() {
      if (!this.isAnswerShown) {
        this.$refs.reviewCard.showAnswer();
      } else {
        this.$refs.reviewCard.handleScore(5);
      }
    },
    handleKeydownGlobal(e) {
        // Prevent action if user is typing in an input (not likely here but good practice)
        if (['INPUT', 'TEXTAREA'].includes(document.activeElement.tagName)) return;
        
        this.handleKeydown(e);
    },
    handleKeydown(e) {
        if(this.isFinished) return;
        if(e.key === 'ArrowLeft') {
            this.handleUnknow();
        } else if (e.key === 'ArrowRight' || e.key === 'Enter' || e.key === ' ') {
            e.preventDefault(); // Prevent scrolling for space/arrow keys
            this.handleKnow();
        }
    }
  }
};
</script>

<style scoped>
.review-container {
    max-width: 800px;
    margin: 0 auto;
    padding-top: 30px;
    display: flex;
    flex-direction: column;
    min-height: 80vh;
    outline: none; /* Remove focus outline if clicked */
}

.review-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 20px;
}
.back-btn {
    background: #fff;
    border: 1px solid #ddd;
    padding: 8px 15px;
    border-radius: 20px;
    font-size: 14px;
    cursor: pointer;
    color: #666;
    display: flex;
    align-items: center;
    gap: 5px;
}
.back-btn:hover { background: #f9f9f9; }

.review-content {
    flex: 1;
}

/* Footer Buttons */
.review-footer {
    margin-top: 30px;
    text-align: center;
}

.pc-btn-group {
    display: flex;
    justify-content: center;
    gap: 40px;
    margin-bottom: 15px;
}

.action-btn {
    width: 200px;
    height: 50px;
    border-radius: 25px;
    font-size: 18px;
    font-weight: bold;
    border: none;
    cursor: pointer;
    transition: transform 0.1s;
}
.action-btn:active { transform: scale(0.98); }

.unknow {
    background: #fff;
    border: 2px solid #ff7d45;
    color: #ff7d45;
}
.unknow:hover { background: #fff5f0; }

.know {
    background: #00cc99;
    border: 2px solid #00cc99;
    color: #fff;
}
.know:hover { background: #00b386; border-color: #00b386; }

.keyboard-tips {
    font-size: 12px;
    color: #999;
}
</style>
