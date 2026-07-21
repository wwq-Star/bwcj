<template>
  <div class="order-manager">
    <!-- 页面标题区域 -->
    <!-- <div class="page-header">
      <h2>霸王茶姬订单数据管理</h2>
      <el-tag type="info">共 {{ total }} 条订单记录</el-tag>
    </div> -->

    <!-- 数据统计卡片 -->
    <div class="statistics-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-left">
                <div class="stat-icon"><i class="el-icon-coin"></i></div>
                <div class="stat-title">总数据量</div>
              </div>
              <div class="stat-value">{{ statistics.totalCount  }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-left">
                <div class="stat-icon"><i class="el-icon-connection"></i></div>
                <div class="stat-title">门店数量</div>
              </div>
              <div class="stat-value">{{ statistics.storeCount  }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-left">
                <div class="stat-icon"><i class="el-icon-odometer"></i></div>
                <div class="stat-title">销售数量</div>
              </div>
              <div class="stat-value">{{ statistics.salesCount  }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-left">
                <div class="stat-icon"><i class="el-icon-place"></i></div>
                <div class="stat-title">总销售额</div>
              </div>
              <div class="stat-value">¥{{ statistics.totalSales  }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 搜索和操作区域 -->
    <el-card class="operation-area" shadow="hover">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="省份">
          <el-input v-model="searchForm.province" placeholder="请输入省份" clearable></el-input>
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="searchForm.city" placeholder="请输入城市" clearable></el-input>
        </el-form-item>
        <el-form-item label="门店">
          <el-input v-model="searchForm.store" placeholder="请输入门店" clearable></el-input>
        </el-form-item>
        <el-form-item label="产品">
          <el-input v-model="searchForm.product" placeholder="请输入产品名称" clearable></el-input>
        </el-form-item>
        <el-form-item>
          <el-button size="medium" plain type="primary" @click="handleSearch">查询</el-button>
          <el-button size="medium" plain @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="operation-buttons">
        <el-button plain size="medium" type="primary" icon="el-icon-plus" class="add-button" @click="handleAdd">新增订单</el-button>
        <el-button plain size="medium" icon="el-icon-refresh" @click="getList">刷新</el-button>
      </div>
    </el-card>

        <!-- 订单列表 -->
    <el-card class="table-card" shadow="hover">
      <el-table :data="orders" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="province" label="省份" show-overflow-tooltip></el-table-column>
        <el-table-column prop="city" label="城市" show-overflow-tooltip></el-table-column>
        <el-table-column prop="region" label="区域" show-overflow-tooltip>
          <template slot-scope="scope">
            {{ scope.row.region }}{{ scope.row.region ? '(区/县)' : '' }}
          </template>
        </el-table-column>
        <el-table-column prop="store" label="门店" show-overflow-tooltip></el-table-column>
        <el-table-column prop="product" label="产品" show-overflow-tooltip></el-table-column>
        <el-table-column prop="orderId" label="订单ID" show-overflow-tooltip></el-table-column>
        <el-table-column prop="orderDate" label="订单日期" show-overflow-tooltip></el-table-column>
        <el-table-column prop="category" label="分类" show-overflow-tooltip></el-table-column>
        <el-table-column prop="count" label="数量" show-overflow-tooltip></el-table-column>
        <el-table-column prop="price" label="价格" show-overflow-tooltip>
          <template slot-scope="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" icon="el-icon-edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="text" size="small" icon="el-icon-delete" class="delete-btn" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <pagination v-show="total > 0" :total="total" :page.sync="queryParams.currentPage" :limit.sync="queryParams.size" @pagination="getList" />
    </el-card>

    <!-- 订单表单对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="1000px" :close-on-click-modal="false">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px" class="order-form">
        <!-- 自动生成选项（仅新增时显示） -->
        <el-form-item v-if="!form.id" label="自动生成">
          <el-switch
            v-model="autoGenerate"
            active-text="是"
            inactive-text="否"
            active-color="#67c23a"
            inactive-color="#c0c4cc">
          </el-switch>
          <span class="auto-generate-tip">开启后，将自动生成订单数据</span>
        </el-form-item>
        <el-form-item v-if="!form.id && autoGenerate" label="生成数量">
          <el-input-number 
            v-model="generateCount" 
            :min="1" 
            :max="1000" 
            :step="1"
            style="width: 200px;">
          </el-input-number>
          <span class="auto-generate-tip" style="margin-left: 10px;">请输入要生成的订单数量（1-1000）</span>
        </el-form-item>
        <el-divider v-if="!form.id && autoGenerate"></el-divider>
        <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="日期" prop="day">
                <el-date-picker v-model="form.day" type="datetime" placeholder="选择日期时间" format="yyyy-MM-dd HH:mm:ss" style="width: 100%;"></el-date-picker>
              </el-form-item>
            </el-col>
          <el-col :span="12">
            <el-form-item label="省份" prop="province">
              <el-input v-model="form.province" placeholder="请输入省份"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="城市" prop="city">
              <el-input v-model="form.city" placeholder="请输入城市"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="区域" prop="region">
              <el-input v-model="form.region" placeholder="请输入区域"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="门店" prop="store">
              <el-input v-model="form.store" placeholder="请输入门店"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品" prop="product">
              <el-input v-model="form.product" placeholder="请输入产品名称"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="订单ID" prop="orderId">
              <el-input v-model="form.orderId" placeholder="请输入订单ID"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="订单日期" prop="orderDate">
              <el-date-picker v-model="form.orderDate" type="datetime" placeholder="选择订单日期时间" format="yyyy-MM-dd HH:mm:ss" style="width: 100%;"></el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="星期" prop="dayWeek">
              <el-select v-model="form.dayWeek" placeholder="请选择星期" style="width: 100%;">
                <el-option label="星期一" value="星期一"></el-option>
                <el-option label="星期二" value="星期二"></el-option>
                <el-option label="星期三" value="星期三"></el-option>
                <el-option label="星期四" value="星期四"></el-option>
                <el-option label="星期五" value="星期五"></el-option>
                <el-option label="星期六" value="星期六"></el-option>
                <el-option label="星期日" value="星期日"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="小时" prop="hourDay">
              <el-input-number v-model="form.hourDay" :min="0" :max="23" :step="1" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="分类" prop="category">
              <el-input v-model="form.category" placeholder="请输入分类"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="数量" prop="count">
              <el-input-number v-model="form.count" :min="1" :step="1" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :precision="2" :step="0.01" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting">
          {{ autoGenerate && !form.id ? '生成订单' : '确 定' }}
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import Request from '@/utils/request'
import Pagination from '@/components/Pagination/index.vue'

export default {
  name: 'OrderManager',
  inject: ['userInfo'],
  components: {
    Pagination
  },
  data() {
    return {
      // 搜索表单
      searchForm: {
        province: '',
        city: '',
        store: '',
        product: ''
      },
      // 查询参数
      queryParams: {
        currentPage: 1,
        size: 10
      },
      // 订单列表
      orders: [],
      // 总数
      total: 0,
      // 统计数据
      statistics: {
        totalCount: 0,
        storeCount: 0,
        salesCount: 0,
        totalSales: 0
      },
      // 对话框显示
      dialogVisible: false,
      // 对话框标题
      dialogTitle: '',
      // 是否自动生成
      autoGenerate: false,
      // 生成数量
      generateCount: 10,
      // 提交状态
      submitting: false,
      // 表单数据
      form: {
        id: undefined,
        day: '',
        province: '',
        city: '',
        region: '',
        store: '',
        product: '',
        orderId: '',
        orderDate: '',
        dayWeek: '',
        hourDay: 0,
        category: '',
        count: 1,
        price: 0
      },
      // 表单校验规则
      rules: {
        day: [
          { required: true, message: '请选择日期', trigger: 'change' }
        ],
        province: [
          { required: true, message: '请输入省份', trigger: 'blur' }
        ],
        city: [
          { required: true, message: '请输入城市', trigger: 'blur' }
        ],
        store: [
          { required: true, message: '请输入门店', trigger: 'blur' }
        ],
        product: [
          { required: true, message: '请输入产品名称', trigger: 'blur' }
        ],
        orderId: [
          { required: true, message: '请输入订单ID', trigger: 'blur' }
        ],
        orderDate: [
          { required: true, message: '请选择订单日期', trigger: 'change' }
        ],
        count: [
          { required: true, message: '请输入数量', trigger: 'blur' }
        ],
        price: [
          { required: true, message: '请输入价格', trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.getList()
    this.getStatistics()
  },
  methods: {
    // 获取订单列表
    async getList() {
      try {
        const params = {
          ...this.queryParams,
          province: this.searchForm.province,
          city: this.searchForm.city,
          store: this.searchForm.store,
          product: this.searchForm.product
        }
        const res = await Request.get('/order/page', { params })
        if (res.code === '0') {
          this.orders = res.data.records || []
          this.total = res.data.total
        }
      } catch (error) {
        // 静默处理获取订单列表失败
        this.orders = []
        this.total = 0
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
    // 搜索
    handleSearch() {
      this.queryParams.currentPage = 1
      this.getList()
    },
    // 重置搜索
    resetSearch() {
      this.searchForm = {
        province: '',
        city: '',
        store: '',
        product: ''
      }
      this.handleSearch()
    },
    // 新增订单
    handleAdd() {
      this.dialogTitle = '新增订单'
      this.autoGenerate = false
      this.generateCount = 10
      this.form = {
        id: undefined,
        day: '',
        province: '',
        city: '',
        region: '',
        store: '',
        product: '',
        orderId: '',
        orderDate: '',
        dayWeek: '',
        hourDay: 0,
        category: '',
        count: 1,
        price: 0
      }
      this.dialogVisible = true
    },
    // 编辑订单
    handleEdit(row) {
      this.dialogTitle = '编辑订单'
      this.form = { ...row }
      
      // 处理日期字段，将字符串转换为Date对象
      if (this.form.day && typeof this.form.day === 'string') {
        this.form.day = new Date(this.form.day)
      }
      if (this.form.orderDate && typeof this.form.orderDate === 'string') {
        this.form.orderDate = new Date(this.form.orderDate)
      }
      
      this.dialogVisible = true
    },
    // 删除订单
    handleDelete(row) {
      this.$confirm('确认删除该订单?', '提示', {
        type: 'warning'
      }).then(async () => {
        try {
          const res = await Request.delete(`/order/${row.id}`)
          if (res.code === '0') {
            this.$message.success('删除成功')
            this.getList()
          } else {
            this.$message({
              message: res.msg,
              type: 'error'
            })
          }
        } catch (error) {
          // 静默处理删除订单失败
        }
      }).catch(() => { })
    },
    // 提交表单
    submitForm() {
      // 如果是自动生成模式
      if (this.autoGenerate && !this.form.id) {
        this.generateOrders()
        return
      }
      
      this.$refs.form.validate(async (valid) => {
        if (valid) {
          this.submitting = true
          try {
            const method = this.form.id ? 'put' : 'post'
            const url = this.form.id ? `/order/${this.form.id}` : '/order'
            
            // 处理日期格式
            const formData = { ...this.form }
            if (formData.day instanceof Date) {
              formData.day = this.formatDateTime(formData.day)
            }
            if (formData.orderDate instanceof Date) {
              formData.orderDate = this.formatDateTime(formData.orderDate)
            }
            
            const res = await Request[method](url, formData)
            if (res.code === '0') {
              this.$message.success(`${this.form.id ? '更新' : '添加'}成功`)
              this.dialogVisible = false
              this.getList()
            }
          } catch (error) {
            this.$message.error('操作失败，请重试')
          } finally {
            this.submitting = false
          }
        }
      })
    },
    // 自动生成订单
    async generateOrders() {
      if (!this.generateCount || this.generateCount < 1 || this.generateCount > 1000) {
        this.$message.warning('请输入有效的生成数量（1-1000）')
        return
      }
      
      this.submitting = true
      try {
        const res = await Request.post('/order/batchGenerate', {
          count: this.generateCount
        })
        
        if (res.code === '0') {
          this.$message.success(`成功生成 ${this.generateCount} 条订单数据`)
          this.dialogVisible = false
          this.getList()
          this.getStatistics()
        } else {
          this.$message.error(res.msg || '生成订单失败')
        }
      } catch (error) {
        this.$message.error('生成订单失败，请重试')
      } finally {
        this.submitting = false
      }
    },
    // 格式化日期时间
    formatDateTime(date) {
      if (!date) return ''
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      const seconds = String(date.getSeconds()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
    }
  },
  computed: {
    getStoreCount() {
      const stores = new Set(this.orders.map(order => order.store).filter(Boolean))
      return stores.size
    },
    getSalesCount() {
      return this.orders.reduce((total, order) => {
        const count = parseInt(order.count) || 0
        return total + count
      }, 0)
    },
    getTotalSales() {
      return this.orders.reduce((total, order) => {
        const price = parseFloat(order.price) || 0
        const count = parseInt(order.count) || 0
        return total + (price * count)
      }, 0).toFixed(2)
    }
  }
}
</script>

<style scoped>
.order-manager {
  padding: 12px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 60px);
}

.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.page-header h2 {
  font-size: 12px;
  font-weight: 500;
  color: #1f2f3d;
  margin: 0;
  margin-right: 15px;
}

.statistics-cards {
  margin-bottom: 12px;
}

.stat-card {
  border-radius: 8px;
  transition: all 0.3s;
  border: none;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.stat-content {
  padding: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-left {
  display: flex;
  flex-direction: column;
  text-align: center;
  width: 100px;
  gap: 4px;
  align-items: flex-start;
}

.stat-icon {
  font-size: 24px;
  color: #409eff;
  opacity: 0.8;
  width: 100%;
  text-align: center;
}

.stat-title {
  font-size: 13px;
  color: #909399;
  width: 100%;
  text-align: center;
}

.stat-value {
  font-size: 22px;
  font-weight: 600;
  color: #1f2f3d;
}

.operation-area {
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  margin-bottom: 12px;
}

.table-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
  padding-bottom: 15px;
}

.operation-buttons {
  margin-top: 10px;
  display: flex;
  gap: 12px;
}

:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: none;

  th {
    background-color: #fafafa;
    font-weight: 500;
    color: #1f2f3d;
    padding: 12px 0;
  }

  td {
    padding: 12px 0;
  }
}

/* 美化对话框 */
:deep(.el-dialog) {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

:deep(.el-dialog__header) {
  padding: 12px;
  border-bottom: 2px solid #ebeef5;
  margin: 0;
}

:deep(.el-dialog__title) {
  font-size: 18px;
  font-weight: 500;
  color: #1f2f3d;
}

:deep(.el-dialog__body) {
  padding: 32px 12px;
}

:deep(.el-dialog__footer) {
  padding: 16px 12px;
  border-top: 1px solid #ebeef5;
}

/* 美化表单 */
:deep(.el-form-item__label) {
  font-weight: 500;
  color: #1f2f3d;
}

:deep(.el-input__inner) {
  border-radius: 6px;
}

.delete-btn {
  color: #f56c6c;
  margin-left: 12px;
}

.delete-btn:hover {
  color: #ff4949;
}

.discount-tip {
  margin-left: 10px;
  color: #909399;
  font-size: 13px;
}

:deep(.el-switch.is-checked .el-switch__core) {
  border-color: #67c23a;
  background-color: #67c23a;
}

/* 订单表单样式 */
.order-form {
  padding: 20px;
}

.order-form .el-form-item {
  margin-bottom: 20px;
}

.order-form .el-input-number {
  width: 100%;
}

.order-form .el-select {
  width: 100%;
}

.order-form .el-date-picker {
  width: 100%;
}

.auto-generate-tip {
  margin-left: 10px;
  color: #909399;
  font-size: 13px;
}
</style> 
</style> 