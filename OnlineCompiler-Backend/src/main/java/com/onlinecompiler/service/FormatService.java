package com.onlinecompiler.service;

import com.google.googlejavaformat.java.Formatter;
import com.google.googlejavaformat.java.FormatterException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 代码格式化服务
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Service
@Slf4j
public class FormatService {
    
    private final Formatter javaFormatter = new Formatter();
    
    /**
     * 格式化Java代码
     * 
     * @param code 原始代码
     * @return 格式化后的代码
     */
    public String formatJava(String code) {
        try {
            return javaFormatter.formatSource(code);
        } catch (FormatterException e) {
            log.warn("Java code formatting failed: {}", e.getMessage());
            // 如果格式化失败，返回原始代码
            return code;
        }
    }
    
    /**
     * 格式化Python代码
     * 
     * @param code 原始代码
     * @return 格式化后的代码
     */
    public String formatPython(String code) {
        // 简单的Python格式化：保持缩进一致
        return formatPythonCode(code);
    }
    
    /**
     * 格式化JavaScript代码
     * 
     * @param code 原始代码
     * @return 格式化后的代码
     */
    public String formatJavaScript(String code) {
        // 使用简单的格式化逻辑
        return formatJsCode(code);
    }
    
    /**
     * 格式化TypeScript代码
     * 
     * @param code 原始代码
     * @return 格式化后的代码
     */
    public String formatTypeScript(String code) {
        return formatJsCode(code);
    }
    
    /**
     * 根据语言格式化代码
     * 
     * @param code 原始代码
     * @param language 语言类型
     * @return 格式化后的代码
     */
    public String formatCode(String code, String language) {
        if (code == null || code.isEmpty()) {
            return code;
        }
        
        String upperLang = language.toUpperCase();
        return switch (upperLang) {
            case "JAVA" -> formatJava(code);
            case "PYTHON" -> formatPython(code);
            case "JAVASCRIPT" -> formatJavaScript(code);
            case "TYPESCRIPT" -> formatTypeScript(code);
            default -> code;
        };
    }
    
    /**
     * 简单的Python代码格式化
     */
    private String formatPythonCode(String code) {
        String[] lines = code.split("\n");
        StringBuilder formatted = new StringBuilder();
        int currentIndent = 0;
        boolean inMultiLineString = false;
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            
            // 处理多行字符串
            int quoteCount = countOccurrences(line, "\"\"\"") + countOccurrences(line, "'''");
            if (quoteCount % 2 != 0) {
                inMultiLineString = !inMultiLineString;
            }
            
            if (!inMultiLineString) {
                // 移除行首空格
                String trimmed = line.trim();
                
                // 检查是否需要减少缩进（以except, else, elif, finally等开头）
                if (trimmed.startsWith("except") || trimmed.startsWith("else") || 
                    trimmed.startsWith("elif") || trimmed.startsWith("finally") ||
                    trimmed.startsWith("return") || trimmed.startsWith("break") ||
                    trimmed.startsWith("continue")) {
                    currentIndent = Math.max(0, currentIndent - 1);
                }
                
                // 添加缩进
                for (int j = 0; j < currentIndent; j++) {
                    formatted.append("    ");
                }
                
                // 添加行内容
                formatted.append(trimmed);
                
                // 检查是否需要增加缩进（以冒号结尾且不是注释或字符串）
                if (trimmed.endsWith(":") && !trimmed.startsWith("#")) {
                    currentIndent++;
                }
            } else {
                // 多行字符串保持原样
                formatted.append(line);
            }
            
            // 添加换行（最后一行除外）
            if (i < lines.length - 1) {
                formatted.append("\n");
            }
        }
        
        return formatted.toString();
    }
    
    /**
     * 简单的JavaScript/TypeScript代码格式化
     */
    private String formatJsCode(String code) {
        StringBuilder formatted = new StringBuilder();
        int indent = 0;
        boolean inString = false;
        char stringChar = '\0';
        boolean inComment = false;
        boolean inBlockComment = false;
        
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            char next = i + 1 < code.length() ? code.charAt(i + 1) : '\0';
            
            // 处理块注释
            if (inBlockComment) {
                formatted.append(c);
                if (c == '*' && next == '/') {
                    formatted.append(next);
                    i++;
                    inBlockComment = false;
                }
                continue;
            }
            
            // 处理行注释
            if (inComment) {
                formatted.append(c);
                if (c == '\n') {
                    inComment = false;
                }
                continue;
            }
            
            // 处理字符串
            if (inString) {
                formatted.append(c);
                if (c == '\\' && next == stringChar) {
                    formatted.append(next);
                    i++;
                } else if (c == stringChar) {
                    inString = false;
                }
                continue;
            }
            
            // 检测字符串开始
            if (c == '"' || c == '\'') {
                inString = true;
                stringChar = c;
                formatted.append(c);
                continue;
            }
            
            // 检测注释
            if (c == '/' && next == '/') {
                inComment = true;
                formatted.append(c);
                continue;
            }
            if (c == '/' && next == '*') {
                inBlockComment = true;
                formatted.append(c);
                continue;
            }
            
            // 处理大括号
            if (c == '{') {
                formatted.append(c);
                formatted.append('\n');
                indent++;
                addIndent(formatted, indent);
            } else if (c == '}') {
                formatted.append('\n');
                indent--;
                addIndent(formatted, indent);
                formatted.append(c);
                if (next == ';' || next == ',') {
                    formatted.append(next);
                    i++;
                }
                formatted.append('\n');
                addIndent(formatted, indent);
            } else if (c == ';') {
                formatted.append(c);
                formatted.append('\n');
                addIndent(formatted, indent);
            } else if (c == ',') {
                formatted.append(c);
                formatted.append(' ');
            } else if (c == '\n') {
                formatted.append('\n');
                addIndent(formatted, indent);
            } else if (c == ' ') {
                // 只在需要的地方添加空格
                char prev = i > 0 ? code.charAt(i - 1) : '\0';
                if (!Character.isWhitespace(prev) && prev != '(' && prev != '[' && prev != '{' &&
                    !Character.isWhitespace(next) && next != ')' && next != ']' && next != '}' && next != ';') {
                    formatted.append(c);
                }
            } else {
                formatted.append(c);
            }
        }
        
        return formatted.toString().trim();
    }
    
    private void addIndent(StringBuilder sb, int indent) {
        for (int i = 0; i < indent; i++) {
            sb.append("    ");
        }
    }
    
    private int countOccurrences(String str, String substr) {
        int count = 0;
        int idx = 0;
        while ((idx = str.indexOf(substr, idx)) != -1) {
            count++;
            idx += substr.length();
        }
        return count;
    }
}
