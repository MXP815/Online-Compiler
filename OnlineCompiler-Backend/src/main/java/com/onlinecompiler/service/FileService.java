package com.onlinecompiler.service;

import com.onlinecompiler.dto.request.FileCreateRequest;
import com.onlinecompiler.dto.request.FileUpdateRequest;
import com.onlinecompiler.dto.response.FileResponse;
import com.onlinecompiler.constant.Language;
import com.onlinecompiler.entity.File;
import com.onlinecompiler.entity.Project;
import com.onlinecompiler.entity.User;
import com.onlinecompiler.exception.ResourceNotFoundException;
import com.onlinecompiler.exception.UnauthorizedException;
import com.onlinecompiler.repository.FileRepository;
import com.onlinecompiler.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务类
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
public class FileService {
    
    private final FileRepository fileRepository;
    private final ProjectRepository projectRepository;
    private final AuthService authService;
    
    /**
     * 创建文件
     * 
     * @param projectId 项目ID
     * @param request 文件创建请求
     * @return 文件响应
     */
    @Transactional
    public FileResponse createFile(Long projectId, FileCreateRequest request) {
        User currentUser = authService.getCurrentUser();
        Project project = getProjectAndCheckAccess(projectId, currentUser);
        
        // 检查文件路径是否已存在
        if (fileRepository.existsByProjectIdAndPath(projectId, request.getPath())) {
            throw new IllegalArgumentException("文件路径已存在");
        }
        
        File file = new File();
        file.setName(request.getName());
        file.setPath(request.getPath());
        file.setContent(request.getContent());
        file.setLanguage(Language.fromCode(request.getLanguage()));
        file.setProject(project);
        
        File savedFile = fileRepository.save(file);
        
        return convertToResponse(savedFile);
    }
    
    /**
     * 获取文件详情
     * 
     * @param fileId 文件ID
     * @return 文件响应
     */
    public FileResponse getFileById(Long fileId) {
        User currentUser = authService.getCurrentUser();
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("文件", "id", fileId));
        
        // 检查访问权限
        if (!projectRepository.isUserMemberOfProject(file.getProject().getId(), currentUser.getId())) {
            throw new UnauthorizedException("您没有访问该文件的权限");
        }
        
