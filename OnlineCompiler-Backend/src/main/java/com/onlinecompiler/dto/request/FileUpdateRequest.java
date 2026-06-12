package com.onlinecompiler.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件更新请求DTO
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileUpdateRequest {
    
    /**
     * 文件内容
     */
    @Size(max = 1000000, message = "文件内容长度不能超过1000000个字符")
    private String content;
    
    /**
     * 文件名
     */
    @Size(min = 1, max = 255, message = "文件名长度必须在1-255个字符之间")
    private String name;
    
    /**
     * 文件路径
     */
    @Size(min = 1, max = 500, message = "文件路径长度必须在1-500个字符之间")
    private String path;
}