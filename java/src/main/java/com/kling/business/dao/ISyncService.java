package com.kling.business.dao;

import com.kling.business.pojo.dto.SyncRequestDTO;
import com.kling.business.pojo.dto.SyncResponseDTO;

public interface ISyncService {
    SyncResponseDTO sync(SyncRequestDTO request);
}
