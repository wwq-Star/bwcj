<template>
  <BaseChart
    :title="title"
    :height="height"
    :options="chartOptions"
    :theme="theme"
  />
</template>

<script>
import BaseChart from './BaseChart.vue'

export default {
  name: 'CompareBarChart',
  components: {
    BaseChart
  },
  props: {
    title: {
      type: String,
      default: '对比柱状图'
    },
    height: {
      type: Number,
      default: 300
    },
    data: {
      type: Array,
      required: true
    },
    series1Name: {
      type: String,
      default: '系列1'
    },
    series2Name: {
      type: String,
      default: '系列2'
    },
    theme: {
      type: String,
      default: 'default'
    },
    color1: {
      type: String,
      default: '#409eff'
    },
    color2: {
      type: String,
      default: '#67c23a'
    },
    xAxisName: {
      type: String,
      default: ''
    },
    yAxisName: {
      type: String,
      default: ''
    }
  },
  computed: {
    xAxisData() {
      return this.data.map(item => item.name)
    },
    values1() {
      return this.data.map(item => item.value1)
    },
    values2() {
      return this.data.map(item => item.value2)
    },
    chartOptions() {
      return {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        legend: {
          data: [this.series1Name, this.series2Name],
          top: '5%',
          textStyle: {
            fontSize: 10
          }
        },
        grid: {
          left: '3%',
          right: '10%',
          bottom: '1%',
          top: '10%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: this.xAxisData,
          axisTick: {
            alignWithLabel: true
          },
          name: this.xAxisName,
          nameLocation: 'end',
          nameGap: 10,
          nameTextStyle: {
            color: '#666',
            fontSize: 12
          }
        },
        yAxis: {
          type: 'value',
          name: this.yAxisName,
          nameLocation: 'end',
          nameGap: 10,
          nameTextStyle: {
            color: '#666',
            fontSize: 12
          }
        },
        series: [
          {
            name: this.series1Name,
            type: 'bar',
            data: this.values1,
            itemStyle: {
              color: {
                type: 'linear',
                x: 0,
                y: 0,
                x2: 0,
                y2: 1,
                colorStops: [
                  {
                    offset: 0,
                    color: this.color1
                  },
                  {
                    offset: 1,
                    color: this.color1 + '80'
                  }
                ]
              }
            },
            label: {
              show: true,
              position: 'top',
              color: '#333',
              fontSize: 12
            }
          },
          {
            name: this.series2Name,
            type: 'bar',
            data: this.values2,
            itemStyle: {
              color: {
                type: 'linear',
                x: 0,
                y: 0,
                x2: 0,
                y2: 1,
                colorStops: [
                  {
                    offset: 0,
                    color: this.color2
                  },
                  {
                    offset: 1,
                    color: this.color2 + '80'
                  }
                ]
              }
            },
            label: {
              show: true,
              position: 'top',
              color: '#333',
              fontSize: 12
            }
          }
        ]
      }
    }
  }
}
</script>
