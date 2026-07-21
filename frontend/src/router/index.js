import Vue from 'vue'
import VueRouter from 'vue-router'
<<<<<<< HEAD
import home from '../layout/index.vue';


import Home from '@/views/Home.vue';

import Login from '@/views/Login.vue';
import LRLayout from '@/layout/LRLayout.vue';
import Register from '@/views/Register.vue';
import MenuManager from '@/views/MenuManager.vue';
import ElementUI from "element-ui";
=======
import Dashboard from '@/views/Dashboard.vue'
>>>>>>> 821cd85e586cffcb60716a8e7597de5364be7316

Vue.use(VueRouter)

const routes = [
<<<<<<< HEAD

  {
    path: "/login",
    name: "LRLayout",
    redirect: '/login',  
    component:LRLayout,
    children: [
      {
        path: "/login",
        name: "Login",
        component: Login,
      },
      {
        path: "/register",
        name: "Register",
        component: Register
      },
    ]
  },
  {
    path: '/',
    redirect: '/home'
    // name: 'Home',
    // component: Home
  },
  {
    path: '/404',
    name: '404',
    component: () => import('../views/404.vue')
  },
  {
    path: '/dashboard-fullscreen',
    name: 'DashboardFullscreen',
    component: () => import('../views/DashboardFullscreen.vue'),
    meta: { title: "数据大屏全屏" }
  },
  {
    id: 998,
    path: '/chat-fullscreen',
    name: 'ChatFullscreen',
    component: () => import('../views/ChatFullscreen.vue'),
    meta: { title: "智能助手全屏" }
  },
];



const router = new VueRouter({
  mode: "history",
  base: process.env.BASE_URL,
  routes,
});
export const setRoutes = () => {
  const userMenuListStr = localStorage.getItem("userMenuList")
  if (userMenuListStr && userMenuListStr !== 'undefined') {
    const currentRoutes = router.getRoutes().map(v => v.name)
    if (!currentRoutes.includes('Layout')) {
      const currRouter = {
        path: '/',
        name: 'home',
        component: home,
        redirect: '/home',
        children: [
          {
            path: "/home",
            name: "Home",
            component: Home,
            meta: {
              title: "首页"
            },
          },
          {
            path: '/menu',
            name: 'MenuManager',
            component: MenuManager,
            meta: {
              title: "菜单管理"
            },
          },
        ]
      }
      try {
      const menus = JSON.parse(userMenuListStr);
      menus.forEach((item) => {
        // 过滤掉不显示的菜单
        if (item.isVisible === false || item.isVisible === 0) {
          return;
        }
        
        if (item.path) {
          const itemMenu = {
            path: item.path.replace("/", ""),
            name: item.name,
            component: () => import(`../views/${item.pagePath}.vue`),
              meta: {
                title: item.name
            }
          };
          currRouter.children.push(itemMenu);
        } else if (item.children?.length) {
          item.children.forEach((subItem) => {
            // 过滤掉不显示的子菜单
            if (subItem.isVisible === false || subItem.isVisible === 0) {
              return;
            }
            
            if (subItem.path) {
              const itemMenu = {
                path: subItem.path.replace("/", ""),
                name: subItem.name,
                component: () => import(`../views/${subItem.pagePath}.vue`),
                  meta: {
                    title: subItem.name
                }
              };
              currRouter.children.push(itemMenu);
            }
          });
        }
      });
      router.addRoute(currRouter)
      } catch (err) {
        // 静默处理解析用户菜单列表失败
    }
  }
  }
}
setRoutes()
router.onError((error) => {
  if (error.message.includes('Cannot find module')) {
    // 如果错误是因为找不到模块，跳转到404页面
    router.replace('/404');
  }
});
router.beforeEach((to, from, next) => {
  if (to.name) {
    localStorage.setItem('currentPathName', to.name);
  }
  // store.commit('setPath')
  const localMenus = localStorage.getItem("userMenuList");
  // console.log(localMenus)
  if (!to.matched.length) {
    if (localMenus) {
      next('/404')
    } else {
      ElementUI.Message({
        message: '请先登录',
        type: 'warning'
      });
      next('/login')
    }
      // eslint-disable-next-line no-empty
  } else { }
  next();
})
const originalPush = VueRouter.prototype.push
   VueRouter.prototype.push = function push(location) {
   return originalPush.call(this, location).catch(err => err)
}

export default router;
=======
  {
    path: '/',
    name: 'Dashboard',
    component: Dashboard
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

export default router
>>>>>>> 821cd85e586cffcb60716a8e7597de5364be7316
