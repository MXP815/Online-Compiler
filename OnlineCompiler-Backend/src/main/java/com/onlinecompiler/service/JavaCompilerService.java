package com.onlinecompiler.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Java编译器服务
 * 使用ProcessBuilder调用javac和java命令编译和执行Java代码
 *
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Service
@Slf4j
public class JavaCompilerService {

    // 编译超时时间（秒）
    private static final int COMPILE_TIMEOUT_SECONDS = 30;
    // 执行超时时间（秒）
    private static final int RUN_TIMEOUT_SECONDS = 30;

    /**
     * 编译并执行Java代码
     *
     * @param className 类名
     * @param sourceCode Java源代码
     * @param input 程序输入（标准输入）
     * @param timeout 超时时间（毫秒）
     * @return 执行结果
     */
    public ExecutionResult compileAndRun(String className, String sourceCode, String input, long timeout) {
        ExecutionResult result = new ExecutionResult();
        
        File tempDir = null;
        
        try {
            // 创建临时目录
            tempDir = Files.createTempDirectory("javacompiler").toFile();
            log.info("Created temp directory: {}", tempDir.getAbsolutePath());
            
            // 写入源文件
            Path sourcePath = Paths.get(tempDir.getAbsolutePath(), className + ".java");
            Files.writeString(sourcePath, sourceCode, StandardCharsets.UTF_8);
            log.info("Wrote source file: {}", sourcePath);
            
            // 编译阶段
            String compileOutput = compileSource(tempDir.getAbsolutePath(), sourcePath.toString());
            log.info("Compile output: {}", compileOutput);
            
            if (compileOutput.contains("error")) {
                result.setSuccess(false);
                result.setCompileOutput("Compiling " + className + ".java...\n" + compileOutput);
                result.setExitCode(1);
                return result;
            }
            
            result.setCompileOutput("Compiling " + className + ".java...\nBuild successful.\n0 errors, 0 warnings");
            
            // 执行阶段
            String executionOutput = runProgram(tempDir.getAbsolutePath(), className, input);
            log.info("Execution output: {}", executionOutput);
            
            result.setExecutionOutput(executionOutput.trim());
            result.setSuccess(true);
            result.setExitCode(0);
            
        } catch (TimeoutException e) {
            log.error("编译执行超时: {}", e.getMessage());
            result.setSuccess(false);
            result.setErrorMessage("程序执行超时（超过 " + timeout + "ms）");
            result.setExitCode(-1);
        } catch (Exception e) {
            log.error("编译执行失败: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
            result.setExitCode(1);
        } finally {
            // 清理临时目录
            if (tempDir != null && tempDir.exists()) {
                deleteDirectory(tempDir);
            }
        }
        
        return result;
    }

    /**
     * 编译源代码
     */
    private String compileSource(String outputDir, String sourcePath) throws TimeoutException, InterruptedException {
        ProcessBuilder compileBuilder = new ProcessBuilder(
                "javac", "-d", outputDir, "-encoding", "UTF-8", sourcePath
        );
        
        // 设置环境变量
        Map<String, String> env = compileBuilder.environment();
        env.put("LANG", "en_US.UTF-8");
        env.put("JAVA_TOOL_OPTIONS", "-Dfile.encoding=UTF-8");
        compileBuilder.redirectErrorStream(true);
        
        AtomicReference<Process> processRef = new AtomicReference<>();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        
        try {
            Process process = compileBuilder.start();
            processRef.set(process);
            
            StringBuilder output = new StringBuilder();
            Future<String> future = executor.submit(() -> {
                Process p = processRef.get();
                if (p == null) {
                    return output.toString();
                }
                
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        output.append(line).append("\n");
                    }
                } catch (IOException e) {
                    log.warn("读取编译输出失败: {}", e.getMessage());
                }
                return output.toString();
            });
            
            // 等待编译完成或超时
            boolean completed = process.waitFor(COMPILE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            
            if (!completed) {
                process.destroyForcibly();
                throw new TimeoutException("编译超时（超过 " + COMPILE_TIMEOUT_SECONDS + "秒）");
            }
            
            // 等待输出读取完成
            try {
                future.get(5, TimeUnit.SECONDS);
            } catch (TimeoutException | ExecutionException e) {
                log.warn("等待编译输出读取超时");
            }
            
            return output.toString();
        } catch (IOException e) {
            log.error("启动编译进程失败: {}", e.getMessage());
            throw new RuntimeException("启动编译进程失败: " + e.getMessage());
        } finally {
            executor.shutdownNow();
            Process p = processRef.get();
            if (p != null && p.isAlive()) {
                p.destroyForcibly();
            }
        }
    }

