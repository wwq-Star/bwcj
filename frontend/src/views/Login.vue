<template>
  <div class="login-container">
    <h2 class="login-title">欢迎登录</h2>
    <el-form ref="loginForm" :model="loginForm" :rules="rules" class="login-form">
      <div class="form-content">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="用户名" prefix-icon="el-icon-user">
          </el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input type="password" v-model="loginForm.password" placeholder="密码" prefix-icon="el-icon-lock">
          </el-input>
        </el-form-item>

        <el-form-item>
          <div class="validate-container">
            <el-input v-model="loginForm.validCode" placeholder="验证码" prefix-icon="el-icon-key">
            </el-input>
            <ValidCode @input="createValidCode" class="validate-code" />
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" class="login-button" @click="onLogin">
            登录
          </el-button>
        </el-form-item>

        <div class="login-actions">
          <el-link type="success" @click="$router.push('/forget')" class="forget-link">
<!--            <i class="el-icon-question"></i> 忘记密码？-->
          </el-link>
          <div class="register-link">
            还没有账号？
            <el-link type="success" @click="toRegister">立即注册</el-link>
          </div>
        </div>
      </div>
    </el-form>
  </div>
</template>

<script>
import ValidCode from "../components/Validate";
import request from "@/utils/request";
import { setRoutes } from "@/router";
import logoImg from '@/assets/logo.png';


export default {
  name: 'Login',
  components: {
    ValidCode
  },
  data() {
    return {
      logoImg: logoImg,
      validCode: '', //通过valicode获取的验证码
      loginForm: {
        username: '',
        password: '',
        validCode: ''
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
        ]
      }
    };
  },
  methods: {
    toRegister() {
      this.$router.push("/register");
    },
    createValidCode(data) {
      this.validCode = data
    },
    onLogin() {
      
      this.$refs.loginForm.validate((valid) => {
        if (valid) {
          // 验证码比较时转换为小写，实现不区分大小写
          if (this.loginForm.validCode.toLowerCase() !== this.validCode.toLowerCase()) {
            this.$message.error("验证码错误");
            return;
          }
          request.post("/user/login", this.loginForm)
            .then(res => {
              if (res.code === "0") {
                this.$message.success("登录成功");
                if (res.data.token) {
                  localStorage.setItem("token", res.data.token);
                }
                if (res.data) {
                  localStorage.setItem("userInfo", JSON.stringify(res.data));
                }

                // 根据用户角色决定跳转路径
                if (res.data.menuList) {
                  localStorage.setItem("userMenuList", JSON.stringify(res.data.menuList));
                }
                setRoutes();
                this.$router.push('/home');
              } else {
                this.$message.error(res.msg);
              }
            })
            .catch(error => {
              console.error("登录失败:", error);
            });
        } else {
          return false;
        }
      });
    }
  }
};
</script>

<style scoped>
.login-container {
  width: 100%;
  max-width: 314px;
  animation: fadeIn 0.6s ease-out;
}

.login-title {
  font-size: 26px;
  color: #2c3e50;
  margin-bottom: 10px;
  text-align: center;
  font-weight: 600;
}

.login-subtitle {
  font-size: 13px;
  color: #7f8c8d;
  margin-bottom: 33px;
  text-align: center;
}

.login-form {
  margin-top: 17px;
}

.validate-container {
  display: flex;
  gap: 13px;
}

.validate-code {
  flex-shrink: 0;
  width: 99px;
  border-radius: 7px;
  overflow: hidden;
}

.login-button {
  width: 100%;
  height: 35px;
  font-size: 13px;
  font-weight: 500;
  letter-spacing: 1px;
  margin-top: 17px;
  border-radius: 7px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%);
  border: none;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.3);
}

/* 覆盖Element UI按钮的默认悬停样式 */
:deep(.login-button:hover) {
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%) !important;
  border-color: transparent !important;
}

:deep(.login-button:focus) {
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%) !important;
  border-color: transparent !important;
}

:deep(.login-button:active) {
  background: linear-gradient(135deg, #409eff 0%, #67c23a 100%) !important;
  border-color: transparent !important;
}

.login-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  font-size: 12px;
}

.forget-link {
  display: flex;
  align-items: center;
  gap: 4px;
}

.register-link {
  color: #7f8c8d;
}

/* Element UI 组件样式覆盖 */
:deep(.el-input__inner) {
  height: 35px;
  line-height: 35px;
  border-radius: 7px;
  border: 1px solid #dcdfe6;
  transition: all 0.3s ease;
}

:deep(.el-input__inner:focus) {
  border-color: #67c23a;
  box-shadow: 0 0 0 2px rgba(103, 194, 58, 0.2);
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}

/* 修复图标垂直居中 */
:deep(.el-input__prefix) {
  left: 10px;
  top: 0;
  height: 100%;
  display: flex;
  align-items: center;
}

:deep(.el-input__prefix i) {
  font-size: 13px;
  line-height: 1;
  display: flex;
  align-items: center;
}

:deep(.el-input__inner) {
  padding-left: 32px;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.form-content {
  width: 85%;
  margin: 0 auto;
}

/* 修复按钮文字居中 */
.validate-btn {
  height: 35px;
  padding: 0 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 登录按钮样式调整 */
.login-button {
  height: 35px;
  line-height: 35px;
}

/* 响应式调整 */
@media (max-width: 480px) {
  .form-content {
    width: 100%;
  }
}

</style>