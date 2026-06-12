package com.onlinecompiler.controller;

import com.onlinecompiler.dto.request.ProjectCreateRequest;
import com.onlinecompiler.dto.request.ProjectUpdateRequest;
import com.onlinecompiler.dto.response.ApiResponse;
import com.onlinecompiler.dto.response.ProjectResponse;
import com.onlinecompiler.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目控制器
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {
    
    private final ProjectService projectService;
    
    /**
     * 创建项目
     * 
     * @param request 项目创建请求
     * @return 项目响应
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ProjectResponse>> createProject(@Valid @RequestBody ProjectCreateRequest request) {
        ProjectResponse response = projectService.createProject(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "项目创建成功"));
    }
    
    /**
     * 获取项目详情
     * 
     * @param projectId 项目ID
     * @return 项目响应
     */
    @GetMapping("/{projectId}")
    public ResponseEntity<ApiResponse<ProjectResponse>> getProject(@PathVariable Long projectId) {
        ProjectResponse response = projectService.getProjectById(projectId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * 获取用户的所有项目
     * 
     * @return 项目列表
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProjectResponse>>> getUserProjects() {
        List<ProjectResponse> projects = projectService.getUserProjects();
        return ResponseEntity.ok(ApiResponse.success(projects));
    }
    
    /**
     * 更新项目
     * 
     * @param projectId 项目ID
     * @param request 项目更新请求
     * @return 项目响应
     */
    @PutMapping("/{projectId}")
    public ResponseEntity<ApiResponse<ProjectResponse>> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectUpdateRequest request) {
        ProjectResponse response = projectService.updateProject(projectId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "项目更新成功"));
    }
    
    /**
     * 删除项目
     * 
     * @param projectId 项目ID
     * @return 响应
     */
    @DeleteMapping("/{projectId}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(@PathVariable Long projectId) {
        projectService.deleteProject(projectId);
        return ResponseEntity.ok(ApiResponse.success(null, "项目删除成功"));
    }
    
    /**
     * 添加协作者
     * 
     * @param projectId 项目ID
     * @param collaboratorId 协作者ID
     * @return 响应
     */
    @PostMapping("/{projectId}/collaborators/{collaboratorId}")
    public ResponseEntity<ApiResponse<Void>> addCollaborator(
            @PathVariable Long projectId,
            @PathVariable Long collaboratorId) {
        projectService.addCollaborator(projectId, collaboratorId);
        return ResponseEntity.ok(ApiResponse.success(null, "协作者添加成功"));
    }
    
    /**
     * 移除协作者
     * 
     * @param projectId 项目ID
     * @param collaboratorId 协作者ID
     * @return 响应
     */
    @DeleteMapping("/{projectId}/collaborators/{collaboratorId}")
    public ResponseEntity<ApiResponse<Void>> removeCollaborator(
            @PathVariable Long projectId,
            @PathVariable Long collaboratorId) {
        projectService.removeCollaborator(projectId, collaboratorId);
        return ResponseEntity.ok(ApiResponse.success(null, "协作者移除成功"));
    }
}