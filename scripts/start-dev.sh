#!/bin/bash

# 开发环境启动脚本

set -e

echo "启动开发环境..."

# 检查Java环境
if ! command -v java &> /dev/null; then
    echo "错误: Java未安装，请先安装JDK 8+"
    exit 1
fi

# 检查Node.js环境
if ! command -v node &> /dev/null; then
    echo "错误: Node.js未安装，请先安装Node.js 16+"
    exit 1
fi

# 进入项目根目录
cd "$(dirname "$0")/.."

# 启动基础服务（MySQL, Redis, Elasticsearch）
echo "启动基础服务..."
cd docker
docker-compose up -d mysql redis elasticsearch
cd ..

echo "等待基础服务启动..."
sleep 20

# 启动后端服务
echo "启动后端服务..."
cd backend
./mvnw spring-boot:run &
BACKEND_PID=$!
cd ..

# 启动前端服务
echo "启动前端服务..."
cd frontend
npm install
npm run dev &
FRONTEND_PID=$!
cd ..

echo "开发环境启动完成！"
echo "前端地址: http://localhost:3000"
echo "后端API: http://localhost:8080/api"
echo "API文档: http://localhost:8080/doc.html"

# 等待用户输入退出
echo "按 Ctrl+C 停止服务"
trap "kill $BACKEND_PID $FRONTEND_PID; docker-compose -f docker/docker-compose.yml stop mysql redis elasticsearch; exit" INT
wait
