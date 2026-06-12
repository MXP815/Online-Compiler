package com.onlinecompiler.service;

import com.onlinecompiler.config.CompilerConfig;
import com.onlinecompiler.dto.request.CompileRequest;
import com.onlinecompiler.dto.response.CompileResponse;
import com.onlinecompiler.entity.File;
import com.onlinecompiler.entity.Project;
import com.onlinecompiler.entity.User;
import com.onlinecompiler.exception.CompilationException;
import com.onlinecompiler.exception.ResourceNotFoundException;
import com.onlinecompiler.exception.UnauthorizedException;
import com.onlinecompiler.repository.FileRepository;
import com.onlinecompiler.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

/**
 * 编译服务类
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CompileService {
    
    private final FileRepository fileRepository;
    private final ProjectRepository projectRepository;
    private final AuthService authService;
    private final JavaCompilerService javaCompilerService;
    private final CompilerConfig compilerConfig;
    
    // 用于存储正在进行和已完成的编译任务
    private final Map<String, CompileResponse> taskResults = new ConcurrentHashMap<>();
    // 用于存储取消标志
    private final Map<String, Boolean> cancelledTasks = new ConcurrentHashMap<>();
    
    /**
     * 提交编译任务（同步方式，用于简单的编译执行）
     * 
     * @param request 编译请求
     * @return 编译响应
     */
    @Transactional
    public CompileResponse compileCode(CompileRequest request) {
        User currentUser = authService.getCurrentUser();
        
        // 将字符串ID转换为Long
        Long projectId = Long.parseLong(request.getProjectId());
        Long fileId = Long.parseLong(request.getMainFileId());
        
        // 验证项目访问权限
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("项目", "id", projectId));
        
        if (!projectRepository.isUserMemberOfProject(projectId, currentUser.getId())) {
            throw new UnauthorizedException("您没有访问该项目的权限");
        }
        
        // 获取主文件
        File mainFile = fileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("文件", "id", fileId));
        
        // 验证文件是否属于该项目
        if (!mainFile.getProject().getId().equals(projectId)) {
            throw new IllegalArgumentException("文件不属于指定项目");
        }
        
        // 生成任务ID
        String taskId = UUID.randomUUID().toString();
        
        try {
            // 使用带超时的编译执行
            CompileResponse response = executeCompilationWithTimeout(taskId, request, mainFile);
            taskResults.put(taskId, response);
            return response;
            
        } catch (TimeoutException e) {
            log.warn("编译任务超时: {}", taskId);
            CompileResponse timeoutResponse = CompileResponse.builder()
                    .taskId(taskId)
                    .projectId(request.getProjectId())
                    .fileId(request.getMainFileId())
                    .status("TIMEOUT")
                    .errorMessage("编译执行超时（超过 " + compilerConfig.getRequestTimeout() + "ms）")
                    .createdAt(LocalDateTime.now())
                    .completedAt(LocalDateTime.now())
                    .exitCode(-1)
                    .build();
            taskResults.put(taskId, timeoutResponse);
            return timeoutResponse;
            
        } catch (Exception e) {
            log.error("编译失败: {}", e.getMessage(), e);
            CompileResponse errorResponse = CompileResponse.builder()
                    .taskId(taskId)
                    .projectId(request.getProjectId())
                    .fileId(request.getMainFileId())
                    .status("FAILED")
                    .errorMessage(e.getMessage())
                    .createdAt(LocalDateTime.now())
                    .completedAt(LocalDateTime.now())
                    .exitCode(1)
                    .build();
            taskResults.put(taskId, errorResponse);
            return errorResponse;
        }
    }
    
    /**
     * 执行编译并设置总超时时间
     */
    private CompileResponse executeCompilationWithTimeout(String taskId, CompileRequest request, File mainFile) 
            throws TimeoutException, InterruptedException, ExecutionException {
        
        ExecutorService executor = Executors.newSingleThreadExecutor();
        
        try {
            CompletableFuture<CompileResponse> future = CompletableFuture.supplyAsync(() -> {
                return simulateCompilation(taskId, request, mainFile);
            }, executor);
            
            // 设置总超时时间（包括编译和执行）
            long timeout = request.getTimeout() != null ? request.getTimeout() : compilerConfig.getRequestTimeout();
            return future.get(timeout, TimeUnit.MILLISECONDS);
            
        } catch (TimeoutException e) {
            cancelledTasks.put(taskId, true);
            throw e;
        } finally {
            executor.shutdownNow();
        }
    }
    
    /**
     * 执行真实的编译过程
     * 
     * @param taskId 任务ID
     * @param request 编译请求
     * @param mainFile 主文件
     * @return 编译响应
     */
    private CompileResponse simulateCompilation(String taskId, CompileRequest request, File mainFile) {
        LocalDateTime startTime = LocalDateTime.now();
        long startMillis = System.currentTimeMillis();
        
        try {
            // 检查任务是否已取消
            if (cancelledTasks.getOrDefault(taskId, false)) {
                return CompileResponse.builder()
                        .taskId(taskId)
                        .projectId(request.getProjectId())
                        .fileId(request.getMainFileId())
                        .status("CANCELLED")
                        .errorMessage("任务已取消")
                        .createdAt(startTime)
                        .completedAt(LocalDateTime.now())
                        .exitCode(-1)
                        .build();
            }
            
            // 从文件名中提取类名（去掉.java扩展名）
            String fileName = mainFile.getName();
            String className;
            int lastDotIndex = fileName.lastIndexOf('.');
            if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
                // 文件名包含有效的扩展名
                className = fileName.substring(0, lastDotIndex);
            } else {
                // 文件名没有扩展名或以.开头，直接使用整个文件名作为类名
                className = fileName;
            }
            
            // 使用真正的Java编译器编译和执行
            // 设置单个编译/执行步骤的超时，比总超时短一些
            long stepTimeout = request.getTimeout() != null ? 
                    Math.min(request.getTimeout(), compilerConfig.getTimeout()) : 
                    compilerConfig.getTimeout();
            
            JavaCompilerService.ExecutionResult executionResult = javaCompilerService.compileAndRun(
                    className,
                    mainFile.getContent(),
                    request.getInput(),
                    stepTimeout
            );
            
            long executionTime = System.currentTimeMillis() - startMillis;
            if (executionTime < 0) executionTime = 0;
            
            LocalDateTime endTime = LocalDateTime.now();
            
            return CompileResponse.builder()
                    .taskId(taskId)
                    .projectId(request.getProjectId())
                    .fileId(request.getMainFileId())
                    .status(executionResult.isSuccess() ? "SUCCESS" : "FAILED")
                    .compileOutput(executionResult.getCompileOutput())
                    .executionOutput(executionResult.getExecutionOutput())
                    .errorOutput(executionResult.getErrorMessage())
                    .exitCode(executionResult.getExitCode())
                    .executionTime(executionTime)
                    .memoryUsage(1024L)
                    .createdAt(startTime)
                    .completedAt(endTime)
                    .errorMessage(executionResult.getErrorMessage())
                    .build();
                    
        } catch (Exception e) {
            log.error("编译执行失败: {}", e.getMessage(), e);
            LocalDateTime endTime = LocalDateTime.now();
            return CompileResponse.builder()
                    .taskId(taskId)
                    .projectId(request.getProjectId())
                    .fileId(request.getMainFileId())
                    .status("FAILED")
                    .errorMessage(e.getMessage())
                    .createdAt(startTime)
                    .completedAt(endTime)
                    .exitCode(1)
                    .build();
        }
    }
    
    /**
     * 获取编译结果
     * 
     * @param taskId 任务ID
     * @return 编译响应
     */
    public CompileResponse getCompileResult(String taskId) {
        return taskResults.getOrDefault(taskId, CompileResponse.builder()
                .taskId(taskId)
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build());
    }
    
    /**
     * 取消编译任务
     * 
     * @param taskId 任务ID
     */
    public void cancelCompileTask(String taskId) {
        cancelledTasks.put(taskId, true);
        log.info("取消编译任务: {}", taskId);
    }
}