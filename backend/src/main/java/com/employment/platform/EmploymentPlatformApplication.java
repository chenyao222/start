package com.employment.platform;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 就业服务平台启动类
 * 
 * @author Employment Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.employment.platform.mapper")
@EnableCaching
@EnableAsync
@EnableScheduling
public class EmploymentPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmploymentPlatformApplication.class, args);
        System.out.println("=================================");
        System.out.println("就业服务平台启动成功！");
        System.out.println("API文档地址: http://localhost:8080/doc.html");
        System.out.println("=================================");
    }
}
