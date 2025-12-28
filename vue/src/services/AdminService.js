import request from './request';

export default {
  // 检查当前用户是否是超级管理员
  checkAdmin() {
    return request.get('/user/admin/check');
  },
  
  // 获取所有超级管理员列表
  getAdminList() {
    return request.get('/user/admin/list');
  },
  
  // 添加超级管理员
  addAdmin(data) {
    return request.post('/user/admin/add', data);
  },
  
  // 移除超级管理员
  removeAdmin(userId) {
    return request.delete(`/user/admin/remove/${userId}`);
  }
};

