package com.kling.config;

import lombok.Getter;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;


public class ThreadPoolConfig {
    @Getter
    private static final ThreadPoolExecutor aiThreadPool = new ThreadPoolExecutor(20, 40,
            10, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>(1000), new ThreadPoolExecutor.AbortPolicy());

    @Getter
    private static final ThreadPoolExecutor manulThreadPool = new ThreadPoolExecutor(16, 32,
            10, TimeUnit.SECONDS, new LinkedBlockingQueue<Runnable>(1000), new ThreadPoolExecutor.AbortPolicy());

}
