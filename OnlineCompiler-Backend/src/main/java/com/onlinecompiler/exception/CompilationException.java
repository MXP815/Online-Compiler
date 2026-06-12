package com.onlinecompiler.exception;

/**
 * 编译异常
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
public class CompilationException extends RuntimeException {
    
    private String errorCode;
    
    public CompilationException(String message) {
        super(message);
    }
    
    public CompilationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public CompilationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}