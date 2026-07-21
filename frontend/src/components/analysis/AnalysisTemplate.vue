<template>
  <div>
    <!-- 查询条件区域 -->
    <AnalysisFilter v-if="showFilter" @search="handleSearch" @refresh="handleRefresh" @download="handleDownload" />

    <!-- 标签页区域 -->
    <el-tabs v-model="activeName" @tab-click="handleTabClick">
      <el-tab-pane label="数据分析" name="chart">
        <AnalysisChart
          :title="title"
          :type="chartType"
          :height="height"
          :data="chartData"
          :chart-props="chartProps"
          :x-axis-name="finalXAxisName"
          :y-axis-name="finalYAxisName"
          @refresh="refreshChart"
        />
      </el-tab-pane>
      
      <el-tab-pane label="数据表格" name="table">
        <el-card class="data-card">
          <div slot="header" class="card-header">
            <span class="table-title">{{ title }} - 数据表格</span>
            <el-button type="text" @click="openTableHeaderDialog" class="edit-btn">编辑表头</el-button>
          </div>
          <el-table :data="tableData" border style="width: 100%" v-loading="loading" max-height="450">
            <el-table-column prop="name" :label="tableColumns.name" show-overflow-tooltip></el-table-column>
            <el-table-column prop="value" :label="tableColumns.value" show-overflow-tooltip>
              <template slot-scope="scope">
                {{ formatNumber(scope.row.value) }}
              </template>
            </el-table-column>
            <el-table-column label="占比" show-overflow-tooltip>
              <template slot-scope="scope">
                {{ getPercentage(scope.row.value) }}%
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 编辑表头对话框 -->
    <el-dialog title="编辑表头" :visible.sync="showTableHeaderDialog" width="500px">
      <el-form :model="tableHeaderForm" label-width="100px">
        <el-form-item label="第一列名称">
          <el-input v-model="tableHeaderForm.name" placeholder="请输入第一列名称"></el-input>
        </el-form-item>
        <el-form-item label="第二列名称">
          <el-input v-model="tableHeaderForm.value" placeholder="请输入第二列名称"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="showTableHeaderDialog = false">取消</el-button>
        <el-button type="primary" @click="saveTableHeader">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import AnalysisFilter from '@/components/analysis/AnalysisFilter.vue'
import AnalysisChart from '@/components/analysis/AnalysisChart.vue'
import Request from '@/utils/request'

