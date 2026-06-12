package com.onlinecompiler.repository;

import com.onlinecompiler.entity.File;
import com.onlinecompiler.entity.Project;
import com.onlinecompiler.constant.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 文件数据访问接口
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Repository
public interface FileRepository extends JpaRepository<File, Long> {
    
    /**
     * 根据项目查找文件
     * 
     * @param project 项目对象
     * @return 文件列表
     */
    List<File> findByProject(Project project);
    
    /**
     * 根据项目ID查找文件
     * 
     * @param projectId 项目ID
     * @return 文件列表
     */
    List<File> findByProjectId(Long projectId);
    
    /**
     * 根据项目ID和路径查找文件
     * 
     * @param projectId 项目ID
     * @param path 文件路径
     * @return 文件对象
     */
    Optional<File> findByProjectIdAndPath(Long projectId, String path);
    
    /**
     * 根据项目ID和文件名查找文件
     * 
     * @param projectId 项目ID
     * @param name 文件名
     * @return 文件列表
     */
    List<File> findByProjectIdAndName(Long projectId, String name);
    
    /**
     * 根据项目ID和语言查找文件
     * 
     * @param projectId 项目ID
     * @param language 编程语言
     * @return 文件列表
     */
    List<File> findByProjectIdAndLanguage(Long projectId, Language language);
    
    /**
     * 检查项目中是否存在指定路径的文件
     * 
     * @param projectId 项目ID
     * @param path 文件路径
     * @return 是否存在
     */
    boolean existsByProjectIdAndPath(Long projectId, String path);
    
    /**
     * 删除项目的所有文件
     * 
     * @param projectId 项目ID
     */
    void deleteByProjectId(Long projectId);
    
    /**
     * 根据路径前缀查找文件（用于查找目录下的文件）
     * 
     * @param projectId 项目ID
     * @param pathPrefix 路径前缀
     * @return 文件列表
     */
    @Query("SELECT f FROM File f WHERE f.project.id = :projectId AND f.path LIKE :pathPrefix")
    List<File> findByProjectIdAndPathStartingWith(@Param("projectId") Long projectId, 
                                                    @Param("pathPrefix") String pathPrefix);
}