package com.onlinecompiler.util;

import java.util.regex.Pattern;

/**
 * 验证工具类
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
public class ValidationUtil {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    );
    
    private static final Pattern USERNAME_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_]{3,50}$"
    );
    
    private static final Pattern FILE_PATH_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_\\-./]+$"
    );
    
    private static final Pattern FILE_NAME_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_\\-./]+$"
    );
    
    /**
     * 验证邮箱格式
     * 
     * @param email 邮箱地址
     * @return 是否有效
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }
    
    /**
     * 验证用户名格式
     * 
     * @param username 用户名
     * @return 是否有效
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.isEmpty()) {
            return false;
        }
        return USERNAME_PATTERN.matcher(username).matches();
    }
    
    /**
     * 验证密码强度
     * 
     * @param password 密码
     * @return 是否有效
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        // 至少包含字母和数字
        boolean hasLetter = false;
        boolean hasDigit = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        
        return hasLetter && hasDigit;
    }
    
    /**
     * 验证文件路径格式
     * 
     * @param path 文件路径
     * @return 是否有效
     */
    public static boolean isValidFilePath(String path) {
        if (path == null || path.isEmpty()) {
            return false;
        }
        return FILE_PATH_PATTERN.matcher(path).matches();
    }
    
    /**
     * 验证文件名格式
     * 
     * @param fileName 文件名
     * @return 是否有效
     */
    public static boolean isValidFileName(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }
        return FILE_NAME_PATTERN.matcher(fileName).matches();
    }
    
    /**
     * 验证字符串是否为空或空白
     * 
     * @param str 字符串
     * @return 是否为空或空白
     */
    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * 验证字符串是否不为空且不为空白
     * 
     * @param str 字符串
     * @return 是否不为空且不为空白
     */
    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }
    
    /**
     * 验证对象是否为null
     * 
     * @param obj 对象
     * @return 是否为null
     */
    public static boolean isNull(Object obj) {
        return obj == null;
    }
    
    /**
     * 验证对象是否不为null
     * 
     * @param obj 对象
     * @return 是否不为null
     */
    public static boolean isNotNull(Object obj) {
        return obj != null;
    }
    
    /**
     * 验证数字是否在指定范围内
     * 
     * @param value 数值
     * @param min 最小值
     * @param max 最大值
     * @return 是否在范围内
     */
    public static boolean isInRange(long value, long min, long max) {
        return value >= min && value <= max;
    }
    
    /**
     * 验证数字是否为正数
     * 
     * @param value 数值
     * @return 是否为正数
     */
    public static boolean isPositive(long value) {
        return value > 0;
    }
    
    /**
     * 验证数字是否为非负数
     * 
     * @param value 数值
     * @return 是否为非负数
     */
    public static boolean isNonNegative(long value) {
        return value >= 0;
    }
}