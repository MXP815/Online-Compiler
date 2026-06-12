package com.onlinecompiler.controller;

import com.onlinecompiler.dto.request.CompileRequest;
import com.onlinecompiler.dto.response.ApiResponse;
import com.onlinecompiler.dto.response.CompileResponse;
import com.onlinecompiler.service.CompileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 编译控制器
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/compile")
@RequiredArgsConstructor
public class CompileController {
    
    private final CompileService compileService;
    
    /**
     * 提交编译任务
     * 
     * @param request 编译请求
     * @return 编译响应
     */
    @PostMapping
    public ResponseEntity<ApiResponse<CompileResponse>> compile(
            @Valid @RequestBody CompileRequest request) {
        CompileResponse response = compileService.compileCode(request);
        return ResponseEntity.ok(ApiResponse.success(response, "编译任务已提交"));
    }
    
    /**
     * 编译并运行代码
     * 
     * @param request 编译请求
     * @return 编译响应
     */
    @PostMapping("/run")
    public ResponseEntity<ApiResponse<CompileResponse>> compileAndRun(
            @Valid @RequestBody CompileRequest request) {
        CompileResponse response = compileService.compileCode(request);
        return ResponseEntity.ok(ApiResponse.success(response, "编译任务已提交"));
    }
    
    /**
     * 获取编译结果
     * 
     * @param taskId 任务ID
     * @return 编译响应
     */
    @GetMapping("/{taskId}")
    public ResponseEntity<ApiResponse<CompileResponse>> getCompileResult(@PathVariable String taskId) {
        CompileResponse response = compileService.getCompileResult(taskId);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    /**
     * 取消编译任务
     * 
     * @param taskId 任务ID
     * @return 响应
     */
    @DeleteMapping("/{taskId}")
    public ResponseEntity<ApiResponse<Void>> cancelCompileTask(@PathVariable String taskId) {
        compileService.cancelCompileTask(taskId);
        return ResponseEntity.ok(ApiResponse.success(null, "编译任务已取消"));
    }
}