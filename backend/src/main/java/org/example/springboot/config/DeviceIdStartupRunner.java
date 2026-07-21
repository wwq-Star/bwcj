package org.example.springboot.config;

import org.example.springboot.common.DeviceIdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 应用启动时自动打印设备ID
 */
@Component
@Order(1) // 设置执行顺序，数字越小越先执行
public class DeviceIdStartupRunner implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DeviceIdStartupRunner.class);
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("========================================");
        logger.info("正在获取Windows设备ID...");
        String deviceId = DeviceIdGenerator.getWindowsDeviceId();
        if (deviceId != null && !deviceId.isEmpty()) {
            logger.info("Windows设备ID: {}", deviceId);
        } else {
            logger.warn("未能获取Windows设备ID");
        }
        logger.info("========================================");
    }
}

