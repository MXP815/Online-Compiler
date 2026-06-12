package com.onlinecompiler.repository;

import com.onlinecompiler.entity.ProjectShare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 项目分享仓库
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Repository
public interface ProjectShareRepository extends JpaRepository<ProjectShare, Long> {
    
    /**
     * 根据分享令牌查找分享记录
     */
    Optional<ProjectShare> findByShareToken(String shareToken);
    
    /**
     * 根据项目ID查找所有分享记录
     */
    List<ProjectShare> findByProjectId(Long projectId);
    
    /**
     * 根据项目ID和用户ID查找分享记录
     */
    List<ProjectShare> findByProjectIdAndSharedById(Long projectId, Long userId);
    
    /**
     * 根据分享令牌查找有效的分享记录（未过期且启用）
     */
    @Query("SELECT s FROM ProjectShare s WHERE s.shareToken = :token AND s.enabled = true AND (s.expireTime IS NULL OR s.expireTime > :now)")
    Optional<ProjectShare> findValidShareByToken(@Param("token") String token, @Param("now") LocalDateTime now);
    
    /**
     * 更新访问次数
     */
    @Modifying
    @Query("UPDATE ProjectShare s SET s.visitCount = s.visitCount + 1 WHERE s.id = :id")
    void incrementVisitCount(@Param("id") Long id);
    
    /**
     * 禁用项目的所有分享链接
     */
    @Modifying
    @Query("UPDATE ProjectShare s SET s.enabled = false WHERE s.project.id = :projectId")
    void disableAllByProjectId(@Param("projectId") Long projectId);
    
    /**
     * 删除过期的分享记录
     */
    @Modifying
    @Query("DELETE FROM ProjectShare s WHERE s.expireTime IS NOT NULL AND s.expireTime < :now")
    void deleteExpiredShares(@Param("now") LocalDateTime now);
}