export default {
  name: 'AnalysisTemplate',
  components: {
    AnalysisFilter,
    AnalysisChart
  },
  props: {
    height: {
      type: Number,
      default: 430
    },
    category: {
      type: String,
      default: ''
    },
    showFilter: {
      type: Boolean,
      default: true
    },
    // 图表配置
    title: {
      type: String,
      required: true
    },
    chartType: {
      type: String,
      required: true
    },
    chartProps: {
      type: Object,
      default: () => ({})
    },
    xAxisName: {
      type: String,
      default: ''
    },
    yAxisName: {
      type: String,
      default: ''
    },
    // API配置（使用 path 字段）
    apiUrl: {
      type: String,
      required: true
    },
    // 表格列配置
    tableColumns: {
      type: Object,
      default: () => ({
        name: '名称',
        value: '数值'
      })
    }
  },
  computed: {
    // 自动从 tableColumns 获取轴名称
    finalXAxisName() {
      // 水平条形图的轴名称是相反的
      if (this.chartType === 'horizontal-bar') {
        return this.xAxisName || this.tableColumns.value || ''
      }
      return this.xAxisName || this.tableColumns.name || ''
    },
    finalYAxisName() {
      // 水平条形图的轴名称是相反的
      if (this.chartType === 'horizontal-bar') {
        return this.yAxisName || this.tableColumns.name || ''
      }
      return this.yAxisName || this.tableColumns.value || ''
    }
  },
  data() {
    return {
      activeName: 'chart',
      chartData: [],
      tableData: [],
      loading: false,
      searchForm: {
        category: ''
      },
      showTableHeaderDialog: false,
      tableHeaderForm: {
        name: '',
        value: ''
      }
    }
  },
  watch: {
    category: {
      handler(newVal) {
        this.searchForm.category = newVal
        this.fetchData()
      },
      immediate: true
    }
  },
  created() {
    this.searchForm.category = this.category
  },
  methods: {
    async fetchData() {
      try {
        this.loading = true
        const params = {}
        if (this.searchForm.category && this.searchForm.category.length > 0) {
          // 多选分类，用逗号分隔
          params.province = this.searchForm.category.join(',')
        }
        
        const res = await Request.get(this.apiUrl, { params })
        if (res.code === '0') {
          const rawData = res.data || []
          // 如果是水平条形图，需要反转数据顺序
          this.chartData = this.chartType === 'horizontal-bar' ? [...rawData].reverse() : rawData
          this.tableData = rawData
        }
      } catch (error) {
      } finally {
        this.loading = false
      }
    },
    handleSearch(searchForm) {
      this.searchForm = { ...searchForm }
      this.fetchData()
    },
    refreshChart() {
      this.fetchData()
    },
    handleTabClick(tab, event) {
      console.log('切换到标签页:', tab.name)
    },
    handleRefresh() {
      this.fetchData()
    },
    handleDownload() {
      this.downloadData()
    },
    downloadData() {
      if (this.tableData && this.tableData.length > 0) {
        // 生成Excel数据
        const headers = [this.tableColumns.name, this.tableColumns.value, '占比']
        const data = this.tableData.map(item => [
          item.name,
          this.formatNumber(item.value),
          this.getPercentage(item.value) + '%'
        ])
        
        // 创建CSV内容
        const csvContent = [headers, ...data]
          .map(row => row.join(','))
          .join('\n')
        
        // 下载文件
        const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' })
        const link = document.createElement('a')
        const url = URL.createObjectURL(blob)
        link.setAttribute('href', url)
        link.setAttribute('download', `${this.title}数据.csv`)
        link.style.visibility = 'hidden'
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        
        this.$message.success('数据下载成功')
      } else {
        this.$message.warning('暂无数据可下载')
      }
    },
    formatNumber(value) {
      if (typeof value === 'number') {
        return value.toLocaleString()
      }
      return value
    },
    getPercentage(value) {
      if (!this.tableData || this.tableData.length === 0) return '0.00'
      const total = this.tableData.reduce((sum, item) => sum + (parseFloat(item.value) || 0), 0)
      if (total === 0) return '0.00'
      return ((parseFloat(value) || 0) / total * 100).toFixed(2)
    },
    // 打开编辑表头对话框
    openTableHeaderDialog() {
      this.tableHeaderForm = {
        name: this.tableColumns.name,
        value: this.tableColumns.value
      }
      this.showTableHeaderDialog = true
    },
    // 保存表头配置
    async saveTableHeader() {
      try {
        // 验证输入
        if (!this.tableHeaderForm.name.trim()) {
          this.$message.error('请输入第一列名称')
          return
        }
        if (!this.tableHeaderForm.value.trim()) {
          this.$message.error('请输入第二列名称')
          return
        }

        // 获取当前菜单数据
        const menuData = JSON.parse(localStorage.getItem('userMenuList') || '[]')
        const currentMenu = this.findMenuByName(menuData, this.title)
        
        if (!currentMenu) {
          this.$message.error('未找到对应的菜单项')
          return
        }

        // 更新菜单配置
        const updateData = {
          id: currentMenu.id,
          tableColumnName: this.tableHeaderForm.name.trim(),
          tableColumnValue: this.tableHeaderForm.value.trim()
        }

        // 发送请求更新数据库
        const res = await Request.put(`/menu/${currentMenu.id}`, updateData)
        if (res.code === '0') {
          // 更新本地菜单数据
          this.updateLocalMenuData(currentMenu.id, updateData)
          
          // 更新当前组件的表格列配置
          this.$emit('update-table-columns', {
            name: this.tableHeaderForm.name.trim(),
            value: this.tableHeaderForm.value.trim()
          })
          
          this.$message.success('表头配置保存成功，重新登录生效')
          this.showTableHeaderDialog = false
        } else {
          this.$message.error('保存失败：' + res.message)
        }
      } catch (error) {
        // 静默处理保存表头配置失败
        this.$message.error('保存失败')
      }
    },
    // 递归查找菜单项
    findMenuByName(menus, targetName) {
      for (const menu of menus) {
        if (menu.name === targetName) {
          return menu
        }
        if (menu.children && menu.children.length > 0) {
          const found = this.findMenuByName(menu.children, targetName)
          if (found) {
            return found
          }
        }
      }
      return null
    },
    // 更新本地菜单数据
    updateLocalMenuData(menuId, updateData) {
      const menuData = JSON.parse(localStorage.getItem('userMenuList') || '[]')
      
      const updateMenu = (menus) => {
        menus.forEach(menu => {
          if (menu.id === menuId) {
            Object.assign(menu, updateData)
          }
          if (menu.children && menu.children.length > 0) {
            updateMenu(menu.children)
          }
        })
      }
      
      updateMenu(menuData)
      localStorage.setItem('userMenuList', JSON.stringify(menuData))
    }
  }
}
</script>

<style scoped>
.data-card {
  border-radius: 8px;
}

:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
}

:deep(.el-table th) {
  background-color: #fafafa;
  font-weight: 500;
  color: #1f2f3d;
}

:deep(.el-table td) {
  padding: 12px 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px 10px;
  border-bottom: 1px solid #ebeef5;
}

.table-title {
  font-size: 16px;
  font-weight: 500;
  color: #1f2f3d;
}

.edit-btn {
  color: #409EFF;
  font-size: 14px;
}

.edit-btn:hover {
  color: #66b1ff;
}
</style>
