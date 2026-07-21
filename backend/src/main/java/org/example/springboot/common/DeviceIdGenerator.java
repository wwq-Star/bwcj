package org.example.springboot.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class DeviceIdGenerator {
    private static final Logger logger = LoggerFactory.getLogger(DeviceIdGenerator.class);
    
    public static String getWindowsDeviceId() {
        try {
            Process process = Runtime.getRuntime().exec("wmic csproduct get UUID");
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            String uuid = null;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && !line.equals("UUID")) {
                    uuid = line;
                    break;
                }
            }
            if (uuid != null && !uuid.isEmpty()) {
                String deviceId = uuid.replaceAll("-", "").toUpperCase();
                return deviceId;
            } else {
                logger.warn("未能获取Windows设备UUID，返回null");
            }
        } catch (Exception e) {
            logger.error("获取Windows设备ID时发生异常", e);
        }
        return null;
    }

    public static void main(String[] args) {
        String deviceId = getWindowsDeviceId();
        System.out.println("Windows Device ID: " + deviceId);
    }
}
