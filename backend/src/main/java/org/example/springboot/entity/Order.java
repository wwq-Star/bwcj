package org.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("dwd_bwcj_info")
@Schema(description = "霸王茶姬订单数据实体")
public class Order {
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Integer id;

    @Schema(description = "日期")
    private String day;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区域")
    private String region;

    @Schema(description = "门店")
    private String store;

    @Schema(description = "产品")
    private String product;

    @Schema(description = "订单ID")
    private String orderId;

    @Schema(description = "订单日期")
    private String orderDate;

    @Schema(description = "星期几")
    private String dayWeek;

    @Schema(description = "小时")
    private String hourDay;

    @Schema(description = "分类")
    private String category;

    @Schema(description = "数量")
    private Integer count;

    @Schema(description = "价格")
    private BigDecimal price;
}

