package com.onlinecompiler.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;
import org.springframework.web.socket.messaging.SessionUnsubscribeEvent;

/**
 * WebSocket事件监听器
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Component
@Slf4j
public class WebSocketEventListener {
    
    /**
     * 处理WebSocket连接建立事件
     */
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        log.info("WebSocket连接建立: sessionId={}", sessionId);
    }
    
    /**
     * 处理WebSocket断开连接事件
     */
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        log.info("WebSocket断开连接: sessionId={}", sessionId);
        
        // 这里可以清理用户会话信息
        // 比如从Redis中移除会话，通知其他用户该用户已离线等
    }
    
    /**
     * 处理用户订阅事件
     */
    @EventListener
    public void handleSessionSubscribeEvent(SessionSubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        String destination = headerAccessor.getDestination();
        log.info("用户订阅主题: sessionId={}, destination={}", sessionId, destination);
        
        // 这里可以记录用户订阅了哪个项目的主题
        // 用于维护在线用户列表
    }
    
    /**
     * 处理用户取消订阅事件
     */
    @EventListener
    public void handleSessionUnsubscribeEvent(SessionUnsubscribeEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        String subscriptionId = headerAccessor.getSubscriptionId();
        log.info("用户取消订阅: sessionId={}, subscriptionId={}", sessionId, subscriptionId);
        
        // 这里可以清理用户的订阅信息
    }
}