        return convertToResponse(file);
    }
    
    /**
     * 获取项目的所有文件
     * 
     * @param projectId 项目ID
     * @return 文件列表
     */
    public List<FileResponse> getProjectFiles(Long projectId) {
        User currentUser = authService.getCurrentUser();
        getProjectAndCheckAccess(projectId, currentUser);
        
        List<File> files = fileRepository.findByProjectId(projectId);
        
        return files.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * 更新文件
     * 
     * @param fileId 文件ID
     * @param request 文件更新请求
     * @return 文件响应
     */
    @Transactional
    public FileResponse updateFile(Long fileId, FileUpdateRequest request) {
        User currentUser = authService.getCurrentUser();
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("文件", "id", fileId));
        
        // 检查访问权限
        if (!projectRepository.isUserMemberOfProject(file.getProject().getId(), currentUser.getId())) {
            throw new UnauthorizedException("您没有修改该文件的权限");
        }
        
        if (request.getContent() != null) {
            file.setContent(request.getContent());
        }
        if (request.getName() != null) {
            file.setName(request.getName());
        }
        if (request.getPath() != null) {
            // 检查新路径是否与其他文件冲突
            if (!file.getPath().equals(request.getPath()) && 
                fileRepository.existsByProjectIdAndPath(file.getProject().getId(), request.getPath())) {
                throw new IllegalArgumentException("文件路径已存在");
            }
            file.setPath(request.getPath());
        }
        
        File updatedFile = fileRepository.save(file);
        
        return convertToResponse(updatedFile);
    }
    
    /**
     * 删除文件
     * 
     * @param fileId 文件ID
     */
    @Transactional
    public void deleteFile(Long fileId) {
        User currentUser = authService.getCurrentUser();
        File file = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("文件", "id", fileId));
        
        // 检查访问权限
        if (!projectRepository.isUserMemberOfProject(file.getProject().getId(), currentUser.getId())) {
            throw new UnauthorizedException("您没有删除该文件的权限");
        }
        
        fileRepository.delete(file);
    }
    
    /**
     * 上传文件到项目
     * 
     * @param projectId 项目ID
     * @param files 上传的文件列表
     * @return 文件响应列表
     */
    @Transactional
    public List<FileResponse> uploadFiles(Long projectId, List<MultipartFile> files) {
        User currentUser = authService.getCurrentUser();
        Project project = getProjectAndCheckAccess(projectId, currentUser);
        
        return files.stream()
                .map(file -> {
                    try {
                        String filename = file.getOriginalFilename();
                        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
                        String path = "/" + filename;
                        
                        // 检查文件路径是否已存在，若存在则添加数字后缀
                        String finalPath = path;
                        int counter = 1;
                        while (fileRepository.existsByProjectIdAndPath(projectId, finalPath)) {
                            int dotIndex = filename.lastIndexOf('.');
                            String nameWithoutExt = dotIndex > 0 ? filename.substring(0, dotIndex) : filename;
                            String extension = dotIndex > 0 ? filename.substring(dotIndex) : "";
                            finalPath = "/" + nameWithoutExt + "_" + counter + extension;
                            counter++;
                        }
                        
                        // 根据文件名确定语言
                        String language = determineLanguage(filename);
                        
                        File newFile = new File();
                        newFile.setName(filename);
                        newFile.setPath(finalPath);
                        newFile.setContent(content);
                        newFile.setLanguage(Language.fromCode(language));
                        newFile.setProject(project);
                        
                        File savedFile = fileRepository.save(newFile);
                        return convertToResponse(savedFile);
                    } catch (IOException e) {
                        throw new RuntimeException("文件读取失败: " + file.getOriginalFilename(), e);
                    }
                })
                .collect(Collectors.toList());
    }
    
    /**
     * 根据文件名确定语言类型
     * 
     * @param filename 文件名
     * @return 语言代码
     */
    private String determineLanguage(String filename) {
        if (filename == null) {
            return "JAVA";
        }
        String lower = filename.toLowerCase();
        if (lower.endsWith(".java")) {
            return "JAVA";
        } else if (lower.endsWith(".py")) {
            return "PYTHON";
        } else if (lower.endsWith(".js")) {
            return "JAVASCRIPT";
        } else if (lower.endsWith(".ts")) {
            return "TYPESCRIPT";
        } else if (lower.endsWith(".cpp") || lower.endsWith(".cxx") || lower.endsWith(".cc")) {
            return "CPP";
        } else if (lower.endsWith(".go")) {
            return "GO";
        } else if (lower.endsWith(".rs")) {
            return "RUST";
        }
        return "JAVA";
    }
    
    /**
     * 根据路径获取文件
     * 
     * @param projectId 项目ID
     * @param path 文件路径
     * @return 文件响应
     */
    public FileResponse getFileByPath(Long projectId, String path) {
        User currentUser = authService.getCurrentUser();
        getProjectAndCheckAccess(projectId, currentUser);
        
        File file = fileRepository.findByProjectIdAndPath(projectId, path)
                .orElseThrow(() -> new ResourceNotFoundException("文件", "path", path));
        
        return convertToResponse(file);
    }
    
    /**
     * 获取项目并检查访问权限
     * 
     * @param projectId 项目ID
     * @param user 用户
     * @return 项目
     */
    private Project getProjectAndCheckAccess(Long projectId, User user) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("项目", "id", projectId));
        
        if (!projectRepository.isUserMemberOfProject(projectId, user.getId())) {
            throw new UnauthorizedException("您没有访问该项目的权限");
        }
        
        return project;
    }
    
    /**
     * 转换为响应DTO
     * 
     * @param file 文件
     * @return 文件响应
     */
    private FileResponse convertToResponse(File file) {
        long size = file.getContent() != null ? file.getContent().getBytes().length : 0;
        
        return FileResponse.builder()
                .id(file.getId())
                .name(file.getName())
                .path(file.getPath())
                .content(file.getContent())
                .language(file.getLanguage())
                .projectId(file.getProject().getId())
                .createdAt(file.getCreatedAt())
                .updatedAt(file.getUpdatedAt())
                .size(size)
                .build();
    }
}