<template>
    <div class="lr-container">
<!--        <el-button class="back-home-btn" type="success" @click="goToHome">-->
<!--            <i class="el-icon-back"></i>-->
<!--            返回首页-->
<!--        </el-button>-->
        <div class="lr-content">
            <div class="lr-left">
                <div class="brand-info">
                    <h1>欢迎来到</h1>
                    <h1>{{ title }}</h1>
                    <p>数据驱动 • 智能分析</p>
                    <div class="features">
                        <div class="feature-item">
                            <i class="el-icon-data-analysis"></i>
                            <span>数据分析</span>
                        </div>
                        <div class="feature-item">
                            <i class="el-icon-pie-chart"></i>
                            <span>可视化图表</span>
                        </div>
                        <div class="feature-item">
                            <i class="el-icon-d-arrow-right"></i>
                            <span>趋势预测</span>
                        </div>
                    </div>
                </div>
            </div>
            <div class="lr-right">
                <router-view />
            </div>
        </div>
    </div>
</template>

<script>
export default {
    name: 'LRLayout',
    data() {
        return {
            title: process.env.VUE_APP_TITLE || '数据分析系统'
        }
    },
    methods: {
        goToHome() {
            this.$router.push('/')
        }
    }
}
</script>

<style scoped>
.lr-container {
    min-height: 100vh;
    display: flex;
    align-items: center;
    justify-content: center;
    background-image: url("@/assets/imgs/bg.jpg");
    background-size: cover;
    padding: 17px;
    position: relative;
}

.lr-content {
    display: flex;
    width: 825px;
    height: 495px;
    background: white;
    border-radius: 9px;
    box-shadow: 0 17px 50px rgba(0, 0, 0, 0.08);
    overflow: hidden;
    animation: slideUp 0.6s ease-out;
}

.lr-left {
    flex: 1;
    background-image: url("@/assets/imgs/bg.jpg");
    background-size: cover;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 50px;
    position: relative;
    overflow: hidden;
}

.brand-info {
    position: relative;
    color: white;
    text-align: center;
    z-index: 1;
}

.logo-container {
    width: 66px;
    height: 66px;
    margin: 0 auto 20px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
}

.logo-container i {
    font-size: 33px;
}

.brand-info h1 {
    font-size: 30px;
    font-weight: 600;
    margin-bottom: 13px;
    letter-spacing: 1px;
}

.brand-info p {
    font-size: 15px;
    opacity: 0.9;
    margin-bottom: 33px;
}

.features {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 17px;
    margin-top: 50px;
}

.feature-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 10px;
}

.feature-item i {
    font-size: 26px;
    opacity: 0.9;
}

.feature-item span {
    font-size: 12px;
}

.lr-right {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 50px;
    background: white;
}

@keyframes slideUp {
    from {
        opacity: 0;
        transform: translateY(20px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

@media (max-width: 1200px) {
    .lr-content {
        width: 743px;
        height: 561px;
    }
}

@media (max-width: 992px) {
    .lr-left {
        display: none;
    }
}

.back-home-btn {
    position: fixed;
    top: 17px;
    left: 17px;
    font-size: 12px;
    padding: 7px 10px;
    border-radius: 7px;
    transition: all 0.3s ease;
    z-index: 100;
}

.back-home-btn:hover {
    transform: translateX(-4px);
    box-shadow: 0 2px 8px rgba(103, 194, 58, 0.2);
}

.back-home-btn i {
    margin-right: 4px;
    transition: transform 0.3s ease;
}

.back-home-btn:hover i {
    transform: translateX(-2px);
}
</style>