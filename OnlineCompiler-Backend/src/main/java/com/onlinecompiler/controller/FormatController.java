package com.onlinecompiler.controller;

import com.onlinecompiler.dto.response.ApiResponse;
import com.onlinecompiler.service.FormatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 代码格式化控制器
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/format")
@RequiredArgsConstructor
public class FormatController {
    
    private final FormatService formatService;
    
    /**
     * 格式化代码
     * 
     * @param code 原始代码
     * @param language 语言类型
     * @return 格式化后的代码
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> formatCode(
            @RequestParam String code,
            @RequestParam(defaultValue = "JAVA") String language) {
        
        String formattedCode = formatService.formatCode(code, language);
        
        Map<String, String> result = new HashMap<>();
        result.put("formattedCode", formattedCode);
        
        return ResponseEntity.ok(ApiResponse.success(result, "代码格式化成功"));
    }
    
    /**
     * 格式化Java代码
     * 
     * @param code 原始代码
     * @return 格式化后的代码
     */
    @PostMapping("/java")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> formatJava(@RequestParam String code) {
        return formatCode(code, "JAVA");
    }
    
    /**
     * 格式化Python代码
     * 
     * @param code 原始代码
     * @return 格式化后的代码
     */
    @PostMapping("/python")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> formatPython(@RequestParam String code) {
        return formatCode(code, "PYTHON");
    }
    
    /**
     * 格式化JavaScript代码
     * 
     * @param code 原始代码
     * @return 格式化后的代码
     */
    @PostMapping("/javascript")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> formatJavaScript(@RequestParam String code) {
        return formatCode(code, "JAVASCRIPT");
    }
    
    /**
     * 格式化TypeScript代码
     * 
     * @param code 原始代码
     * @return 格式化后的代码
     */
    @PostMapping("/typescript")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, String>>> formatTypeScript(@RequestParam String code) {
        return formatCode(code, "TYPESCRIPT");
    }
}
