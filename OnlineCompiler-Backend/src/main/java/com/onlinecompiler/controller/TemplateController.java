package com.onlinecompiler.controller;

import com.onlinecompiler.service.TemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 模板控制器
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/templates")
@RequiredArgsConstructor
public class TemplateController {
    
    private final TemplateService templateService;
    
    /**
     * 获取所有模板
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TemplateService.TemplateResponse>> getAllTemplates() {
        return ResponseEntity.ok(templateService.getAllTemplates());
    }
    
    /**
     * 根据语言获取模板
     */
    @GetMapping("/language/{language}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TemplateService.TemplateResponse>> getTemplatesByLanguage(
            @PathVariable String language) {
        return ResponseEntity.ok(templateService.getTemplatesByLanguage(language));
    }
    
    /**
     * 获取模板内容
     */
    @GetMapping("/{templateId}/content")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, String>> getTemplateContent(
            @PathVariable String templateId,
            @RequestParam(required = false) String className) {
        String content = templateService.getTemplateContent(templateId, className);
        Map<String, String> response = new HashMap<>();
        response.put("content", content);
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取支持的语言列表
     */
    @GetMapping("/languages")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<String>> getSupportedLanguages() {
        return ResponseEntity.ok(templateService.getSupportedLanguages());
    }
}
