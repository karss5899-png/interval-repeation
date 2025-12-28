package com.kling.business.dao;

import com.baomidou.mybatisplus.extension.service.IService;
import com.kling.business.pojo.po.FilePO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IFileService extends IService<FilePO> {
    FilePO upload(MultipartFile file);
    
    /**
     * 获取所有文件列表
     */
    List<FilePO> getAllFiles();
}
