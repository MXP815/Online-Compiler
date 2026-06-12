package com.onlinecompiler.websocket;

import com.onlinecompiler.constant.WebSocketTopic;
import com.onlinecompiler.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket协同编辑处理器
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class CollaborationHandler {
    
    private final SimpMessagingTemplate messagingTemplate;
    private final AuthService authService;
    
    /**
     * 处理文本变更
     * 
     * @param projectId 项目ID
     * @param message 消息内容
     * @param headerAccessor 消息头访问器
     */
    @MessageMapping("/collaboration/{projectId}/text-change")
    @SendTo(WebSocketTopic.TEXT_CHANGE)
    public Map<String, Object> handleTextChange(
            @DestinationVariable Long projectId,
            @Payload Map<String, Object> message,
            SimpMessageHeaderAccessor headerAccessor) {
        
        log.info("收到项目 {} 的文本变更消息", projectId);
        
        // 获取当前用户信息
        try {
            var currentUser = authService.getCurrentUser();
            message.put("userId", currentUser.getId());
            message.put("username", currentUser.getUsername());
            message.put("timestamp", System.currentTimeMillis());
        } catch (Exception e) {
            log.warn("无法获取当前用户信息: {}", e.getMessage());
        }
        
        return message;
    }
    
    /**
     * 处理光标移动
     * 
     * @param projectId 项目ID
     * @param message 消息内容
     */
    @MessageMapping("/collaboration/{projectId}/cursor-move")
    @SendTo(WebSocketTopic.CURSOR_MOVE)
    public Map<String, Object> handleCursorMove(
            @DestinationVariable Long projectId,
            @Payload Map<String, Object> message) {
        
        log.debug("收到项目 {} 的光标移动消息", projectId);
        
        try {
            var currentUser = authService.getCurrentUser();
            message.put("userId", currentUser.getId());
            message.put("username", currentUser.getUsername());
        } catch (Exception e) {
            log.warn("无法获取当前用户信息: {}", e.getMessage());
        }
        
        return message;
    }
    
    /**
     * 处理用户加入项目
     * 
     * @param projectId 项目ID
     * @param headerAccessor 消息头访问器
     */
    @MessageMapping("/project/{projectId}/join")
    public void handleUserJoin(
            @DestinationVariable Long projectId,
            SimpMessageHeaderAccessor headerAccessor) {
        
        String sessionId = headerAccessor.getSessionId();
        log.info("用户会话 {} 加入项目 {}", sessionId, projectId);
        
        try {
            var currentUser = authService.getCurrentUser();
            
            Map<String, Object> message = new HashMap<>();
            message.put("userId", currentUser.getId());
            message.put("username", currentUser.getUsername());
            message.put("email", currentUser.getEmail());
            message.put("sessionId", sessionId);
            message.put("timestamp", System.currentTimeMillis());
            
            // 广播用户加入消息
            String topic = WebSocketTopic.buildProjectTopic(WebSocketTopic.USER_JOINED, projectId);
            messagingTemplate.convertAndSend(topic, message);
            
        } catch (Exception e) {
            log.error("处理用户加入失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 处理用户离开项目
     * 
     * @param projectId 项目ID
     * @param headerAccessor 消息头访问器
     */
    @MessageMapping("/project/{projectId}/leave")
    public void handleUserLeave(
            @DestinationVariable Long projectId,
            SimpMessageHeaderAccessor headerAccessor) {
        
        String sessionId = headerAccessor.getSessionId();
        log.info("用户会话 {} 离开项目 {}", sessionId, projectId);
        
        try {
            var currentUser = authService.getCurrentUser();
            
            Map<String, Object> message = new HashMap<>();
            message.put("userId", currentUser.getId());
            message.put("username", currentUser.getUsername());
            message.put("sessionId", sessionId);
            message.put("timestamp", System.currentTimeMillis());
            
            // 广播用户离开消息
            String topic = WebSocketTopic.buildProjectTopic(WebSocketTopic.USER_LEFT, projectId);
            messagingTemplate.convertAndSend(topic, message);
            
        } catch (Exception e) {
            log.error("处理用户离开失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 处理编译请求
     * 
     * @param message 编译请求消息
     */
    @MessageMapping("/compile/request")
    public void handleCompileRequest(@Payload Map<String, Object> message) {
        log.info("收到编译请求: {}", message);
        
        // 这里应该调用编译服务处理编译请求
        // 编译结果通过WebSocket返回给客户端
        
        try {
            String taskId = (String) message.get("taskId");
            Long projectId = Long.valueOf(message.get("projectId").toString());
            
            // 模拟编译结果
            Map<String, Object> result = new HashMap<>();
            result.put("taskId", taskId);
            result.put("status", "SUCCESS");
            result.put("output", "编译成功");
            result.put("timestamp", System.currentTimeMillis());
            
            String topic = WebSocketTopic.buildTaskTopic(WebSocketTopic.COMPILE_RESULT, taskId);
            messagingTemplate.convertAndSend(topic, result);
            
        } catch (Exception e) {
            log.error("处理编译请求失败: {}", e.getMessage(), e);
        }
    }
}