package com.kling.business.pojo.dto;

import lombok.Data;

@Data
public class SyncItemDTO<T> {
    private Long localId; // UniApp SQLite ID
    private Long serverId; // Java DB ID
    private T data;
    private Integer status; // 0: synced, 1: new/modified, 2: deleted
    private String updateTime;
}
