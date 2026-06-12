package com.onlinecompiler.constant;

/**
 * WebSocket主题常量定义
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
public class WebSocketTopic {
    
    // 主题前缀
    public static final String PROJECT_PREFIX = "/topic/project/";
    public static final String COLLABORATION_PREFIX = "/topic/collaboration/";
    public static final String COMPILE_PREFIX = "/topic/compile/";
    public static final String USER_PREFIX = "/topic/user/";
    
    // 项目相关主题
    public static final String PROJECT_CREATED = PROJECT_PREFIX + "created";
    public static final String PROJECT_UPDATED = PROJECT_PREFIX + "updated";
    public static final String PROJECT_DELETED = PROJECT_PREFIX + "deleted";
    
    // 协同编辑主题
    public static final String TEXT_CHANGE = COLLABORATION_PREFIX + "{projectId}/text-change";
    public static final String CURSOR_MOVE = COLLABORATION_PREFIX + "{projectId}/cursor-move";
    public static final String SELECTION_CHANGE = COLLABORATION_PREFIX + "{projectId}/selection-change";
    
    // 用户状态主题
    public static final String USER_JOINED = PROJECT_PREFIX + "{projectId}/user-joined";
    public static final String USER_LEFT = PROJECT_PREFIX + "{projectId}/user-left";
    public static final String USER_STATUS = USER_PREFIX + "status";
    
    // 编译执行主题
    public static final String COMPILE_REQUEST = "/app/compile/request";
    public static final String COMPILE_RESULT = COMPILE_PREFIX + "{taskId}/result";
    public static final String COMPILE_PROGRESS = COMPILE_PREFIX + "{taskId}/progress";
    public static final String EXECUTION_OUTPUT = COMPILE_PREFIX + "{taskId}/output";
    public static final String EXECUTION_ERROR = COMPILE_PREFIX + "{taskId}/error";
    
    // 文件操作主题
    public static final String FILE_CREATED = PROJECT_PREFIX + "{projectId}/file-created";
    public static final String FILE_UPDATED = PROJECT_PREFIX + "{projectId}/file-updated";
    public static final String FILE_DELETED = PROJECT_PREFIX + "{projectId}/file-deleted";
    
    /**
     * 构建项目特定主题
     * 
     * @param template 主题模板
     * @param projectId 项目ID
     * @return 完整主题路径
     */
    public static String buildProjectTopic(String template, Long projectId) {
        return template.replace("{projectId}", String.valueOf(projectId));
    }
    
    /**
     * 构建任务特定主题
     * 
     * @param template 主题模板
     * @param taskId 任务ID
     * @return 完整主题路径
     */
    public static String buildTaskTopic(String template, String taskId) {
        return template.replace("{taskId}", taskId);
    }
}