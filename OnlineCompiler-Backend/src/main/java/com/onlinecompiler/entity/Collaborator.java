package com.onlinecompiler.entity;

import com.onlinecompiler.constant.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 协作者实体类
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Entity
@Table(name = "collaborators", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"project_id", "collaborator_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Collaborator {
    
    /**
     * 协作者ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 所属项目
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    
    /**
     * 协作用户
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collaborator_id", nullable = false)
    private User collaborator;
    
    /**
     * 协作者角色
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.COLLABORATOR;
    
    /**
     * 加入时间
     */
    @CreationTimestamp
    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;
}