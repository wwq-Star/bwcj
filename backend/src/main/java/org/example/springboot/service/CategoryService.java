package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.springboot.common.Result;
import org.example.springboot.entity.Category;
import org.example.springboot.mapper.CategoryMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CategoryService.class);

    @Autowired
    private CategoryMapper categoryMapper;

    public Result<?> createCategory(Category category) {
        try {
            int result = categoryMapper.insert(category);
            if (result > 0) {
                LOGGER.info("创建分类成功，分类ID：{}", category.getId());
                return Result.success(category);
            }
            return Result.error("-1", "创建分类失败");
        } catch (Exception e) {
            LOGGER.error("创建分类失败：{}", e.getMessage());
            return Result.error("-1", "创建分类失败：" + e.getMessage());
        }
    }

    public Result<?> updateCategory(Long id, Category category) {
        category.setId(id);
        try {
            int result = categoryMapper.updateById(category);
            if (result > 0) {
                LOGGER.info("更新分类成功，分类ID：{}", id);
                return Result.success(category);
            }
            return Result.error("-1", "更新分类失败");
        } catch (Exception e) {
            LOGGER.error("更新分类失败：{}", e.getMessage());
            return Result.error("-1", "更新分类失败：" + e.getMessage());
        }
    }

    public Result<?> deleteCategory(Long id) {
        try {
            int result = categoryMapper.deleteById(id);
            if (result > 0) {
                LOGGER.info("删除分类成功，分类ID：{}", id);
                return Result.success();
            }
            return Result.error("-1", "删除分类失败");
        } catch (Exception e) {
            LOGGER.error("删除分类失败：{}", e.getMessage());
            return Result.error("-1", "删除分类失败：" + e.getMessage());
        }
    }

    public Result<?> getCategoryById(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category != null) {
            return Result.success(category);
        }
        return Result.error("-1", "未找到分类");
    }

    public Result<?> getCategoriesByPage(String name, Integer currentPage, Integer size) {
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        if (name != null) {
            queryWrapper.like(Category::getName, name);
        }

        Page<Category> page = new Page<>(currentPage, size);
        Page<Category> result = categoryMapper.selectPage(page, queryWrapper);

        return Result.success(result);
    }

    public Result<?> deleteBatch(List<Long> ids) {
        try {
            int result = categoryMapper.deleteBatchIds(ids);
            if (result > 0) {
                LOGGER.info("批量删除分类成功，删除数量：{}", result);
                return Result.success();
            }
            return Result.error("-1", "批量删除分类失败");
        } catch (Exception e) {
            LOGGER.error("批量删除分类失败：{}", e.getMessage());
            return Result.error("-1", "批量删除分类失败：" + e.getMessage());
        }
    }

    public List<Category> getAllCategories() {
        try {
            List<Category> categories = categoryMapper.selectList(null);
            LOGGER.info("获取分类列表成功，共{}个分类", categories.size());
            return categories;
        } catch (Exception e) {
            LOGGER.error("获取分类列表失败：{}", e.getMessage());
            return List.of();
        }
    }
} 