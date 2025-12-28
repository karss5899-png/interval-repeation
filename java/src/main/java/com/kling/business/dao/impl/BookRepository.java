package com.kling.business.dao.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kling.business.dao.IBookRepository;
import com.kling.business.dao.mapper.BookMapper;
import com.kling.business.pojo.dto.BookDTO;
import com.kling.business.pojo.po.BookPO;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class BookRepository extends ServiceImpl<BookMapper, BookPO> implements IBookRepository {
    /**
     * 优化查询：一次性获取所有书籍及其卡片数量
     * 使用 LEFT JOIN 和子查询来避免 N+1 查询问题
     */
   public List<BookDTO> getBooksWithCardCount(Long userId){
       return this.baseMapper.getBooksWithCardCount(userId);
    };

    /**
     * 获取所有书籍（不按用户过滤），用于选择书籍功能
     */
    public  List<BookDTO> getAllBooksWithCardCount(){
        return this.baseMapper.getAllBooksWithCardCount();
    };

    /**
     * 分页查询所有书籍（管理员功能，支持搜索条件）
     */
    public   List<BookDTO> getBooksWithCardCountPage(String keyword, Long offset, Long size){
        return this.baseMapper.getBooksWithCardCountPage(keyword, offset, size);
    };

    /**
     * 统计符合条件的书籍总数（用于分页）
     */
    public  Long countBooksWithCondition(String keyword){
        return this.baseMapper.countBooksWithCondition(keyword);
    };
}
