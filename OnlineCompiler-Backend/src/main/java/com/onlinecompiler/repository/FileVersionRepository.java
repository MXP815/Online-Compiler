package com.onlinecompiler.repository;

import com.onlinecompiler.entity.FileVersion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 文件版本仓库
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Repository
public interface FileVersionRepository extends JpaRepository<FileVersion, Long> {
    
    /**
     * 根据文件ID查找所有版本（按版本号降序）
     */
    List<FileVersion> findByFileIdOrderByVersionNumberDesc(Long fileId);
    
    /**
     * 根据文件ID分页查找版本
     */
    Page<FileVersion> findByFileIdOrderByVersionNumberDesc(Long fileId, Pageable pageable);
    
    /**
     * 根据文件ID和版本号查找版本
     */
    Optional<FileVersion> findByFileIdAndVersionNumber(Long fileId, Integer versionNumber);
    
    /**
     * 获取文件的最新版本
     */
    Optional<FileVersion> findFirstByFileIdOrderByVersionNumberDesc(Long fileId);
    
    /**
     * 获取文件的版本数量
     */
    long countByFileId(Long fileId);
    
    /**
     * 获取文件的最大版本号
     */
    @Query("SELECT COALESCE(MAX(v.versionNumber), 0) FROM FileVersion v WHERE v.file.id = :fileId")
    Integer findMaxVersionNumber(@Param("fileId") Long fileId);
    
    /**
     * 根据文件ID删除所有版本
     */
    void deleteByFileId(Long fileId);
    
    /**
     * 查找文件的重要版本
     */
    List<FileVersion> findByFileIdAndIsMajorTrueOrderByVersionNumberDesc(Long fileId);
}
