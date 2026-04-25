<template>
  <el-container class="app-container">
    <el-header class="app-header">
      <h1>库存盘点系统</h1>
      <el-menu
        :default-active="activeMenu"
        mode="horizontal"
        router
        class="header-menu"
      >
        <el-menu-item index="/inventory">库存列表</el-menu-item>
        <el-menu-item index="/check/create">创建盘点单</el-menu-item>
        <el-menu-item index="/check/review">复核管理</el-menu-item>
        <el-menu-item index="/flow">库存流水</el-menu-item>
      </el-menu>
    </el-header>
    <el-main class="app-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const activeMenu = computed(() => {
  if (route.path.startsWith('/check/input')) {
    return '/check/create'
  }
  return route.path
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
}

.app-container {
  height: 100%;
}

.app-header {
  background: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.app-header h1 {
  font-size: 20px;
  margin-right: 40px;
}

.header-menu {
  background: transparent;
  border: none;
}

.header-menu .el-menu-item {
  color: #fff;
  border-bottom: none;
}

.header-menu .el-menu-item:hover,
.header-menu .el-menu-item.is-active {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.app-main {
  background: #f5f7fa;
  padding: 20px;
}

.page-card {
  margin-bottom: 20px;
}

.status-tag {
  margin-left: 5px;
}
</style>
