// uniapp/services/request.js
const BASE_URL = 'http://localhost:8080/api'; // 请根据实际后端地址修改

const request = (options) => {
    return new Promise((resolve, reject) => {
        // 从本地存储获取 token
        const token = uni.getStorageSync('token');
        
        // 构建请求头
        const headers = {
            'content-type': 'application/json',
            ...options.header
        };
        
        // 如果有 token，添加到请求头
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }
        
        uni.request({
            url: BASE_URL + options.url,
            method: options.method || 'GET',
            data: options.data || {},
            timeout: 20000, // 20s 超时
            header: headers,
            success: (res) => {
                if (res.statusCode === 200) {
                    const data = res.data;
                    if (data.success) {
                        resolve(data.data);
                    } else {
                        // 检查是否是未授权错误 (code: 10003)
                        if (data.code === 10003) {
                            // 清除本地存储的 token 和用户信息
                            uni.removeStorageSync('token');
                            uni.removeStorageSync('user');
                            
                            // 跳转到登录页
                            uni.reLaunch({
                                url: '/pages/login/login'
                            });
                            return;
                        }
                        
                        // 业务错误
                        uni.showToast({
                            title: data.msg || '请求失败',
                            icon: 'none'
                        });
                        reject(new Error(data.msg));
                    }
                } else if (res.statusCode === 401) {
                    // 处理 401 未授权错误
                    uni.removeStorageSync('token');
                    uni.removeStorageSync('user');
                    uni.showToast({
                        title: '登录已过期，请重新登录',
                        icon: 'none'
                    });
                    uni.reLaunch({
                        url: '/pages/login/login'
                    });
                    reject(new Error('Unauthorized'));
                } else {
                    uni.showToast({
                        title: '网络错误',
                        icon: 'none'
                    });
                    reject(new Error('Network Error'));
                }
            },
            fail: (err) => {
                uni.showToast({
                    title: '请求失败',
                    icon: 'none'
                });
                reject(err);
            }
        });
    });
};

export default {
    get(url, data) {
        return request({ url, method: 'GET', data });
    },
    post(url, data) {
        return request({ url, method: 'POST', data });
    },
    put(url, data) {
        return request({ url, method: 'PUT', data });
    },
    delete(url) {
        return request({ url, method: 'DELETE' });
    }
};

