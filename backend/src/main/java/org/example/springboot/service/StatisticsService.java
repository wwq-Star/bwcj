package org.example.springboot.service;

import jakarta.annotation.Resource;
import org.example.springboot.mapper.StatisticsMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {
    private static final Logger LOGGER = LoggerFactory.getLogger(StatisticsService.class);

    @Resource
    private StatisticsMapper statisticsMapper;

    public List<Map<String, Object>> getCityPriceAnalysis(String province) {
        try {
            // 处理多选省份参数
            List<String> provinceList = null;
            if (province != null && !province.trim().isEmpty()) {
                provinceList = Arrays.asList(province.split(","));
            }
            
            List<Map<String, Object>> result = statisticsMapper.getCityPriceAnalysis(province, provinceList);
            LOGGER.info("获取城市金额分析成功，共{}条记录", result.size());
            return result;
        } catch (Exception e) {
            LOGGER.error("获取城市金额分析失败: {}", e.getMessage());
            return List.of();
        }
    }

    public List<Map<String, Object>> getRegionPriceAnalysis(String province) {
        try {
            // 处理多选省份参数
            List<String> provinceList = null;
            if (province != null && !province.trim().isEmpty()) {
                provinceList = Arrays.asList(province.split(","));
            }
            
            List<Map<String, Object>> result = statisticsMapper.getRegionPriceAnalysis(province, provinceList);
            LOGGER.info("获取区域金额分析成功，共{}条记录", result.size());
            return result;
        } catch (Exception e) {
            LOGGER.error("获取区域金额分析失败: {}", e.getMessage());
            return List.of();
        }
    }

    public List<Map<String, Object>> getStorePriceRanking(String province) {
        try {
            // 处理多选省份参数
            List<String> provinceList = null;
            if (province != null && !province.trim().isEmpty()) {
                provinceList = Arrays.asList(province.split(","));
            }
            
            List<Map<String, Object>> result = statisticsMapper.getStorePriceRanking(province, provinceList);
            LOGGER.info("获取门店金额排名成功，共{}条记录", result.size());
            return result;
        } catch (Exception e) {
            LOGGER.error("获取门店金额排名失败: {}", e.getMessage());
            return List.of();
        }
    }

    public List<Map<String, Object>> getDailySalesAnalysis(String province) {
        try {
            // 处理多选省份参数
            List<String> provinceList = null;
            if (province != null && !province.trim().isEmpty()) {
                provinceList = Arrays.asList(province.split(","));
            }
            
            List<Map<String, Object>> result = statisticsMapper.getDailySalesAnalysis(province, provinceList);
            LOGGER.info("获取每天销量分析成功，共{}条记录", result.size());
            return result;
        } catch (Exception e) {
            LOGGER.error("获取每天销量分析失败: {}", e.getMessage());
            return List.of();
        }
    }

    public List<Map<String, Object>> getHourlySalesAnalysis(String province) {
        try {
            // 处理多选省份参数
            List<String> provinceList = null;
            if (province != null && !province.trim().isEmpty()) {
                provinceList = Arrays.asList(province.split(","));
            }
            
            List<Map<String, Object>> result = statisticsMapper.getHourlySalesAnalysis(province, provinceList);
            LOGGER.info("获取小时销售分析成功，共{}条记录", result.size());
            return result;
        } catch (Exception e) {
            LOGGER.error("获取小时销售分析失败: {}", e.getMessage());
            return List.of();
        }
    }

    public List<Map<String, Object>> getCategoryCountAnalysis(String province) {
        try {
            // 处理多选省份参数
            List<String> provinceList = null;
            if (province != null && !province.trim().isEmpty()) {
                provinceList = Arrays.asList(province.split(","));
            }
            
            List<Map<String, Object>> result = statisticsMapper.getCategoryCountAnalysis(province, provinceList);
            LOGGER.info("获取渠道销量分析成功，共{}条记录", result.size());
            return result;
        } catch (Exception e) {
            LOGGER.error("获取渠道销量分析失败: {}", e.getMessage());
            return List.of();
        }
    }

    public List<Map<String, Object>> getOrderHotAnalysis(String province) {
        try {
            // 处理多选省份参数
            List<String> provinceList = null;
            if (province != null && !province.trim().isEmpty()) {
                provinceList = Arrays.asList(province.split(","));
            }
            
            List<Map<String, Object>> result = statisticsMapper.getOrderHotAnalysis(province, provinceList);
            LOGGER.info("获取订单热度分析成功，共{}条记录", result.size());
            return result;
        } catch (Exception e) {
            LOGGER.error("获取订单热度分析失败: {}", e.getMessage());
            return List.of();
        }
    }
} 