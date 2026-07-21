package org.example.springboot.mapper;

import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface StatisticsMapper {

    @MapKey("province")
    List<Map<String, Object>> getCityPriceAnalysis(@Param("province") String province, @Param("provinceList") List<String> provinceList);
    @MapKey("province")
    List<Map<String, Object>> getRegionPriceAnalysis(@Param("province") String province, @Param("provinceList") List<String> provinceList);
    @MapKey("province")
    List<Map<String, Object>> getStorePriceRanking(@Param("province") String province, @Param("provinceList") List<String> provinceList);
    @MapKey("province")
    List<Map<String, Object>> getDailySalesAnalysis(@Param("province") String province, @Param("provinceList") List<String> provinceList);
    @MapKey("province")
    List<Map<String, Object>> getHourlySalesAnalysis(@Param("province") String province, @Param("provinceList") List<String> provinceList);
    @MapKey("province")
    List<Map<String, Object>> getCategoryCountAnalysis(@Param("province") String province, @Param("provinceList") List<String> provinceList);
    @MapKey("province")
    List<Map<String, Object>> getOrderHotAnalysis(@Param("province") String province, @Param("provinceList") List<String> provinceList);
}
