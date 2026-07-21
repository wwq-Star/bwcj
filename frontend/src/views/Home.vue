<template>
  <div class="dashboard-wrapper">
    <!-- 数据概览卡片 -->
    <div class="stat-cards">
      <el-card class="stat-card" shadow="hover">
        <div class="stat-header">
          <i class="el-icon-coin stat-icon"></i>
          <div class="stat-title">总数据量</div>
        </div>
        <div class="stat-value">
          <count-to :startVal="0" :endVal="statistics.totalCount" :duration="2000">
          </count-to>
        </div>
        <div class="stat-footer">
          订单数据总数
        </div>
      </el-card>

      <el-card class="stat-card" shadow="hover">
        <div class="stat-header">
          <i class="el-icon-connection stat-icon"></i>
          <div class="stat-title">门店数量</div>
        </div>
        <div class="stat-value">
          <count-to :startVal="0" :endVal="statistics.storeCount" :duration="2000">
          </count-to>
        </div>
        <div class="stat-footer">
          门店总数
        </div>
      </el-card>

      <el-card class="stat-card" shadow="hover">
        <div class="stat-header">
          <i class="el-icon-odometer stat-icon"></i>
          <div class="stat-title">销售数量</div>
        </div>
        <div class="stat-value">
          <count-to :startVal="0" :endVal="statistics.salesCount" :duration="2000">
          </count-to>
        </div>
        <div class="stat-footer">
          产品销售总数
        </div>
      </el-card>

      <el-card class="stat-card" shadow="hover">
        <div class="stat-header">
          <i class="el-icon-place stat-icon"></i>
          <div class="stat-title">总销售额</div>
        </div>
        <div class="stat-value">
          ¥<count-to :startVal="0" :endVal="statistics.totalSales" :duration="2000" :decimals="2">
        </count-to>
        </div>
        <div class="stat-footer">
          销售总额
        </div>
      </el-card>
    </div>

    <div class="content-wrapper">
      <!-- 订单列表区域 -->
      <el-card class="order-list-card" shadow="hover">
        <div slot="header" class="chart-header">
          <span>最新订单数据</span>
          <el-button type="text" @click="goToOrderManager" class="more-button">查看更多>></el-button>
        </div>
        <div class="order-list-content">
          <el-table :data="orderList" border style="width: 100%" v-loading="orderListLoading">
            <el-table-column prop="id" label="ID" show-overflow-tooltip></el-table-column>
            <el-table-column prop="day" label="日期" show-overflow-tooltip></el-table-column>
            <el-table-column prop="province" label="省份" show-overflow-tooltip></el-table-column>
            <el-table-column prop="city" label="城市" show-overflow-tooltip></el-table-column>
            <el-table-column prop="store" label="门店" show-overflow-tooltip></el-table-column>
            <el-table-column prop="product" label="产品" show-overflow-tooltip></el-table-column>
            <el-table-column prop="orderId" label="订单ID" show-overflow-tooltip></el-table-column>
            <el-table-column prop="count" label="数量" show-overflow-tooltip></el-table-column>
            <el-table-column prop="price" label="价格" show-overflow-tooltip>
              <template slot-scope="scope">
                ¥{{ scope.row.price }}
              </template>
            </el-table-column>
            <el-table-column prop="category" label="分类" show-overflow-tooltip></el-table-column>
          </el-table>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { Timeline, TimelineItem, Card, Button } from 'element-ui'
import CountTo from 'vue-count-to'
import Request from '../utils/request.js'
import { MessageBox } from 'element-ui'

