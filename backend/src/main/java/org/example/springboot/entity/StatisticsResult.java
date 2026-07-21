package org.example.springboot.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "统计结果实体")
public class StatisticsResult {
    @Schema(description = "名称")
    private String name;
    
    @Schema(description = "数值")
    private Object value;
    
    public StatisticsResult() {}
    
    public StatisticsResult(String name, Object value) {
        this.name = name;
        this.value = value;
    }
}
