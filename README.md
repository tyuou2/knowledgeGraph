# 石油工程智慧问答与决策系统 (Petroleum Engineering Smart Q&A and Decision System)

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?style=flat-square&logo=springboot)
![Vue.js](https://img.shields.io/badge/Vue.js-3.x-4FC08D?style=flat-square&logo=vue.js)
![TypeScript](https://img.shields.io/badge/TypeScript-Yes-3178C6?style=flat-square&logo=typescript)
![Neo4j](https://img.shields.io/badge/Database-Neo4j-008CC1?style=flat-square&logo=neo4j)
![Dify](https://img.shields.io/badge/AI-Dify-blue?style=flat-square)

## 📖 项目介绍

**石油工程智慧问答与决策系统** 是一个融合了领域知识图谱与大型语言模型（LLM）的综合性全栈应用平台。该系统旨在通过可视化的知识关联和智能化的问答服务，辅助石油工程领域的勘探、开发、生产等环节的决策制定。

项目采用前后端分离架构：
- **后端 (Backer)**：基于 Spring Boot 构建，集成 Neo4j 图数据库、MinIO 对象存储、RabbitMQ 消息队列及 Dify AI 平台接口。
- **前端 (Vfronter)**：基于 Vue 3 + TypeScript + Vite 构建，使用 Vis-Network 实现高性能图谱可视化。
![img.png](img.png)
## ✨ 核心功能

### 1. 🔐 用户与权限管理
- **安全认证**：基于 Spring Security + JWT 实现无状态认证。
- **注册流程**：支持邮箱验证码校验（RabbitMQ 异步发送邮件），包含完整的表单验证。
- **个人中心**：用户资料管理与头像上传（MinIO 存储）。

### 2. 🌐 知识图谱可视化 (Knowledge Graph)
- **数据存储**：后端采用 Neo4j 图数据库存储复杂的石油工程实体与关系。
- **交互式前端**：
    - 基于 `vis-network` 实现节点的拖拽、缩放、点击高亮。
    - 支持按“事故等级”、“岩石类型”等实体类型筛选子图。
    - 智能搜索节点并自动聚焦。
    - 物理引擎开关与全屏切换。

### 3. 💬 智能问答与决策 (AI & Dify)
- **AI 集成**：后端集成 Dify 平台 API，提供基于 RAG（检索增强生成）的专业问答。
- **流式响应**：支持打字机效果的 AI 对话体验。
- **智能查询**：结合知识图谱数据的辅助决策建议。

## 🛠️ 技术栈

### 后端 (Backer)
| 技术 | 说明 |
| --- | --- |
| **Spring Boot** | 核心应用框架 |
| **MyBatis** | ORM 框架 (配合 Mapper XML) |
| **Spring Security** | 安全认证与授权 |
| **Neo4j** | 图数据库 (知识图谱存储) |
| **MinIO** | 分布式对象存储 (文件/图片) |
| **RabbitMQ** | 消息队列 (邮件异步发送) |
| **Dify API** | LLM 应用开发平台集成 |

### 前端 (Vfronter)
| 技术 | 说明 |
| --- | --- |
| **Vue 3** | Composition API (`<script setup>`) |
| **Vite** | 构建工具 |
| **TypeScript** | 静态类型检查 |
| **Element Plus** | UI 组件库 |
| **Vis-Network** | 复杂网络拓扑图渲染 |
| **Axios** | HTTP 请求客户端 |

## 📂 目录结构概览

```text
root/
├── backer/                  # 后端工程 (Spring Boot)
│   ├── src/main/java/com/example/backer/
│   │   ├── config/          # 配置类 (Neo4j, MinIO, Dify, Security等)
│   │   ├── controller/      # 控制器 (API 接口)
│   │   ├── entity/          # 实体类 (Account, KnowledgeGraphData)
│   │   ├── filter/          # 过滤器 (JWT, CORS)
│   │   ├── listen/          # 消息监听 (MailQueueListener)
│   │   ├── mapper/          # 数据访问层
│   │   └── service/         # 业务逻辑层
│   └── src/main/resources/  # 配置文件 (application.yml, Mapper XML)
│
├── vfronter/                # 前端工程 (Vue 3)
│   ├── src/
│   │   ├── api/             # API 接口定义
│   │   ├── components/      # 公共组件
│   │   ├── layout/          # 页面布局
│   │   ├── views/           # 页面 (HomePage, knowledgeGraph, smartQuery)
│   │   └── utils/           # 工具函数
│   └── vite.config.ts       # Vite 配置
└── README.md                # 项目说明文档
```

## 🌐页面预览
### 1.知识图谱页面
![img_1.png](img_1.png)
### 2.智能问答页面
![img_2.png](img_2.png)

## 🚀 快速开始
### 后端 (Backer)
1. 克隆仓库并进入 `backer` 目录：
    ```bash
    git clone https://github.com/tyuou2/knowledgeGraph.git
    cd backer
    ```
2. 配置 根据`application-produce-model.yml`模板创建`application-produce.yml`，设置 Neo4j、MinIO、RabbitMQ 和 Dify 等服务的连接信息。
3. 使用 Maven 构建项目：
    ```bash
    mvn clean install
    ```
4. 运行 Spring Boot 应用：
    ```bash
    mvn spring-boot:run
    ```
### 前端 (Vfronter)
1. 进入 `vfronter` 目录：
2. ```bash
   cd vfronter
   ```
3. 安装依赖：
4. ```bash
   npm install
   ```
5. 运行Vue项目
    ```bash
   npm run dev
   ```
6. 打开浏览器访问
    ```bash
   http://localhost:5173
   ```
## 📄 许可证
本项目采用 [Apache License 2.0](LICENSE) 开源协议。