# 全栈工程演示项目

## 项目简介

这是一个完整的前后端分离全栈演示工程，基于 React + Spring Boot 技术栈构建，用于展示现代Web应用的开发架构和最佳实践。

## 技术栈

### 前端技术栈
- **React 18** - 用户界面构建框架
- **Axios** - HTTP 网络请求库
- **React Hooks** - 状态管理和生命周期
- **CSS3** - 样式设计

### 后端技术栈
- **Spring Boot 2.7** - 后端开发框架
- **Java 11+** - 开发语言
- **Maven** - 项目构建工具
- **Lombok** - 代码简化工具
- **RESTful API** - 接口设计规范

## 项目结构

```
.
├── frontend/                 # React前端项目
│   ├── public/              # 静态资源
│   ├── src/
│   │   ├── components/      # React组件
│   │   │   ├── UserForm.js      # 用户表单
│   │   │   ├── UserList.js      # 用户列表展示
│   │   │   ├── Counter.js       # 计数器演示
│   │   │   └── ScrollListener.js # 滚动监听
│   │   ├── App.js           # 主应用组件
│   │   ├── App.css          # 全局样式
│   │   └── index.js         # 入口文件
│   └── package.json         # 前端依赖配置
│
├── backend/                  # SpringBoot后端项目
│   ├── src/main/
│   │   ├── java/com/example/bugdemo/
│   │   │   ├── BugDemoApplication.java  # 启动类
│   │   │   ├── controller/              # 控制层
│   │   │   ├── service/                 # 业务逻辑层
│   │   │   └── entity/                  # 实体类
│   │   └── resources/
│   │       └── application.properties   # 配置文件
│   └── pom.xml              # Maven依赖配置
│
└── README.md
```

## 核心功能

### 用户管理模块
- 用户信息录入（用户名、邮箱、年龄）
- 用户列表展示
- 平均年龄统计
- 用户批量添加
- 按ID查询用户

### 功能演示模块
- 计数器功能（支持立即和延迟递增）
- 滚动位置实时监听
- 大数据量处理接口

## API 接口说明

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/users` | 获取所有用户列表 |
| POST | `/api/users` | 添加单个用户 |
| GET | `/api/users/{id}` | 根据ID查询用户 |
| GET | `/api/users/average-age` | 计算用户平均年龄 |
| POST | `/api/users/batch-concurrent` | 并发批量添加用户 |
| POST | `/api/users/process-large/{count}` | 处理大量测试数据 |

## 快速开始

### 环境要求
- JDK 11 或更高版本
- Node.js 14 或更高版本
- Maven 3.6 或更高版本

### 后端启动

```bash
cd backend
mvn spring-boot:run
```
后端服务将在 http://localhost:8080 启动

### 前端启动

```bash
cd frontend
npm install
npm start
```
前端应用将在 http://localhost:3000 启动

### 访问应用
打开浏览器访问 http://localhost:3000 即可使用完整功能

## 前后端联调说明

- 后端服务端口：8080
- 前端服务端口：3000
- 已配置跨域支持（CORS）
- 前端通过 Axios 直接调用后端接口
- 支持本地开发环境热更新

## 开发架构特点

1. **前后端完全分离** - 独立开发、独立部署
2. **RESTful API设计** - 标准化接口风格
3. **分层架构** - Controller/Service/Entity 经典三层架构
4. **组件化开发** - React组件复用，代码可维护性高
5. **跨域支持** - 本地开发联调无需额外配置

## 适用场景

- 全栈开发学习和练习
- React + Spring Boot 技术栈参考模板
- 项目基础架构原型
- Web应用开发调试练习

---

**开发说明**：本项目采用标准的工程化开发流程，适合作为全栈开发的学习参考模板。
