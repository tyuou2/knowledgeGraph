<template>
  <div class="home-page">
    <img src="../../public/Robot3.png" alt="小机器人" class="robot-float">
    <header class="home-header">
      <h1 class="main-title">石油工程智慧问答与决策系统</h1>
      <p class="subtitle">融合领域知识，赋能智能决策</p>
    </header>

    <main class="home-main">
      <div class="feature-cards">
        <!-- 智能问答卡片 -->
        <router-link to="/KnowledgeGraph/smartQuery" class="feature-card-link">
          <div class="feature-card">
            <div class="card-icon-wrapper chat-icon">
              <span class="icon-text">💬</span>
            </div>
            <h2 class="card-title">智能问答</h2>
            <p class="card-description">
              基于大型语言模型与领域知识图谱，为您提供精准、专业的问答服务。
            </p>
            <button class="card-button">开始问答</button>
          </div>
        </router-link>

        <!-- 知识图谱卡片 -->
        <router-link to="/KnowledgeGraph/graph" class="feature-card-link">
          <div class="feature-card">
            <div class="card-icon-wrapper graph-icon">
              <span class="icon-text">🌐</span>
            </div>
            <h2 class="card-title">知识图谱探索</h2>
            <p class="card-description">
              可视化勘探、开发、生产等环节的实体与关系，直观探索石油工程知识。
            </p>
            <button class="card-button">进入图谱</button>
          </div>
        </router-link>
      </div>
    </main>

    <footer class="home-footer">
      <p>© 2025 HXS 石油工程智能系统. All Rights Reserved.</p>
    </footer>
  </div>
</template>

<script setup lang="ts">

</script>

<style scoped>
.home-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, #f8fbff 0%, #ffffff 100%);
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-rendering: optimizeLegibility;
}

.home-header {
  text-align: center;
  padding: 48px 24px 32px;
  flex-shrink: 0;
}

.main-title {
  margin: 0 0 12px;
  font-size: 2.5rem;
  font-weight: 800;
  color: #1e40af;
  letter-spacing: 1px;
}

.subtitle {
  margin: 0;
  font-size: 1.1rem;
  color: #475569;
}

.home-main {
  flex-grow: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.feature-cards {
  display: flex;
  gap: 32px;
  justify-content: center;
  flex-wrap: wrap;
}

.feature-card-link {
  text-decoration: none;
  color: inherit;
  display: block;
}

.feature-card {
  width: 360px;
  background: linear-gradient(180deg, #ffffff 0%, #f7fbff 100%);
  border: 1px solid #dbeafe;
  border-radius: 16px;
  padding: 32px;
  text-align: center;
  box-shadow: 0 8px 24px rgba(30, 64, 175, 0.08);
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  cursor: pointer;
}

.feature-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(30, 64, 175, 0.12);
  border-color: #c7ddff;
}

.card-icon-wrapper {
  margin: 0 auto 20px;
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.chat-icon {
  background: linear-gradient(135deg, #60a5fa, #2563eb);
}

.graph-icon {
  background: linear-gradient(135deg, #52c41a, #389e0d);
}

.icon-text {
  font-size: 2rem;
  filter: drop-shadow(0 2px 3px rgba(0,0,0,0.1));
}

.card-title {
  margin: 0 0 12px;
  font-size: 1.5rem;
  font-weight: 700;
  color: #1e3a8a;
}

.card-description {
  margin: 0 0 24px;
  font-size: 0.95rem;
  color: #475569;
  line-height: 1.6;
  min-height: 50px;
}

.card-button {
  padding: 10px 24px;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  background-color: #2563eb;
  color: #ffffff;
  border: 1px solid #2563eb;
  box-shadow: 0 2px 8px rgba(37, 99, 235, 0.15);
}

.feature-card:hover .card-button {
  background-color: #1d4ed8;
  transform: scale(1.02);
}

.home-footer {
  text-align: center;
  padding: 20px;
  font-size: 0.85rem;
  color: #94a3b8;
  flex-shrink: 0;
}

@media (max-width: 800px) {
  .feature-cards {
    flex-direction: column;
    gap: 24px;
  }
  .feature-card {
    width: 100%;
    max-width: 400px;
  }
  .main-title {
    font-size: 2rem;
  }
  .subtitle {
    font-size: 1rem;
  }
}
/* CSS */
.robot-float {
  position: fixed;
  right: 370px;
  bottom: 500px;
  width: 120px;
  z-index: 999;
}

</style>
