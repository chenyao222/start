# 就业服务平台

## 项目简介

就业服务平台是一个基于SpringBoot + Vue3的前后端分离项目，为学生、企业、学校管理员、系统管理员提供全方位的就业服务。

## 技术栈

### 后端技术栈
- **框架**: Spring Boot 2.7.x
- **数据库**: MySQL 8.0
- **缓存**: Redis
- **搜索**: Elasticsearch 7.17.9
- **ORM**: MyBatis-Plus 3.5.x
- **安全**: Spring Security + JWT
- **文档**: Knife4j (Swagger)
- **工具**: Hutool、Lombok

### 前端技术栈
- **框架**: Vue 3 + TypeScript
- **构建工具**: Vite
- **状态管理**: Pinia
- **UI组件**: Element Plus
- **HTTP客户端**: Axios
- **图表**: ECharts
- **样式**: SCSS

## 系统功能

### 学生端功能
1. **学生注册与学籍验证** - 学号验证、手机号验证
2. **在线简历创建与维护** - 结构化简历编辑、PDF导出
3. **岗位信息浏览与筛选** - 全文检索、多条件筛选
4. **岗位收藏与投递记录** - 收藏管理、申请跟踪
5. **面试通知查看与反馈** - 站内信、邮件提醒
6. **智能岗位匹配推荐** - 基于协同过滤算法
7. **模拟面试练习系统** - 分类题库、进度跟踪

### 企业端功能
8. **企业注册与资质审核** - 营业执照上传、审核流程
9. **招聘岗位发布与管理** - 岗位发布、状态管理
10. **简历收件箱与筛选** - 多维度筛选、标签系统
11. **人才库与简历收藏** - 人才收藏、备注管理
12. **面试流程管理** - 状态跟踪、批量操作
13. **线上宣讲会管理** - 在线会议、预约系统

### 学校管理端功能
14. **学生信息统一管理** - 学生信息查看、导出
15. **企业资质人工审核** - 审核流程、历史记录
16. **岗位信息内容审核** - 内容审核、敏感词过滤
17. **就业数据统计看板** - 数据可视化、多维分析
18. **就业协议上传核验** - 文件管理、状态标记

### 系统管理功能
19. **系统公告与通知管理** - 富文本编辑、定时发布
20. **操作日志与安全审计** - 日志收集、行为分析

## 项目结构

```
employment-platform/
├── backend/                 # 后端SpringBoot项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/employment/platform/
│   │   │   │       ├── controller/     # 控制器层
│   │   │   │       ├── service/        # 服务层
│   │   │   │       ├── mapper/         # 数据访问层
│   │   │   │       ├── entity/         # 实体类
│   │   │   │       ├── dto/            # 数据传输对象
│   │   │   │       ├── vo/             # 视图对象
│   │   │   │       ├── config/         # 配置类
│   │   │   │       ├── security/       # 安全相关
│   │   │   │       ├── utils/          # 工具类
│   │   │   │       ├── common/         # 公共类
│   │   │   │       └── enums/          # 枚举类
│   │   │   └── resources/
│   │   │       ├── application.yml     # 配置文件
│   │   │       └── sql/                # SQL脚本
│   │   └── test/                       # 测试代码
│   ├── pom.xml                         # Maven配置
│   └── Dockerfile                      # Docker构建文件
├── frontend/                # 前端Vue3项目
│   ├── src/
│   │   ├── components/      # 公共组件
│   │   ├── views/           # 页面组件
│   │   ├── layouts/         # 布局组件
│   │   ├── router/          # 路由配置
│   │   ├── stores/          # 状态管理
│   │   ├── api/             # API接口
│   │   ├── utils/           # 工具函数
│   │   ├── types/           # TypeScript类型定义
│   │   ├── styles/          # 样式文件
│   │   └── assets/          # 静态资源
│   ├── package.json         # 依赖配置
│   ├── vite.config.ts       # Vite配置
│   ├── tsconfig.json        # TypeScript配置
│   ├── Dockerfile           # Docker构建文件
│   └── nginx.conf           # Nginx配置
├── docker/                  # Docker编排
│   ├── docker-compose.yml   # 容器编排文件
│   └── nginx/               # Nginx配置
├── docs/                    # 项目文档
└── README.md               # 项目说明
```

## 快速开始

### 环境要求
- JDK 8+
- Node.js 16+
- MySQL 8.0+
- Redis 6.0+
- Elasticsearch 7.17+

### 本地开发

#### 1. 克隆项目
```bash
git clone <repository-url>
cd employment-platform
```

#### 2. 启动后端
```bash
cd backend
# 配置数据库连接信息
# 修改 src/main/resources/application.yml
mvn spring-boot:run
```

#### 3. 启动前端
```bash
cd frontend
npm install
npm run dev
```

#### 4. 访问应用
- 前端地址: http://localhost:3000
- 后端API: http://localhost:8080/api
- API文档: http://localhost:8080/doc.html

### Docker部署

#### 1. 构建并启动所有服务
```bash
cd docker
docker-compose up -d
```

#### 2. 访问应用
- 应用地址: http://localhost
- API地址: http://localhost:8080/api

## 数据库初始化

1. 创建数据库
```sql
CREATE DATABASE employment_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 执行初始化脚本
```bash
mysql -u root -p employment_platform < backend/src/main/resources/sql/employment_platform.sql
```

## 配置说明

### 后端配置
主要配置文件: `backend/src/main/resources/application.yml`

```yaml
# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/employment_platform
    username: root
    password: 123456
    
# Redis配置
  redis:
    host: localhost
    port: 6379
    
# JWT配置
jwt:
  secret: employment-platform-secret-key-2023
  expiration: 604800
```

### 前端配置
主要配置文件: `frontend/vite.config.ts`

```typescript
export default defineConfig({
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```

## API文档

启动后端服务后，访问 http://localhost:8080/doc.html 查看完整的API文档。

## 用户角色

### 默认管理员账户
- 用户名: admin
- 密码: admin123
- 角色: 系统管理员

### 角色权限
1. **学生** - 简历管理、岗位浏览、求职申请
2. **企业** - 岗位发布、简历筛选、面试管理
3. **学校管理员** - 学生管理、企业审核、数据统计
4. **系统管理员** - 用户管理、系统配置、日志审计

## 开发规范

### 后端开发规范
1. 使用RESTful API设计
2. 统一返回结果格式
3. 异常统一处理
4. 日志规范记录
5. 代码注释完整

### 前端开发规范
1. 组件化开发
2. TypeScript类型定义
3. 统一状态管理
4. 响应式设计
5. 代码格式化

## 部署说明

### 生产环境部署
1. 修改配置文件中的数据库、Redis等连接信息
2. 构建前后端项目
3. 使用Docker Compose部署
4. 配置Nginx反向代理
5. 配置SSL证书（可选）

### 性能优化
1. 数据库索引优化
2. Redis缓存策略
3. 前端资源压缩
4. CDN加速
5. 服务器负载均衡

## 贡献指南

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 联系方式

- 项目维护者: Employment Platform Team
- 邮箱: support@employment-platform.com
- 项目地址: https://github.com/employment-platform/employment-platform

## 更新日志

### v1.0.0 (2024-01-15)
- 初始版本发布
- 完成基础功能开发
- 支持四端用户登录
- 实现核心业务流程
