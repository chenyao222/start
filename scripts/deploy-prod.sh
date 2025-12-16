#!/bin/bash

# 生产环境部署脚本
# 使用方法: ./deploy-prod.sh [version]

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查必要的工具
check_requirements() {
    log_info "检查部署环境..."
    
    # 检查Docker
    if ! command -v docker &> /dev/null; then
        log_error "Docker未安装，请先安装Docker"
        exit 1
    fi
    
    # 检查Docker Compose
    if ! command -v docker-compose &> /dev/null; then
        log_error "Docker Compose未安装，请先安装Docker Compose"
        exit 1
    fi
    
    # 检查Git
    if ! command -v git &> /dev/null; then
        log_error "Git未安装，请先安装Git"
        exit 1
    fi
    
    log_success "环境检查通过"
}

# 检查环境变量文件
check_env_file() {
    log_info "检查环境变量配置..."
    
    if [ ! -f ".env" ]; then
        log_warning ".env文件不存在，从示例文件创建..."
        if [ -f "env.example" ]; then
            cp env.example .env
            log_warning "请编辑.env文件并配置正确的环境变量"
            exit 1
        else
            log_error "env.example文件不存在"
            exit 1
        fi
    fi
    
    log_success "环境变量配置检查完成"
}

# 创建必要的目录
create_directories() {
    log_info "创建必要的目录..."
    
    mkdir -p docker/logs/{nginx,mysql,redis,backend,elasticsearch}
    mkdir -p docker/backup
    mkdir -p docker/config/{backend,nginx,mysql,redis}
    mkdir -p docker/ssl
    
    log_success "目录创建完成"
}

# 构建镜像
build_images() {
    local version=${1:-latest}
    log_info "构建应用镜像 (版本: $version)..."
    
    # 构建后端镜像
    log_info "构建后端镜像..."
    cd backend
    docker build -t employment-backend:$version -t employment-backend:latest .
    cd ..
    
    # 构建前端镜像
    log_info "构建前端镜像..."
    cd frontend
    docker build -t employment-frontend:$version -t employment-frontend:latest .
    cd ..
    
    log_success "镜像构建完成"
}

# 备份数据
backup_data() {
    log_info "备份现有数据..."
    
    # 创建备份目录
    backup_dir="docker/backup/$(date +%Y%m%d_%H%M%S)"
    mkdir -p "$backup_dir"
    
    # 备份数据库
    if docker ps | grep -q employment-mysql-prod; then
        log_info "备份MySQL数据库..."
        docker exec employment-mysql-prod mysqldump -u root -p${MYSQL_ROOT_PASSWORD} employment_platform > "$backup_dir/database.sql"
    fi
    
    # 备份上传文件
    if docker volume ls | grep -q employment-platform_backend_uploads; then
        log_info "备份上传文件..."
        docker run --rm -v employment-platform_backend_uploads:/source -v $(pwd)/$backup_dir:/backup alpine tar czf /backup/uploads.tar.gz -C /source .
    fi
    
    log_success "数据备份完成: $backup_dir"
}

# 停止现有服务
stop_services() {
    log_info "停止现有服务..."
    
    cd docker
    if [ -f "docker-compose.prod.yml" ]; then
        docker-compose -f docker-compose.prod.yml down
    fi
    cd ..
    
    log_success "服务停止完成"
}

# 启动服务
start_services() {
    log_info "启动生产环境服务..."
    
    cd docker
    
    # 启动基础服务
    log_info "启动基础服务 (MySQL, Redis, Elasticsearch)..."
    docker-compose -f docker-compose.prod.yml up -d mysql redis elasticsearch
    
    # 等待基础服务就绪
    log_info "等待基础服务就绪..."
    sleep 30
    
    # 启动应用服务
    log_info "启动应用服务..."
    docker-compose -f docker-compose.prod.yml up -d backend frontend
    
    # 启动监控服务
    log_info "启动监控服务..."
    docker-compose -f docker-compose.prod.yml up -d prometheus grafana filebeat
    
    cd ..
    
    log_success "服务启动完成"
}

# 健康检查
health_check() {
    log_info "执行健康检查..."
    
    local max_attempts=30
    local attempt=1
    
    while [ $attempt -le $max_attempts ]; do
        log_info "健康检查尝试 $attempt/$max_attempts..."
        
        # 检查后端服务
        if curl -f -s http://localhost:8080/api/health > /dev/null; then
            log_success "后端服务健康检查通过"
            break
        fi
        
        if [ $attempt -eq $max_attempts ]; then
            log_error "健康检查失败，请检查服务状态"
            docker-compose -f docker/docker-compose.prod.yml logs backend
            exit 1
        fi
        
        sleep 10
        ((attempt++))
    done
    
    # 检查前端服务
    if curl -f -s http://localhost/health > /dev/null; then
        log_success "前端服务健康检查通过"
    else
        log_warning "前端服务健康检查失败，请检查Nginx配置"
    fi
}

# 清理旧镜像
cleanup_images() {
    log_info "清理旧镜像..."
    
    # 删除未使用的镜像
    docker image prune -f
    
    # 删除悬挂镜像
    docker images -f "dangling=true" -q | xargs -r docker rmi
    
    log_success "镜像清理完成"
}

# 显示部署信息
show_deployment_info() {
    log_success "部署完成！"
    echo
    echo "==================================="
    echo "部署信息"
    echo "==================================="
    echo "前端地址: http://localhost"
    echo "后端API: http://localhost:8080/api"
    echo "Grafana监控: http://localhost:3000"
    echo "Prometheus: http://localhost:9090"
    echo "==================================="
    echo
    echo "服务状态:"
    docker-compose -f docker/docker-compose.prod.yml ps
    echo
    echo "查看日志: docker-compose -f docker/docker-compose.prod.yml logs -f [service]"
    echo "停止服务: docker-compose -f docker/docker-compose.prod.yml down"
}

# 主函数
main() {
    local version=${1:-latest}
    
    log_info "开始生产环境部署 (版本: $version)..."
    
    # 检查环境
    check_requirements
    check_env_file
    
    # 创建目录
    create_directories
    
    # 备份数据
    if docker ps | grep -q employment; then
        backup_data
    fi
    
    # 停止现有服务
    stop_services
    
    # 构建镜像
    build_images "$version"
    
    # 启动服务
    start_services
    
    # 健康检查
    health_check
    
    # 清理镜像
    cleanup_images
    
    # 显示部署信息
    show_deployment_info
}

# 错误处理
trap 'log_error "部署过程中发生错误，退出码: $?"' ERR

# 执行主函数
main "$@"

