// 全局确认对话框工具
let confirmModalInstance = null;

export function setConfirmModalInstance(instance) {
  confirmModalInstance = instance;
}

export function showConfirm(options) {
  if (!confirmModalInstance) {
    // 如果没有注册实例，降级使用原生 confirm（虽然阻塞，但至少能工作）
    return Promise.resolve(window.confirm(options.content || options.title || '确定要执行此操作吗？'));
  }
  
  // 调用 App 实例的 show 方法
  return confirmModalInstance.show({
    title: options.title || '提示',
    content: options.content || '',
    confirmText: options.confirmText || '确定',
    cancelText: options.cancelText || '取消'
  });
}

export default {
  show: showConfirm
};

