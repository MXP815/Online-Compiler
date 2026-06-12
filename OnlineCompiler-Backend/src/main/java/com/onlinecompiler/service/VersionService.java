package com.onlinecompiler.service;

import com.onlinecompiler.entity.File;
import com.onlinecompiler.entity.FileVersion;
import com.onlinecompiler.entity.User;
import com.onlinecompiler.exception.ResourceNotFoundException;
import com.onlinecompiler.exception.UnauthorizedException;
import com.onlinecompiler.repository.FileRepository;
import com.onlinecompiler.repository.FileVersionRepository;
import com.onlinecompiler.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 文件版本服务
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VersionService {
    
    private final FileVersionRepository versionRepository;
    private final FileRepository fileRepository;
    private final ProjectRepository projectRepository;
    private final AuthService authService;
    
    /**
     * 创建文件版本快照
     * 
     * @param fileId 文件ID
     * @param description 版本描述
     * @param isMajor 是否重要版本
     * @return 版本信息
     */
    @Transactional
    public VersionResult createVersion(Long fileId, String description, Boolean isMajor) {
        User currentUser = authService.getCurrentUser();
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("文件", "id", fileId));
        
        // 检查用户权限
        if (!projectRepository.isUserMemberOfProject(file.getProject().getId(), currentUser.getId())) {
            throw new UnauthorizedException("您没有创建版本的权限");
        }
        
        // 获取当前最大版本号
        Integer maxVersion = versionRepository.findMaxVersionNumber(fileId);
        Integer newVersion = maxVersion + 1;
        
        FileVersion version = FileVersion.builder()
                .file(file)
                .versionNumber(newVersion)
                .content(file.getContent())
                .description(description)
                .modifiedBy(currentUser)
                .isMajor(isMajor != null && isMajor)
                .build();
        
        FileVersion savedVersion = versionRepository.save(version);
        
        log.info("User {} created version {} for file {}", currentUser.getId(), newVersion, fileId);
        
        return convertToResult(savedVersion);
    }
    
    /**
     * 获取文件的所有版本
     * 
     * @param fileId 文件ID
     * @return 版本列表
     */
    public List<VersionResult> getFileVersions(Long fileId) {
        User currentUser = authService.getCurrentUser();
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("文件", "id", fileId));
        
        // 检查用户权限
        if (!projectRepository.isUserMemberOfProject(file.getProject().getId(), currentUser.getId())) {
            throw new UnauthorizedException("您没有访问版本历史的权限");
        }
        
        return versionRepository.findByFileIdOrderByVersionNumberDesc(fileId).stream()
                .map(this::convertToResult)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取特定版本的详情
     * 
     * @param fileId 文件ID
     * @param versionNumber 版本号
     * @return 版本详情
     */
    public VersionResult getVersion(Long fileId, Integer versionNumber) {
        User currentUser = authService.getCurrentUser();
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("文件", "id", fileId));
        
        // 检查用户权限
        if (!projectRepository.isUserMemberOfProject(file.getProject().getId(), currentUser.getId())) {
            throw new UnauthorizedException("您没有访问该版本的权限");
        }
        
        FileVersion version = versionRepository.findByFileIdAndVersionNumber(fileId, versionNumber)
                .orElseThrow(() -> new ResourceNotFoundException("版本", "version", versionNumber.toString()));
        
        return convertToResult(version);
    }
    
    /**
     * 恢复到指定版本
     * 
     * @param fileId 文件ID
     * @param versionNumber 版本号
     * @return 恢复后的版本信息
     */
    @Transactional
    public VersionResult restoreVersion(Long fileId, Integer versionNumber) {
        User currentUser = authService.getCurrentUser();
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("文件", "id", fileId));
        
        // 检查用户权限
        if (!projectRepository.isUserMemberOfProject(file.getProject().getId(), currentUser.getId())) {
            throw new UnauthorizedException("您没有恢复版本的权限");
        }
        
        FileVersion version = versionRepository.findByFileIdAndVersionNumber(fileId, versionNumber)
                .orElseThrow(() -> new ResourceNotFoundException("版本", "version", versionNumber.toString()));
        
        // 在恢复前先创建当前版本的快照
        createVersion(fileId, "恢复前自动保存", false);
        
        // 恢复文件内容
        file.setContent(version.getContent());
        fileRepository.save(file);
        
        log.info("User {} restored file {} to version {}", currentUser.getId(), fileId, versionNumber);
        
        return convertToResult(version);
    }
    
    /**
     * 删除版本
     * 
     * @param fileId 文件ID
     * @param versionNumber 版本号
     */
    @Transactional
    public void deleteVersion(Long fileId, Integer versionNumber) {
        User currentUser = authService.getCurrentUser();
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("文件", "id", fileId));
        
        // 检查用户权限
        if (!projectRepository.isUserMemberOfProject(file.getProject().getId(), currentUser.getId())) {
            throw new UnauthorizedException("您没有删除版本的权限");
        }
        
        FileVersion version = versionRepository.findByFileIdAndVersionNumber(fileId, versionNumber)
                .orElseThrow(() -> new ResourceNotFoundException("版本", "version", versionNumber.toString()));
        
        versionRepository.delete(version);
        
        log.info("User {} deleted version {} of file {}", currentUser.getId(), versionNumber, fileId);
    }
    
    /**
     * 获取文件的版本数量
     * 
     * @param fileId 文件ID
     * @return 版本数量
     */
    public long getVersionCount(Long fileId) {
        return versionRepository.countByFileId(fileId);
    }
    
    /**
     * 转换为版本结果DTO
     */
    private VersionResult convertToResult(FileVersion version) {
        return VersionResult.builder()
                .id(version.getId())
                .fileId(version.getFile().getId())
                .versionNumber(version.getVersionNumber())
                .content(version.getContent())
                .description(version.getDescription())
                .modifiedBy(version.getModifiedBy().getUsername())
                .isMajor(version.getIsMajor())
                .createdAt(version.getCreatedAt())
                .build();
    }
    
    /**
     * 版本结果DTO
     */
    @lombok.Data
    @lombok.Builder
    @lombok.AllArgsConstructor
    @lombok.NoArgsConstructor
    public static class VersionResult {
        private Long id;
        private Long fileId;
        private Integer versionNumber;
        private String content;
        private String description;
        private String modifiedBy;
        private Boolean isMajor;
        private java.time.LocalDateTime createdAt;
    }
}
