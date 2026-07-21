<template>
  <AnalysisTemplate
    :title="title"
    :chart-type="finalChartType"
    :chart-props="finalChartProps"
    :api-url="apiUrl"
    :table-columns="finalTableColumns"
  />
</template>

<script>
import AnalysisTemplate from '@/components/analysis/AnalysisTemplate.vue'

export default {
  name: 'AnalysisConfig',
  components: {
    AnalysisTemplate
  },
  props: {
    title: {
      type: String,
      required: true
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
            // 如果当前菜单名称匹配
            if (menu.name === targetName) {
              return menu
            }
            // 如果有子菜单，递归查找
            if (menu.children && menu.children.length > 0) {
              const found = findMenu(menu.children, targetName)
              if (found) {
                return found
              }
            }
          }
          return null
        }
        
        const menu = findMenu(menuData, this.title)
        return menu
      } catch (error) {
        // 静默处理获取菜单数据失败
        return null
      }
    },
    // 从菜单数据中获取 API 地址（使用 path 字段）
    apiUrl() {
      return this.currentMenu?.path || ''
    },
    // 从菜单数据中获取图表类型，如果没有则使用默认值
    finalChartType() {
      const chartType = this.currentMenu?.chartType
      return chartType && chartType.trim() !== '' ? chartType : 'bar'
    },
    // 从菜单数据中获取图表颜色，如果没有则使用默认值
    finalChartProps() {
      const props = {}
      
      // 如果菜单中有保存的颜色且不为空，使用保存的颜色
      const chartColor = this.currentMenu?.chartColor
      if (chartColor && chartColor.trim() !== '') {
        props.color = chartColor
      } else {
        // 默认蓝色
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
      // 默认配置
      return { name: '名称', value: '数值' }
    }
  }
}
</script>
