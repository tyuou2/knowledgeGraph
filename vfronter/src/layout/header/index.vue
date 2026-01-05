<!-- vfronter/src/layout/header/index.vue -->
<template>
  <div class="header-content">
    <div class="logo-section">
      <div class="brand-mark">
        <span class="bubble a"></span>
        <span class="bubble b"></span>
        <span class="brand-core">K</span>
      </div>
      <span class="logo-text">PetroGraph图谱智策</span>
      <span class="logo-text2">石油工程知识图谱决策问答系统</span>
    </div>

    <!-- 新增：水平导航（原 menu 的按钮部分） -->
    <el-menu
        class="header-nav"
        mode="horizontal"
        :default-active="active"
        router
        background-color="transparent"
        text-color="#3b5a92"
        active-text-color="#0d55b6"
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

    <div class="header-actions">
      <el-dropdown trigger="click" class="user-dropdown" @command="handleCommand">
        <div class="user-info">
          <el-avatar :size="34" class="user-avatar" :src="avatarUrl">
            <el-icon v-if="!avatarUrl"><User /></el-icon>
          </el-avatar>
          <span class="username">{{ username || '加载中...' }}</span>
          <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu class="user-menu">
            <el-dropdown-item command="logout" divided>
              <el-icon><SwitchButton /></el-icon> 退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup lang="ts">
import { User, Setting, SwitchButton, ArrowDown, House, TrendCharts } from '@element-plus/icons-vue'
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { getAccountById } from '@/api/auth.ts'

const username = localStorage.getItem('username')
const router = useRouter()
const route = useRoute()
const active = computed(() => route.path)

const avatarUrl = ref<string | undefined>()
const defaultAvatar = 'http://127.0.0.1:9000/api/v1/default-avatar.jpg'

const handleCommand = (c: string) => {
  if (c === 'profile') router.push('/profile')
  else if (c === 'logout') logout()
}

const logout = () => {
  ElMessage.success('退出登录成功')
  localStorage.clear()
  router.push('/login')
}

const fetchProfile = async () => {
  const accountId = localStorage.getItem('accountId')
  if (!accountId) return
  try {
    const res = await getAccountById(Number(accountId))
    avatarUrl.value = res.data.picture || defaultAvatar
  } catch {
    avatarUrl.value = defaultAvatar
  }
}
onMounted(fetchProfile)
</script>