    /**
     * 运行编译后的程序
     */
    private String runProgram(String classPath, String className, String input) throws TimeoutException, InterruptedException {
        ProcessBuilder runBuilder = new ProcessBuilder(
                "java", "-cp", classPath, "-Dfile.encoding=UTF-8", className
        );
        
        // 设置环境变量
        Map<String, String> env = runBuilder.environment();
        env.put("LANG", "en_US.UTF-8");
        env.put("LC_ALL", "en_US.UTF-8");
        env.put("JAVA_TOOL_OPTIONS", "-Dfile.encoding=UTF-8");
        runBuilder.redirectErrorStream(true);
        
        AtomicReference<Process> processRef = new AtomicReference<>();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        
        try {
            Process process = runBuilder.start();
            processRef.set(process);
            
            // 写入输入
            if (input != null && !input.isEmpty()) {
                try (OutputStreamWriter writer = new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8)) {
                    writer.write(input);
                    writer.flush();
                } catch (IOException e) {
                    log.warn("写入程序输入失败: {}", e.getMessage());
                }
            }
            
            StringBuilder output = new StringBuilder();
            Future<String> future = executor.submit(() -> {
                Process p = processRef.get();
                if (p == null) {
                    return output.toString();
                }
                
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        output.append(line).append("\n");
                    }
                } catch (IOException e) {
                    log.warn("读取程序输出失败: {}", e.getMessage());
                }
                return output.toString();
            });
            
            // 等待程序执行完成或超时
            boolean completed = process.waitFor(RUN_TIMEOUT_SECONDS, java.util.concurrent.TimeUnit.SECONDS);
            
            if (!completed) {
                process.destroyForcibly();
                throw new TimeoutException("程序执行超时（超过 " + RUN_TIMEOUT_SECONDS + "秒）");
            }
            
            // 等待输出读取完成
            try {
                future.get(5, java.util.concurrent.TimeUnit.SECONDS);
            } catch (TimeoutException | ExecutionException e) {
                log.warn("等待程序输出读取超时");
            }
            
            return output.toString();
        } catch (IOException e) {
            log.error("启动执行进程失败: {}", e.getMessage());
            throw new RuntimeException("启动执行进程失败: " + e.getMessage());
        } finally {
            executor.shutdownNow();
            Process p = processRef.get();
            if (p != null && p.isAlive()) {
                p.destroyForcibly();
            }
        }
    }

    /**
     * 删除目录
     */
    private void deleteDirectory(File directory) {
        if (directory == null || !directory.exists()) {
            return;
        }
        
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                deleteDirectory(file);
            }
        }
        
        if (!directory.delete()) {
            log.warn("删除目录失败: {}", directory.getAbsolutePath());
        }
    }

    /**
     * 执行结果
     */
    public static class ExecutionResult {
        private boolean success;
        private String compileOutput;
        private String executionOutput;
        private String errorMessage;
        private int exitCode;
        
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        
        public String getCompileOutput() { return compileOutput; }
        public void setCompileOutput(String compileOutput) { this.compileOutput = compileOutput; }
        
        public String getExecutionOutput() { return executionOutput; }
        public void setExecutionOutput(String executionOutput) { this.executionOutput = executionOutput; }
        
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        
        public int getExitCode() { return exitCode; }
        public void setExitCode(int exitCode) { this.exitCode = exitCode; }
    }
}