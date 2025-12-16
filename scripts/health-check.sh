#!/bin/bash

# 系统健康检查脚本
# 用于监控各个服务的运行状态

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# 配置
BACKEND_URL="http://localhost:8080"
FRONTEND_URL="http://localhost"
MYSQL_HOST="localhost"
MYSQL_PORT="3306"
REDIS_HOST="localhost"
REDIS_PORT="6379"
ELASTICSEARCH_URL="http://localhost:9200"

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

# 检查HTTP服务
check_http_service() {
    local name=$1
    local url=$2
    local expected_status=${3:-200}
    
    log_info "检查 $name 服务..."
    
    local response=$(curl -s -o /dev/null -w "%{http_code}" "$url" 2>/dev/null || echo "000")
    
    if [ "$response" = "$expected_status" ]; then
        log_success "$name 服务正常 (HTTP $response)"
        return 0
    else
        log_error "$name 服务异常 (HTTP $response)"
        return 1
    fi
}

# 检查TCP端口
check_tcp_port() {
    local name=$1
    local host=$2
    local port=$3
    
    log_info "检查 $name 端口连接..."
    
    if timeout 5 bash -c "</dev/tcp/$host/$port" 2>/dev/null; then
        log_success "$name 端口 $host:$port 可达"
        return 0
    else
        log_error "$name 端口 $host:$port 不可达"
        return 1
    fi
}

# 检查Docker容器状态
check_docker_containers() {
    log_info "检查Docker容器状态..."
    
    local containers=(
        "employment-mysql-prod"
        "employment-redis-prod"
        "employment-elasticsearch-prod"
        "employment-backend-prod"
        "employment-frontend-prod"
    )
    
    local all_healthy=true
    
    for container in "${containers[@]}"; do
        if docker ps --format "table {{.Names}}\t{{.Status}}" | grep -q "$container.*Up"; then
            local status=$(docker ps --format "{{.Status}}" --filter "name=$container")
            log_success "$container: $status"
        else
            log_error "$container: 容器未运行"
            all_healthy=false
        fi
    done
    
    return $all_healthy
}

# 检查系统资源
check_system_resources() {
    log_info "检查系统资源使用情况..."
    
    # CPU使用率
    local cpu_usage=$(top -bn1 | grep "Cpu(s)" | awk '{print $2}' | awk -F'%' '{print $1}')
    if (( $(echo "$cpu_usage > 80" | bc -l) )); then
        log_warning "CPU使用率较高: ${cpu_usage}%"
    else
        log_success "CPU使用率正常: ${cpu_usage}%"
    fi
    
    # 内存使用率
    local mem_info=$(free | grep Mem)
    local mem_total=$(echo $mem_info | awk '{print $2}')
    local mem_used=$(echo $mem_info | awk '{print $3}')
    local mem_usage=$(echo "scale=2; $mem_used * 100 / $mem_total" | bc)
    
    if (( $(echo "$mem_usage > 80" | bc -l) )); then
        log_warning "内存使用率较高: ${mem_usage}%"
    else
        log_success "内存使用率正常: ${mem_usage}%"
    fi
    
    # 磁盘使用率
    local disk_usage=$(df -h / | awk 'NR==2 {print $5}' | sed 's/%//')
    if [ "$disk_usage" -gt 80 ]; then
        log_warning "磁盘使用率较高: ${disk_usage}%"
    else
        log_success "磁盘使用率正常: ${disk_usage}%"
    fi
}

# 检查数据库连接
check_database() {
    log_info "检查数据库连接..."
    
    # 检查MySQL连接
    if command -v mysql &> /dev/null; then
        if mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u root -p"${MYSQL_ROOT_PASSWORD}" -e "SELECT 1;" &>/dev/null; then
            log_success "MySQL数据库连接正常"
        else
            log_error "MySQL数据库连接失败"
            return 1
        fi
    else
        log_warning "MySQL客户端未安装，跳过数据库连接检查"
    fi
    
    return 0
}

# 检查Redis连接
check_redis() {
    log_info "检查Redis连接..."
    
    if command -v redis-cli &> /dev/null; then
        if redis-cli -h "$REDIS_HOST" -p "$REDIS_PORT" ping | grep -q "PONG"; then
            log_success "Redis连接正常"
        else
            log_error "Redis连接失败"
            return 1
        fi
    else
        log_warning "Redis客户端未安装，跳过Redis连接检查"
    fi
    
    return 0
}

# 检查Elasticsearch
check_elasticsearch() {
    log_info "检查Elasticsearch..."
    
    local response=$(curl -s "$ELASTICSEARCH_URL/_cluster/health" 2>/dev/null || echo "{}")
    local status=$(echo "$response" | grep -o '"status":"[^"]*"' | cut -d'"' -f4)
    
    case "$status" in
        "green")
            log_success "Elasticsearch集群状态: $status"
            ;;
        "yellow")
            log_warning "Elasticsearch集群状态: $status"
            ;;
        "red"|"")
            log_error "Elasticsearch集群状态异常: $status"
            return 1
            ;;
    esac
    
    return 0
}

# 检查应用健康接口
check_application_health() {
    log_info "检查应用健康状态..."
    
    # 检查后端健康接口
    local backend_health=$(curl -s "$BACKEND_URL/api/health" 2>/dev/null || echo "{}")
    if echo "$backend_health" | grep -q "healthy"; then
        log_success "后端应用健康检查通过"
    else
        log_error "后端应用健康检查失败"
        return 1
    fi
    
    return 0
}

