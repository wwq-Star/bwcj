package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.springboot.common.Result;
import org.example.springboot.entity.Order;
import org.example.springboot.mapper.OrderMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private static final Logger LOGGER = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderMapper orderMapper;

    public Result<?> createOrder(Order order) {
        try {
            int result = orderMapper.insert(order);
            if (result > 0) {
                LOGGER.info("创建订单数据成功，ID：{}", order.getId());
                return Result.success(order);
            }
            return Result.error("-1", "创建订单数据失败");
        } catch (Exception e) {
            LOGGER.error("创建订单数据失败：{}", e.getMessage());
            return Result.error("-1", "创建订单数据失败：" + e.getMessage());
        }
    }

    public Result<?> updateOrder(Integer id, Order order) {
        order.setId(id);
        try {
            int result = orderMapper.updateById(order);
            if (result > 0) {
                LOGGER.info("更新订单数据成功，ID：{}", id);
                return Result.success(order);
            }
            return Result.error("-1", "更新订单数据失败");
        } catch (Exception e) {
            LOGGER.error("更新订单数据失败：{}", e.getMessage());
            return Result.error("-1", "更新订单数据失败：" + e.getMessage());
        }
    }

    public Result<?> deleteOrder(Integer id) {
        try {
            int result = orderMapper.deleteById(id);
            if (result > 0) {
                LOGGER.info("删除订单数据成功，ID：{}", id);
                return Result.success();
            }
            return Result.error("-1", "删除订单数据失败");
        } catch (Exception e) {
            LOGGER.error("删除订单数据失败：{}", e.getMessage());
            return Result.error("-1", "删除订单数据失败：" + e.getMessage());
        }
    }

    public Result<?> getOrderById(Integer id) {
        Order order = orderMapper.selectById(id);
        if (order != null) {
            return Result.success(order);
        }
        return Result.error("-1", "未找到订单数据");
    }

    public Page<Order> getOrdersByPage(String province, String city, String store, String product, Integer currentPage, Integer size) {
        QueryWrapper<Order> queryWrapper = new QueryWrapper<>();
        
        // 添加过滤条件
        if (province != null && !province.isEmpty()) {
            queryWrapper.like("province", province);
        }
        if (city != null && !city.isEmpty()) {
            queryWrapper.like("city", city);
        }
        if (store != null && !store.isEmpty()) {
            queryWrapper.like("store", store);
        }
        if (product != null && !product.isEmpty()) {
            queryWrapper.like("product", product);
        }
        
        // 默认按ID倒序排序
        queryWrapper.orderByDesc("id");

        Page<Order> page = new Page<>(currentPage, size);
        return orderMapper.selectPage(page, queryWrapper);
    }

    public Result<?> deleteBatch(List<Integer> ids) {
        try {
            int result = orderMapper.deleteBatchIds(ids);
            if (result > 0) {
                LOGGER.info("批量删除订单数据成功，删除数量：{}", result);
                return Result.success();
            }
            return Result.error("-1", "批量删除订单数据失败");
        } catch (Exception e) {
            LOGGER.error("批量删除订单数据失败：{}", e.getMessage());
            return Result.error("-1", "批量删除订单数据失败：" + e.getMessage());
        }
    }

    public List<Order> getAllOrders() {
        return orderMapper.selectList(null);
    }

    public Result<?> getTop10Orders() {
        try {
            List<Order> orders = orderMapper.getTop10Orders();
            return Result.success(orders);
        } catch (Exception e) {
            LOGGER.error("获取前10条订单数据失败：{}", e.getMessage());
            return Result.error("-1", "获取前10条订单数据失败：" + e.getMessage());
        }
    }

    public Map<String, Object> getOrderStatistics() {
        try {
            Map<String, Object> statistics = new HashMap<>();
            
            // 获取总数据量
            Long totalCount = orderMapper.selectCount(null);
            statistics.put("totalCount", totalCount);
            
            // 获取所有订单数据用于统计
            List<Order> allOrders = orderMapper.selectList(null);
            
            // 统计门店数量
            long storeCount = allOrders.stream()
                    .map(Order::getStore)
                    .filter(store -> store != null && !store.isEmpty())
                    .distinct()
                    .count();
            statistics.put("storeCount", storeCount);
            
            // 统计销售数量
            int salesCount = allOrders.stream()
                    .mapToInt(order -> order.getCount() != null ? order.getCount() : 0)
                    .sum();
            statistics.put("salesCount", salesCount);
            
            // 统计总销售额
            BigDecimal totalSales = allOrders.stream()
                    .map(order -> {
                        BigDecimal price = order.getPrice() != null ? order.getPrice() : BigDecimal.ZERO;
                        int count = order.getCount() != null ? order.getCount() : 0;
                        return price.multiply(BigDecimal.valueOf(count));
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            statistics.put("totalSales", totalSales);
            
            LOGGER.info("获取订单统计数据成功");
            return statistics;
        } catch (Exception e) {
            LOGGER.error("获取订单统计数据失败：{}", e.getMessage());
            Map<String, Object> errorStats = new HashMap<>();
            errorStats.put("totalCount", 0);
            errorStats.put("storeCount", 0);
            errorStats.put("salesCount", 0);
            errorStats.put("totalSales", BigDecimal.ZERO);
            return errorStats;
        }
    }

    /**
     * 批量自动生成订单数据
     */
    public Result<?> batchGenerateOrders(Integer count) {
        if (count == null || count <= 0 || count > 1000) {
            return Result.error("-1", "生成数量必须在1-1000之间");
        }

        try {
            List<Order> orders = new ArrayList<>();
            Random random = new Random();
            
            // 数据池
            String[] provinces = {"江苏", "甘肃", "广东", "浙江", "四川", "山东", "河南", "湖北", "湖南", "安徽"};
            String[] cities = {"泰州", "陇南", "广州", "深圳", "杭州", "成都", "济南", "郑州", "武汉", "长沙", "合肥"};
            String[] regions = {"靖江", "文", "天河", "南山", "西湖", "锦江", "历下", "金水", "江汉", "岳麓", "庐阳"};
            String[] products = {"霸气鲜果系列", "幽兰拿铁", "书亦烧仙草", "泡鲁达", "龙井香青团", "珍珠奶茶", "柠檬茶", "水果茶", "咖啡", "冰淇淋"};
            String[] categories = {"美团", "堂食", "饿了么", "小程序"};
            
            // 星期数组
            String[] dayWeeks = {"星期1", "星期2", "星期3", "星期4", "星期5", "星期6", "星期7"};
            
            // 生成日期范围（最近3个月）
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.MONTH, -3);
            long startTime = calendar.getTimeInMillis();
            long endTime = System.currentTimeMillis();
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
            SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            
            for (int i = 0; i < count; i++) {
                Order order = new Order();
                
                // 随机生成日期
                long randomTime = startTime + (long)(random.nextDouble() * (endTime - startTime));
                Date randomDate = new Date(randomTime);
                calendar.setTime(randomDate);
                
                // day字段：yyyyMMdd格式
                order.setDay(dateFormat.format(randomDate));
                
                // 省份、城市、区域
                String province = provinces[random.nextInt(provinces.length)];
                order.setProvince(province);
                
                String city = cities[random.nextInt(cities.length)];
                order.setCity(city);
                
                String region = regions[random.nextInt(regions.length)];
                order.setRegion(region);
                
                // 门店：城市+区域+**店
                order.setStore(city + region + "**店");
                
                // 产品
                order.setProduct(products[random.nextInt(products.length)]);
                
                // 订单ID：172 + 随机数字 + ***** + 随机数字
                String orderIdPrefix = "172" + String.format("%04d", random.nextInt(10000));
                String orderIdSuffix = String.format("%06d", random.nextInt(1000000));
                order.setOrderId(orderIdPrefix + "*****" + orderIdSuffix);
                
                // 订单日期：yyyy-MM-dd HH:mm:ss
                int hour = random.nextInt(24);
                int minute = random.nextInt(60);
                int second = random.nextInt(60);
                calendar.set(Calendar.HOUR_OF_DAY, hour);
                calendar.set(Calendar.MINUTE, minute);
                calendar.set(Calendar.SECOND, second);
                order.setOrderDate(dateTimeFormat.format(calendar.getTime()));
                
                // 星期几
                int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
                // Calendar中星期日是1，需要转换为星期7；星期一对应星期1
                // Calendar: 1=SUNDAY, 2=MONDAY, ..., 7=SATURDAY
                // 目标: 星期1=MONDAY, 星期2=TUESDAY, ..., 星期7=SUNDAY
                int weekIndex;
                if (dayOfWeek == Calendar.SUNDAY) {
                    weekIndex = 6; // 星期日对应星期7
                } else {
                    weekIndex = dayOfWeek - 2; // 星期一到星期六对应星期1到星期6
                }
                order.setDayWeek(dayWeeks[weekIndex]);
                
                // 小时
                order.setHourDay(String.valueOf(hour));
                
                // 分类
                order.setCategory(categories[random.nextInt(categories.length)]);
                
                // 数量：1-5
                order.setCount(1 + random.nextInt(5));
                
                // 价格：5.00-50.00之间，保留2位小数
                double price = 5.0 + random.nextDouble() * 45.0;
                order.setPrice(BigDecimal.valueOf(Math.round(price * 100.0) / 100.0));
                
                orders.add(order);
            }
            
            // 批量插入
            int successCount = 0;
            for (Order order : orders) {
                try {
                    int result = orderMapper.insert(order);
                    if (result > 0) {
                        successCount++;
                    }
                } catch (Exception e) {
                    LOGGER.error("插入订单失败：{}", e.getMessage());
                }
            }
            
            LOGGER.info("批量生成订单数据完成，成功生成：{} 条，总计：{} 条", successCount, count);
            
            if (successCount > 0) {
                return Result.success("成功生成 " + successCount + " 条订单数据");
            } else {
                return Result.error("-1", "生成订单数据失败");
            }
        } catch (Exception e) {
            LOGGER.error("批量生成订单数据失败：{}", e.getMessage());
            return Result.error("-1", "批量生成订单数据失败：" + e.getMessage());
        }
    }
}

