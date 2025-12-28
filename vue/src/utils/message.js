// utils/message.js
const message = {
  success(msg) {
    console.log('✓', msg);
    // 可选：显示简单的成功提示（不阻塞）
    this.showToast(msg, 'success');
  },
  error(msg) {
    console.error('✗', msg);
    // 可选：显示简单的错误提示（不阻塞）
    this.showToast(msg, 'error');
  },
  warning(msg) {
    console.warn('⚠', msg);
    this.showToast(msg, 'warning');
  },
  info(msg) {
    console.info('ℹ', msg);
    this.showToast(msg, 'info');
  },
  showToast(msg, type = 'info') {
    // 创建简单的 toast 提示
    const toast = document.createElement('div');
    toast.textContent = msg;
    toast.className = 'message-toast';
    toast.setAttribute('data-type', type);
    document.body.appendChild(toast);
    
    // 触发动画
    setTimeout(() => {
      toast.classList.add('show');
    }, 10);
    
    setTimeout(() => {
      toast.classList.remove('show');
      setTimeout(() => {
        if (document.body.contains(toast)) {
          document.body.removeChild(toast);
        }
      }, 300);
    }, 2500);
  }
};

// 添加动画样式
if (!document.getElementById('message-styles')) {
  const style = document.createElement('style');
  style.id = 'message-styles';
  style.textContent = `
    .message-toast {
      position: fixed;
      top: 80px;
      left: 50%;
      transform: translateX(-50%) translateY(-100%);
      padding: 12px 20px;
      background: #333;
      color: white;
      border-radius: 8px;
      box-shadow: 0 4px 12px rgba(0,0,0,0.25);
      z-index: 10000;
      font-size: 14px;
      max-width: 90%;
      word-wrap: break-word;
      text-align: center;
      opacity: 0;
      transition: all 0.3s ease-out;
      pointer-events: none;
    }
    
    .message-toast[data-type="success"] {
      background: #00cc99;
    }
    
    .message-toast[data-type="error"] {
      background: #ff4d4f;
    }
    
    .message-toast[data-type="warning"] {
      background: #ff9800;
    }
    
    .message-toast[data-type="info"] {
      background: #007aff;
    }
    
    .message-toast.show {
      transform: translateX(-50%) translateY(0);
      opacity: 1;
    }
    
    /* 移动端优化 */
    @media (max-width: 768px) {
      .message-toast {
        top: 60px;
        left: 10px;
        right: 10px;
        max-width: calc(100% - 20px);
        transform: translateY(-100%);
        font-size: 15px;
        padding: 14px 18px;
        border-radius: 10px;
      }
      
      .message-toast.show {
        transform: translateY(0);
      }
    }
    
    /* 小屏幕手机优化 */
    @media (max-width: 480px) {
      .message-toast {
        font-size: 14px;
        padding: 12px 16px;
        top: 50px;
        left: 8px;
        right: 8px;
        max-width: calc(100% - 16px);
      }
    }
  `;
  document.head.appendChild(style);
}

export default message;