# 检查日志文件
check_logs() {
    log_info "检查关键日志..."
    
    local log_dir="docker/logs"
    local error_count=0
    
    # 检查后端日志中的错误
    if [ -f "$log_dir/backend/application.log" ]; then
        local backend_errors=$(tail -n 100 "$log_dir/backend/application.log" | grep -c "ERROR" || echo "0")
        if [ "$backend_errors" -gt 0 ]; then
            log_warning "后端日志中发现 $backend_errors 个错误"
            error_count=$((error_count + backend_errors))
        fi
    fi
    
    # 检查Nginx日志中的错误
    if [ -f "$log_dir/nginx/error.log" ]; then
        local nginx_errors=$(tail -n 100 "$log_dir/nginx/error.log" | grep -c "error" || echo "0")
        if [ "$nginx_errors" -gt 0 ]; then
            log_warning "Nginx日志中发现 $nginx_errors 个错误"
            error_count=$((error_count + nginx_errors))
        fi
    fi
    
    if [ "$error_count" -eq 0 ]; then
        log_success "日志检查正常"
    else
        log_warning "发现 $error_count 个日志错误"
    fi
    
    return 0
}

# 性能测试
performance_test() {
    log_info "执行性能测试..."
    
    # 测试API响应时间
    local start_time=$(date +%s%N)
    curl -s "$BACKEND_URL/api/health" > /dev/null
    local end_time=$(date +%s%N)
    local response_time=$(( (end_time - start_time) / 1000000 ))
    
    if [ "$response_time" -lt 1000 ]; then
        log_success "API响应时间正常: ${response_time}ms"
    elif [ "$response_time" -lt 3000 ]; then
        log_warning "API响应时间较慢: ${response_time}ms"
    else
        log_error "API响应时间过慢: ${response_time}ms"
    fi
}

# 生成健康报告
generate_report() {
    local report_file="health_report_$(date +%Y%m%d_%H%M%S).txt"
    
    log_info "生成健康检查报告: $report_file"
    
    {
        echo "==============================================="
        echo "系统健康检查报告"
        echo "检查时间: $(date)"
        echo "==============================================="
        echo
        echo "1. 服务状态检查"
        echo "2. 系统资源检查"
        echo "3. 数据库连接检查"
        echo "4. 应用健康检查"
        echo "5. 日志检查"
        echo "6. 性能测试"
        echo
        echo "详细信息请查看控制台输出"
        echo "==============================================="
    } > "$report_file"
    
    log_success "健康检查报告已生成: $report_file"
}

# 主健康检查函数
main_health_check() {
    local overall_status=0
    
    echo "==============================================="
    echo "开始系统健康检查"
    echo "检查时间: $(date)"
    echo "==============================================="
    
    # 执行各项检查
    check_docker_containers || overall_status=1
    check_system_resources || overall_status=1
    
    # 网络连接检查
    check_tcp_port "MySQL" "$MYSQL_HOST" "$MYSQL_PORT" || overall_status=1
    check_tcp_port "Redis" "$REDIS_HOST" "$REDIS_PORT" || overall_status=1
    
    # 服务检查
    check_http_service "前端" "$FRONTEND_URL/health" || overall_status=1
    check_http_service "后端API" "$BACKEND_URL/api/health" || overall_status=1
    
    # 数据库检查
    check_database || overall_status=1
    check_redis || overall_status=1
    check_elasticsearch || overall_status=1
    
    # 应用检查
    check_application_health || overall_status=1
    
    # 日志检查
    check_logs || overall_status=1
    
    # 性能测试
    performance_test || overall_status=1
    
    echo "==============================================="
    if [ $overall_status -eq 0 ]; then
        log_success "系统健康检查完成 - 所有检查项通过"
    else
        log_error "系统健康检查完成 - 发现问题，请查看详细信息"
    fi
    echo "==============================================="
    
    # 生成报告
    generate_report
    
    return $overall_status
}

# 快速检查模式
quick_check() {
    log_info "执行快速健康检查..."
    
    local services=(
        "前端:$FRONTEND_URL/health"
        "后端:$BACKEND_URL/api/health"
    )
    
    for service in "${services[@]}"; do
        local name=$(echo "$service" | cut -d':' -f1)
        local url=$(echo "$service" | cut -d':' -f2-)
        check_http_service "$name" "$url"
    done
}

# 监控模式
monitor_mode() {
    log_info "启动监控模式 (每30秒检查一次，Ctrl+C退出)..."
    
    while true; do
        echo "$(date): 执行健康检查..."
        quick_check
        echo "---"
        sleep 30
    done
}

# 使用说明
usage() {
    echo "用法: $0 [选项]"
    echo "选项:"
    echo "  -h, --help     显示帮助信息"
    echo "  -q, --quick    快速检查模式"
    echo "  -m, --monitor  监控模式"
    echo "  -f, --full     完整检查模式 (默认)"
    echo
    echo "示例:"
    echo "  $0              # 完整健康检查"
    echo "  $0 --quick      # 快速检查"
    echo "  $0 --monitor    # 监控模式"
}

# 主函数
main() {
    case "${1:-full}" in
        "-h"|"--help")
            usage
            ;;
        "-q"|"--quick")
            quick_check
            ;;
        "-m"|"--monitor")
            monitor_mode
            ;;
        "-f"|"--full"|"")
            main_health_check
            ;;
        *)
            echo "未知选项: $1"
            usage
            exit 1
            ;;
    esac
}

# 执行主函数
main "$@"

