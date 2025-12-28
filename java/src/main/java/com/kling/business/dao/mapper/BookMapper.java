package com.kling.business.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kling.business.pojo.dto.BookDTO;
import com.kling.business.pojo.po.BookPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BookMapper extends BaseMapper<BookPO> {
    
    /**
     * 优化查询：一次性获取所有书籍及其卡片数量
     * 使用 LEFT JOIN 和子查询来避免 N+1 查询问题
     */
    @Select("SELECT " +
            "b.id, " +
            "b.book_name as bookName, " +
            "b.book_description as bookDescription, " +
            "b.book_author as bookAuthor, " +
            "b.create_time as createTime, " +
            "b.update_time as updateTime, " +
            "COALESCE(COUNT(DISTINCT c.id), 0) as cardCount " +
            "FROM book b " +
            "JOIN user_book ub ON ub.book_id = b.id " +
            "LEFT JOIN card_label cl ON cl.unique_id = b.id AND cl.label_type = 1 " +
            "LEFT JOIN card c ON FIND_IN_SET(cl.id, c.card_labels) > 0 " +
            "WHERE ub.user_id = #{userId} " +
            "GROUP BY b.id, b.book_name, b.book_description, b.book_author, b.create_time, b.update_time " +
            "ORDER BY b.create_time DESC")
    List<BookDTO> getBooksWithCardCount(Long userId);
    
    /**
     * 获取所有书籍（不按用户过滤），用于选择书籍功能
     */
    @Select("SELECT " +
            "b.id, " +
            "b.book_name as bookName, " +
            "b.book_description as bookDescription, " +
            "b.book_author as bookAuthor, " +
            "b.create_time as createTime, " +
            "b.update_time as updateTime, " +
            "COALESCE(COUNT(DISTINCT c.id), 0) as cardCount " +
            "FROM book b " +
            "LEFT JOIN card_label cl ON cl.unique_id = b.id AND cl.label_type = 1 " +
            "LEFT JOIN card c ON FIND_IN_SET(cl.id, c.card_labels) > 0 " +
            "WHERE b.is_deleted = 0 " +
            "GROUP BY b.id, b.book_name, b.book_description, b.book_author, b.create_time, b.update_time " +
            "ORDER BY b.create_time DESC")
    List<BookDTO> getAllBooksWithCardCount();
    
    /**
     * 分页查询所有书籍（管理员功能，支持搜索条件）
     */
    @Select("<script>" +
            "SELECT " +
            "b.id, " +
            "b.book_name as bookName, " +
            "b.book_description as bookDescription, " +
            "b.book_author as bookAuthor, " +
            "b.create_time as createTime, " +
            "b.update_time as updateTime, " +
            "COALESCE(COUNT(DISTINCT c.id), 0) as cardCount " +
            "FROM book b " +
            "LEFT JOIN card_label cl ON cl.unique_id = b.id AND cl.label_type = 1 " +
            "LEFT JOIN card c ON FIND_IN_SET(cl.id, c.card_labels) > 0 " +
            "WHERE b.is_deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (b.book_name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.book_description LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.book_author LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "GROUP BY b.id, b.book_name, b.book_description, b.book_author, b.create_time, b.update_time " +
            "ORDER BY b.create_time DESC " +
            "LIMIT #{offset}, #{size}" +
            "</script>")
    List<BookDTO> getBooksWithCardCountPage(@Param("keyword") String keyword, @Param("offset") Long offset, @Param("size") Long size);
    
    /**
     * 统计符合条件的书籍总数（用于分页）
     */
    @Select("<script>" +
            "SELECT COUNT(DISTINCT b.id) " +
            "FROM book b " +
            "WHERE b.is_deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (b.book_name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.book_description LIKE CONCAT('%', #{keyword}, '%') " +
            "OR b.book_author LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "</script>")
    Long countBooksWithCondition(@Param("keyword") String keyword);
}
