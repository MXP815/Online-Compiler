package com.onlinecompiler.service;

import com.onlinecompiler.dto.request.ProjectCreateRequest;
import com.onlinecompiler.dto.request.ProjectUpdateRequest;
import com.onlinecompiler.dto.response.ProjectResponse;
import com.onlinecompiler.entity.Collaborator;
import com.onlinecompiler.entity.Project;
import com.onlinecompiler.entity.User;
import com.onlinecompiler.exception.ResourceNotFoundException;
import com.onlinecompiler.exception.UnauthorizedException;
import com.onlinecompiler.repository.CollaboratorRepository;
import com.onlinecompiler.repository.FileRepository;
import com.onlinecompiler.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 项目服务类
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
public class ProjectService {
    
    private final ProjectRepository projectRepository;
    private final CollaboratorRepository collaboratorRepository;
    private final FileRepository fileRepository;
    private final AuthService authService;
    
    /**
     * 创建项目
     * 
     * @param request 项目创建请求
     * @return 项目响应
     */
    @Transactional
    public ProjectResponse createProject(ProjectCreateRequest request) {
        User currentUser = authService.getCurrentUser();
        
        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setLanguage(request.getLanguage());
        project.setOwner(currentUser);
        
        Project savedProject = projectRepository.save(project);
        
        return convertToResponse(savedProject, currentUser);
    }
    
    /**
     * 获取项目详情
     * 
     * @param projectId 项目ID
     * @return 项目响应
     */
    public ProjectResponse getProjectById(Long projectId) {
        User currentUser = authService.getCurrentUser();
        Project project = getProjectAndCheckAccess(projectId, currentUser);
        
        return convertToResponse(project, currentUser);
    }
    
    /**
     * 获取用户的所有项目
     * 
     * @return 项目列表
     */
    public List<ProjectResponse> getUserProjects() {
        User currentUser = authService.getCurrentUser();
        List<Project> projects = projectRepository.findAllProjectsByUserId(currentUser.getId());
        
        return projects.stream()
                .map(project -> convertToResponse(project, currentUser))
                .collect(Collectors.toList());
    }
    
    /**
     * 更新项目
     * 
     * @param projectId 项目ID
     * @param request 项目更新请求
     * @return 项目响应
     */
    @Transactional
    public ProjectResponse updateProject(Long projectId, ProjectUpdateRequest request) {
        User currentUser = authService.getCurrentUser();
        Project project = getProjectAndCheckOwnership(projectId, currentUser);
        
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        
        Project updatedProject = projectRepository.save(project);
        
        return convertToResponse(updatedProject, currentUser);
    }
    
    /**
     * 删除项目
     * 
     * @param projectId 项目ID
     */
    @Transactional
    public void deleteProject(Long projectId) {
        User currentUser = authService.getCurrentUser();
        Project project = getProjectAndCheckOwnership(projectId, currentUser);
        
        // 删除项目的所有文件
        fileRepository.deleteByProjectId(projectId);
        
        // 删除项目的所有协作者
        collaboratorRepository.deleteByProjectId(projectId);
        
        // 删除项目
        projectRepository.delete(project);
    }
    
    /**
     * 添加协作者
     * 
     * @param projectId 项目ID
     * @param collaboratorId 协作者ID
     */
    @Transactional
    public void addCollaborator(Long projectId, Long collaboratorId) {
        User currentUser = authService.getCurrentUser();
        Project project = getProjectAndCheckOwnership(projectId, currentUser);
        
        if (collaboratorRepository.existsByProjectIdAndCollaboratorId(projectId, collaboratorId)) {
            throw new IllegalArgumentException("该用户已经是项目协作者");
        }
        
        Collaborator collaborator = new Collaborator();
        collaborator.setProject(project);
        collaborator.setCollaborator(new User()); // 这里需要根据ID获取用户
        collaborator.getCollaborator().setId(collaboratorId);
        
        collaboratorRepository.save(collaborator);
    }
    
    /**
     * 移除协作者
     * 
     * @param projectId 项目ID
     * @param collaboratorId 协作者ID
     */
    @Transactional
    public void removeCollaborator(Long projectId, Long collaboratorId) {
        User currentUser = authService.getCurrentUser();
        getProjectAndCheckOwnership(projectId, currentUser);
        
        Collaborator collaborator = collaboratorRepository.findByProjectIdAndCollaboratorId(projectId, collaboratorId)
                .orElseThrow(() -> new ResourceNotFoundException("协作者", "id", collaboratorId));
        
        collaboratorRepository.delete(collaborator);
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
     * 获取项目并检查所有权
     * 
     * @param projectId 项目ID
     * @param user 用户
     * @return 项目
     */
    private Project getProjectAndCheckOwnership(Long projectId, User user) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("项目", "id", projectId));
        
        if (!project.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("只有项目所有者才能执行此操作");
        }
        
        return project;
    }
    
    /**
     * 转换为响应DTO
     * 
     * @param project 项目
     * @param currentUser 当前用户
     * @return 项目响应
     */
    private ProjectResponse convertToResponse(Project project, User currentUser) {
        boolean isOwner = project.getOwner().getId().equals(currentUser.getId());
        String userRole = isOwner ? "OWNER" : "COLLABORATOR";
        
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .language(project.getLanguage())
                .ownerId(project.getOwner().getId())
                .ownerUsername(project.getOwner().getUsername())
                .fileCount(project.getFiles().size())
                .collaboratorCount(project.getCollaborators().size())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .isOwner(isOwner)
                .userRole(userRole)
                .build();
    }
}