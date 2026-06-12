package com.onlinecompiler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 在线协同编译器后端主应用类
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
public class OnlineCompilerApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineCompilerApplication.class, args);
    }
}