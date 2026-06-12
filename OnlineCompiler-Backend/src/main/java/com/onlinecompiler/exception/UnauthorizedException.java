package com.onlinecompiler.exception;

/**
 * 未授权异常
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
public class UnauthorizedException extends RuntimeException {
    
    public UnauthorizedException(String message) {
        super(message);
    }
    
    public UnauthorizedException() {
        super("未授权访问");
    }
}