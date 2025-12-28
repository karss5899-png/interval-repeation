package com.kling.business.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.kling.business.dao.IBookRepository;
import com.kling.business.dao.mapper.CardLabelMapper;
import com.kling.business.dao.mapper.UserBookMapper;
import com.kling.business.pojo.dto.BookDTO;
import com.kling.business.pojo.po.BookPO;
import com.kling.business.pojo.po.CardLabelPO;
import com.kling.business.pojo.po.UserBookPO;
import com.kling.common.pojo.PageResult;
import com.kling.common.utils.LRUCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Repository
public class BookService {

    @Autowired
    private CardLabelMapper cardLabelMapper;

    @Autowired
    private UserBookMapper userBookMapper;

    @Autowired
    private IBookRepository bookRepository;

    // LRU 缓存，按用户维度缓存书籍列表
    private static final LRUCache<String, List<BookDTO>> BOOKS_CACHE = new LRUCache<>(1000);

    // 缓存键常量
    private static final String CACHE_KEY_BOOKS = "books_with_card_count";

    public Boolean add(BookPO book) {
        return bookRepository.save(book);
    }

    public Boolean addBatch(List<BookPO> book) {
        return bookRepository.saveBatch(book);
    }

    @Transactional(readOnly = true)
    public List<BookDTO> getBooksWithCardCount(Long userId) {
        // 先从缓存获取
        String cacheKey = CACHE_KEY_BOOKS + "_" + userId;
        List<BookDTO> cached = BOOKS_CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        // 缓存未命中，从数据库查询
        List<BookDTO> books = bookRepository.getBooksWithCardCount(userId);

        // 存入缓存
        BOOKS_CACHE.put(cacheKey, books);

        return books;
    }


    @Transactional(readOnly = true)
    public List<BookDTO> getAllBooksWithCardCount() {
        // 获取所有书籍，不按用户过滤
        return bookRepository.getAllBooksWithCardCount();
    }


    @Transactional(readOnly = true)
    public PageResult<BookDTO> getBooksWithCardCountPage(String keyword, Long current, Long size) {
        // 计算偏移量
        Long offset = (current - 1) * size;

        // 查询总数
        Long total = bookRepository.countBooksWithCondition(keyword);

        // 查询分页数据
        List<BookDTO> records = bookRepository.getBooksWithCardCountPage(keyword, offset, size);

        return new PageResult<>(records, total, current, size);
    }


    @Transactional
    public void deleteBookCascade(Long id) {
        // 1. 删除用户-书籍关联
        userBookMapper.delete(new LambdaQueryWrapper<UserBookPO>().eq(UserBookPO::getBookId, id));

        // 2. 最后删除书籍
        boolean b = bookRepository.removeById(id);
        if (!b) {
            throw new RuntimeException("删除书籍失败！");
        }
        // 3. 清除缓存
        clearBooksCache();
    }


    @Transactional
    public Boolean addBookWithLabel(BookPO book, Long userId) {
        boolean saved = bookRepository.save(book);
        if (saved) {
            // 创建书对应的标签
            CardLabelPO label = new CardLabelPO();
            label.setLabelName(book.getBookName());
            label.setUniqueId(book.getId());
            label.setLabelType(1); // 1: 书籍
            label.setCreateTime(new Date());
            label.setUpdateTime(new Date());
            cardLabelMapper.insert(label);

            // 关联用户与书籍
            if (userId != null) {
                UserBookPO userBook = new UserBookPO();
                userBook.setUserId(userId);
                userBook.setBookId(book.getId());
                userBook.setCreateTime(new Date());
                userBook.setUpdateTime(new Date());
                userBookMapper.insert(userBook);
            }

            // 清除缓存
            clearBooksCache();
        }
        return saved;
    }


    @Transactional
    public Boolean updateBookWithLabel(BookPO book) {
        boolean updated = bookRepository.updateById(book);
        if (updated) {
            CardLabelPO label = cardLabelMapper.selectOne(new LambdaQueryWrapper<CardLabelPO>()
                    .eq(CardLabelPO::getUniqueId, book.getId())
                    .eq(CardLabelPO::getLabelType, 1));
            if (label != null) {
                label.setLabelName(book.getBookName());
                label.setUpdateTime(new Date());
                cardLabelMapper.updateById(label);
            }

            // 清除缓存
            clearBooksCache();
        }
        return updated;
    }


    @Transactional
    public Boolean selectBook(Long bookId, Long userId) {
        // 检查是否已经关联
        UserBookPO existing = userBookMapper.selectOne(new LambdaQueryWrapper<UserBookPO>()
                .eq(UserBookPO::getUserId, userId)
                .eq(UserBookPO::getBookId, bookId));

        if (existing != null) {
            // 已经关联，返回成功
            return true;
        }

        // 创建关联
        UserBookPO userBook = new UserBookPO();
        userBook.setUserId(userId);
        userBook.setBookId(bookId);
        userBook.setCreateTime(new Date());
        userBook.setUpdateTime(new Date());

        boolean inserted = userBookMapper.insert(userBook) > 0;

        // 清除缓存
        if (inserted) {
            clearBooksCache();
        }

        return inserted;
    }


    @Transactional
    public Boolean removeBookFromUser(Long bookId, Long userId) {
        // 只删除当前用户和书籍的关联关系，不删除书籍本身
        int deleted = userBookMapper.delete(new LambdaQueryWrapper<UserBookPO>()
                .eq(UserBookPO::getUserId, userId)
                .eq(UserBookPO::getBookId, bookId));

        // 清除缓存
        if (deleted > 0) {
            clearBooksCache();
        }

        return deleted > 0;
    }

    /**
     * 清除书籍列表缓存
     * 公开方法，供其他 Service 调用（如 CardService）
     */
    public void clearBooksCache() {
        BOOKS_CACHE.clear();
    }
}
