<template>
  <div class="file-test-container">
    <el-card class="box-card">
      <div slot="header" class="clearfix">
        <span>文件上传测试</span>
      </div>
      
      <el-upload
        class="upload-demo"
        drag
        action="#"
        :http-request="handleUpload"
        :show-file-list="true"
        :on-success="handleSuccess"
        :on-error="handleError"
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <div class="el-upload__tip" slot="tip">支持任意文件上传</div>
      </el-upload>

      <div v-if="uploadedFile" class="result-box">
        <h3>上传成功</h3>
        <p>文件名: {{ uploadedFile.originalName }}</p>
        <p>文件URL: <a :href="uploadedFile.url" target="_blank">{{ uploadedFile.url }}</a></p>
        <p>文件大小: {{ formatSize(uploadedFile.fileSize) }}</p>
      </div>
    </el-card>
  </div>
</template>

<script>
import FileService from '@/services/FileService';

export default {
  name: 'FileTest',
  data() {
    return {
      uploadedFile: null
    };
  },
  methods: {
    async handleUpload(option) {
      try {
        const res = await FileService.upload(option.file);
        this.uploadedFile = res;
        option.onSuccess(res);
      } catch (e) {
        option.onError(e);
      }
    },
    handleSuccess(response, file, fileList) {
      this.$message.success('上传成功');
    },
    handleError(err, file, fileList) {
      this.$message.error('上传失败: ' + (err?.message || '未知错误'));
    },
    formatSize(limit) {
      var size = "";
      if (limit < 0.1 * 1024) { //小于0.1KB，则转化成B
        size = limit.toFixed(2) + "B"
      } else if (limit < 0.1 * 1024 * 1024) { //小于0.1MB，则转化成KB
        size = (limit / 1024).toFixed(2) + "KB"
      } else if (limit < 0.1 * 1024 * 1024 * 1024) { //小于0.1GB，则转化成MB
        size = (limit / (1024 * 1024)).toFixed(2) + "MB"
      } else { //其他转化成GB
        size = (limit / (1024 * 1024 * 1024)).toFixed(2) + "GB"
      }

      var sizeStr = size + ""; //转成字符串
      var index = sizeStr.indexOf("."); //获取小数点处的索引
      var dou = sizeStr.substr(index + 1, 2) //获取小数点后两位的值
      if (dou == "00") { //判断后两位是否为00，如果是则删除00
        return sizeStr.substring(0, index) + sizeStr.substr(index + 3, 2)
      }
      return size;
    }
  }
};
</script>

<style scoped>
.file-test-container {
  padding: 20px;
}
.result-box {
  margin-top: 20px;
  padding: 10px;
  background-color: #f0f9eb;
  border: 1px solid #e1f3d8;
  border-radius: 4px;
}
</style>

