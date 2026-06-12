package com.onlinecompiler.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文件版本实体类
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Entity
@Table(name = "file_versions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileVersion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 关联的文件
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "file_id", nullable = false)
    private File file;
    
    /**
     * 版本号
     */
    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;
    
    /**
     * 文件内容快照
     */
    @Column(name = "content", columnDefinition = "TEXT")
    private String content;
    
    /**
     * 修改描述/备注
     */
    @Column(name = "description", length = 500)
    private String description;
    
    /**
     * 修改者
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modified_by", nullable = false)
    private User modifiedBy;
    
    /**
     * 是否标记为重要版本
     */
    @Column(name = "is_major", nullable = false)
    @Builder.Default
    private Boolean isMajor = false;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
