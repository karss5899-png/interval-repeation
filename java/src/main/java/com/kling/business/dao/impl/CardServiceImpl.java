package com.kling.business.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kling.business.converter.CardConverter;
import com.kling.business.dao.IBookRepository;
import com.kling.business.dao.ICardService;
import com.kling.business.dao.mapper.CardLabelMapper;
import com.kling.business.dao.mapper.CardMapper;
import com.kling.business.pojo.dto.CardDTO;
import com.kling.business.pojo.po.BookPO;
import com.kling.business.pojo.po.CardLabelPO;
import com.kling.business.pojo.po.CardPO;
import com.kling.common.pojo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class CardServiceImpl extends ServiceImpl<CardMapper, CardPO> implements ICardService {

    @Autowired
    private CardLabelMapper cardLabelMapper;

    @Autowired
    private IBookRepository bookService;

    @Autowired
    private CardConverter cardConverter;

    @Override
    @Transactional(readOnly = true)
    public List<CardDTO> getCardsByBookId(Long bookId) {
        CardLabelPO label = cardLabelMapper.selectOne(new LambdaQueryWrapper<CardLabelPO>()
                .eq(CardLabelPO::getUniqueId, bookId)
                .eq(CardLabelPO::getLabelType, 1));

        if (label == null) {
            return new ArrayList<>();
        }

        // 查询 cardLabels 包含 labelId 的卡片
        List<CardPO> cards = list(new LambdaQueryWrapper<CardPO>()
                .like(CardPO::getCardLabels, label.getId().toString())
                .orderByAsc(CardPO::getCreateTime));

        return cardConverter.toDtoList(cards);
    }

    @Override
    @Transactional
    public Boolean addCardWithLabel(CardDTO cardDTO) {
        if (cardDTO.getBookId() == null) {
            throw new RuntimeException("Book ID is required");
        }
        Long bookId = cardDTO.getBookId();

        // 1. 找到书对应的 Label
        CardLabelPO label = cardLabelMapper.selectOne(new LambdaQueryWrapper<CardLabelPO>()
                .eq(CardLabelPO::getUniqueId, bookId)
                .eq(CardLabelPO::getLabelType, 1));

        if (label == null) {
            // 尝试修复：检查书籍是否存在，如果存在则创建对应的 Label
            BookPO book = bookService.getById(bookId);
            if (book != null) {
                label = new CardLabelPO();
                label.setLabelName(book.getBookName());
                label.setUniqueId(book.getId());
                label.setLabelType(1);
                label.setCreateTime(new Date());
                label.setUpdateTime(new Date());
                cardLabelMapper.insert(label);
            } else {
                throw new RuntimeException("Book not found");
            }
        }

        CardPO card = cardConverter.toEntity(cardDTO);
        card.setCardType(1);
        card.setCardLabels(label.getId().toString());
        card.setCreateTime(new Date());
        card.setUpdateTime(new Date());

        boolean saved = save(card);

        // 清除书籍列表缓存（因为卡片数量变化了）
        if (saved) {
           // bookService.clearBooksCache();
        }

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<CardDTO> getCardsPage(String keyword, Long current, Long size) {
        // 计算偏移量
        Long offset = (current - 1) * size;

        // 查询总数
        Long total = baseMapper.countCardsWithCondition(keyword);

        // 查询分页数据
        List<CardDTO> records = baseMapper.getCardsPage(keyword, offset, size);

        return new PageResult<>(records, total, current, size);
    }
}
