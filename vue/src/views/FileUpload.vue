<template>
  <div class="file-upload-container">
    <!-- 标签页切换 -->
    <div class="tabs">
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'upload' }"
        @click="activeTab = 'upload'"
      >
        文件上传
      </button>
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'browse' }"
        @click="activeTab = 'browse'"
      >
        文件浏览
      </button>
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'list' }"
        @click="activeTab = 'list'"
      >
        已上传文件
      </button>
    </div>

    <!-- 文件上传标签页 -->
    <div v-if="activeTab === 'upload'" class="upload-card">
      <h1>文件上传</h1>
      <p class="subtitle">仅管理员可以使用此功能</p>

      <!-- 文件上传区域 -->
      <div 
        class="upload-area" 
        :class="{ 'dragover': isDragging, 'has-file': selectedFile }"
        @dragover.prevent="handleDragOver"
        @dragleave.prevent="handleDragLeave"
        @drop.prevent="handleDrop"
        @click="triggerFileInput"
      >
        <input
          ref="fileInput"
          type="file"
          class="file-input"
          @change="handleFileSelect"
          :disabled="uploading"
        />
        
        <div v-if="!selectedFile" class="upload-placeholder">
          <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
            <polyline points="17 8 12 3 7 8"></polyline>
            <line x1="12" y1="3" x2="12" y2="15"></line>
          </svg>
          <p class="upload-text">点击或拖拽文件到此处上传</p>
          <p class="upload-hint">支持任意格式文件</p>
        </div>

        <div v-else class="file-info">
          <div class="file-icon">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M13 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V9z"></path>
              <polyline points="13 2 13 9 20 9"></polyline>
            </svg>
          </div>
          <div class="file-details">
            <p class="file-name">{{ selectedFile.name }}</p>
            <p class="file-size">{{ formatFileSize(selectedFile.size) }}</p>
          </div>
          <button class="remove-btn" @click.stop="removeFile" :disabled="uploading">×</button>
        </div>
      </div>

      <!-- 上传按钮 -->
      <div class="upload-actions">
        <button 
          class="btn-primary" 
          @click="handleUpload"
          :disabled="!selectedFile || uploading"
        >
          <span v-if="uploading">上传中...</span>
          <span v-else>开始上传</span>
        </button>
        <button 
          class="btn-secondary" 
          @click="removeFile"
          :disabled="!selectedFile || uploading"
        >
          清除
        </button>
      </div>

      <!-- 上传结果 -->
      <div v-if="uploadResult" class="result-box success">
        <h3>✓ 上传成功</h3>
        <div class="result-info">
          <p><strong>文件名：</strong>{{ uploadResult.originalName }}</p>
          <p><strong>文件大小：</strong>{{ formatFileSize(uploadResult.fileSize) }}</p>
          <p><strong>文件类型：</strong>{{ uploadResult.fileType || '未知' }}</p>
          <p><strong>访问URL：</strong></p>
          <div class="url-box">
            <input 
              type="text" 
              :value="uploadResult.url" 
              readonly 
              class="url-input"
              @click="$event.target.select()"
            />
            <button class="copy-btn" @click="copyUrl">复制</button>
          </div>
          <a :href="uploadResult.url" target="_blank" class="view-link">在新窗口打开</a>
        </div>
      </div>

      <!-- 错误提示 -->
      <div v-if="errorMessage" class="result-box error">
        <h3>✗ 上传失败</h3>
        <p>{{ errorMessage }}</p>
      </div>
    </div>

    <!-- 文件浏览标签页 -->
    <div v-if="activeTab === 'browse'" class="browse-card">
      <div class="browse-header">
        <h1>文件浏览</h1>
        <button class="btn-secondary" @click="loadBrowseFiles" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>刷新</span>
        </button>
      </div>

      <!-- 路径导航 -->
      <div class="path-nav">
        <button 
          v-if="browseData.parentPath !== null" 
          class="path-item"
          @click="navigateToPath(browseData.parentPath)"
        >
          ← 返回上级
        </button>
        <span class="current-path">{{ browseData.currentPath || '/' }}</span>
      </div>

      <!-- 文件夹列表 -->
      <div v-if="browseData.folders && browseData.folders.length > 0" class="file-list">
        <div 
          v-for="folder in browseData.folders" 
          :key="folder.path"
          class="file-item folder-item"
          @click="navigateToPath(folder.path)"
        >
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"></path>
          </svg>
          <span class="file-name">{{ folder.name }}</span>
          <span class="file-type">文件夹</span>
        </div>
      </div>

      <!-- 文件列表 -->
      <div v-if="browseData.files && browseData.files.length > 0" class="file-list">
        <div 
          v-for="file in browseData.files" 
          :key="file.path"
          class="file-item"
        >
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M13 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V9z"></path>
            <polyline points="13 2 13 9 20 9"></polyline>
          </svg>
          <span class="file-name">{{ file.name }}</span>
          <span class="file-size">{{ formatFileSize(file.size) }}</span>
          <div class="file-actions">
            <a :href="file.url" target="_blank" class="action-btn">打开</a>
            <button class="action-btn" @click="copyFileUrl(file.url)">复制URL</button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="!loading && (!browseData.folders || browseData.folders.length === 0) && (!browseData.files || browseData.files.length === 0)" class="empty-state">
        <p>当前目录为空</p>
      </div>
    </div>

    <!-- 已上传文件列表标签页 -->
    <div v-if="activeTab === 'list'" class="list-card">
      <div class="list-header">
        <h1>已上传文件</h1>
        <button class="btn-secondary" @click="loadFileList" :disabled="loading">
          <span v-if="loading">加载中...</span>
          <span v-else>刷新</span>
        </button>
      </div>

      <div v-if="fileList && fileList.length > 0" class="file-list">
        <div 
          v-for="file in fileList" 
          :key="file.id"
          class="file-item"
        >
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M13 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V9z"></path>
            <polyline points="13 2 13 9 20 9"></polyline>
          </svg>
          <div class="file-info-detail">
            <span class="file-name">{{ file.originalName }}</span>
            <span class="file-meta">{{ formatFileSize(file.fileSize) }} · {{ file.fileType || '未知类型' }}</span>
            <span class="file-time">{{ formatDate(file.createTime) }}</span>
          </div>
          <div class="file-actions">
            <a :href="file.url" target="_blank" class="action-btn">打开</a>
            <button class="action-btn" @click="copyFileUrl(file.url)">复制URL</button>
          </div>
        </div>
      </div>

      <div v-else-if="!loading" class="empty-state">
        <p>暂无已上传的文件</p>
      </div>
    </div>
  </div>
