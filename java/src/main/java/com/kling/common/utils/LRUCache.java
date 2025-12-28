package com.kling.common.utils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * LRU (Least Recently Used) 缓存实现
 * 直接继承 LinkedHashMap，利用其 accessOrder 特性实现 LRU
 * 
 * @param <K> 键类型
 * @param <V> 值类型
 */
public class LRUCache<K, V> extends LinkedHashMap<K, V> {
    
    private final int maxSize;
    
    /**
     * 创建 LRU 缓存
     * 
     * @param maxSize 最大缓存数量
     */
    public LRUCache(int maxSize) {
        // 调用父类构造函数
        // initialCapacity: maxSize + 1 (避免扩容)
        // loadFactor: 0.75f (默认负载因子)
        // accessOrder: true (按访问顺序排序，实现 LRU)
        super(maxSize + 1, 0.75f, true);
        if (maxSize <= 0) {
            throw new IllegalArgumentException("缓存大小必须大于 0");
        }
        this.maxSize = maxSize;
    }
    
    /**
     * 重写此方法，当容量超过 maxSize 时，删除最久未使用的元素
     * 
     * @param eldest 最久未使用的元素
     * @return 如果应该删除返回 true
     */
    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > maxSize;
    }
}

