<template>
  <div style="display: flex;flex-direction: row; align-items: center;">
    <el-breadcrumb separator-class="el-icon-arrow-right">
      <el-breadcrumb-item :to="{ path: '/home' }">工作台</el-breadcrumb-item>
      <el-breadcrumb-item :key="breadcrumbItem.path" style="font-size: medium;">{{ breadcrumbItem.meta.title }}</el-breadcrumb-item>
    </el-breadcrumb>
  </div>
</template>

<script>

export default {
  name: 'BreadCrumbs',
  data() {
    return {

      hasClick: false
    }
  },
  computed: {
    breadcrumbItem() {
      const breadcrumbItem = this.$route.matched.find(item => item.path === this.$route.path)
      return breadcrumbItem
    }
  },
  created() {
    this.isHome(this.$route.path)
  },
  methods: {
    isHome(path) {
      if (path === '/home') {
        this.hasClick = false
      } else {
        this.hasClick = true
      }
    },
    goHome() {
      this.$router.push('/home')
    },
  }
}
</script>

<style lang="less">
.el-breadcrumb__inner{
  font-size: medium;
  
  font-weight:600
}
.home-link{
  font-size: medium;

  font-weight:600
}
</style>