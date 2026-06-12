package com.onlinecompiler.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 项目分享实体类
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Entity
@Table(name = "project_shares")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectShare {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 分享链接唯一标识
     */
    @Column(name = "share_token", unique = true, nullable = false, length = 64)
    private String shareToken;
    
    /**
     * 关联的项目
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    
    /**
     * 分享者（创建分享链接的用户）
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shared_by", nullable = false)
    private User sharedBy;
    
    /**
     * 权限类型：READ_ONLY, READ_WRITE
     */
    @Column(name = "permission", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private SharePermission permission;
    
    /**
     * 过期时间（可选）
     */
    @Column(name = "expire_time")
    private LocalDateTime expireTime;
    
    /**
     * 是否启用
     */
    @Column(name = "enabled", nullable = false)
    @Builder.Default
    private Boolean enabled = true;
    
    /**
     * 访问次数
     */
    @Column(name = "visit_count")
    @Builder.Default
    private Integer visitCount = 0;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    /**
     * 分享权限枚举
     */
    public enum SharePermission {
        READ_ONLY,
        READ_WRITE
    }
}
