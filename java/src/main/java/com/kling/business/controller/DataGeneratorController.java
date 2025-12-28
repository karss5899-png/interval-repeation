package com.kling.business.controller;

import com.kling.business.dao.ICardService;
import com.kling.business.dao.IUserRepository;
import com.kling.business.pojo.po.BookPO;
import com.kling.business.pojo.po.CardPO;
import com.kling.business.pojo.po.UserPO;
import com.kling.business.service.BookService;
import com.kling.common.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据生成器Controller
 * 提供API接口用于生成随机测试数据
 */
@RestController
@RequestMapping("/api/data-generator")
@CrossOrigin(origins = "*")
public class DataGeneratorController {

    @Autowired
    private BookService bookService;
    @Autowired
    private ICardService cardService;
    @Autowired
    private IUserRepository userRepository;

    private final RandomDataGenerator generator = new RandomDataGenerator();

    /**
     * 生成单个BookPO对象
     */
    @GetMapping("/book/single")
    public Result<BookPO> generateSingleBook() {
        BookPO book = generator.generateBookPO();
        bookService.add(book);
        return Result.success(book);
    }

    /**
     * 批量生成BookPO对象
     *
     * @param count 生成数量（最大1000000）
     */
    @GetMapping("/book/batch")
    public Result<Map<String, Object>> generateBooks(@RequestParam(defaultValue = "100") int count) {
        if (count < 1) {
            count = 1;
        }
        if (count > 1000000) {
            count = 1000000;
        }

        long startTime = System.currentTimeMillis();
        List<BookPO> books = generator.generateBookPOs(count);
        bookService.addBatch(books);
        long endTime = System.currentTimeMillis();

        Map<String, Object> result = new HashMap<>();
        result.put("count", books.size());
        result.put("timeCost", endTime - startTime);
        result.put("data", books);

        return Result.success(result);
    }

    /**
     * 生成单个UserPO对象
     */
    @GetMapping("/user/single")
    public Result<UserPO> generateSingleUser() {
        UserPO user = generator.generateUserPO();
        userRepository.save(user);
        return Result.success(user);
    }

    /**
     * 批量生成UserPO对象
     *
     * @param count 生成数量（最大1000000）
     */
    @GetMapping("/user/batch")
    public Result<Map<String, Object>> generateUsers(@RequestParam(defaultValue = "100") int count) {
        if (count < 1) {
            count = 1;
        }
        if (count > 1000000) {
            count = 1000000;
        }

        long startTime = System.currentTimeMillis();
        List<UserPO> users = generator.generateUserPOs(count);
        userRepository.saveBatch(users);
        long endTime = System.currentTimeMillis();

        Map<String, Object> result = new HashMap<>();
        result.put("count", users.size());
        result.put("timeCost", endTime - startTime);
        result.put("data", users);

        return Result.success(result);
    }

    /**
     * 生成单个CardPO对象
     */
    @GetMapping("/card/single")
    public Result<CardPO> generateSingleCard() {
        CardPO card = generator.generateCardPO();
        cardService.save(card);
        return Result.success(card);
    }

    /**
     * 批量生成CardPO对象
     *
     * @param count 生成数量（最大1000000）
     */
    @GetMapping("/card/batch")
    public Result<Map<String, Object>> generateCards(@RequestParam(defaultValue = "100") int count) {
        if (count < 1) {
            count = 1;
        }
        if (count > 1000000) {
            count = 1000000;
        }

        long startTime = System.currentTimeMillis();
        List<CardPO> cards = generator.generateCardPOs(count);
        cardService.saveBatch(cards);
        long endTime = System.currentTimeMillis();

        Map<String, Object> result = new HashMap<>();
        result.put("count", cards.size());
        result.put("timeCost", endTime - startTime);
        result.put("data", cards);

        return Result.success(result);
    }

    /**
     * 获取生成器统计信息
     */
    @GetMapping("/statistics")
    public Result<Map<String, Integer>> getStatistics() {
        return Result.success(generator.getStatistics());
    }

    /**
     * 重置生成器状态
     */
    @PostMapping("/reset")
    public Result<String> reset() {
        generator.reset();
        return Result.success("生成器状态已重置");
    }
}

