<!-- vfronter/src/layout/index.vue -->
<template>
  <el-container class="layout">
    <el-header class="app-header">
      <Header />
    </el-header>
    <el-main class="app-main">
      <div class="main-wrap">
        <router-view />
      </div>
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import Header from './header/index.vue'
</script>

<style>
/* 全局样式，移除 body 的默认 margin */
body { margin: 0; }
</style>

<style scoped>
.layout {
  min-height: 100vh;
}

/* 固定主区域高度，禁止页面滚动 */
.app-header {
  height: 70px;
  padding: 0;
  box-shadow: 0 2px 8px rgba(0,0,0,.06);
  background: #f5f8ff;
  z-index: 10;
}

.app-main {
  height: calc(100vh - 70px); /* 关键：固定主区域高度 */
  overflow: hidden;           /* 关键：禁止窗口滚动，只让内部区域滚动 */
  background: #f8fbff;
  --el-main-padding: 0;
  padding: 0;
}

/* 让路由页填满主区域高度，内部 flex 才能正常撑开 */
.main-wrap {
  height: 100%;               /* 关键：由 min-height 改为 height */
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 24px;
  box-sizing: border-box;
}
</style>