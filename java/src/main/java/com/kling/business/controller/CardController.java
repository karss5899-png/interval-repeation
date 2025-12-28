package com.kling.business.controller;

import com.kling.business.converter.CardConverter;
import com.kling.business.dao.IBookRepository;
import com.kling.business.service.UserService;
import com.kling.business.pojo.dto.CardDTO;
import com.kling.business.pojo.po.CardPO;
import com.kling.business.dao.ICardService;
import com.kling.common.BizException;
import com.kling.common.context.UserContext;
import com.kling.common.pojo.PageResult;
import com.kling.common.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/cards")
@CrossOrigin(origins = "*")
public class CardController {

    @Autowired
    private ICardService cardService;

    @Autowired
    private CardConverter cardConverter;
    
    @Autowired
    private IBookRepository bookService;
    
    @Autowired
    private UserService userService;

    @GetMapping
    public Result<List<CardDTO>> getCards(@RequestParam Long bookId) {
        return Result.success(cardService.getCardsByBookId(bookId));
    }

    @GetMapping("/{id}")
    public Result<CardDTO> getCard(@PathVariable Long id) {
        return Result.success(cardConverter.toDto(cardService.getById(id)));
    }

    @PostMapping
    public Result<Boolean> addCard(@RequestBody CardDTO cardDTO) {
        return Result.success(cardService.addCardWithLabel(cardDTO));
    }

    @PutMapping
    public Result<Boolean> updateCard(@RequestBody CardDTO cardDTO) {
        CardPO card = cardConverter.toEntity(cardDTO);
        card.setUpdateTime(new Date());
        boolean updated = cardService.updateById(card);
        
        // 清除书籍列表缓存（因为卡片可能影响书籍的卡片数量）
        if (updated) {
            // bookService.clearBooksCache();
        }
        
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteCard(@PathVariable Long id) {
        boolean deleted = cardService.removeById(id);
        
        // 清除书籍列表缓存（因为卡片数量变化了）
        if (deleted) {
           // ((BookServiceImpl) bookService).clearBooksCache();
        }
        
        return Result.success(deleted);
    }
    
    /**
     * 分页查询所有卡片（管理员功能，支持搜索条件）
     */
    @GetMapping("/page")
    public Result<PageResult<CardDTO>> getCardsPage(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        // 检查是否是管理员
        Long userId = UserContext.getUserId();
        if (userId == null || !userService.isAdmin(userId)) {
            throw new BizException("无权限访问");
        }
        return Result.success(cardService.getCardsPage(keyword, current, size));
    }
}