</template>

<script>
import FileService from '@/services/FileService';
import message from '@/utils/message';

export default {
  name: 'FileUpload',
  data() {
    return {
      activeTab: 'upload',
      selectedFile: null,
      isDragging: false,
      uploading: false,
      uploadResult: null,
      errorMessage: null,
      loading: false,
      browseData: {
        currentPath: '',
        parentPath: null,
        folders: [],
        files: []
      },
      fileList: []
    };
  },
  watch: {
    activeTab(newTab) {
      if (newTab === 'browse') {
        this.loadBrowseFiles();
      } else if (newTab === 'list') {
        this.loadFileList();
      }
    }
  },
  mounted() {
    // 默认加载文件列表
    if (this.activeTab === 'list') {
      this.loadFileList();
    } else if (this.activeTab === 'browse') {
      this.loadBrowseFiles();
    }
  },
  methods: {
    triggerFileInput() {
      if (!this.uploading) {
        this.$refs.fileInput.click();
      }
    },
    handleFileSelect(event) {
      const file = event.target.files[0];
      if (file) {
        this.selectedFile = file;
        this.errorMessage = null;
        this.uploadResult = null;
      }
    },
    handleDragOver(event) {
      event.preventDefault();
      this.isDragging = true;
    },
    handleDragLeave(event) {
      event.preventDefault();
      this.isDragging = false;
    },
    handleDrop(event) {
      event.preventDefault();
      this.isDragging = false;
      
      const files = event.dataTransfer.files;
      if (files.length > 0) {
        this.selectedFile = files[0];
        this.errorMessage = null;
        this.uploadResult = null;
      }
    },
    removeFile() {
      this.selectedFile = null;
      this.uploadResult = null;
      this.errorMessage = null;
      if (this.$refs.fileInput) {
        this.$refs.fileInput.value = '';
      }
    },
    async handleUpload() {
      if (!this.selectedFile) {
        message.error('请先选择文件');
        return;
      }

      this.uploading = true;
      this.errorMessage = null;
      this.uploadResult = null;

      try {
        const result = await FileService.upload(this.selectedFile);
        this.uploadResult = result;
        message.success('文件上传成功');
        // 清空选择的文件，准备下次上传
        this.removeFile();
        // 刷新文件列表
        if (this.activeTab === 'list') {
          this.loadFileList();
        }
      } catch (error) {
        this.errorMessage = error.message || '上传失败，请稍后重试';
        message.error(this.errorMessage);
      } finally {
        this.uploading = false;
      }
    },
    async loadBrowseFiles(path = '') {
      this.loading = true;
      try {
        const data = await FileService.browseFiles(path);
        this.browseData = data;
      } catch (error) {
        message.error('加载文件列表失败: ' + (error.message || '未知错误'));
      } finally {
        this.loading = false;
      }
    },
    navigateToPath(path) {
      this.loadBrowseFiles(path);
    },
    async loadFileList() {
      this.loading = true;
      try {
        this.fileList = await FileService.getFileList();
      } catch (error) {
        message.error('加载文件列表失败: ' + (error.message || '未知错误'));
      } finally {
        this.loading = false;
      }
    },
    copyFileUrl(url) {
      if (url) {
        navigator.clipboard.writeText(url).then(() => {
          message.success('URL已复制到剪贴板');
        }).catch(() => {
          const input = document.createElement('input');
          input.value = url;
          document.body.appendChild(input);
          input.select();
          document.execCommand('copy');
          document.body.removeChild(input);
          message.success('URL已复制到剪贴板');
        });
      }
    },
    formatFileSize(bytes) {
      if (!bytes) return '0 B';
      if (bytes < 1024) return bytes + ' B';
      if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB';
      if (bytes < 1024 * 1024 * 1024) return (bytes / (1024 * 1024)).toFixed(2) + ' MB';
      return (bytes / (1024 * 1024 * 1024)).toFixed(2) + ' GB';
    },
    formatDate(dateStr) {
      if (!dateStr) return '-';
      const date = new Date(dateStr);
      return date.toLocaleString('zh-CN');
    },
    copyUrl() {
      if (this.uploadResult && this.uploadResult.url) {
        this.copyFileUrl(this.uploadResult.url);
      }
    }
  }
};
</script>

