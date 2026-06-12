package com.onlinecompiler.dto.request;

import com.onlinecompiler.constant.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件创建请求DTO
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileCreateRequest {
    
    /**
     * 文件名
     */
    @NotBlank(message = "文件名不能为空")
    @Size(min = 1, max = 255, message = "文件名长度必须在1-255个字符之间")
    private String name;
    
    /**
     * 文件路径
     */
    @NotBlank(message = "文件路径不能为空")
    @Size(min = 1, max = 500, message = "文件路径长度必须在1-500个字符之间")
    private String path;
    
    /**
     * 文件内容
     */
    private String content;
    
    /**
     * 编程语言
     */
    @NotBlank(message = "编程语言不能为空")
    private String language;
}