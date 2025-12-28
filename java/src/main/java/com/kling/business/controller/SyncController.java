package com.kling.business.controller;

import com.kling.common.pojo.Result;
import com.kling.business.pojo.dto.SyncRequestDTO;
import com.kling.business.pojo.dto.SyncResponseDTO;
import com.kling.business.dao.ISyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sync")
@CrossOrigin(origins = "*")
public class SyncController {

    @Autowired
    private ISyncService syncService;

    @PostMapping
    public Result<SyncResponseDTO> sync(@RequestBody SyncRequestDTO request) {
        return Result.success(syncService.sync(request));
    }
}
