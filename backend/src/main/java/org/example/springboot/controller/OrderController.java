package org.example.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.springboot.common.Result;
import org.example.springboot.entity.Order;
import org.example.springboot.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "订单数据管理接口")
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Operation(summary = "创建订单数据")
    @PostMapping
    public Result<?> createOrder(@RequestBody Order order) {
        return orderService.createOrder(order);
    }

    @Operation(summary = "更新订单数据")
    @PutMapping("/{id}")
    public Result<?> updateOrder(@PathVariable Integer id, @RequestBody Order order) {
        return orderService.updateOrder(id, order);
    }
    @Operation(summary = "删除订单数据")
    @DeleteMapping("/{id}")
    public Result<?> deleteOrder(@PathVariable Integer id) {
        return orderService.deleteOrder(id);
    }

    @Operation(summary = "根据ID获取订单详情")
    @GetMapping("/{id}")
    public Result<?> getOrderById(@PathVariable Integer id) {
        return orderService.getOrderById(id);
    }

    @Operation(summary = "分页查询订单数据")
    @GetMapping("/page")
    public Result<?> getOrdersByPage(
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String store,
            @RequestParam(required = false) String product,
            @RequestParam(defaultValue = "1") Integer currentPage,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(orderService.getOrdersByPage(province, city, store, product, currentPage, size));
    }

    @Operation(summary = "批量删除订单数据")
    @DeleteMapping("/batch")
    public Result<?> deleteBatch(@RequestParam List<Integer> ids) {
        return orderService.deleteBatch(ids);
    }

    @Operation(summary = "获取全部订单数据")
    @GetMapping("/all")
    public Result<?> getAllOrders() {
        return Result.success(orderService.getAllOrders());
    }

    @Operation(summary = "查询前10条订单数据")
    @GetMapping("/top10")
    public Result<?> getTop10Orders() {
        return orderService.getTop10Orders();
    }

    @Operation(summary = "获取订单数据统计")
    @GetMapping("/statistics")
    public Result<?> getOrderStatistics() {
        return Result.success(orderService.getOrderStatistics());
    }

    @Operation(summary = "批量自动生成订单数据")
    @PostMapping("/batchGenerate")
    public Result<?> batchGenerateOrders(@RequestBody Map<String, Object> request) {
        if (request == null) {
            return Result.error("-1", "请求参数不能为空");
        }
        Integer count = null;
        if (request.containsKey("count")) {
            Object countObj = request.get("count");
            if (countObj instanceof Integer) {
                count = (Integer) countObj;
            } else if (countObj instanceof Number) {
                count = ((Number) countObj).intValue();
            }
        }
        if (count == null) {
            return Result.error("-1", "缺少必需参数：count");
        }
        return orderService.batchGenerateOrders(count);
    }

}