<style scoped>
.file-upload-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

/* 标签页样式 */
.tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  border-bottom: 2px solid #e0e0e0;
}

.tab-btn {
  background: none;
  border: none;
  padding: 12px 24px;
  font-size: 16px;
  color: #666;
  cursor: pointer;
  border-bottom: 2px solid transparent;
  margin-bottom: -2px;
  transition: all 0.2s;
}

.tab-btn:hover {
  color: #00cc99;
}

.tab-btn.active {
  color: #00cc99;
  border-bottom-color: #00cc99;
  font-weight: 500;
}

/* 卡片样式 */
.upload-card,
.browse-card,
.list-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  padding: 40px;
}

h1 {
  font-size: 28px;
  color: #333;
  margin: 0 0 8px 0;
}

.subtitle {
  text-align: center;
  color: #999;
  margin: 0 0 30px 0;
  font-size: 14px;
}

.browse-header,
.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

/* 路径导航 */
.path-nav {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 6px;
  margin-bottom: 20px;
}

.path-item {
  background: #00cc99;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.path-item:hover {
  background: #00b386;
}

.current-path {
  color: #666;
  font-size: 14px;
  font-family: monospace;
}

/* 文件列表 */
.file-list {
  display: grid;
  gap: 12px;
}

.file-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border: 1px solid #e0e0e0;
  border-radius: 6px;
  transition: all 0.2s;
  background: white;
}

