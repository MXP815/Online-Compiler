package com.onlinecompiler.service;

import com.onlinecompiler.entity.Project;
import com.onlinecompiler.entity.ProjectShare;
import com.onlinecompiler.entity.User;
import com.onlinecompiler.exception.ResourceNotFoundException;
import com.onlinecompiler.exception.UnauthorizedException;
import com.onlinecompiler.repository.ProjectRepository;
import com.onlinecompiler.repository.ProjectShareRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 项目分享服务
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ShareService {
    
    private final ProjectShareRepository shareRepository;
    private final ProjectRepository projectRepository;
    private final AuthService authService;
    
    /**
     * 创建分享链接
     * 
     * @param projectId 项目ID
     * @param permission 权限类型
     * @param expireHours 过期时间（小时），null表示不过期
     * @return 分享链接信息
     */
    @Transactional
    public ShareResult createShare(Long projectId, ProjectShare.SharePermission permission, Integer expireHours) {
        User currentUser = authService.getCurrentUser();
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("项目", "id", projectId));
        
        // 检查用户是否有权限分享该项目
        if (!projectRepository.isUserMemberOfProject(projectId, currentUser.getId())) {
            throw new UnauthorizedException("您没有分享该项目的权限");
        }
        
        // 生成唯一分享令牌
        String shareToken = generateShareToken();
        
        // 计算过期时间
        LocalDateTime expireTime = expireHours != null && expireHours > 0 
                ? LocalDateTime.now().plusHours(expireHours) 
                : null;
        
        ProjectShare share = ProjectShare.builder()
                .shareToken(shareToken)
                .project(project)
                .sharedBy(currentUser)
                .permission(permission)
                .expireTime(expireTime)
                .enabled(true)
                .visitCount(0)
                .build();
        
        ProjectShare savedShare = shareRepository.save(share);
        
        log.info("User {} created share for project {} with token {}", 
                currentUser.getId(), projectId, shareToken);
        
        return convertToResult(savedShare);
    }
    
    /**
     * 获取项目的所有分享链接
     * 
     * @param projectId 项目ID
     * @return 分享链接列表
     */
    public List<ShareResult> getProjectShares(Long projectId) {
        User currentUser = authService.getCurrentUser();
        
        // 检查用户是否有权限访问该项目
        if (!projectRepository.isUserMemberOfProject(projectId, currentUser.getId())) {
            throw new UnauthorizedException("您没有访问该项目分享链接的权限");
        }
        
        return shareRepository.findByProjectId(projectId).stream()
                .map(this::convertToResult)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据分享令牌获取分享信息
     * 
     * @param shareToken 分享令牌
     * @return 分享信息
     */
    @Transactional
    public ShareResult getShareByToken(String shareToken) {
        ProjectShare share = shareRepository.findValidShareByToken(shareToken, LocalDateTime.now())
                .orElseThrow(() -> new ResourceNotFoundException("分享链接", "token", shareToken));
        
        // 更新访问次数
        shareRepository.incrementVisitCount(share.getId());
        
        return convertToResult(share);
    }
    
    /**
     * 禁用分享链接
     * 
     * @param shareId 分享记录ID
     */
    @Transactional
    public void disableShare(Long shareId) {
        User currentUser = authService.getCurrentUser();
        ProjectShare share = shareRepository.findById(shareId)
                .orElseThrow(() -> new ResourceNotFoundException("分享链接", "id", shareId));
        
        // 检查用户是否有权限操作
        if (!share.getSharedBy().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("您没有禁用该分享链接的权限");
        }
        
        share.setEnabled(false);
        shareRepository.save(share);
        
        log.info("User {} disabled share {}", currentUser.getId(), shareId);
    }
    
    /**
     * 删除分享链接
     * 
     * @param shareId 分享记录ID
     */
    @Transactional
    public void deleteShare(Long shareId) {
        User currentUser = authService.getCurrentUser();
        ProjectShare share = shareRepository.findById(shareId)
                .orElseThrow(() -> new ResourceNotFoundException("分享链接", "id", shareId));
        
        // 检查用户是否有权限操作
        if (!share.getSharedBy().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("您没有删除该分享链接的权限");
        }
        
        shareRepository.delete(share);
        
        log.info("User {} deleted share {}", currentUser.getId(), shareId);
    }
    
    /**
     * 禁用项目的所有分享链接
     * 
     * @param projectId 项目ID
     */
    @Transactional
    public void disableAllShares(Long projectId) {
        User currentUser = authService.getCurrentUser();
        
        if (!projectRepository.isUserMemberOfProject(projectId, currentUser.getId())) {
            throw new UnauthorizedException("您没有权限禁用该项目的分享链接");
        }
        
        shareRepository.disableAllByProjectId(projectId);
        
        log.info("User {} disabled all shares for project {}", currentUser.getId(), projectId);
    }
    
    /**
     * 生成唯一分享令牌
     */
    private String generateShareToken() {
        String token;
        do {
            token = UUID.randomUUID().toString().replace("-", "");
        } while (shareRepository.findByShareToken(token).isPresent());
        return token;
    }
    
    /**
     * 转换为分享结果
     */
    private ShareResult convertToResult(ProjectShare share) {
        String shareUrl = "http://localhost:5173/share/" + share.getShareToken();
        
        return ShareResult.builder()
                .id(share.getId())
                .shareUrl(shareUrl)
                .shareToken(share.getShareToken())
                .projectId(share.getProject().getId())
                .projectName(share.getProject().getName())
                .permission(share.getPermission().name())
                .expireTime(share.getExpireTime())
                .enabled(share.getEnabled())
                .visitCount(share.getVisitCount())
                .sharedBy(share.getSharedBy().getUsername())
                .createdAt(share.getCreatedAt())
                .build();
    }
    
    /**
     * 分享结果DTO
     */
    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class ShareResult {
        private Long id;
        private String shareUrl;
        private String shareToken;
        private Long projectId;
        private String projectName;
        private String permission;
        private LocalDateTime expireTime;
        private Boolean enabled;
        private Integer visitCount;
        private String sharedBy;
        private LocalDateTime createdAt;
    }
}
