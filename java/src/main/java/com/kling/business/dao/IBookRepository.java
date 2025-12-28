package com.kling.business.dao;

import com.baomidou.mybatisplus.extension.service.IService;
import com.kling.business.pojo.dto.BookDTO;
import com.kling.business.pojo.po.BookPO;
import com.kling.common.pojo.PageResult;

import java.util.List;

public interface IBookRepository extends IService<BookPO> {
    /**
     * 优化查询：一次性获取所有书籍及其卡片数量
     * 使用 LEFT JOIN 和子查询来避免 N+1 查询问题
     */
    List<BookDTO> getBooksWithCardCount(Long userId);

    /**
     * 获取所有书籍（不按用户过滤），用于选择书籍功能
     */
    List<BookDTO> getAllBooksWithCardCount();

    /**
     * 分页查询所有书籍（管理员功能，支持搜索条件）
     */
    List<BookDTO> getBooksWithCardCountPage(String keyword, Long offset, Long size);

    /**
     * 统计符合条件的书籍总数（用于分页）
     */
    Long countBooksWithCondition(String keyword);
}
