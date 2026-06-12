package com.onlinecompiler.controller;

import com.onlinecompiler.dto.request.FileCreateRequest;
import com.onlinecompiler.dto.request.FileUpdateRequest;
import com.onlinecompiler.dto.response.ApiResponse;
import com.onlinecompiler.dto.response.FileResponse;
import com.onlinecompiler.service.FileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件控制器
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FileController {
    
    private final FileService fileService;
    
    /**
     * 创建文件
     * 
     * @param projectId 项目ID
     * @param request 文件创建请求
     * @return 文件响应
     */
    @PostMapping("/projects/{projectId}/files")
    public ResponseEntity<ApiResponse<FileResponse>> createFile(
            @PathVariable Long projectId,
            @Valid @RequestBody FileCreateRequest request) {
        FileResponse response = fileService.createFile(projectId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "文件创建成功"));
    }
    
    /**
     * 获取文件详情（通过项目ID和文件ID）
     * 
     * @param projectId 项目ID
     * @param fileId 文件ID
     * @return 文件响应
     */
    @GetMapping("/projects/{projectId}/files/file/{fileId}")
    public ResponseEntity<ApiResponse<FileResponse>> getFileByProject(
            @PathVariable Long projectId,
            @PathVariable Long fileId) {
        FileResponse response = fileService.getFileById(fileId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * 获取文件详情（直接通过文件ID）
     * 
     * @param fileId 文件ID
     * @return 文件响应
     */
    @GetMapping("/files/{fileId}")
    public ResponseEntity<ApiResponse<FileResponse>> getFile(@PathVariable Long fileId) {
        FileResponse response = fileService.getFileById(fileId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * 获取项目的所有文件
     * 
     * @param projectId 项目ID
     * @return 文件列表
     */
    @GetMapping("/projects/{projectId}/files")
    public ResponseEntity<ApiResponse<List<FileResponse>>> getProjectFiles(@PathVariable Long projectId) {
        List<FileResponse> files = fileService.getProjectFiles(projectId);
        return ResponseEntity.ok(ApiResponse.success(files));
    }
    
    /**
     * 根据路径获取文件
     * 
     * @param projectId 项目ID
     * @param path 文件路径
     * @return 文件响应
     */
    @GetMapping("/projects/{projectId}/files/path/**")
    public ResponseEntity<ApiResponse<FileResponse>> getFileByPath(
            @PathVariable Long projectId,
            @RequestParam String path) {
        FileResponse response = fileService.getFileByPath(projectId, path);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * 更新文件（通过项目ID和文件ID）
     * 
     * @param projectId 项目ID
     * @param fileId 文件ID
     * @param request 文件更新请求
     * @return 文件响应
     */
    @PutMapping("/projects/{projectId}/files/file/{fileId}")
    public ResponseEntity<ApiResponse<FileResponse>> updateFileByProject(
            @PathVariable Long projectId,
            @PathVariable Long fileId,
            @Valid @RequestBody FileUpdateRequest request) {
        FileResponse response = fileService.updateFile(fileId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "文件更新成功"));
    }
    
    /**
     * 更新文件（直接通过文件ID）
     * 
     * @param fileId 文件ID
     * @param request 文件更新请求
     * @return 文件响应
     */
    @PutMapping("/files/{fileId}")
    public ResponseEntity<ApiResponse<FileResponse>> updateFile(
            @PathVariable Long fileId,
            @Valid @RequestBody FileUpdateRequest request) {
        FileResponse response = fileService.updateFile(fileId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "文件更新成功"));
    }
    
    /**
     * 删除文件（通过项目ID和文件ID）
     * 
     * @param projectId 项目ID
     * @param fileId 文件ID
     * @return 响应
     */
    @DeleteMapping("/projects/{projectId}/files/file/{fileId}")
    public ResponseEntity<ApiResponse<Void>> deleteFileByProject(
            @PathVariable Long projectId,
            @PathVariable Long fileId) {
        fileService.deleteFile(fileId);
        return ResponseEntity.ok(ApiResponse.success(null, "文件删除成功"));
    }
    
    /**
     * 删除文件（直接通过文件ID）
     * 
     * @param fileId 文件ID
     * @return 响应
     */
    @DeleteMapping("/files/{fileId}")
    public ResponseEntity<ApiResponse<Void>> deleteFile(@PathVariable Long fileId) {
        fileService.deleteFile(fileId);
        return ResponseEntity.ok(ApiResponse.success(null, "文件删除成功"));
    }
    
    /**
     * 上传文件到项目
     * 
     * @param projectId 项目ID
     * @param files 上传的文件
     * @return 文件列表
     */
    @PostMapping("/projects/{projectId}/files/upload")
    public ResponseEntity<ApiResponse<List<FileResponse>>> uploadFiles(
            @PathVariable Long projectId,
            @RequestParam("files") List<MultipartFile> files) {
        List<FileResponse> responses = fileService.uploadFiles(projectId, files);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(responses, "文件上传成功"));
    }
}