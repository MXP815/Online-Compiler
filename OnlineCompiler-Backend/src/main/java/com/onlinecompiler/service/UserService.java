package com.onlinecompiler.service;

import com.onlinecompiler.dto.request.ChangePasswordRequest;
import com.onlinecompiler.dto.request.UpdateUserRequest;
import com.onlinecompiler.dto.response.UserResponse;
import com.onlinecompiler.entity.User;
import com.onlinecompiler.exception.BusinessException;
import com.onlinecompiler.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 用户服务
 * 
 * @author Online Compiler Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    private static final String AVATAR_DIR = "uploads/avatars";
    
    /**
     * 获取当前用户
     */
    public UserResponse getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        return UserResponse.fromEntity(user);
    }
    
    /**
     * 更新用户信息
     */
    public UserResponse updateUser(UpdateUserRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        if (request.getUsername() != null && !request.getUsername().isBlank()) {
            // 检查用户名是否已被使用
            if (userRepository.findByUsername(request.getUsername()).isPresent() && 
                !user.getUsername().equals(request.getUsername())) {
                throw new BusinessException("用户名已被使用");
            }
            user.setUsername(request.getUsername());
        }
        
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            // 检查邮箱是否已被使用
            if (userRepository.findByEmail(request.getEmail()).isPresent() && 
                !user.getEmail().equals(request.getEmail())) {
                throw new BusinessException("邮箱已被使用");
            }
            user.setEmail(request.getEmail());
        }
        
        User savedUser = userRepository.save(user);
        return UserResponse.fromEntity(savedUser);
    }
    
    /**
     * 上传头像
     */
    public UserResponse uploadAvatar(MultipartFile file) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 验证文件
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || 
            (!originalFilename.endsWith(".jpg") && !originalFilename.endsWith(".jpeg") && 
             !originalFilename.endsWith(".png") && !originalFilename.endsWith(".gif"))) {
            throw new BusinessException("只支持 JPG、JPEG、PNG、GIF 格式的图片");
        }
        
        try {
            // 确保目录存在
            Path avatarDir = Paths.get(AVATAR_DIR);
            if (!Files.exists(avatarDir)) {
                Files.createDirectories(avatarDir);
            }
            
            // 生成唯一文件名
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + extension;
            Path filePath = avatarDir.resolve(fileName);
            
            // 保存文件
            Files.write(filePath, file.getBytes());
            
            // 更新用户头像URL
            String avatarUrl = "/api/users/avatars/" + fileName;
            user.setAvatarUrl(avatarUrl);
            
            User savedUser = userRepository.save(user);
            return UserResponse.fromEntity(savedUser);
            
        } catch (IOException e) {
            throw new BusinessException("头像上传失败");
        }
    }
    
    /**
     * 修改密码
     */
    public void changePassword(ChangePasswordRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 验证旧密码
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("旧密码不正确");
        }
        
        // 验证新密码
        if (request.getNewPassword().length() < 6) {
            throw new BusinessException("密码长度至少为6位");
        }
        
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}
