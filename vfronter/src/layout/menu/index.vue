<template>
  <div class="menu-container">
    <div class="menu-header">
      <span class="menu-title">导航</span>
    </div>
    <el-menu
        class="nav-menu"
        :default-active="active"
        router
        background-color="transparent"
        text-color="#445065"
        active-text-color="#fff"
    >
      <el-menu-item index="/KnowledgeGraph">
        <el-icon><House /></el-icon><span>首页</span>
      </el-menu-item>
      <el-menu-item index="/KnowledgeGraph/graph">
        <el-icon><TrendCharts /></el-icon><span>知识图谱</span>
      </el-menu-item>
      <el-menu-item index="/KnowledgeGraph/smartQuery">
        <el-icon><TrendCharts /></el-icon><span>智能问答</span>
      </el-menu-item>
    </el-menu>
    <div class="menu-footer">
      <span class="footer-tip">© 2025 HXS Knowledge Graph</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { House, TrendCharts, UserFilled } from '@element-plus/icons-vue'
import { useRoute } from 'vue-router'
import { computed } from 'vue'

const route = useRoute()
const active = computed(() => route.path)
</script>

<style scoped>
.menu-container {
  height:100%;
  display:flex;
  flex-direction:column;
  background:
      linear-gradient(180deg,#f3f8ff 0%,#eef5ff 40%,#e6f0fe 100%);
  position:relative;
  overflow:hidden;
}
.menu-container::before {
  content:"";
  position:absolute;
  inset:0;
  background:
      radial-gradient(circle at 85% 18%, rgba(70,140,255,.22), transparent 60%),
      radial-gradient(circle at 18% 78%, rgba(120,170,255,.18), transparent 62%);
  pointer-events:none;
  mix-blend-mode:normal;
}
.menu-header {
  padding:18px 18px 6px;
  font-size:13px;
  font-weight:600;
  letter-spacing:.5px;
  color:#3d5f92;
  text-transform:uppercase;
  opacity:.85;
}
.menu-title {
  position:relative;
  padding-left:10px;
}
.menu-title::before {
  content:"";
  position:absolute;
  left:0; top:50%;
  width:4px; height:14px;
  background:linear-gradient(180deg,#1d6dff,#56a2ff);
  border-radius:2px;
  transform:translateY(-50%);
  box-shadow:0 0 0 2px rgba(29,109,255,.15);
}
.nav-menu {
  flex:1;
  border:none;
  padding:4px 10px 12px;
  display:flex;
  flex-direction:column;
  gap:2px;
  overflow-y:auto;
  mask-image:linear-gradient(#000 85%,rgba(0,0,0,0));
  scrollbar-width:thin;
}
.nav-menu::-webkit-scrollbar {
  width:6px;
}
.nav-menu::-webkit-scrollbar-track {
  background:transparent;
}
.nav-menu::-webkit-scrollbar-thumb {
  background:linear-gradient(#c5d8f5,#b1c9ef);
  border-radius:30px;
}

:deep(.el-menu-item) {
  height:44px;
  line-height:44px;
  border-radius:10px;
  margin:2px 4px;
  font-size:14px;
  font-weight:500;
  letter-spacing:.3px;
  transition:.25s;
  position:relative;
  padding-left:18px !important;
  color:#445065;
}
:deep(.el-menu-item .el-icon) {
  font-size:18px;
  margin-right:10px;
  color:#3577d8;
  transition:.25s;
}
:deep(.el-menu-item:hover) {
  background:linear-gradient(90deg,#e4f1ff,#d8ebff);
  color:#0e4fa8;
}
:deep(.el-menu-item:hover .el-icon) {
  color:#1565e3;
  transform:scale(1.08);
}
:deep(.el-menu-item.is-active) {
  background:
      linear-gradient(100deg,#1d6dff,#3d86ff 55%,#5aa2ff);
  color:#fff !important;
  box-shadow:0 6px 14px -6px rgba(30,110,220,.55),0 2px 6px -2px rgba(30,110,220,.45);
}
:deep(.el-menu-item.is-active .el-icon) {
  color:#fff;
  text-shadow:0 2px 6px rgba(0,40,120,.35);
  transform:translateY(-1px);
}
:deep(.el-menu-item.is-active::after) {
  content:"";
  position:absolute;
  right:8px;
  top:50%;
  width:8px;
  height:8px;
  border-radius:50%;
  background:rgba(255,255,255,.9);
  transform:translateY(-50%);
  box-shadow:0 0 0 4px rgba(255,255,255,.18);
}

.menu-footer {
  padding:10px 14px 16px;
  font-size:11px;
  text-align:center;
  letter-spacing:.5px;
  color:#5a6e8d;
  opacity:.7;
  user-select:none;
}
.footer-tip { display:block; }
</style>
