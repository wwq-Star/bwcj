<<<<<<< HEAD
import Vue from "vue";
import App from "./App.vue";
import router from "./router";
import store from "./store";
import ElementUI from "element-ui";
import "element-ui/lib/theme-chalk/index.css";
import '../src/assets/init.css'
// 自动导入组件
import './components'
Vue.use(ElementUI);
Vue.config.productionTip = false;

Vue.prototype.HOST = "/api"

new Vue({
  router,
  store,
  render: h => h(App),
}).$mount("#app");
=======
import Vue from 'vue'
import App from './App.vue'
import router from './router'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'

Vue.use(ElementUI)

Vue.config.productionTip = false

new Vue({
  router,
  render: h => h(App)
}).$mount('#app')
>>>>>>> 821cd85e586cffcb60716a8e7597de5364be7316
