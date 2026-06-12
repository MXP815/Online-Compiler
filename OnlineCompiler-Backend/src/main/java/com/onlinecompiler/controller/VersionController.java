package com.onlinecompiler.controller;

import com.onlinecompiler.dto.response.ApiResponse;
import com.onlinecompiler.service.VersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文件版本控制器
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/versions")
@RequiredArgsConstructor
public class VersionController {
    
    private final VersionService versionService;
    
    /**
     * 创建文件版本快照
     * 
     * @param fileId 文件ID
     * @param description 版本描述（可选）
     * @param isMajor 是否重要版本（可选，默认false）
     * @return 版本信息
     */
    @PostMapping("/files/{fileId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<VersionService.VersionResult>> createVersion(
            @PathVariable Long fileId,
            @RequestParam(required = false) String description,
            @RequestParam(defaultValue = "false") Boolean isMajor) {
        
        VersionService.VersionResult result = versionService.createVersion(fileId, description, isMajor);
        return ResponseEntity.ok(ApiResponse.success(result, "版本创建成功"));
    }
    
    /**
     * 获取文件的所有版本
     * 
     * @param fileId 文件ID
     * @return 版本列表
     */
    @GetMapping("/files/{fileId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<VersionService.VersionResult>>> getFileVersions(
            @PathVariable Long fileId) {
        
        List<VersionService.VersionResult> versions = versionService.getFileVersions(fileId);
        return ResponseEntity.ok(ApiResponse.success(versions));
    }
    
    /**
     * 获取特定版本的详情
     * 
     * @param fileId 文件ID
     * @param versionNumber 版本号
     * @return 版本详情
     */
    @GetMapping("/files/{fileId}/{versionNumber}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<VersionService.VersionResult>> getVersion(
            @PathVariable Long fileId,
            @PathVariable Integer versionNumber) {
        
        VersionService.VersionResult result = versionService.getVersion(fileId, versionNumber);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    /**
     * 恢复到指定版本
     * 
     * @param fileId 文件ID
     * @param versionNumber 版本号
     * @return 恢复后的版本信息
     */
    @PutMapping("/files/{fileId}/{versionNumber}/restore")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<VersionService.VersionResult>> restoreVersion(
            @PathVariable Long fileId,
            @PathVariable Integer versionNumber) {
        
        VersionService.VersionResult result = versionService.restoreVersion(fileId, versionNumber);
        return ResponseEntity.ok(ApiResponse.success(result, "版本恢复成功"));
    }
    
    /**
     * 删除版本
     * 
     * @param fileId 文件ID
     * @param versionNumber 版本号
     * @return 响应
     */
    @DeleteMapping("/files/{fileId}/{versionNumber}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> deleteVersion(
            @PathVariable Long fileId,
            @PathVariable Integer versionNumber) {
        
        versionService.deleteVersion(fileId, versionNumber);
        return ResponseEntity.ok(ApiResponse.success(null, "版本删除成功"));
    }
    
    /**
     * 获取文件的版本数量
     * 
     * @param fileId 文件ID
     * @return 版本数量
     */
    @GetMapping("/files/{fileId}/count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Long>> getVersionCount(@PathVariable Long fileId) {
        long count = versionService.getVersionCount(fileId);
        return ResponseEntity.ok(ApiResponse.success(count));
    }
}
