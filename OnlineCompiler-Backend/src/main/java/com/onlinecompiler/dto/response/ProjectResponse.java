package com.onlinecompiler.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 项目响应DTO
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {
    
    /**
     * 项目ID
     */
    private Long id;
    
    /**
     * 项目名称
     */
    private String name;
    
    /**
     * 项目描述
     */
    private String description;
    
    /**
     * 项目语言
     */
    private String language;
    
    /**
     * 所有者ID
     */
    private Long ownerId;
    
    /**
     * 所有者用户名
     */
    private String ownerUsername;
    
    /**
     * 文件数量
     */
    private Integer fileCount;
    
    /**
     * 协作者数量
     */
    private Integer collaboratorCount;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    /**
     * 当前用户是否是所有者
     */
    private Boolean isOwner;
    
    /**
     * 当前用户角色
     */
    private String userRole;
}