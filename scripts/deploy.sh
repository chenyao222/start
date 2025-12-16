#!/bin/bash

# 就业服务平台部署脚本

set -e

echo "开始部署就业服务平台..."

# 检查Docker是否安装
if ! command -v docker &> /dev/null; then
    echo "错误: Docker未安装，请先安装Docker"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "错误: Docker Compose未安装，请先安装Docker Compose"
    exit 1
fi

# 进入项目根目录
cd "$(dirname "$0")/.."

# 构建后端项目
echo "构建后端项目..."
cd backend
./mvnw clean package -DskipTests
cd ..

# 构建前端项目
echo "构建前端项目..."
cd frontend
npm install
npm run build
cd ..

# 启动Docker服务
echo "启动Docker服务..."
cd docker
docker-compose down
docker-compose up -d

echo "等待服务启动..."
sleep 30

# 检查服务状态
echo "检查服务状态..."
docker-compose ps

# 检查后端健康状态
echo "检查后端服务..."
for i in {1..30}; do
    if curl -f http://localhost:8080/api/actuator/health &> /dev/null; then
        echo "后端服务启动成功"
        break
    fi
    echo "等待后端服务启动... ($i/30)"
    sleep 2
done

# 检查前端服务
echo "检查前端服务..."
if curl -f http://localhost &> /dev/null; then
    echo "前端服务启动成功"
else
    echo "前端服务启动失败"
fi

echo "部署完成！"
echo "访问地址: http://localhost"
echo "API文档: http://localhost:8080/doc.html"
