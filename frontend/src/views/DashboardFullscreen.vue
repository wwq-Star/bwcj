<template>
  <div class="dashboard-container">
    <!-- 数据大屏标题 -->
    <div class="dashboard-header">
      <h1 class="main-title">
        <span class="title-icon"></span>
        奶茶数据分析可视化大屏
        <span class="title-icon"></span>
      </h1>
    </div>

    <!-- 图表网格布局 -->
    <div class="charts-grid">
      <!-- 第一行：2-1-1布局 -->
      <div class="chart-row chart-row-multi">
        <div class="chart-item chart-item-double">
          <div class="chart-label">每天销量分析</div>
          <AnalysisDashboard title="每天销量分析" />
        </div>
        <div class="chart-item chart-item-single">
          <div class="chart-label">门店金额排名</div>
          <AnalysisDashboard title="门店金额排名" />
        </div>
        <div class="chart-item chart-item-single">
          <div class="chart-label">渠道销量分析</div>
          <AnalysisDashboard title="渠道销量分析" />
        </div>
      </div>

      <!-- 第二行：1-1-2布局 -->
      <div class="chart-row chart-row-multi">
        <div class="chart-item chart-item-single">
          <div class="chart-label">产品热度分析</div>
          <AnalysisDashboard title="产品热度分析" />
        </div>
        <div class="chart-item chart-item-single">
          <div class="chart-label">区域金额分析</div>
          <AnalysisDashboard title="区域金额分析" />
        </div>
        <div class="chart-item chart-item-double">
          <div class="chart-label">小时销售分析</div>
          <AnalysisDashboard title="小时销售分析" />
        </div>
      </div>
    </div>

    <!-- 装饰性元素（仅保留浮动圆圈） -->

  </div>
</template>

<style scoped>
.dashboard-container {
  padding: 10px;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 25%, #667eea 50%, #764ba2 75%, #f093fb 100%);
  min-height: 100vh;
  color: white;
  position: relative;
  overflow-y: auto;
}

.dashboard-header {
  text-align: center;
  margin-bottom: 10px;
  position: relative;
  z-index: 10;
}

.main-title {
  font-size: 48px;
  font-weight: 800;
  margin: 0 0 10px 0;
}

.title-icon {
  font-size: 40px;
  margin: 0 10px;
  animation: iconFloat 2s ease-in-out infinite alternate;
}

.subtitle {
  font-size: 18px;
  font-weight: 300;
  opacity: 0.9;
  letter-spacing: 2px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.charts-grid {
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-height: calc(100vh - 180px);
}

.chart-row {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
}

.chart-row-single {
  justify-content: center;
}

.chart-row-multi {
  justify-content: space-between;
}

.chart-item {
  position: relative;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 10px;
  backdrop-filter: blur(20px);
  border: 0.5px solid rgba(255, 255, 255, 0.15);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
  overflow: hidden;
}

.chart-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.1) 0%, rgba(255, 255, 255, 0.05) 100%);
  border-radius: 16px;
  z-index: 1;
}

.chart-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.3);
  border-color: rgba(255, 255, 255, 0.3);
}

.chart-label {
  position: relative;
  z-index: 2;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 10px;
  text-align: center;
  color: rgba(255, 255, 255, 0.9);
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.chart-item-city {
  width: 100%;
  max-width: 1200px;
  min-height: 270px;
}

.chart-item-single {
  flex: 1;
  min-height: 230px;
}

.chart-item-double {
  flex: 2;
  min-height: 230px;
}

/* 装饰性元素 */
.decorative-elements {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

.floating-circle {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(45deg, rgba(255, 255, 255, 0.1), rgba(255, 255, 255, 0.05));
  animation: float 6s ease-in-out infinite;
}

.circle-1 {
  width: 120px;
  height: 120px;
  top: 10%;
  left: 5%;
  animation-delay: 0s;
}

.circle-2 {
  width: 80px;
  height: 80px;
  top: 20%;
  right: 8%;
  animation-delay: 2s;
}

.circle-3 {
  width: 100px;
  height: 100px;
  bottom: 15%;
  left: 10%;
  animation-delay: 4s;
}

.circle-4 {
  width: 60px;
  height: 60px;
  bottom: 25%;
  right: 15%;
  animation-delay: 1s;
}

/* 动画效果 */
@keyframes titleGlow {
  0% {
    text-shadow: 0 4px 8px rgba(0, 0, 0, 0.4);
  }
  100% {
    text-shadow: 0 4px 20px rgba(255, 255, 255, 0.3), 0 0 30px rgba(255, 255, 255, 0.2);
  }
}

@keyframes iconFloat {
  0% {
    transform: translateY(0px);
  }
  100% {
    transform: translateY(-10px);
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) rotate(0deg);
    opacity: 0.7;
  }
  50% {
    transform: translateY(-20px) rotate(180deg);
    opacity: 0.3;
  }
}

/* 响应式设计 */
@media (max-width: 1600px) {
  .main-title {
    font-size: 42px;
  }

  .chart-item-city {
    min-height: 250px;
  }

  .chart-item-single {
    min-height: 200px;
  }

  .chart-item-double {
    min-height: 200px;
  }
}

@media (max-width: 1200px) {
  .dashboard-container {
    padding: 10px;
  }

  .main-title {
    font-size: 36px;
  }

  .charts-grid {
    min-height: calc(100vh - 160px);
  }

  .chart-row-multi {
    flex-direction: column;
    gap: 10px;
  }

  .chart-item-city,
  .chart-item-single,
  .chart-item-double {
    min-height: 150px;
  }
}

@media (max-width: 768px) {
  .dashboard-container {
    padding: 10px;
  }

  .main-title {
    font-size: 28px;
  }

  .title-icon {
    font-size: 24px;
    margin: 0 10px;
  }

  .subtitle {
    font-size: 14px;
  }

  .charts-grid {
    min-height: calc(100vh - 140px);
    gap: 10px;
  }

  .chart-item {
    padding: 10px;
  }

  .chart-item-city,
  .chart-item-single,
  .chart-item-double {
    min-height: 130px;
  }
}

/* 深色模式优化 */
@media (prefers-color-scheme: dark) {
  .chart-item {
    background: rgba(0, 0, 0, 0.2);
    border-color: rgba(255, 255, 255, 0.1);
  }
}
</style>