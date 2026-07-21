package org.example.springboot.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.springboot.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 */
@Tag(name="测试接口")
@RestController
@RequestMapping()
public class TestController {

    @Operation(summary = "测试")
    @GetMapping("/test")
    public Result<?> testDeviceCheck() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "测试");
        data.put("timestamp", System.currentTimeMillis());
        return Result.success(data);
    }
}