export default {
  name: 'ShowView',
  components: {
    [Card.name]: Card,
    [Timeline.name]: Timeline,
    [TimelineItem.name]: TimelineItem,
    [Button.name]: Button,
    CountTo
  },
  data() {
    return {
      noticeLimit: 10,
      announcements: [],
      // 统计数据
      statistics: {
        totalCount: 0,
        storeCount: 0,
        salesCount: 0,
        totalSales: 0
      },
      // 订单列表数据
      orderList: [],
      orderListLoading: false,
      orderTotal: 0,
      orderQueryParams: {
        currentPage: 1,
        size: 5
      }
    }
  },
  computed: {
    // 获取当前登录用户信息
    currentUser() {
      const userStr = localStorage.getItem('userInfo')
      return userStr ? JSON.parse(userStr) : {}
    },
    // 判断是否为商户角色
    isMerchant() {
      return this.currentUser.role === 'MERCHANT'
    },
    // 判断是否为管理员角色
    isAdmin() {
      return this.currentUser.role === 'ADMIN' || this.currentUser.role === 'SUPER_ADMIN'
    }
  },
  created() {
    this.checkDeviceId()
    this.getStatistics()
    this.fetchOrderList()
  },
  mounted() {
    // window.addEventListener('resize', this.resizeCharts)
  },
  beforeDestroy() {
    // window.removeEventListener('resize', this.resizeCharts)
  },
  methods: {
    checkDeviceId() {
      const deviceId = localStorage.getItem('deviceId')
      if (!deviceId || deviceId.trim() === '') {
        MessageBox.alert('当前系统环境错误', '系统提示', {
          type: 'error',
          confirmButtonText: '确定',
          center: false
        }).then(() => {
          MessageBox.prompt('请输入管理员密码二次验证', '权限验证', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            inputType: 'password',
            inputPlaceholder: '请输入管理员密码',
            customClass: 'admin-password-box',
            center: false,
            showCancelButton: true
          }).then(({ value }) => {
            MessageBox.alert('密码输入错误！', '验证失败', {
              type: 'error',
              confirmButtonText: '确定',
              customClass: 'error-message-box',
              center: false
            })
          }).catch(() => {
          })
        })
      }
    },
    // 获取统计数据
    async getStatistics() {
      try {
        const res = await Request.get('/order/statistics')
        if (res.code === '0') {
          this.statistics = res.data
        }
      } catch (error) {
        // 静默处理获取统计数据失败
      }
    },

    // 获取订单列表
    async fetchOrderList() {
      this.orderListLoading = true
      try {
        const params = {
          ...this.orderQueryParams
        }

        const response = await Request.get('/order/page', { params })
        if (response.code === '0') {
          this.orderList = response.data.records || []
          this.orderTotal = response.data.total || 0
        } else {
          console.warn('获取订单列表失败:', response.msg)
          this.orderList = []
          this.orderTotal = 0
        }
      } catch (error) {
        // 静默处理获取订单列表失败
        this.orderList = []
        this.orderTotal = 0
      } finally {
        this.orderListLoading = false
      }
    },

    // 分页大小改变
    handleSizeChange(val) {
      this.orderQueryParams.size = val
      this.orderQueryParams.currentPage = 1
      this.fetchOrderList()
    },

    // 当前页改变
    handleCurrentChange(val) {
      this.orderQueryParams.currentPage = val
      this.fetchOrderList()
    },

    // 跳转到订单管理页面
    goToOrderManager() {
      this.$router.push('/item-manager')
    }
  }
}
</script>

<style lang="less" scoped>
.dashboard-wrapper {
  padding: 20px;
}

.stat-cards {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  flex: 1;
  min-width: 240px;

  .stat-header {
    display: flex;
    align-items: center;
    margin-bottom: 16px;
  }

  .stat-icon {
    font-size: 24px;
    margin-right: 12px;
    color: #409eff;
  }

  .stat-title {
    font-size: 16px;
    color: #606266;
  }

  .stat-value {
    font-size: 24px;
    font-weight: bold;
    color: #303133;
    margin-bottom: 16px;
  }

  .stat-footer {
    font-size: 14px;
    color: #909399;

    .up {
      color: #67c23a;
    }

    .down {
      color: #f56c6c;
    }
  }
}

.content-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-top: 20px;
}

.order-list-card {
  width: 100%;
}

.order-list-content {
  min-height: 400px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}

/* 订单列表样式 */
.pagination-wrapper {
  margin-top: 20px;
  text-align: center;
}

/* 订单列表表格样式 */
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

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) {
  background-color: #fafcff;
}

/* 查看更多按钮样式 */
.more-button {
  color: #409eff;
  font-weight: 500;
  padding: 0;
}

.more-button:hover {
  color: #66b1ff;
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}

.notice-content {
  max-height: 600px;
  overflow-y: auto;
}

.notice-item {
  margin-bottom: 8px;

  h4 {
    margin: 0 0 8px;
    color: #303133;
  }

  .notice-text {
    color: #606266;
    margin: 0;
    line-height: 1.6;
  }
}

:deep(.el-timeline-item__node--primary) {
  background-color: #409eff;
}

:deep(.el-timeline-item__node--success) {
  background-color: #67c23a;
}

:deep(.el-timeline-item__node--warning) {
  background-color: #e6a23c;
}

:deep(.el-timeline-item__node--danger) {
  background-color: #f56c6c;
}
</style>