.file-item:hover {
  border-color: #00cc99;
  box-shadow: 0 2px 8px rgba(0, 204, 153, 0.1);
}

.folder-item {
  cursor: pointer;
}

.folder-item:hover {
  background: #f0fdfa;
}

.file-item svg {
  color: #00cc99;
  flex-shrink: 0;
}

.file-name {
  flex: 1;
  font-size: 14px;
  color: #333;
  word-break: break-all;
}

.file-type,
.file-size {
  font-size: 12px;
  color: #999;
  min-width: 80px;
  text-align: right;
}

.file-info-detail {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.file-meta {
  font-size: 12px;
  color: #999;
}

.file-time {
  font-size: 12px;
  color: #999;
}

.file-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  background: #f5f5f5;
  color: #666;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  text-decoration: none;
  transition: background 0.2s;
}

.action-btn:hover {
  background: #e0e0e0;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

/* 上传区域样式 */
.upload-area {
  border: 2px dashed #d0d0d0;
  border-radius: 8px;
  padding: 40px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  background: #fafafa;
  margin-bottom: 20px;
  position: relative;
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-area:hover {
  border-color: #00cc99;
  background: #f0fdfa;
}

.upload-area.dragover {
  border-color: #00cc99;
  background: #e6faf5;
  transform: scale(1.02);
}

.upload-area.has-file {
  border-color: #00cc99;
  background: #f0fdfa;
}

.file-input {
  display: none;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #999;
}

.upload-placeholder svg {
  color: #00cc99;
  margin-bottom: 16px;
}

.upload-text {
  font-size: 16px;
  font-weight: 500;
  color: #666;
  margin: 8px 0;
}

.upload-hint {
  font-size: 14px;
  color: #999;
  margin: 4px 0;
}

.file-info {
  display: flex;
  align-items: center;
  width: 100%;
  gap: 16px;
}

.file-icon {
  color: #00cc99;
  flex-shrink: 0;
}

.file-details {
  flex: 1;
  text-align: left;
}

.remove-btn {
  background: #ff4757;
  color: white;
  border: none;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  font-size: 20px;
  cursor: pointer;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
}

.remove-btn:hover:not(:disabled) {
  background: #ee5a6f;
}

.remove-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.upload-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-bottom: 20px;
}

.btn-primary {
  background: #00cc99;
  color: white;
  border: none;
  padding: 12px 32px;
  border-radius: 6px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
  min-width: 120px;
}

.btn-primary:hover:not(:disabled) {
  background: #00b386;
}

.btn-primary:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.btn-secondary {
  background: #f5f5f5;
  color: #666;
  border: none;
  padding: 12px 24px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-secondary:hover:not(:disabled) {
  background: #e0e0e0;
}

.btn-secondary:disabled {
  background: #f5f5f5;
  color: #ccc;
  cursor: not-allowed;
}

.result-box {
  padding: 20px;
  border-radius: 8px;
  margin-top: 20px;
}

.result-box.success {
  background: #f0f9eb;
  border: 1px solid #e1f3d8;
}

.result-box.error {
  background: #fef0f0;
  border: 1px solid #fde2e2;
}

.result-box h3 {
  margin: 0 0 16px 0;
  font-size: 18px;
}

.result-box.success h3 {
  color: #67c23a;
}

.result-box.error h3 {
  color: #f56c6c;
}

.result-info p {
  margin: 8px 0;
  color: #666;
  line-height: 1.6;
}

.result-info strong {
  color: #333;
}

.url-box {
  display: flex;
  gap: 8px;
  margin: 8px 0;
}

.url-input {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 14px;
  background: white;
  cursor: text;
}

.url-input:focus {
  outline: none;
  border-color: #00cc99;
}

.copy-btn {
  background: #00cc99;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.copy-btn:hover {
  background: #00b386;
}

.view-link {
  display: inline-block;
  margin-top: 12px;
  color: #00cc99;
  text-decoration: none;
  font-size: 14px;
  transition: color 0.2s;
}

.view-link:hover {
  color: #00b386;
  text-decoration: underline;
}
</style>
