package com.kling.business.controller;

import com.kling.business.pojo.po.BookPO;
import com.kling.business.pojo.po.CardPO;
import com.kling.business.pojo.po.UserPO;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 随机数据生成器
 * 支持生成BookPO、CardPO、UserPO对象，确保百万条数据无重复
 */
public class RandomDataGenerator {

    // 用于确保唯一性的集合
    private final Set<String> generatedBookNames = ConcurrentHashMap.newKeySet();
    private final Set<String> generatedUsernames = ConcurrentHashMap.newKeySet();
    private final Set<String> generatedCardTitles = ConcurrentHashMap.newKeySet();
    
    // 计数器用于生成唯一标识
    private final AtomicLong bookCounter = new AtomicLong(0);
    private final AtomicLong userCounter = new AtomicLong(0);
    private final AtomicLong cardCounter = new AtomicLong(0);
    
    private final Random random = new Random();
    
    // 预定义的随机数据池
    private static final String[] BOOK_NAME_PREFIXES = {
        "深入理解", "精通", "实战", "从零开始学", "高级", "现代", "经典", 
        "权威指南", "完全手册", "核心原理", "最佳实践", "设计模式", 
        "算法导论", "数据结构", "系统设计", "微服务", "分布式", "云计算"
    };
    
    private static final String[] BOOK_SUBJECTS = {
        "Java", "Python", "JavaScript", "Go", "Rust", "C++", "C#", 
        "Spring", "Vue", "React", "Angular", "Docker", "Kubernetes",
        "MySQL", "Redis", "MongoDB", "Elasticsearch", "Kafka", "RabbitMQ",
        "Spring Boot", "MyBatis", "Hibernate", "JPA", "Netty", "Nginx"
    };
    
    private static final String[] AUTHOR_NAMES = {
        "张三", "李四", "王五", "赵六", "钱七", "孙八", "周九", "吴十",
        "郑一", "王二", "冯三", "陈四", "褚五", "卫六", "蒋七", "沈八",
        "韩九", "杨十", "朱一", "秦二", "尤三", "许四", "何五", "吕六",
        "施七", "张八", "孔九", "曹十", "严一", "华二", "金三", "魏四"
    };
    
    private static final String[] USERNAME_PREFIXES = {
        "user", "admin", "test", "demo", "guest", "member", "vip",
        "dev", "prod", "qa", "alpha", "beta", "gamma", "delta"
    };
    
    private static final String[] NICKNAME_ADJECTIVES = {
        "勇敢的", "聪明的", "优雅的", "强大的", "神秘的", "智慧的", 
        "快乐的", "自由的", "梦想的", "创新的", "激情的", "专注的"
    };
    
    private static final String[] NICKNAME_NOUNS = {
        "程序员", "开发者", "工程师", "架构师", "设计师", "分析师",
        "学习者", "探索者", "创造者", "思考者", "实践者", "梦想家"
    };
    
    private static final String[] CARD_TITLE_PREFIXES = {
        "第", "关于", "深入理解", "学习", "掌握", "实践", "探索",
        "分析", "总结", "回顾", "思考", "笔记", "要点", "重点"
    };
    
    private static final String[] CARD_CONTENT_TEMPLATES = {
        "这是一个重要的知识点，需要深入理解。",
        "在实际开发中，这个技巧非常有用。",
        "注意：这里有一个常见的陷阱。",
        "最佳实践：建议采用这种方式。",
        "原理说明：这个机制的工作原理是...",
        "示例代码：可以参考以下实现。",
        "注意事项：使用时要特别小心。",
        "扩展阅读：可以进一步了解相关内容。"
    };

    /**
     * 生成单个BookPO对象（确保唯一性）
     */
    public BookPO generateBookPO() {
        BookPO book = new BookPO();
        
        // 生成唯一的书名
        String bookName = generateUniqueBookName();
        book.setBookName(bookName);
        
        // 生成描述
        book.setBookDescription(generateBookDescription(bookName));
        
        // 生成作者
        book.setBookAuthor(generateRandomAuthor());
        
        // 设置BasePO字段
        Date now = new Date();
        book.setCreateTime(now);
        book.setUpdateTime(now);
        book.setCreateUser("system");
        book.setUpdateUser("system");
        book.setIsDeleted(0);
        
        return book;
    }

    /**
     * 生成单个UserPO对象（确保唯一性）
     */
    public UserPO generateUserPO() {
        UserPO user = new UserPO();
        
        // 生成唯一的用户名
        String username = generateUniqueUsername();
        user.setUsername(username);
        
        // 生成密码（使用固定密码或随机密码）
        user.setPassword(generatePassword());
        
        // 生成昵称
        user.setNickname(generateNickname());
        
        // 生成头像URL
        user.setAvatar(generateAvatarUrl());
        
        // 设置BasePO字段
        Date now = new Date();
        user.setCreateTime(now);
        user.setUpdateTime(now);
        user.setCreateUser("system");
        user.setUpdateUser("system");
        user.setIsDeleted(0);
        
        return user;
    }

    /**
     * 生成单个CardPO对象（确保唯一性）
     */
    public CardPO generateCardPO() {
        CardPO card = new CardPO();
        
        // 生成唯一的卡片标题
        String cardTitle = generateUniqueCardTitle();
        card.setCardTitle(cardTitle);
        
        // 生成卡片内容
        card.setCardContent(generateCardContent());
        
        // 生成卡片类型（默认1）
        card.setCardType(1);
        
        // 生成卡片标签（可选，格式：1,2,3）
        card.setCardLabels(generateCardLabels());
        
        // 设置BasePO字段
        Date now = new Date();
        card.setCreateTime(now);
        card.setUpdateTime(now);
        card.setCreateUser("system");
        card.setUpdateUser("system");
        card.setIsDeleted(0);
        
        return card;
    }

