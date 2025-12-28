<template>
  <transition name="modal-fade">
    <div v-if="visible" class="confirm-modal-overlay" @click.self="handleCancel">
      <div class="confirm-modal">
        <div class="confirm-modal-header">
          <h3 class="confirm-modal-title">{{ title }}</h3>
        </div>
        <div class="confirm-modal-body">
          <p class="confirm-modal-content">{{ content }}</p>
        </div>
        <div class="confirm-modal-footer">
          <button class="confirm-btn cancel" @click="handleCancel">{{ cancelText }}</button>
          <button class="confirm-btn confirm" @click="handleConfirm">{{ confirmText }}</button>
        </div>
      </div>
    </div>
  </transition>
</template>

<script>
export default {
  name: 'ConfirmModal',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    title: {
      type: String,
      default: '提示'
    },
    content: {
      type: String,
      default: ''
    },
    confirmText: {
      type: String,
      default: '确定'
    },
    cancelText: {
      type: String,
      default: '取消'
    }
  },
  emits: ['confirm', 'cancel', 'update:visible'],
  methods: {
    handleConfirm() {
      this.$emit('confirm');
      this.$emit('update:visible', false);
    },
    handleCancel() {
      this.$emit('cancel');
      this.$emit('update:visible', false);
    }
  }
}
</script>

<style scoped>
.confirm-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10001;
  padding: 20px;
}

.confirm-modal {
  background: #fff;
  border-radius: 12px;
  width: 100%;
  max-width: 400px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
  overflow: hidden;
  animation: modalSlideIn 0.3s ease-out;
}

@keyframes modalSlideIn {
  from {
    transform: translateY(-20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.confirm-modal-header {
  padding: 20px 20px 0;
}

.confirm-modal-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.confirm-modal-body {
  padding: 20px;
}

.confirm-modal-content {
  margin: 0;
  font-size: 15px;
  color: #666;
  line-height: 1.6;
  word-wrap: break-word;
}

.confirm-modal-footer {
  display: flex;
  gap: 12px;
  padding: 0 20px 20px;
  justify-content: flex-end;
}

.confirm-btn {
  padding: 10px 24px;
  border: none;
  border-radius: 6px;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.2s;
  min-width: 80px;
}

.confirm-btn.confirm {
  background: #007aff;
  color: #fff;
}

.confirm-btn.confirm:hover {
  background: #0069d9;
}

.confirm-btn.cancel {
  background: #f5f5f5;
  color: #666;
}

.confirm-btn.cancel:hover {
  background: #e8e8e8;
}

/* 移动端优化 */
@media (max-width: 768px) {
  .confirm-modal-overlay {
    padding: 16px;
  }
  
  .confirm-modal {
    max-width: 100%;
    border-radius: 10px;
  }
  
  .confirm-modal-header {
    padding: 16px 16px 0;
  }
  
  .confirm-modal-title {
    font-size: 17px;
  }
  
  .confirm-modal-body {
    padding: 16px;
  }
  
  .confirm-modal-content {
    font-size: 14px;
  }
  
  .confirm-modal-footer {
    padding: 0 16px 16px;
    flex-direction: column-reverse;
  }
  
  .confirm-btn {
    width: 100%;
    padding: 12px;
    font-size: 16px;
  }
}

/* 动画 */
.modal-fade-enter-active,
.modal-fade-leave-active {
  transition: opacity 0.3s;
}

.modal-fade-enter-from,
.modal-fade-leave-to {
  opacity: 0;
}
</style>

