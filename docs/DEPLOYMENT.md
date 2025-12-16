# 就业服务平台部署指南

## 目录
- [系统要求](#系统要求)
- [快速开始](#快速开始)
- [生产环境部署](#生产环境部署)
- [配置说明](#配置说明)
- [监控与维护](#监控与维护)
- [故障排除](#故障排除)
- [备份与恢复](#备份与恢复)

## 系统要求

### 硬件要求
- **CPU**: 4核心以上
- **内存**: 8GB以上 (推荐16GB)
- **存储**: 100GB以上可用空间
- **网络**: 稳定的互联网连接

### 软件要求
- **操作系统**: Linux (Ubuntu 20.04+, CentOS 7+) 或 macOS
- **Docker**: 20.10+
- **Docker Compose**: 2.0+
- **Git**: 2.0+

### 端口要求
确保以下端口可用：
- `80`: HTTP服务
- `443`: HTTPS服务 (可选)
- `3306`: MySQL数据库
- `6379`: Redis缓存
- `9200`: Elasticsearch
- `8080`: 后端API
- `3000`: Grafana监控
- `9090`: Prometheus监控

## 快速开始

### 1. 克隆项目
```bash
git clone <repository-url>
cd employment-platform
```

### 2. 配置环境变量
```bash
cp env.example .env
# 编辑 .env 文件，配置数据库密码、JWT密钥等
vim .env
```

### 3. 启动开发环境
```bash
# 启动开发环境
./scripts/start-dev.sh

# 或者手动启动
cd docker
docker-compose up -d
```

### 4. 访问应用
- 前端: http://localhost
- 后端API: http://localhost:8080/api
- API文档: http://localhost:8080/api/doc.html

## 生产环境部署

### 1. 环境准备

#### 安装Docker
```bash
# Ubuntu/Debian
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh
sudo usermod -aG docker $USER

# CentOS/RHEL
sudo yum install -y docker-ce docker-ce-cli containerd.io
sudo systemctl start docker
sudo systemctl enable docker
```

#### 安装Docker Compose
```bash
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

### 2. 项目部署

#### 克隆项目
```bash
git clone <repository-url>
cd employment-platform
```

#### 配置环境变量
```bash
cp env.example .env
```

编辑 `.env` 文件，配置以下关键参数：
```bash
# 数据库配置
MYSQL_ROOT_PASSWORD=your_strong_root_password
MYSQL_USER=employment_user
MYSQL_PASSWORD=your_strong_mysql_password

# JWT密钥 (至少32位)
JWT_SECRET=your_very_long_and_secure_jwt_secret_key

# 监控配置
GRAFANA_USER=admin
GRAFANA_PASSWORD=your_strong_grafana_password

# 邮件配置
MAIL_HOST=smtp.qq.com
MAIL_USERNAME=your_email@qq.com
MAIL_PASSWORD=your_email_auth_code
```

#### 执行部署
```bash
# 给脚本执行权限
chmod +x scripts/*.sh

# 执行生产环境部署
./scripts/deploy-prod.sh
```

### 3. SSL证书配置 (HTTPS)

#### 使用Let's Encrypt
```bash
# 安装certbot
sudo apt install certbot

# 获取证书
sudo certbot certonly --standalone -d your-domain.com

# 复制证书到项目目录
sudo cp /etc/letsencrypt/live/your-domain.com/fullchain.pem docker/ssl/cert.pem
sudo cp /etc/letsencrypt/live/your-domain.com/privkey.pem docker/ssl/key.pem
```

#### 配置Nginx HTTPS
编辑 `docker/nginx/nginx.conf`，取消HTTPS配置的注释并修改域名。

### 4. 域名配置

#### DNS设置
将域名解析到服务器IP地址：
```
A记录: your-domain.com -> 服务器IP
A记录: www.your-domain.com -> 服务器IP
```

#### 修改配置
更新 `.env` 文件中的域名配置：
```bash
DOMAIN_NAME=your-domain.com
API_BASE_URL=https://your-domain.com/api
```

## 配置说明

### 数据库配置
```yaml
# MySQL配置
mysql:
  image: mysql:8.0
  environment:
    MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
    MYSQL_DATABASE: employment_platform
    MYSQL_USER: ${MYSQL_USER}
    MYSQL_PASSWORD: ${MYSQL_PASSWORD}
```

### Redis配置
```yaml
# Redis配置
redis:
  image: redis:7-alpine
  command: redis-server /etc/redis/redis.conf
```

### 应用配置
后端应用配置文件位于 `backend/src/main/resources/application-prod.yml`：
```yaml
spring:
  profiles:
    active: prod
  datasource:
    url: jdbc:mysql://mysql:3306/employment_platform
    username: ${MYSQL_USERNAME}
    password: ${MYSQL_PASSWORD}
```

### Nginx配置
Nginx配置文件位于 `docker/nginx/nginx.conf`，包含：
- 静态文件服务
- API代理
- 文件上传配置
- 安全头设置
- Gzip压缩
- 缓存策略

## 监控与维护

### 1. 监控服务

#### Grafana监控面板
访问 http://localhost:3000
- 用户名: admin
- 密码: 在 `.env` 文件中配置的 `GRAFANA_PASSWORD`

#### Prometheus指标
访问 http://localhost:9090
- 系统指标监控
- 应用性能监控
- 业务指标监控

### 2. 健康检查
```bash
# 执行完整健康检查
./scripts/health-check.sh

# 快速检查
./scripts/health-check.sh --quick

# 监控模式
./scripts/health-check.sh --monitor
```

### 3. 日志管理

#### 查看日志
```bash
# 查看所有服务日志
docker-compose -f docker/docker-compose.prod.yml logs -f

# 查看特定服务日志
docker-compose -f docker/docker-compose.prod.yml logs -f backend
docker-compose -f docker/docker-compose.prod.yml logs -f frontend
docker-compose -f docker/docker-compose.prod.yml logs -f mysql
```

#### 日志文件位置
- 应用日志: `docker/logs/backend/`
- Nginx日志: `docker/logs/nginx/`
- MySQL日志: `docker/logs/mysql/`
- Redis日志: `docker/logs/redis/`

### 4. 性能优化

#### JVM调优
编辑 `.env` 文件：
```bash
JAVA_OPTS=-Xms1g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200
```

#### MySQL调优
编辑 `docker/mysql/conf/my.cnf`：
```ini
[mysqld]
innodb_buffer_pool_size = 2G
max_connections = 1000
query_cache_size = 256M
```

#### Redis调优
编辑 `docker/redis/redis.conf`：
```
maxmemory 1gb
maxmemory-policy allkeys-lru
```

## 故障排除

### 常见问题

#### 1. 容器启动失败
```bash
# 检查容器状态
docker-compose -f docker/docker-compose.prod.yml ps

# 查看容器日志
docker-compose -f docker/docker-compose.prod.yml logs [service-name]

# 重启服务
docker-compose -f docker/docker-compose.prod.yml restart [service-name]
```

#### 2. 数据库连接失败
```bash
# 检查MySQL容器状态
docker exec employment-mysql-prod mysqladmin -u root -p ping

# 检查网络连接
docker network ls
docker network inspect employment-platform_employment-network
```

#### 3. 文件上传失败
```bash
# 检查上传目录权限
docker exec employment-backend-prod ls -la /app/uploads

# 检查Nginx配置
docker exec employment-frontend-prod nginx -t
```

#### 4. 内存不足
```bash
# 检查系统资源
free -h
df -h

# 清理Docker资源
docker system prune -a
```

### 性能问题诊断

#### 1. 应用响应慢
```bash
# 检查JVM内存使用
docker exec employment-backend-prod jstat -gc 1

# 检查数据库慢查询
docker exec employment-mysql-prod mysql -u root -p -e "SHOW PROCESSLIST;"
```

#### 2. 数据库性能问题
```bash
# 查看慢查询日志
docker exec employment-mysql-prod tail -f /var/log/mysql/slow.log

# 分析查询性能
docker exec employment-mysql-prod mysql -u root -p -e "SHOW ENGINE INNODB STATUS\G"
```

## 备份与恢复

### 1. 自动备份

#### 配置定时备份
```bash
# 编辑crontab
crontab -e

# 添加定时任务 (每天凌晨2点备份)
0 2 * * * /path/to/employment-platform/scripts/backup.sh backup
```

#### 手动备份
```bash
# 执行备份
./scripts/backup.sh backup

# 查看备份列表
./scripts/backup.sh list
```

### 2. 数据恢复

#### 恢复备份
```bash
# 恢复指定日期的备份
./scripts/backup.sh restore 20231201_020000
```

#### 手动恢复数据库
```bash
# 恢复数据库
docker exec -i employment-mysql-prod mysql -u root -p employment_platform < backup.sql

# 恢复上传文件
tar -xzf uploads.tar.gz -C docker/volumes/backend_uploads/
```

### 3. 灾难恢复

#### 完整系统恢复
1. 重新部署系统
2. 恢复数据库备份
3. 恢复上传文件
4. 验证系统功能

```bash
# 1. 重新部署
./scripts/deploy-prod.sh

# 2. 恢复数据
./scripts/backup.sh restore [backup-date]

# 3. 验证系统
./scripts/health-check.sh
```

## 更新与升级

### 1. 应用更新
```bash
# 拉取最新代码
git pull origin main

# 重新部署
./scripts/deploy-prod.sh [new-version]
```

### 2. 数据库迁移
```bash
# 执行数据库迁移脚本
docker exec employment-backend-prod java -jar app.jar --spring.profiles.active=prod --migrate
```

### 3. 零停机更新
```bash
# 使用蓝绿部署
./scripts/blue-green-deploy.sh [new-version]
```

## 安全建议

### 1. 网络安全
- 使用防火墙限制端口访问
- 配置SSL/TLS加密
- 定期更新系统补丁

### 2. 应用安全
- 定期更新依赖包
- 配置强密码策略
- 启用访问日志审计

### 3. 数据安全
- 定期备份数据
- 加密敏感数据
- 限制数据库访问权限

## 联系支持

如果在部署过程中遇到问题，请：
1. 查看本文档的故障排除部分
2. 检查系统日志
3. 联系技术支持团队

---

**注意**: 本文档会持续更新，请定期查看最新版本。

