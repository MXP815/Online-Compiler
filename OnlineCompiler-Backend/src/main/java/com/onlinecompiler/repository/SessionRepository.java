package com.onlinecompiler.repository;

import com.onlinecompiler.entity.Session;
import com.onlinecompiler.entity.Project;
import com.onlinecompiler.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 会话数据访问接口
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
    
    /**
     * 根据项目查找活跃会话
     * 
     * @param project 项目对象
     * @return 会话列表
     */
    List<Session> findByProject(Project project);
    
    /**
     * 根据项目ID查找活跃会话
     * 
     * @param projectId 项目ID
     * @return 会话列表
     */
    List<Session> findByProjectId(Long projectId);
    
    /**
     * 根据用户查找会话
     * 
     * @param user 用户对象
     * @return 会话列表
     */
    List<Session> findByUser(User user);
    
    /**
     * 根据用户ID查找会话
     * 
     * @param userId 用户ID
     * @return 会话列表
     */
    List<Session> findByUserId(Long userId);
    
    /**
     * 根据项目ID和用户ID查找会话
     * 
     * @param projectId 项目ID
     * @param userId 用户ID
     * @return 会话对象
     */
    Optional<Session> findByProjectIdAndUserId(Long projectId, Long userId);
    
    /**
     * 根据Socket ID查找会话
     * 
     * @param socketId WebSocket会话ID
     * @return 会话对象
     */
    Optional<Session> findBySocketId(String socketId);
    
    /**
     * 根据项目ID和状态查找会话
     * 
     * @param projectId 项目ID
     * @param status 会话状态
     * @return 会话列表
     */
    List<Session> findByProjectIdAndStatus(Long projectId, String status);
    
    /**
     * 查找指定时间后活跃的会话
     * 
     * @param lastActive 最后活跃时间
     * @return 会话列表
     */
    List<Session> findByLastActiveAfter(LocalDateTime lastActive);
    
    /**
     * 查找指定时间前活跃的会话（用于清理过期会话）
     * 
     * @param lastActive 最后活跃时间
     * @return 会话列表
     */
    List<Session> findByLastActiveBefore(LocalDateTime lastActive);
    
    /**
     * 统计项目的活跃会话数量
     * 
     * @param projectId 项目ID
     * @return 活跃会话数量
     */
    @Query("SELECT COUNT(s) FROM Session s WHERE s.project.id = :projectId AND s.status = 'ACTIVE'")
    long countActiveSessionsByProjectId(@Param("projectId") Long projectId);
    
    /**
     * 删除项目的所有会话
     * 
     * @param projectId 项目ID
     */
    void deleteByProjectId(Long projectId);
    
    /**
     * 删除用户的所有会话
     * 
     * @param userId 用户ID
     */
    void deleteByUserId(Long userId);
}