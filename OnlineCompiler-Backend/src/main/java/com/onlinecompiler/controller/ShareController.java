package com.onlinecompiler.controller;

import com.onlinecompiler.dto.response.ApiResponse;
import com.onlinecompiler.entity.ProjectShare;
import com.onlinecompiler.service.ShareService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目分享控制器
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/shares")
@RequiredArgsConstructor
public class ShareController {
    
    private final ShareService shareService;
    
    /**
     * 创建分享链接
     * 
     * @param projectId 项目ID
     * @param permission 权限类型（READ_ONLY/READ_WRITE）
     * @param expireHours 过期时间（小时），可选
     * @return 分享链接信息
     */
    @PostMapping("/projects/{projectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<ShareService.ShareResult>> createShare(
            @PathVariable Long projectId,
            @RequestParam(defaultValue = "READ_ONLY") String permission,
            @RequestParam(required = false) Integer expireHours) {
        
        ProjectShare.SharePermission sharePermission = ProjectShare.SharePermission.valueOf(permission.toUpperCase());
        ShareService.ShareResult result = shareService.createShare(projectId, sharePermission, expireHours);
        
        return ResponseEntity.ok(ApiResponse.success(result, "分享链接创建成功"));
    }
    
    /**
     * 获取项目的所有分享链接
     * 
     * @param projectId 项目ID
     * @return 分享链接列表
     */
    @GetMapping("/projects/{projectId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<ShareService.ShareResult>>> getProjectShares(
            @PathVariable Long projectId) {
        
        List<ShareService.ShareResult> shares = shareService.getProjectShares(projectId);
        return ResponseEntity.ok(ApiResponse.success(shares));
    }
    
    /**
     * 根据分享令牌获取分享信息（公开接口，用于分享链接访问）
     * 
     * @param shareToken 分享令牌
     * @return 分享信息
     */
    @GetMapping("/{shareToken}")
    public ResponseEntity<ApiResponse<ShareService.ShareResult>> getShareByToken(
            @PathVariable String shareToken) {
        
        ShareService.ShareResult result = shareService.getShareByToken(shareToken);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    /**
     * 禁用分享链接
     * 
     * @param shareId 分享记录ID
     * @return 响应
     */
    @PutMapping("/{shareId}/disable")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> disableShare(@PathVariable Long shareId) {
        shareService.disableShare(shareId);
        return ResponseEntity.ok(ApiResponse.success(null, "分享链接已禁用"));
    }
    
    /**
     * 删除分享链接
     * 
     * @param shareId 分享记录ID
     * @return 响应
     */
    @DeleteMapping("/{shareId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deleteShare(@PathVariable Long shareId) {
        shareService.deleteShare(shareId);
        return ResponseEntity.ok(ApiResponse.success(null, "分享链接已删除"));
    }
    
    /**
     * 禁用项目的所有分享链接
     * 
     * @param projectId 项目ID
     * @return 响应
     */
    @PutMapping("/projects/{projectId}/disable-all")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> disableAllShares(@PathVariable Long projectId) {
        shareService.disableAllShares(projectId);
        return ResponseEntity.ok(ApiResponse.success(null, "所有分享链接已禁用"));
    }
}
