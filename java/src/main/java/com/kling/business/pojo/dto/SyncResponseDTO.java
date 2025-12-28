package com.kling.business.pojo.dto;

import com.kling.business.pojo.po.BookPO;
import com.kling.business.pojo.po.CardPO;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class SyncResponseDTO {
    private String syncTime;
    
    // Map localId -> serverId for newly created items
    private Map<Long, Long> bookMapping;
    private Map<Long, Long> cardMapping;
    
    // Changes from server to client
    private List<BookPO> serverBooks;
    private List<CardPO> serverCards;
}
