package com.kling.business.pojo.dto;

import lombok.Data;

import java.util.List;

@Data
public class SyncRequestDTO {
    private String lastSyncTime;
    private List<SyncItemDTO<BookDTO>> books;
    private List<SyncItemDTO<CardDTO>> cards;
}
