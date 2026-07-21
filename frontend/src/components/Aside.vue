<script setup>
import '../assets/iconfont.css';

</script>
<template>
    <div>
        <el-menu
            :default-active="$route.path"
            class="el-menu-vertical"
            router
            :collapse-transition="false"
            background-color="#fff"
            text-color="#606266">

            <div v-for="item in userMenuList" :key="item.id">
                <!-- 过滤掉不显示的菜单 -->
                <template v-if="item.isVisible !== false && item.isVisible !== 0">
                    <div v-if="item.path">
                        <div v-if="!item.pid">
                            <el-menu-item
                                :index="isFullscreenPage(item) ? item.id : item.path"
                                @click.native="handleMenuClick(item, $event)"
                            >
                                <i :class="getIconClass(item.icon)"></i>
                                <span>{{ item.name }}</span>
                            </el-menu-item>
                        </div>
                    </div>
                    <div v-else>
                        <!-- 检查是否有可见的子菜单 -->
                        <template v-if="hasVisibleChildren(item)">
                            <el-submenu :index="item.id + ''">
                                <template slot="title">
                                    <i :class="getIconClass(item.icon)"></i>
                                    <span>{{ item.name }}</span>
                                </template>
                                <div v-for="subItem in item.children" :key="subItem.id">
                                    <!-- 过滤掉不显示的子菜单 -->
                                    <el-menu-item v-if="subItem.isVisible !== false && subItem.isVisible !== 0" :index="subItem.path">
                                        <i :class="getIconClass(subItem.icon)"></i>
                                        <span>{{ subItem.name }}</span>
                                    </el-menu-item>
                                </div>
                            </el-submenu>
                        </template>
                    </div>
                </template>
            </div>

        </el-menu>

    </div>
</template>

<script>


import {setRoutes} from "@/router";
import Request from '../utils/request.js'
import { getIconByKey } from '../utils/iconMapping.js'

export default {
    name: 'AsideMenu',
    components: {},
    // 用户信息
    userInfo: {},
    created() {
        let userMenuListStr = localStorage.getItem("userMenuList")
        this.userMenuList = userMenuListStr ? JSON.parse(userMenuListStr) : [];
        this.userInfo = localStorage.getItem("userInfo") ? JSON.parse(localStorage.getItem("userInfo")) : {};
        // console.log("userMenuList:" + userMenuListStr);
    },
    data() {
        return {
          
            userMenuList: [
                {
                    name: 'Dashboard',
                    path: 'dashboard',
                    icon: 'el-icon-menu'
                },
                {
                    name: 'Reports',
                    path: 'reports',
                    icon: 'el-icon-document',
                    children: [
                        {
                            name: 'Report 1',
                            path: 'report1',
                            icon: 'el-icon-document'
                        },
                        {
                            name: 'Report 2',
                            path: 'report2',
                            icon: 'el-icon-document'
                        }
                    ]
                },
                // 更多静态菜单项...
            ],
            user: {},
            path: this.$route.path
        }
    },
    methods: {
        // 判断是否是全屏页面（需要在新窗口打开）
        isFullscreenPage(item) {
            if (!item) return false
            return item.path === '/dashboard-fullscreen' || 
                   item.path === '/chat-fullscreen'
        },
        // 根据图标key获取对应的图标类
        getIconClass(iconKey) {
            if (!iconKey) return 'el-icon-menu'
            return getIconByKey(iconKey)
        },
        // 检查是否有可见的子菜单
        hasVisibleChildren(item) {
            if (!item.children || item.children.length === 0) {
                return false
            }
            return item.children.some(child => child.isVisible !== false && child.isVisible !== 0)
        },
        printMenu(menu) {
            // console.log("Submenu:" + menu)
        },
        refreshMenu(){
            Request.get("/menu/getMenuTree/"+this.userInfo.id).then(response => {
                if (response.code === '0') {
                    localStorage.setItem("userMenuList", JSON.stringify(response.data))
                    setRoutes();
         
                } else {
                    this.$message({
                        type: 'error',
                        message: response.msg
                    })
                }
            })
        },
        
        // 处理菜单点击事件
        handleMenuClick(item, event) {
            // 如果是数据大屏，在新标签页打开
            if (item.path === '/dashboard-fullscreen') {
                event.preventDefault() // 阻止默认行为
                event.stopPropagation() // 阻止事件冒泡
                
                // 构建完整的URL
                const baseUrl = window.location.origin
                const fullscreenUrl = `${item.path}`
                
                // 打开新标签页
                window.open(fullscreenUrl, '_blank')
                
                return false
            }
            // 如果是在线聊天，在新标签页打开
            if (item.path === '/chat-fullscreen') {
                event.preventDefault() // 阻止默认行为
                event.stopPropagation() // 阻止事件冒泡
                
                // 打开新标签页，使用全屏路径
                const fullscreenUrl = `${item.path}`
                
                // 打开新标签页
                window.open(fullscreenUrl, '_blank')
                
                return false
            }
            // 其他菜单项正常路由跳转
            return true
        }

    }
}
</script>

<style scoped>
.el-menu {
    border-right: none;
    padding: 12px;
}

.el-menu-item {
    height: 50px;
    line-height: 50px;
    border-radius: 8px;
    margin-bottom: 4px;
    color: #606266;
    font-size: 14px;
    
    &:hover {
        color: #3AB777;
        background-color: #F0F9F4 !important;
    }
    
    &.is-active {
        color: #3AB777;
        background-color: #F0F9F4 !important;
        font-weight: 600;
    }
}

.el-submenu ::v-deep .el-submenu__title {
    height: 50px;
    line-height: 50px;
    border-radius: 8px;
    color: #606266;
    font-size: 14px;
    
    &:hover {
        color: #3AB777;
        background-color: #F0F9F4 !important;
    }
}

.el-submenu ::v-deep .el-menu--inline {
    padding-left: 0;
    
    .el-menu-item {
        height: 45px;
        line-height: 45px;
        padding-left: 48px !important;
        background-color: transparent;
        
        &:hover {
            color: #3AB777;
            background-color: #F0F9F4 !important;
        }
        
        &.is-active {
            color: #3AB777;
            background-color: #F0F9F4 !important;
            font-weight: 600;
        }
    }
}

/* 图标样式 */
.el-menu-item [class^="el-icon-"],
.el-submenu [class^="el-icon-"] {
    font-size: 18px;
    margin-right: 12px;
    color: #909399;
}

.el-menu-item.is-active [class^="el-icon-"],
.el-submenu.is-active [class^="el-icon-"] {
    color: #3AB777;
}
</style>