import request from './request';

export default {
  upload(file) {
    const formData = new FormData();
    formData.append('file', file);
    // 不要手动设置 Content-Type，让浏览器自动设置（包含 boundary）
    return request.post('/file/upload', formData);
  },
  
  // 获取所有已上传的文件列表（从数据库）
  getFileList() {
    return request.get('/file/list');
  },
  
  // 浏览文件系统中的文件夹和文件
  browseFiles(path = '') {
    return request.get('/file/browse', {
      params: { path }
    });
  }
};

