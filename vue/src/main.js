import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import UniIcons from '@/components/UniIcons.vue'
import message from '@/utils/message.js'

const app = createApp(App)

// Register global components to match uniapp behavior (easy usage)
app.component('uni-icons', UniIcons)

// 全局错误处理 - 使用非阻塞的 toast 显示错误
app.config.errorHandler = (err, instance, info) => {
  console.error('Vue Error:', err, info)
  const errorMsg = err?.message || err?.toString() || '发生未知错误'
  message.error(`错误: ${errorMsg}`)
}

// 全局警告处理
app.config.warnHandler = (msg, instance, trace) => {
  console.warn('Vue Warning:', msg, trace)
  // 警告不显示提示，只记录到控制台
}

// 捕获全局未处理的 Promise 错误
window.addEventListener('unhandledrejection', (event) => {
  console.error('Unhandled Promise Rejection:', event.reason)
  const errorMsg = event.reason?.message || event.reason?.toString() || '请求失败，请稍后重试'
  message.error(`错误: ${errorMsg}`)
  event.preventDefault() // 阻止默认的错误显示
})

// 捕获全局 JavaScript 错误
window.addEventListener('error', (event) => {
  console.error('Global Error:', event.error)
  const errorMsg = event.error?.message || event.message || '发生未知错误'
  message.error(`错误: ${errorMsg}`)
  return true // 阻止默认的错误显示
})

// 添加全局 $message 方法
app.config.globalProperties.$message = message

// 添加全局 $confirm 方法
app.config.globalProperties.$confirm = async (options) => {
  const confirm = await import('@/utils/confirm.js')
  return confirm.default.show(options)
}

// Global Mock for uni object
window.uni = {
  navigateTo: (options) => {
    router.push(options.url)
  },
  navigateBack: () => {
    router.back()
  },
  showToast: ({ title }) => {
    message.info(title)
  },
  showModal: async ({ title, content, success }) => {
    // 使用非阻塞的自定义确认对话框
    try {
      const confirm = await import('@/utils/confirm.js')
      const result = await confirm.default.show({ title, content })
      success({ confirm: result, cancel: !result })
    } catch (error) {
      console.error('showModal error:', error)
      // 降级处理
      const result = window.confirm(`${title}\n${content}`)
      success({ confirm: result, cancel: !result })
    }
  },
  setNavigationBarTitle: ({ title }) => {
    document.title = title
  }
}

app.use(router)
app.mount('#app')

