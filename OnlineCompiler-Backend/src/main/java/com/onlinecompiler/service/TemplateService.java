package com.onlinecompiler.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 代码模板服务
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TemplateService {
    
    private final ObjectMapper objectMapper;
    private List<Template> templates;
    
    @Data
    @AllArgsConstructor
    public static class Template {
        private String id;
        private String name;
        private String language;
        private String icon;
        private String description;
        private String content;
    }
    
    @Data
    @AllArgsConstructor
    public static class TemplateResponse {
        private String id;
        private String name;
        private String language;
        private String icon;
        private String description;
    }
    
    @PostConstruct
    public void init() {
        try {
            ClassPathResource resource = new ClassPathResource("templates/templates.json");
            InputStream inputStream = resource.getInputStream();
            Map<String, List<Template>> data = objectMapper.readValue(
                inputStream, 
                new TypeReference<Map<String, List<Template>>>() {}
            );
            this.templates = data.get("templates");
            log.info("Loaded {} code templates", templates.size());
        } catch (Exception e) {
            log.error("Failed to load templates", e);
            this.templates = List.of();
        }
    }
    
    /**
     * 获取所有模板
     */
    public List<TemplateResponse> getAllTemplates() {
        return templates.stream()
                .map(t -> new TemplateResponse(t.getId(), t.getName(), t.getLanguage(), t.getIcon(), t.getDescription()))
                .collect(Collectors.toList());
    }
    
    /**
     * 根据语言获取模板
     */
    public List<TemplateResponse> getTemplatesByLanguage(String language) {
        return templates.stream()
                .filter(t -> t.getLanguage().equalsIgnoreCase(language))
                .map(t -> new TemplateResponse(t.getId(), t.getName(), t.getLanguage(), t.getIcon(), t.getDescription()))
                .collect(Collectors.toList());
    }
    
    /**
     * 根据ID获取模板内容
     */
    public String getTemplateContent(String templateId, String className) {
        Template template = templates.stream()
                .filter(t -> t.getId().equals(templateId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Template not found"));
        
        String content = template.getContent();
        // 替换占位符
        if (className != null && !className.isBlank()) {
            content = content.replace("${className}", className);
        }
        return content;
    }
    
    /**
     * 获取所有支持的语言
     */
    public List<String> getSupportedLanguages() {
        return templates.stream()
                .map(Template::getLanguage)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}
