package com.onlinecompiler.constant;

/**
 * 支持的编程语言枚举
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
public enum Language {
    /**
     * Java
     */
    JAVA("java", "Java"),
    
    /**
     * Python
     */
    PYTHON("python", "Python"),
    
    /**
     * JavaScript
     */
    JAVASCRIPT("javascript", "JavaScript"),
    
    /**
     * C++
     */
    CPP("cpp", "C++"),
    
    /**
     * C
     */
    C("c", "C"),
    
    /**
     * Go
     */
    GO("go", "Go"),
    
    /**
     * Rust
     */
    RUST("rust", "Rust"),
    
    /**
     * TypeScript
     */
    TYPESCRIPT("typescript", "TypeScript"),
    
    /**
     * PHP
     */
    PHP("php", "PHP"),
    
    /**
     * Ruby
     */
    RUBY("ruby", "Ruby");
    
    private final String code;
    private final String displayName;
    
    Language(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * 根据代码获取语言枚举
     * 
     * @param code 语言代码
     * @return 语言枚举
     */
    public static Language fromCode(String code) {
        for (Language language : Language.values()) {
            if (language.code.equalsIgnoreCase(code)) {
                return language;
            }
        }
        throw new IllegalArgumentException("Unsupported language: " + code);
    }
}