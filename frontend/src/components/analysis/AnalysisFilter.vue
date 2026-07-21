<template>
  <el-card class="operation-area" shadow="hover">
    <div class="search-form-container">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="分类">
          <el-select v-model="searchForm.category" placeholder="请选择分类" clearable multiple collapse-tags>
            <el-option v-for="category in categories" :key="category.name" :label="category.name" :value="category.name"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button size="medium" plain type="primary" @click="handleSearch">查询</el-button>
          <el-button size="medium" plain @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="right-buttons">
        <el-button size="medium" plain type="success" @click="handleRefresh">
          <i class="el-icon-refresh"></i> 刷新
        </el-button>
        <el-button size="medium" plain type="warning" @click="handleDownload">
          <i class="el-icon-download"></i> 下载数据
        </el-button>
      </div>
    </div>
  </el-card>
</template>

<script>
import Request from '@/utils/request'

export default {
  name: 'AnalysisFilter',
  props: {
    // 初始值
    initialValue: {
      type: Object,
      default: () => ({
        category: []
      })
    }
  },
  data() {
    return {
      // 查询表单
      searchForm: {
        category: []
      },
      // 分类列表
      categories: []
    }
  },
  created() {
    this.searchForm = { ...this.initialValue }
    this.getCategories()
  },
  methods: {
    // 获取分类列表
    async getCategories() {
      try {
        const res = await Request.get('/category/all')
        if (res.code === '0') {
          this.categories = res.data || []
        }
      } catch (error) {
        // 静默处理获取分类列表失败
      }
    },
    // 查询
    handleSearch() {
      this.$emit('search', this.searchForm)
    },
    // 重置查询
    resetSearch() {
      this.searchForm = {
        category: []
      }
      this.$emit('search', this.searchForm)
    },
    // 刷新数据
    handleRefresh() {
      this.$emit('refresh')
    },
    // 下载数据
    handleDownload() {
      this.$emit('download')
    }
  }
}
</script>

<style scoped>
.operation-area {
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  margin-bottom: 12px;
}

/* 美化表单 */
:deep(.el-form-item) {
  margin-bottom: 0;
  display: flex;
  align-items: center;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #1f2f3d;
  line-height: 1;
}

:deep(.el-form-item__content) {
  display: flex;
  align-items: center;
  line-height: 1;
}

:deep(.el-input__inner) {
  border-radius: 6px;
}

:deep(.el-select) {
  width: 200px;
}

:deep(.el-date-editor) {
  width: 200px;
}

.search-form-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
}

.search-form {
  display: flex;
  align-items: center;
  margin: 0;
}

.right-buttons {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
