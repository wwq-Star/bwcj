package org.example.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.springboot.common.Result;
import org.example.springboot.service.StatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;
@Tag(name = "统计分析接口")
@RestController
@RequestMapping("/statistics")
public class StatisticsController {
    private static final Logger LOGGER = LoggerFactory.getLogger(StatisticsController.class);
    @Autowired
    private StatisticsService statisticsService;
    @Operation(summary = "城市金额分析")
    @GetMapping("/city/price")
    public Result<?> getCityPriceAnalysis(@RequestParam(required = false) String province) {
        LOGGER.info("获取城市金额分析, province: {}", province);
        List<Map<String, Object>> statistics = statisticsService.getCityPriceAnalysis(province);
        return Result.success(statistics);
    }
    @Operation(summary = "区域金额分析")
    @GetMapping("/region/price")
    public Result<?> getRegionPriceAnalysis(@RequestParam(required = false) String province) {
        LOGGER.info("获取区域金额分析, province: {}", province);
        List<Map<String, Object>> statistics = statisticsService.getRegionPriceAnalysis(province);
        return Result.success(statistics);
    }
    @Operation(summary = "门店金额排名")
    @GetMapping("/store/price")
    public Result<?> getStorePriceRanking(@RequestParam(required = false) String province) {
        LOGGER.info("获取门店金额排名, province: {}", province);
        List<Map<String, Object>> statistics = statisticsService.getStorePriceRanking(province);
        return Result.success(statistics);
    }
    @Operation(summary = "每天销量分析")
    @GetMapping("/day/count")
    public Result<?> getDailySalesAnalysis(@RequestParam(required = false) String province) {
        LOGGER.info("获取每天销量分析, province: {}", province);
        List<Map<String, Object>> statistics = statisticsService.getDailySalesAnalysis(province);
        return Result.success(statistics);
    }
    @Operation(summary = "小时销售分析")
    @GetMapping("/hour/count")
    public Result<?> getHourlySalesAnalysis(@RequestParam(required = false) String province) {
        LOGGER.info("获取小时销售分析, province: {}", province);
        List<Map<String, Object>> statistics = statisticsService.getHourlySalesAnalysis(province);
        return Result.success(statistics);
    }
    @Operation(summary = "渠道销量分析")
    @GetMapping("/category/count")
    public Result<?> getCategoryCountAnalysis(@RequestParam(required = false) String province) {
        LOGGER.info("获取渠道销量分析, province: {}", province);
        List<Map<String, Object>> statistics = statisticsService.getCategoryCountAnalysis(province);
        return Result.success(statistics);
    }
    @Operation(summary = "订单热度分析")
    @GetMapping("/order/hot")
    public Result<?> getOrderHotAnalysis(@RequestParam(required = false) String province) {
        LOGGER.info("获取订单热度分析, province: {}", province);
        List<Map<String, Object>> statistics = statisticsService.getOrderHotAnalysis(province);
        return Result.success(statistics);
    }
} 