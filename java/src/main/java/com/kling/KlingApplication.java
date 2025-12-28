package com.kling;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy  // 启用AspectJ自动代理
@MapperScan({"com.kling.business.dao.mapper"})
public class KlingApplication {

    public static void main(String[] args) {
        SpringApplication.run(KlingApplication.class, args);
    }

}