<style scoped>
.header-content {
  height: 70px;
  display: flex;
  align-items: center;
  /* 三段式：左 logo，中间导航，右侧用户区 */
  justify-content: space-between;
  gap: 12px;
  padding: 0 20px;
  background:
      radial-gradient(circle at 85% 40%, rgba(56,132,255,.12), transparent 60%),
      linear-gradient(90deg,#ffffff,#f5f9ff 46%,#ecf5ff);
  backdrop-filter: saturate(180%) blur(12px);
  border-bottom: 1px solid #e5edf7;
  box-shadow: 0 2px 4px -2px rgba(15,70,150,.08), 0 4px 18px -4px rgba(40,120,255,.08);
  position: relative;
  z-index: 10;
}
.logo-section { display:flex; align-items:center; gap:14px; }
.brand-mark {
  position:relative; width:40px; height:40px; border-radius:12px;
  background:linear-gradient(135deg,#1976ff,#3b8dff 60%,#66b2ff);
  display:flex; align-items:center; justify-content:center;
  font-weight:600; color:#fff; font-size:18px; letter-spacing:.5px; overflow:hidden;
  box-shadow:0 4px 10px -2px rgba(25,118,255,.4),0 2px 4px rgba(25,118,255,.3);
}
.brand-mark .bubble { position:absolute; border-radius:50%; background:rgba(255,255,255,.25); filter:blur(1px); animation:float 6s ease-in-out infinite; }
.brand-mark .bubble.a { width:22px; height:22px; top:4px; left:6px; animation-delay:.4s; }
.brand-mark .bubble.b { width:14px; height:14px; bottom:6px; right:8px; animation-delay:1.2s; }
@keyframes float { 0%,100% { transform:translateY(0) scale(1); opacity:.9; } 50% { transform:translateY(-6px) scale(1.05); opacity:.6; } }
.logo-text { font-size:19px; font-weight:600; background:linear-gradient(90deg,#113a6d,#0d5acb 45%,#2590ff); -webkit-background-clip:text; color:transparent; letter-spacing:.6px; text-shadow:0 1px 1px rgba(0,0,0,.04); }
.logo-text2 { font-size:11px; font-weight:600; background:linear-gradient(90deg,#113a6d,#0d5acb 45%,#2590ff); -webkit-background-clip:text; color:transparent; letter-spacing:.6px; text-shadow:0 1px 1px rgba(0,0,0,.04); }

/* 中部水平导航 */
.header-nav {
  flex: 1;
  display: flex;
  justify-content: center;
  margin-top: 25px;
}
:deep(.header-nav.el-menu--horizontal) {
  border-bottom: none;
  background: transparent;
}
:deep(.header-nav .el-menu-item) {
  height: 38px;
  line-height: 38px;
  border-radius: 10px;
  margin: 0 6px;
  padding: 0 14px;
  font-weight: 600;
  letter-spacing: .2px;
  transition: .2s;
}
:deep(.header-nav .el-menu-item .el-icon) {
  font-size: 18px;
  margin-right: 6px;
  color: #2a6be6;
}
:deep(.header-nav .el-menu-item:hover) {
  background: linear-gradient(90deg,#e6f1ff,#dcebff);
  color: #0d55b6;
}
:deep(.header-nav .el-menu-item.is-active) {
  background: linear-gradient(100deg,#1d6dff,#3d86ff 55%,#5aa2ff);
  color: #fff !important;
  box-shadow: 0 6px 14px -6px rgba(30,110,220,.45),0 2px 6px -2px rgba(30,110,220,.35);
}
:deep(.header-nav .el-menu-item.is-active .el-icon) {
  color: #fff;
}

/* 右侧用户区 */
.header-actions { display:flex; align-items:center; gap:18px; }
.user-info {
  display:flex; align-items:center; gap:10px;
  padding:8px 14px 8px 10px; border-radius:14px; cursor:pointer; position:relative;
  background:rgba(255,255,255,.55); border:1px solid rgba(180,205,235,.45);
  transition:.25s; box-shadow:0 1px 2px rgba(0,40,120,.08);
}
.user-info:hover {
  background:rgba(255,255,255,.85);
  box-shadow:0 4px 14px -4px rgba(30,110,200,.25),0 2px 4px rgba(30,110,200,.18);
  border-color:#b3d3f7;
}
.user-avatar { background:linear-gradient(135deg,#2d7dff,#1d56c8); box-shadow:0 2px 6px -2px rgba(30,90,180,.5); }
.username { font-size:14px; font-weight:500; color:#1f3655; letter-spacing:.3px; max-width:140px; white-space:nowrap; text-overflow:ellipsis; overflow:hidden; }
.dropdown-icon { font-size:14px; color:#5b6d85; transition:.25s; }
.user-info:hover .dropdown-icon { transform:rotate(180deg); color:#1a66da; }
.user-menu { backdrop-filter:blur(8px); }
.user-menu :deep(.el-dropdown-menu__item) { transition:.2s; }
.user-menu :deep(.el-dropdown-menu__item:hover) { background:linear-gradient(90deg,#e7f2ff,#d7ebff); color:#0d55b6; }

/* 响应式：窄屏时隐藏副标题或压缩导航 */
@media (max-width: 920px) {
  .logo-text2 { display: none; }
}
@media (max-width: 720px) {
  .logo-text { display: none; }
  :deep(.header-nav .el-menu-item span) { display: none; } /* 只保留图标 */
  :deep(.header-nav .el-menu-item) { padding: 0 10px; margin: 0 4px; }
}
</style>
