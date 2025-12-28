package com.kling.business.dao.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.kling.business.converter.BookConverter;
import com.kling.business.converter.CardConverter;
import com.kling.business.dao.IBookRepository;
import com.kling.business.dao.ICardService;
import com.kling.business.dao.ISyncService;
import com.kling.business.dao.mapper.CardLabelMapper;
import com.kling.business.pojo.dto.*;
import com.kling.business.pojo.po.BookPO;
import com.kling.business.pojo.po.CardLabelPO;
import com.kling.business.pojo.po.CardPO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SyncServiceImpl implements ISyncService {

    @Autowired
    private IBookRepository bookService;

    @Autowired
    private ICardService cardService;

    @Autowired
    private CardLabelMapper cardLabelMapper;

    @Autowired
    private BookConverter bookConverter;

    @Autowired
    private CardConverter cardConverter;

    @Override
    @Transactional
    public SyncResponseDTO sync(SyncRequestDTO request) {
        SyncResponseDTO response = new SyncResponseDTO();
        Date now = new Date();
        response.setSyncTime(DateUtil.formatDateTime(now));

        // 1. Process Client Changes (Push)
        response.setBookMapping(processBooks(request.getBooks()));
        response.setCardMapping(processCards(request.getCards()));

        // 2. Fetch Server Changes (Pull)
        Date lastSync = null;
        if (StrUtil.isNotBlank(request.getLastSyncTime())) {
            try {
                lastSync = DateUtil.parseDateTime(request.getLastSyncTime());
            } catch (Exception ignored) {
            }
        }

        if (lastSync != null) {
            List<BookPO> serverBooks = bookService.list(new LambdaQueryWrapper<BookPO>()
                    .ge(BookPO::getUpdateTime, lastSync));
            response.setServerBooks(serverBooks);

            List<CardPO> serverCards = cardService.list(new LambdaQueryWrapper<CardPO>()
                    .ge(CardPO::getUpdateTime, lastSync));
            response.setServerCards(serverCards);
        } else {
            // First sync, return all active
            response.setServerBooks(bookService.list());
            response.setServerCards(cardService.list());
        }

        return response;
    }

    private Map<Long, Long> processBooks(List<SyncItemDTO<BookDTO>> items) {
        Map<Long, Long> mapping = new HashMap<>();
        if (items == null) return mapping;

        for (SyncItemDTO<BookDTO> item : items) {
            if (item.getStatus() == 2) { // Deleted
                if (item.getServerId() != null) {
                    // bookService.deleteBookCascade(item.getServerId());
                }
                continue;
            }

            BookPO book = bookConverter.toEntity(item.getData());
            if (item.getServerId() == null) {
                // New Item
                book.setCreateTime(new Date());
                book.setUpdateTime(new Date());
                bookService.save(book);

                // Create associated Label
                createBookLabel(book);

                mapping.put(item.getLocalId(), book.getId());
            } else {
                // Update
                book.setId(item.getServerId());
                book.setUpdateTime(new Date());
                bookService.updateById(book);

                // Update Label name if needed
                updateBookLabel(book);
            }
        }
        return mapping;
    }

    private void createBookLabel(BookPO book) {
        CardLabelPO label = new CardLabelPO();
        label.setLabelName(book.getBookName());
        label.setUniqueId(book.getId());
        label.setLabelType(1);
        label.setCreateTime(new Date());
        label.setUpdateTime(new Date());
        cardLabelMapper.insert(label);
    }

    private void updateBookLabel(BookPO book) {
        CardLabelPO label = cardLabelMapper.selectOne(new LambdaQueryWrapper<CardLabelPO>()
                .eq(CardLabelPO::getUniqueId, book.getId())
                .eq(CardLabelPO::getLabelType, 1));
        if (label != null) {
            label.setLabelName(book.getBookName());
            label.setUpdateTime(new Date());
            cardLabelMapper.updateById(label);
        }
    }

    private Map<Long, Long> processCards(List<SyncItemDTO<CardDTO>> items) {
        Map<Long, Long> mapping = new HashMap<>();
        if (items == null) return mapping;

        for (SyncItemDTO<CardDTO> item : items) {
            if (item.getStatus() == 2) { // Deleted
                if (item.getServerId() != null) {
                    cardService.removeById(item.getServerId());
                }
                continue;
            }

            CardDTO dto = item.getData();
            CardPO card = cardConverter.toEntity(dto);

            if (dto.getBookId() != null) {
                // Try to find label for this book
                CardLabelPO label = cardLabelMapper.selectOne(new LambdaQueryWrapper<CardLabelPO>()
                        .eq(CardLabelPO::getUniqueId, dto.getBookId())
                        .eq(CardLabelPO::getLabelType, 1));
                if (label != null) {
                    card.setCardLabels(label.getId().toString());
                }
            }

            if (item.getServerId() == null) {
                // New
                card.setCardType(1);
                card.setCreateTime(new Date());
                card.setUpdateTime(new Date());
                cardService.save(card);
                mapping.put(item.getLocalId(), card.getId());
            } else {
                // Update
                card.setId(item.getServerId());
                card.setUpdateTime(new Date());
                cardService.updateById(card);
            }
        }
        return mapping;
    }
}
