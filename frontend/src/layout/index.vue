<template>
  <div class="app-wrapper">
    <div class="side-container">
      <div class="logo-container">
        <i class="el-icon-data-line logo-icon"></i>
        <h1 class="logo-text">{{ title }}</h1>
      </div>
      <SideMenu ref="sideMenu" />
    </div>
    <div class="main-container">
      <div class="main-header">
        <HeaderBar />
      </div>
      <div class="main-content">
        <router-view @update:user="updateUser" />
      </div>
    </div>
  </div>
</template>

<script>
import HeaderBar from '../components/Header.vue'
import SideMenu from '../components/Aside.vue'
import { MessageBox } from 'element-ui'

export default {
  name: 'Layout',
  data() {
    return {
      userInfo: JSON.parse(localStorage.getItem("userInfo") || "{}"),
      title: process.env.VUE_APP_TITLE
    };
  },
  created() {
    this.checkDeviceId()
    
    // 判断是否登录
    if(!this.userInfo || !this.userInfo.username){
      this.$message.warning('请先登录')
      this.$router.push('/login')
    }

  },
  provide() {
    return {
      userInfo: this.userInfo,
    
    };
  },
  components: { HeaderBar, SideMenu },
  computed: {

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
    updateUser(user) {
      this.userInfo = user;
      this.$refs.sideMenu.refreshMenu();
    }

  }
}
</script>

<style lang="less">
@import "../assets/less/scroller-bar";

.app-wrapper {
  width: 100%;
  height: 100%;
  overflow: hidden;
  background-color: #f5f7fa;

  .side-container {
    box-shadow: 2px 0 8px rgba(0,0,0,0.08);
    background-color: #fff;
    float: left;
    width: 220px;
    height: 100vh;
    overflow-y: auto;
    overflow-x: hidden;
    // 滚动条宽度
    scrollbar-width: thin;
    scrollbar-color: #3AB777 #f0f0f0;
    border-right: 1px solid #f0f0f0;
    position: relative;
    z-index: 2;

    .logo-container {
      height: 64px;
      background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
      display: flex;
      align-items: center;
      padding: 0 24px;
      gap: 12px;
      position: relative;
      overflow: hidden;
      
      &:before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        height: 1px;
        background: linear-gradient(to right, 
          rgba(255,255,255,0.1),
          rgba(255,255,255,0.3),
          rgba(255,255,255,0.1)
        );
      }
      
      .logo-icon {
        font-size: 26px;
        color: #fff;
        position: relative;
        z-index: 1;
      }
      
      .logo-text {
        margin: 0;
        font-size: 18px;
        color: #fff;
        font-weight: 600;
        letter-spacing: 1px;
        white-space: nowrap;
        position: relative;
        z-index: 1;
      }
    }
  }

  .main-container {
    margin-left: 220px;
    min-height: 100vh;
    background-color: #f5f7fa;
    padding: 16px;
    position: relative;
    overflow: hidden;

    .main-header {
      background: #fff;
      border-radius: 8px;
      margin-bottom: 16px;
      box-shadow: 0 2px 12px rgba(0,0,0,0.04);
      padding: 16px;
      
      .el-header {
        padding: 0;
        height: auto;
      }
    }

    .main-content {
      background: #fff;
      border-radius: 8px;
      box-shadow: 0 2px 12px rgba(0,0,0,0.04);
      min-height: calc(100vh - 140px);
      max-height: calc(100vh - 140px);
      overflow-y: auto;
      overflow-x: hidden;
      padding: 20px;
    }
  }
}
</style>