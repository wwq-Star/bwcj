package org.example.springboot.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密工具类
 * 支持使用设备ID作为盐值进行密码加密
 */
public class PasswordUtils {
    
    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * 使用设备ID作为盐值加密密码
     * 如果设备ID长度超过10位，则截取前10位
     * 
     * @param password 原始密码
     * @param deviceId 设备ID
     * @return 加密后的密码
     */
    public static String encodeWithDeviceId(String password, String deviceId) {
        if (deviceId == null || deviceId.trim().isEmpty()) {
            // 如果没有设备ID，使用默认加密
            return passwordEncoder.encode(password);
        }
        
        // 截取设备ID前10位作为盐值
        String salt = deviceId.length() > 10 ? deviceId.substring(0, 10) : deviceId;
        
        // 将密码和设备ID盐值组合
        String saltedPassword = password + salt;
        
        // 使用BCrypt加密
        return passwordEncoder.encode(saltedPassword);
    }
    
    /**
     * 验证密码是否匹配
     * 
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @param deviceId 设备ID
     * @return 是否匹配
     */
    public static boolean matchesWithDeviceId(String rawPassword, String encodedPassword, String deviceId) {
        if (deviceId == null || deviceId.trim().isEmpty()) {
            // 如果没有设备ID，使用默认验证
            return passwordEncoder.matches(rawPassword, encodedPassword);
        }
        
        // 截取设备ID前10位作为盐值
        String salt = deviceId.length() > 10 ? deviceId.substring(0, 10) : deviceId;
        
        // 将密码和设备ID盐值组合
        String saltedPassword = rawPassword + salt;
        
        // 验证密码
        return passwordEncoder.matches(saltedPassword, encodedPassword);
    }
    
    /**
     * 默认密码加密（不使用设备ID）
     * 
     * @param password 原始密码
     * @return 加密后的密码
     */
    public static String encode(String password) {
        return passwordEncoder.encode(password);
    }
    
    /**
     * 默认密码验证（不使用设备ID）
     * 
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
