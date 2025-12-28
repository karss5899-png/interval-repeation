import request from './request';

export default {
  login(data) {
    return request.post('/user/login', data);
  },
  register(data) {
    return request.post('/user/register', data);
  },
  // 管理员功能
  getUserList(params = {}) {
    return request.get('/user/list', { params });
  },
  // 分页获取用户列表（管理员）
  getUserListPage(params = {}) {
    return request.get('/user/page', { params });
  },
  updateUser(data) {
    return request.put('/user/update', data);
  },
  deleteUser(id) {
    return request.delete(`/user/delete/${id}`);
  }
};

