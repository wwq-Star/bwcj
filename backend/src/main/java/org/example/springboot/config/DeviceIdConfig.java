package org.example.springboot.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 设备ID配置类
 * 提供设备ID的生成、加密、解密、验证等功能
 * 支持多种加密算法和设备指纹识别
 */
public class DeviceIdConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(DeviceIdConfig.class);
    
    @Value("${device.id.secret")
    private String deviceSecret;
    
    @Value("${device.id.algorithm}")
    private String algorithm;
    
    @Value("${device.id.key.length}")
    private int keyLength;
    
    private SecretKey secretKey;
    private IvParameterSpec ivSpec;
    private final Map<String, String> deviceCache = new ConcurrentHashMap<>();
    private final Map<String, Long> deviceTimestamp = new ConcurrentHashMap<>();
    
    private static final String ALGORITHM_AES = "AES";
    private static final String ALGORITHM_AES_CBC = "AES/CBC/PKCS5Padding";
    private static final String ALGORITHM_DES = "DES";
    private static final int IV_LENGTH = 16;
    private static final long CACHE_EXPIRE_TIME = 3600000L; // 1小时
    
    /**
     * 初始化加密密钥和向量
     */
    @PostConstruct
    public void init() {
        try {
            // 使用配置的密钥或默认密钥生成SecretKey
            byte[] keyBytes = generateKeyFromString(deviceSecret, keyLength / 8);
            secretKey = new SecretKeySpec(keyBytes, ALGORITHM_AES);
            
            // 生成固定的IV向量
            byte[] iv = new byte[IV_LENGTH];
            System.arraycopy(deviceSecret.getBytes(StandardCharsets.UTF_8), 0, iv, 0, 
                Math.min(deviceSecret.length(), IV_LENGTH));
            ivSpec = new IvParameterSpec(iv);
            
            logger.info("设备ID配置初始化完成，算法: {}, 密钥长度: {} bits", algorithm, keyLength);
        } catch (Exception e) {
            logger.error("设备ID配置初始化失败", e);
            throw new RuntimeException("设备ID配置初始化失败", e);
        }
    }
    
    /**
     * 从字符串生成指定长度的密钥
     */
    private byte[] generateKeyFromString(String input, int keyLength) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            
            byte[] key = new byte[keyLength];
            if (keyLength <= hash.length) {
                System.arraycopy(hash, 0, key, 0, keyLength);
            } else {
                System.arraycopy(hash, 0, key, 0, hash.length);
                // 如果需要更长的密钥，使用MD5继续填充
                MessageDigest md5 = MessageDigest.getInstance("MD5");
                byte[] md5Hash = md5.digest(input.getBytes(StandardCharsets.UTF_8));
                System.arraycopy(md5Hash, 0, key, hash.length, 
                    Math.min(md5Hash.length, keyLength - hash.length));
            }
            return key;
        } catch (NoSuchAlgorithmException e) {
            logger.error("密钥生成失败", e);
            return input.getBytes(StandardCharsets.UTF_8);
        }
    }
    
    /**
     * 生成新的设备ID
     */
    public String generateDeviceId() {
        String deviceId = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        return deviceId;
    }
    
    /**
     * 基于设备信息生成设备ID
     */
    public String generateDeviceIdFromInfo(String userAgent, String ipAddress, String screenInfo) {
        try {
            String combined = String.format("%s|%s|%s|%d", 
                userAgent != null ? userAgent : "", 
                ipAddress != null ? ipAddress : "",
                screenInfo != null ? screenInfo : "",
                System.currentTimeMillis());
            
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(combined.getBytes(StandardCharsets.UTF_8));
            
            // 转换为16进制字符串，取前32位作为设备ID
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 16; i++) {
                sb.append(String.format("%02X", hash[i]));
            }
            return sb.toString();
        } catch (Exception e) {
            logger.error("基于设备信息生成ID失败", e);
            return generateDeviceId();
        }
    }
    
    /**
     * 加密设备ID
     */
    public String encryptDeviceId(String deviceId) {
        if (deviceId == null || deviceId.isEmpty()) {
            throw new IllegalArgumentException("设备ID不能为空");
        }
        
        try {
            // 检查缓存
            String cacheKey = "encrypt_" + deviceId;
            if (deviceCache.containsKey(cacheKey)) {
                return deviceCache.get(cacheKey);
            }
            
            Cipher cipher = Cipher.getInstance(ALGORITHM_AES_CBC);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            
            byte[] encrypted = cipher.doFinal(deviceId.getBytes(StandardCharsets.UTF_8));
            String encryptedStr = Base64.getEncoder().encodeToString(encrypted);
            
            // 添加时间戳和校验码
            long timestamp = System.currentTimeMillis();
            String checksum = calculateChecksum(encryptedStr + timestamp);
            String result = encryptedStr + "|" + timestamp + "|" + checksum;
            
            // 缓存结果
            deviceCache.put(cacheKey, result);
            deviceTimestamp.put(cacheKey, timestamp);
            
            return result;
        } catch (Exception e) {
            logger.error("加密设备ID失败: {}", deviceId, e);
            throw new RuntimeException("加密设备ID失败", e);
        }
    }
    
    /**
     * 解密设备ID
     */
    public String decryptDeviceId(String encryptedDeviceId) {
        if (encryptedDeviceId == null || encryptedDeviceId.isEmpty()) {
            throw new IllegalArgumentException("加密的设备ID不能为空");
        }
        
        try {
            // 检查缓存
            String cacheKey = "decrypt_" + encryptedDeviceId;
            if (deviceCache.containsKey(cacheKey)) {
                return deviceCache.get(cacheKey);
            }
            
            // 解析加密字符串
            String[] parts = encryptedDeviceId.split("\\|");
            if (parts.length != 3) {
                throw new IllegalArgumentException("加密的设备ID格式不正确");
            }
            
            String encryptedStr = parts[0];
            long timestamp = Long.parseLong(parts[1]);
            String checksum = parts[2];
            
            // 验证校验码
            String expectedChecksum = calculateChecksum(encryptedStr + timestamp);
            if (!checksum.equals(expectedChecksum)) {
                throw new IllegalArgumentException("设备ID校验失败");
            }
            
            // 检查时间戳是否过期（可选）
            long currentTime = System.currentTimeMillis();
            if (currentTime - timestamp > CACHE_EXPIRE_TIME * 24) {
                logger.warn("设备ID已过期，时间戳: {}", timestamp);
            }
            
            // 解密
            byte[] encrypted = Base64.getDecoder().decode(encryptedStr);
            Cipher cipher = Cipher.getInstance(ALGORITHM_AES_CBC);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
            
            byte[] decrypted = cipher.doFinal(encrypted);
            String deviceId = new String(decrypted, StandardCharsets.UTF_8);
            
            // 缓存结果
            deviceCache.put(cacheKey, deviceId);
            
            return deviceId;
        } catch (Exception e) {
            logger.error("解密设备ID失败: {}", encryptedDeviceId, e);
            throw new RuntimeException("解密设备ID失败", e);
        }
    }
    
    /**
     * 计算校验码
     */
    private String calculateChecksum(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString().substring(0, 8).toUpperCase();
        } catch (NoSuchAlgorithmException e) {
            logger.error("计算校验码失败", e);
            return "00000000";
        }
    }
    
    /**
     * 验证设备ID格式
     */
    public boolean validateDeviceId(String deviceId) {
        if (deviceId == null || deviceId.isEmpty()) {
            return false;
        }
        
        // 检查长度（32位十六进制字符串）
        if (deviceId.length() != 32) {
            return false;
        }
        
        // 检查是否为十六进制字符
        try {
            Long.parseLong(deviceId, 16);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    /**
     * 验证加密的设备ID
     */
    public boolean validateEncryptedDeviceId(String encryptedDeviceId) {
        try {
            String[] parts = encryptedDeviceId.split("\\|");
            if (parts.length != 3) {
                return false;
            }
            
            // 验证时间戳
            long timestamp = Long.parseLong(parts[1]);
            long currentTime = System.currentTimeMillis();
            if (timestamp < 0 || timestamp > currentTime + 60000) { // 允许1分钟误差
                return false;
            }
            
            // 验证校验码
            String expectedChecksum = calculateChecksum(parts[0] + parts[1]);
            return expectedChecksum.equals(parts[2]);
        } catch (Exception e) {
            logger.error("验证加密设备ID失败", e);
            return false;
        }
    }
    
    /**
     * 生成设备指纹
     */
    public String generateDeviceFingerprint(String userAgent, String language, 
                                           String timezone, String platform) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(userAgent != null ? userAgent : "");
            sb.append("|");
            sb.append(language != null ? language : "");
            sb.append("|");
            sb.append(timezone != null ? timezone : "");
            sb.append("|");
            sb.append(platform != null ? platform : "");
            
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            
            // 转换为16进制字符串
            StringBuilder fingerprint = new StringBuilder();
            for (byte b : hash) {
                fingerprint.append(String.format("%02x", b));
            }
            
            return fingerprint.toString();
        } catch (Exception e) {
            logger.error("生成设备指纹失败", e);
            return generateDeviceId();
        }
    }
    
    /**
     * 混淆设备ID（添加随机字符）
     */
    public String obfuscateDeviceId(String deviceId) {
        if (deviceId == null || deviceId.length() != 32) {
            throw new IllegalArgumentException("设备ID格式不正确");
        }
        
        StringBuilder sb = new StringBuilder();
        SecureRandom random = new SecureRandom();
        
        for (int i = 0; i < deviceId.length(); i++) {
            sb.append(deviceId.charAt(i));
            // 每4个字符插入一个随机字符
            if ((i + 1) % 4 == 0 && i < deviceId.length() - 1) {
                char randomChar = (char) ('A' + random.nextInt(26));
                sb.append(randomChar);
            }
        }
        
        return sb.toString();
    }
    
    /**
     * 反混淆设备ID
     */
    public String deobfuscateDeviceId(String obfuscatedDeviceId) {
        if (obfuscatedDeviceId == null || obfuscatedDeviceId.length() < 32) {
            throw new IllegalArgumentException("混淆的设备ID格式不正确");
        }
        
        StringBuilder sb = new StringBuilder();
        int charCount = 0;
        
        for (char c : obfuscatedDeviceId.toCharArray()) {
            if (Character.isDigit(c) || (c >= 'A' && c <= 'F')) {
                sb.append(c);
                charCount++;
                if (charCount == 32) {
                    break;
                }
            }
        }
        
        if (sb.length() != 32) {
            throw new IllegalArgumentException("无法正确反混淆设备ID");
        }
        
        return sb.toString();
    }
    
    /**
     * 使用Base64编码设备ID
     */
    public String encodeDeviceId(String deviceId) {
        return Base64.getEncoder().encodeToString(deviceId.getBytes(StandardCharsets.UTF_8));
    }
    
    /**
     * 使用Base64解码设备ID
     */
    public String decodeDeviceId(String encodedDeviceId) {
        byte[] decoded = Base64.getDecoder().decode(encodedDeviceId);
        return new String(decoded, StandardCharsets.UTF_8);
    }
    
    /**
     * 计算设备ID的哈希值（MD5）
     */
    public String hashDeviceIdMD5(String deviceId) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(deviceId.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString().toUpperCase();
        } catch (NoSuchAlgorithmException e) {
            logger.error("MD5哈希计算失败", e);
            return deviceId;
        }
    }
    
    /**
     * 计算设备ID的哈希值（SHA256）
     */
    public String hashDeviceIdSHA256(String deviceId) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(deviceId.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString().toUpperCase();
        } catch (NoSuchAlgorithmException e) {
            logger.error("SHA256哈希计算失败", e);
            return deviceId;
        }
    }
    
    /**
     * 清除过期缓存
     */
    public void clearExpiredCache() {
        long currentTime = System.currentTimeMillis();
        deviceTimestamp.entrySet().removeIf(entry -> 
            currentTime - entry.getValue() > CACHE_EXPIRE_TIME);
        
        // 同步清除设备缓存
        deviceCache.keySet().retainAll(deviceTimestamp.keySet());
        
        logger.info("已清除过期缓存，剩余缓存数量: {}", deviceCache.size());
    }
    
    /**
     * 获取缓存统计信息
     */
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("cacheSize", deviceCache.size());
        stats.put("timestampSize", deviceTimestamp.size());
        stats.put("cacheExpireTime", CACHE_EXPIRE_TIME);
        return stats;
    }
}


