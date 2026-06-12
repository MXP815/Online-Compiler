package com.onlinecompiler.repository;

import com.onlinecompiler.entity.Project;
import com.onlinecompiler.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 项目数据访问接口
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    /**
     * 根据所有者查找项目
     * 
     * @param owner 项目所有者
     * @return 项目列表
     */
    List<Project> findByOwner(User owner);
    
    /**
     * 根据所有者ID查找项目
     * 
     * @param ownerId 所有者ID
     * @return 项目列表
     */
    List<Project> findByOwnerId(Long ownerId);
    
    /**
     * 根据项目名称查找项目
     * 
     * @param name 项目名称
     * @return 项目列表
     */
    List<Project> findByNameContaining(String name);
    
    /**
     * 查找用户参与的所有项目（包括拥有的和协作的）
     * 
     * @param userId 用户ID
     * @return 项目列表
     */
    @Query("SELECT DISTINCT p FROM Project p " +
           "LEFT JOIN p.collaborators c " +
           "WHERE p.owner.id = :userId OR c.collaborator.id = :userId")
    List<Project> findAllProjectsByUserId(@Param("userId") Long userId);
    
    /**
     * 检查用户是否是项目成员
     * 
     * @param projectId 项目ID
     * @param userId 用户ID
     * @return 是否是成员
     */
    @Query("SELECT COUNT(p) > 0 FROM Project p " +
           "LEFT JOIN p.collaborators c " +
           "WHERE p.id = :projectId AND (p.owner.id = :userId OR c.collaborator.id = :userId)")
    boolean isUserMemberOfProject(@Param("projectId") Long projectId, @Param("userId") Long userId);
}