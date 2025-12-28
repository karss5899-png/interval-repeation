package com.kling.business.controller;

import com.kling.business.converter.BookConverter;
import com.kling.business.pojo.dto.BookDTO;
import com.kling.business.pojo.po.BookPO;
import com.kling.business.service.BookService;
import com.kling.business.service.UserService;
import com.kling.common.BizException;
import com.kling.common.context.UserContext;
import com.kling.common.pojo.PageResult;
import com.kling.common.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookConverter bookConverter;

    @Autowired
    private UserService userService;

    @GetMapping
    public Result<List<BookDTO>> getBooks() {
        Long userId = UserContext.getUserId();
        return Result.success(bookService.getBooksWithCardCount(userId));
    }

    @PostMapping
    public Result<Boolean> addBook(@RequestBody BookDTO bookDTO) {
        BookPO book = bookConverter.toEntity(bookDTO);
        book.setCreateTime(new Date());
        book.setUpdateTime(new Date());
        Long userId = UserContext.getUserId();
        return Result.success(bookService.addBookWithLabel(book, userId));
    }

    @PutMapping
    public Result<Boolean> updateBook(@RequestBody BookDTO bookDTO) {
        BookPO book = bookConverter.toEntity(bookDTO);
        book.setUpdateTime(new Date());
        return Result.success(bookService.updateBookWithLabel(book));
    }

    /**
     * 删除书籍（管理员功能，真正删除书籍本身）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteBook(@PathVariable Long id) {
        // 检查是否是管理员
        Long userId = UserContext.getUserId();
        if (userId == null || !userService.isAdmin(userId)) {
            throw new BizException("无权限访问");
        }
        // 真正删除书籍本身
        bookService.deleteBookCascade(id);
        return Result.success();
    }

    /**
     * 从用户书架中移除书籍（只删除关联关系，不删除书籍本身）
     */
    @DeleteMapping("/{id}/remove")
    public Result<Void> removeBookFromUser(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        bookService.removeBookFromUser(id, userId);
        return Result.success();
    }

    /**
     * 获取所有书籍（不按用户过滤），用于选择书籍功能
     */
    @GetMapping("/all")
    public Result<List<BookDTO>> getAllBooks() {
        return Result.success(bookService.getAllBooksWithCardCount());
    }

    /**
     * 分页查询所有书籍（管理员功能，支持搜索条件）
     */
    @GetMapping("/page")
    public Result<PageResult<BookDTO>> getBooksPage(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        // 检查是否是管理员
        Long userId = UserContext.getUserId();
        if (userId == null || !userService.isAdmin(userId)) {
            throw new BizException("无权限访问");
        }
        return Result.success(bookService.getBooksWithCardCountPage(keyword, current, size));
    }

    /**
     * 用户选择书籍，添加到关联表
     */
    @PostMapping("/select/{bookId}")
    public Result<Boolean> selectBook(@PathVariable Long bookId) {
        Long userId = UserContext.getUserId();
        return Result.success(bookService.selectBook(bookId, userId));
    }
}
