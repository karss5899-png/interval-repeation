package com.kling.business.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.kling.business.pojo.dto.CardDTO;
import com.kling.business.pojo.po.CardPO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CardMapper extends BaseMapper<CardPO> {
    
    /**
     * 分页查询所有卡片（管理员功能，支持搜索条件）
     */
    @Select("<script>" +
            "SELECT " +
            "c.id, " +
            "c.card_title as cardTitle, " +
            "c.card_content as cardContent, " +
            "c.card_type as cardType, " +
            "c.card_labels as cardLabels, " +
            "c.create_time as createTime, " +
            "c.update_time as updateTime, " +
            "b.id as bookId, " +
            "b.book_name as bookName " +
            "FROM card c " +
            "LEFT JOIN card_label cl ON FIND_IN_SET(cl.id, c.card_labels) > 0 " +
            "LEFT JOIN book b ON cl.unique_id = b.id AND cl.label_type = 1 " +
            "WHERE c.is_deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (c.card_title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR c.card_content LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "GROUP BY c.id, c.card_title, c.card_content, c.card_type, c.card_labels, c.create_time, c.update_time, b.id, b.book_name " +
            "ORDER BY c.create_time DESC " +
            "LIMIT #{offset}, #{size}" +
            "</script>")
    List<CardDTO> getCardsPage(@Param("keyword") String keyword, @Param("offset") Long offset, @Param("size") Long size);
    
    /**
     * 统计符合条件的卡片总数（用于分页）
     */
    @Select("<script>" +
            "SELECT COUNT(DISTINCT c.id) " +
            "FROM card c " +
            "WHERE c.is_deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (c.card_title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR c.card_content LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "</script>")
    Long countCardsWithCondition(@Param("keyword") String keyword);
}
