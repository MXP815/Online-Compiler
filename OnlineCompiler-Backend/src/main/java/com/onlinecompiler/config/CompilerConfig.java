package com.onlinecompiler.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 编译器配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "compiler")
public class CompilerConfig {
    
    private int timeout = 30000;
    
    private int requestTimeout = 60000;
    
    private String memoryLimit = "512m";
    
    private int cpuLimit = 1;
    
    private DockerConfig docker = new DockerConfig();
    
    @Data
    public static class DockerConfig {
        private boolean enabled = false;
        private String imagePrefix = "compiler-";
    }
}