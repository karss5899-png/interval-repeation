package com.kling.business.dao;

import com.baomidou.mybatisplus.extension.service.IService;
import com.kling.business.pojo.dto.CardDTO;
import com.kling.business.pojo.po.CardPO;
import com.kling.common.pojo.PageResult;

import java.util.List;

public interface ICardService extends IService<CardPO> {
    /**
     * 根据书籍ID获取卡片列表
     */
    List<CardDTO> getCardsByBookId(Long bookId);
    
    /**
     * 添加卡片（自动处理 Label 关联）
     */
    Boolean addCardWithLabel(CardDTO cardDTO);
    
    /**
     * 分页查询所有卡片（管理员功能，支持搜索条件）
     */
    PageResult<CardDTO> getCardsPage(String keyword, Long current, Long size);
}
