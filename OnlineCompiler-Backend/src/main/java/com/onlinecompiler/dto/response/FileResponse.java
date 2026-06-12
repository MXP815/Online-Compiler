package com.onlinecompiler.dto.response;

import com.onlinecompiler.constant.Language;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文件响应DTO
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileResponse {
    
    /**
     * 文件ID
     */
    private Long id;
    
    /**
     * 文件名
     */
    private String name;
    
    /**
     * 文件路径
     */
    private String path;
    
    /**
     * 文件内容
     */
    private String content;
    
    /**
     * 编程语言
     */
    private Language language;
    
    /**
     * 项目ID
     */
    private Long projectId;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 文件大小（字节）
     */
    private Long size;
}