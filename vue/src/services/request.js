import axios from 'axios';
import message from '@/utils/message.js';

// Create an axios instance
const service = axios.create({
  baseURL: '/api', // Use relative path for proxy to handle
  timeout: 20000 // Request timeout (increase to 20s)
});

// Request interceptor
service.interceptors.request.use(
  config => {
    // 从 localStorage 获取 token
    const token = localStorage.getItem('token');
    if (token) {
      // 将 token 添加到请求头
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  error => {
    // do something with request error
    console.log(error); // for debug
    return Promise.reject(error);
  }
);

// Response interceptor
service.interceptors.response.use(
  response => {
    const res = response.data;
    
    // Check if it's a standard Result object
    if (res && typeof res === 'object' && typeof res.success === 'boolean' && typeof res.code === 'number') {
      if (res.success) {
        return res.data;
      } else {
        // 检查是否是未授权错误 (code: 10003)
        if (res.code === 10003) {
          // 清除本地存储的 token 和用户信息
          localStorage.removeItem('token');
          localStorage.removeItem('user');
          
          // 跳转到登录页
          if (window.location.pathname !== '/login' && window.location.pathname !== '/register') {
            window.location.href = '/login';
          }
        }
        
        // Business error - 使用非阻塞的 toast 显示错误
        const errorMsg = res.msg || '操作失败，请稍后重试';
        message.error(`错误: ${errorMsg}`);
        console.error('Business Error:', res.msg);
        return Promise.reject(new Error(errorMsg));
      }
    }

    return res;
  },
  error => {
    console.log('err' + error); // for debug
    
    // 处理 401 未授权错误
    if (error.response && error.response.status === 401) {
      // 清除本地存储的 token 和用户信息
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      
      // 跳转到登录页
      if (window.location.pathname !== '/login' && window.location.pathname !== '/register') {
        message.error('登录已过期，请重新登录');
        window.location.href = '/login';
      }
      return Promise.reject(error);
    }
    
    // 处理网络错误或其他 HTTP 错误
    let errorMsg = '请求失败，请稍后重试';
    if (error.response) {
      // 服务器返回了错误状态码
      errorMsg = error.response.data?.msg || `服务器错误 (${error.response.status})`;
    } else if (error.request) {
      // 请求已发出但没有收到响应
      errorMsg = '网络错误，请检查网络连接';
    } else if (error.message) {
      // 其他错误
      errorMsg = error.message;
    }
    
    message.error(`错误: ${errorMsg}`);
    return Promise.reject(error);
  }
);

export default service;