    /**
     * 批量生成BookPO对象
     * @param count 生成数量
     * @return BookPO列表
     */
    public List<BookPO> generateBookPOs(int count) {
        return Stream.generate(this::generateBookPO)
                .limit(count)
                .collect(Collectors.toList());
    }

    /**
     * 批量生成UserPO对象
     * @param count 生成数量
     * @return UserPO列表
     */
    public List<UserPO> generateUserPOs(int count) {
        return Stream.generate(this::generateUserPO)
                .limit(count)
                .collect(Collectors.toList());
    }

    /**
     * 批量生成CardPO对象
     * @param count 生成数量
     * @return CardPO列表
     */
    public List<CardPO> generateCardPOs(int count) {
        return Stream.generate(this::generateCardPO)
                .limit(count)
                .collect(Collectors.toList());
    }

    /**
     * 生成唯一的书名
     */
    private String generateUniqueBookName() {
        String bookName;
        int attempts = 0;
        do {
            String prefix = BOOK_NAME_PREFIXES[random.nextInt(BOOK_NAME_PREFIXES.length)];
            String subject = BOOK_SUBJECTS[random.nextInt(BOOK_SUBJECTS.length)];
            long counter = bookCounter.getAndIncrement();
            bookName = String.format("%s%s_%d", prefix, subject, counter);
            attempts++;
            // 防止无限循环（理论上不会发生，因为counter是递增的）
            if (attempts > 1000) {
                bookName = String.format("Book_%d_%d", System.currentTimeMillis(), counter);
                break;
            }
        } while (!generatedBookNames.add(bookName));
        
        return bookName;
    }

    /**
     * 生成书籍描述
     */
    private String generateBookDescription(String bookName) {
        return String.format("这是一本关于%s的优秀书籍，内容详实，适合各个层次的读者学习。", bookName);
    }

    /**
     * 生成随机作者
     */
    private String generateRandomAuthor() {
        return AUTHOR_NAMES[random.nextInt(AUTHOR_NAMES.length)];
    }

    /**
     * 生成唯一的用户名
     */
    private String generateUniqueUsername() {
        String username;
        int attempts = 0;
        do {
            String prefix = USERNAME_PREFIXES[random.nextInt(USERNAME_PREFIXES.length)];
            long counter = userCounter.getAndIncrement();
            username = String.format("%s_%d", prefix, counter);
            attempts++;
            if (attempts > 1000) {
                username = String.format("user_%d_%d", System.currentTimeMillis(), counter);
                break;
            }
        } while (!generatedUsernames.add(username));
        
        return username;
    }

    /**
     * 生成密码
     */
    private String generatePassword() {
        // 可以使用固定密码或随机密码
        // 这里使用简单的随机密码
        return "password" + random.nextInt(10000);
    }

    /**
     * 生成昵称
     */
    private String generateNickname() {
        String adjective = NICKNAME_ADJECTIVES[random.nextInt(NICKNAME_ADJECTIVES.length)];
        String noun = NICKNAME_NOUNS[random.nextInt(NICKNAME_NOUNS.length)];
        return adjective + noun;
    }

    /**
     * 生成头像URL
     */
    private String generateAvatarUrl() {
        return String.format("https://avatar.example.com/avatar/%d.jpg", random.nextInt(1000));
    }

    /**
     * 生成唯一的卡片标题
     */
    private String generateUniqueCardTitle() {
        String cardTitle;
        int attempts = 0;
        do {
            String prefix = CARD_TITLE_PREFIXES[random.nextInt(CARD_TITLE_PREFIXES.length)];
            long counter = cardCounter.getAndIncrement();
            cardTitle = String.format("%s%d章", prefix, counter);
            attempts++;
            if (attempts > 1000) {
                cardTitle = String.format("Card_%d_%d", System.currentTimeMillis(), counter);
                break;
            }
        } while (!generatedCardTitles.add(cardTitle));
        
        return cardTitle;
    }

    /**
     * 生成卡片内容
     */
    private String generateCardContent() {
        String template = CARD_CONTENT_TEMPLATES[random.nextInt(CARD_CONTENT_TEMPLATES.length)];
        // 添加一些随机内容使每条记录更独特
        return template + " 随机ID: " + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * 生成卡片标签
     */
    private String generateCardLabels() {
        // 随机生成1-3个标签ID
        int labelCount = random.nextInt(3) + 1;
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < labelCount; i++) {
            labels.add(String.valueOf(random.nextInt(100) + 1));
        }
        return String.join(",", labels);
    }

    /**
     * 重置生成器状态（清空已生成的记录，用于重新开始）
     */
    public void reset() {
        generatedBookNames.clear();
        generatedUsernames.clear();
        generatedCardTitles.clear();
        bookCounter.set(0);
        userCounter.set(0);
        cardCounter.set(0);
    }

    /**
     * 获取已生成的数量统计
     */
    public Map<String, Integer> getStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("generatedBooks", generatedBookNames.size());
        stats.put("generatedUsers", generatedUsernames.size());
        stats.put("generatedCards", generatedCardTitles.size());
        return stats;
    }
}

