<template>
  <div class="chart-only-container">
    <AnalysisChart
      :title="''"
      :type="finalChartType"
      :height="height"
      :data="chartData"
      :chart-props="finalChartProps"
      :x-axis-name="finalXAxisName"
      :y-axis-name="finalYAxisName"
      :show-controls="false"
    />
  </div>
</template>

<script>
import AnalysisChart from '@/components/analysis/AnalysisChart.vue'
import Request from '@/utils/request'

export default {
  name: 'AnalysisChartOnly',
  components: {
    AnalysisChart
  },
  props: {
    title: {
      type: String,
      required: true
    },
    height: {
      type: Number,
      default: 220
    }
  },
  data() {
    return {
      chartData: []
    }
  },
  computed: {
    // 从 localStorage 的菜单数据中获取对应的菜单项
    currentMenu() {
      try {
        const menuData = JSON.parse(localStorage.getItem('userMenuList') || '[]')
        
        // 递归查找菜单项
        const findMenu = (menus, targetName) => {
          for (const menu of menus) {
            if (menu.name === targetName) {
              return menu
            }
            if (menu.children && menu.children.length > 0) {
              const found = findMenu(menu.children, targetName)
              if (found) {
                return found
              }
            }
          }
          return null
        }
        
        return findMenu(menuData, this.title)
      } catch (error) {
        // 静默处理获取菜单数据失败
        return null
      }
    },
    // 从菜单数据中获取 API 地址
    apiUrl() {
      return this.currentMenu?.path || ''
    },
    // 从菜单数据中获取图表类型
    finalChartType() {
      const chartType = this.currentMenu?.chartType
      return chartType && chartType.trim() !== '' ? chartType : 'bar'
    },
    // 从菜单数据中获取图表颜色
    finalChartProps() {
      const props = {}
      const chartColor = this.currentMenu?.chartColor
      if (chartColor && chartColor.trim() !== '') {
        props.color = chartColor
      } else {
        props.color = '#409EFF'
      }
      return props
    },
    // 从菜单数据中获取表格列配置
    finalTableColumns() {
      const columnName = this.currentMenu?.tableColumnName
      const columnValue = this.currentMenu?.tableColumnValue
      
      if (columnName && columnName.trim() !== '' && columnValue && columnValue.trim() !== '') {
        return {
          name: columnName,
          value: columnValue
        }
      }
      return { name: '名称', value: '数值' }
    },
    // 自动从 tableColumns 获取轴名称
    finalXAxisName() {
      if (this.finalChartType === 'horizontal-bar') {
        return this.finalTableColumns.value || ''
      }
      return this.finalTableColumns.name || ''
    },
    finalYAxisName() {
      if (this.finalChartType === 'horizontal-bar') {
        return this.finalTableColumns.name || ''
      }
      return this.finalTableColumns.value || ''
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    async fetchData() {
      try {
        if (!this.apiUrl) {
          console.warn('API URL 为空，跳过数据获取')
          return
        }
        
        const res = await Request.get(this.apiUrl)
        if (res.code === '0') {
          const rawData = res.data || []
          // 如果是水平条形图，需要反转数据顺序
          this.chartData = this.finalChartType === 'horizontal-bar' ? [...rawData].reverse() : rawData
        }
      } catch (error) {
        // console.error('获取分析数据失败:', error)
      }
    }
  }
}
</script>

<style scoped>
.chart-only-container {
  width: 100%;
  height: 100%;
}
</style>
