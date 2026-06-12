package com.onlinecompiler.dto.request;

import com.onlinecompiler.constant.Language;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 编译请求DTO
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompileRequest {
    
    /**
     * 项目ID
     */
    @NotBlank(message = "项目ID不能为空")
    private String projectId;
    
    /**
     * 主文件ID
     */
    @NotBlank(message = "主文件ID不能为空")
    private String mainFileId;
    
    /**
     * 编程语言
     */
    @NotNull(message = "编程语言不能为空")
    private Language language;
    
    /**
     * 编译参数
     */
    private String compileArgs;
    
    /**
     * 运行参数
     */
    private String runArgs;
    
    /**
     * 输入数据
     */
    private String input;
    
    /**
     * 是否需要运行
     */
    private boolean run = true;
    
    /**
     * 超时时间（毫秒）
     */
    private Integer timeout = 30000;
    
    /**
     * 内存限制（MB）
     */
    private Integer memoryLimit = 512;
}