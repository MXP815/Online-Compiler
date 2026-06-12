package com.onlinecompiler.repository;

import com.onlinecompiler.entity.Collaborator;
import com.onlinecompiler.entity.Project;
import com.onlinecompiler.entity.User;
import com.onlinecompiler.constant.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 协作者数据访问接口
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Repository
public interface CollaboratorRepository extends JpaRepository<Collaborator, Long> {
    
    /**
     * 根据项目查找协作者
     * 
     * @param project 项目对象
     * @return 协作者列表
     */
    List<Collaborator> findByProject(Project project);
    
    /**
     * 根据项目ID查找协作者
     * 
     * @param projectId 项目ID
     * @return 协作者列表
     */
    List<Collaborator> findByProjectId(Long projectId);
    
    /**
     * 根据协作用户查找协作记录
     * 
     * @param collaborator 协作用户
     * @return 协作记录列表
     */
    List<Collaborator> findByCollaborator(User collaborator);
    
    /**
     * 根据用户ID查找协作记录
     * 
     * @param collaboratorId 用户ID
     * @return 协作记录列表
     */
    List<Collaborator> findByCollaboratorId(Long collaboratorId);
    
    /**
     * 查找项目中的特定协作者
     * 
     * @param projectId 项目ID
     * @param collaboratorId 协作者ID
     * @return 协作记录
     */
    Optional<Collaborator> findByProjectIdAndCollaboratorId(Long projectId, Long collaboratorId);
    
    /**
     * 检查用户是否是项目的协作者
     * 
     * @param projectId 项目ID
     * @param collaboratorId 协作者ID
     * @return 是否是协作者
     */
    boolean existsByProjectIdAndCollaboratorId(Long projectId, Long collaboratorId);
    
    /**
     * 根据项目ID和角色查找协作者
     * 
     * @param projectId 项目ID
     * @param role 角色
     * @return 协作者列表
     */
    List<Collaborator> findByProjectIdAndRole(Long projectId, Role role);
    
    /**
     * 删除项目的所有协作者
     * 
     * @param projectId 项目ID
     */
    void deleteByProjectId(Long projectId);
    
    /**
     * 统计项目的协作者数量
     * 
     * @param projectId 项目ID
     * @return 协作者数量
     */
    @Query("SELECT COUNT(c) FROM Collaborator c WHERE c.project.id = :projectId")
    long countByProjectId(@Param("projectId") Long projectId);
}