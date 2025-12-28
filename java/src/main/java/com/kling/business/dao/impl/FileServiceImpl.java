package com.kling.business.dao.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kling.business.dao.IFileService;
import com.kling.common.BizException;
import com.kling.business.dao.mapper.FileMapper;
import com.kling.business.pojo.po.FilePO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class FileServiceImpl extends ServiceImpl<FileMapper, FilePO> implements IFileService {

    @Value("${file.upload.path:./uploads/}")
    private String uploadPath;

    @Value("${file.access.url:http://localhost:8080/uploads/}")
    private String accessUrl;

    @Override
    @Transactional
    public FilePO upload(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BizException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String suffix = FileUtil.getSuffix(originalFilename);
        String fileName = IdUtil.simpleUUID() + "." + suffix;
        String datePath = DateUtil.format(new Date(), "yyyy/MM/dd");
        
        // 确保目录存在
        String finalPath = uploadPath + datePath + "/";
        FileUtil.mkdir(finalPath);
        
        File dest = new File(finalPath + fileName);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BizException("文件上传失败");
        }

        FilePO filePO = new FilePO();
        filePO.setOriginalName(originalFilename);
        filePO.setFilePath(dest.getAbsolutePath());
        filePO.setFileType(suffix);
        filePO.setFileSize(file.getSize());
        filePO.setUrl(accessUrl + datePath + "/" + fileName);
        filePO.setCreateTime(new Date());
        filePO.setUpdateTime(new Date());

        this.save(filePO);
        return filePO;
    }

    @Override
    public List<FilePO> getAllFiles() {
        return this.list();
    }
}
