package com.kling.business.controller;

import com.kling.business.dao.IFileService;
import com.kling.business.service.UserService;
import com.kling.common.BizException;
import com.kling.common.context.UserContext;
import com.kling.common.pojo.Result;
import com.kling.business.pojo.po.FilePO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/file")
@CrossOrigin(origins = "*")
public class FileController {

    @Autowired
    private IFileService fileService;

    @Autowired
    private UserService userService;

    @Value("${file.upload.path:./uploads/}")
    private String uploadPath;

    @Value("${file.access.url:http://localhost:8080/uploads/}")
    private String accessUrl;

    @PostMapping("/upload")
    public Result<FilePO> upload(@RequestParam("file") MultipartFile file) {
        // 检查是否是管理员
        Long userId = UserContext.getUserId();
        if (userId == null || !userService.isAdmin(userId)) {
            throw new BizException("无权限访问，仅管理员可以上传文件");
        }
        return Result.success(fileService.upload(file));
    }

    /**
     * 获取所有已上传的文件列表
     */
    @GetMapping("/list")
    public Result<List<FilePO>> getFileList() {
        // 检查是否是管理员
        Long userId = UserContext.getUserId();
        if (userId == null || !userService.isAdmin(userId)) {
            throw new BizException("无权限访问");
        }
        return Result.success(fileService.getAllFiles());
    }

    /**
     * 浏览文件系统中的文件夹和文件
     */
    @GetMapping("/browse")
    public Result<Map<String, Object>> browseFiles(
            @RequestParam(required = false, defaultValue = "") String path) {
        // 检查是否是管理员
        Long userId = UserContext.getUserId();
        if (userId == null || !userService.isAdmin(userId)) {
            throw new BizException("无权限访问");
        }

        try {
            // 构建完整路径
            String fullPath = uploadPath;
            if (path != null && !path.isEmpty()) {
                // 防止路径遍历攻击
                if (path.contains("..") || path.contains("\\")) {
                    throw new BizException("非法路径");
                }
                fullPath = uploadPath + path.replace("/", File.separator);
            }

            File directory = new File(fullPath);
            if (!directory.exists() || !directory.isDirectory()) {
                throw new BizException("目录不存在");
            }

            // 确保路径在允许的范围内
            File uploadDir = new File(uploadPath).getCanonicalFile();
            File currentDir = directory.getCanonicalFile();
            if (!currentDir.getPath().startsWith(uploadDir.getPath())) {
                throw new BizException("访问路径超出允许范围");
            }

            List<Map<String, Object>> folders = new ArrayList<>();
            List<Map<String, Object>> files = new ArrayList<>();

            File[] fileList = directory.listFiles();
            if (fileList != null) {
                for (File file : fileList) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", file.getName());
                    item.put("path", getRelativePath(file));
                    
                    if (file.isDirectory()) {
                        item.put("type", "folder");
                        item.put("size", null);
                        folders.add(item);
                    } else {
                        item.put("type", "file");
                        item.put("size", file.length());
                        item.put("url", accessUrl + getRelativePath(file).replace(File.separator, "/"));
                        files.add(item);
                    }
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("currentPath", path == null ? "" : path);
            result.put("parentPath", getParentPath(path));
            result.put("folders", folders);
            result.put("files", files);

            return Result.success(result);
        } catch (Exception e) {
            throw new BizException("浏览文件失败: " + e.getMessage());
        }
    }

    /**
     * 获取相对路径
     */
    private String getRelativePath(File file) {
        try {
            File uploadDir = new File(uploadPath).getCanonicalFile();
            String relativePath = file.getCanonicalPath().substring(uploadDir.getCanonicalPath().length());
            return relativePath.startsWith(File.separator) ? relativePath.substring(1) : relativePath;
        } catch (Exception e) {
            return file.getName();
        }
    }

    /**
     * 获取父路径
     */
    private String getParentPath(String currentPath) {
        if (currentPath == null || currentPath.isEmpty()) {
            return null;
        }
        int lastIndex = currentPath.lastIndexOf("/");
        if (lastIndex == -1) {
            return "";
        }
        return currentPath.substring(0, lastIndex);
    }
}
