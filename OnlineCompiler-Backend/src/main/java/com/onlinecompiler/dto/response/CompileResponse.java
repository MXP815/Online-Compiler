package com.onlinecompiler.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 编译响应DTO
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompileResponse {
    
    /**
     * 任务ID
     */
    private String taskId;
    
    /**
     * 项目ID
     */
    private String projectId;
    
    /**
     * 文件ID
     */
    private String fileId;
    
    /**
     * 编译状态
     */
    private String status;
    
    /**
     * 编译输出
     */
    private String compileOutput;
    
    /**
     * 执行输出
     */
    private String executionOutput;
    
    /**
     * 错误输出
     */
    private String errorOutput;
    
    /**
     * 退出码
     */
    private Integer exitCode;
    
    /**
     * 执行时间（毫秒）
     */
    private Long executionTime;
    
    /**
     * 内存使用（KB）
     */
    private Long memoryUsage;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 完成时间
     */
    private LocalDateTime completedAt;
    
    /**
     * 错误信息
     */
    private String errorMessage;
}