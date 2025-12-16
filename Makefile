# 就业服务平台 Makefile

.PHONY: help dev prod build clean test lint format docs backup restore health

# 默认目标
.DEFAULT_GOAL := help

# 颜色定义
BLUE := \033[36m
GREEN := \033[32m
YELLOW := \033[33m
RED := \033[31m
NC := \033[0m

# 项目配置
PROJECT_NAME := employment-platform
VERSION := $(shell git describe --tags --always --dirty 2>/dev/null || echo "dev")
BUILD_TIME := $(shell date -u '+%Y-%m-%d_%H:%M:%S')

help: ## 显示帮助信息
	@echo "$(BLUE)就业服务平台 - 可用命令:$(NC)"
	@echo ""
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | sort | awk 'BEGIN {FS = ":.*?## "}; {printf "$(GREEN)%-20s$(NC) %s\n", $$1, $$2}'
	@echo ""
	@echo "$(YELLOW)示例:$(NC)"
	@echo "  make dev          # 启动开发环境"
	@echo "  make prod         # 部署生产环境"
	@echo "  make test         # 运行测试"
	@echo "  make clean        # 清理资源"

# 开发环境
dev: ## 启动开发环境
	@echo "$(BLUE)启动开发环境...$(NC)"
	@./scripts/start-dev.sh

dev-stop: ## 停止开发环境
	@echo "$(BLUE)停止开发环境...$(NC)"
	@cd docker && docker-compose down

dev-logs: ## 查看开发环境日志
	@cd docker && docker-compose logs -f

# 生产环境
prod: ## 部署生产环境
	@echo "$(BLUE)部署生产环境...$(NC)"
	@./scripts/deploy-prod.sh $(VERSION)

prod-stop: ## 停止生产环境
	@echo "$(BLUE)停止生产环境...$(NC)"
	@cd docker && docker-compose -f docker-compose.prod.yml down

prod-logs: ## 查看生产环境日志
	@cd docker && docker-compose -f docker-compose.prod.yml logs -f

prod-restart: ## 重启生产环境
	@echo "$(BLUE)重启生产环境...$(NC)"
	@cd docker && docker-compose -f docker-compose.prod.yml restart

# 构建
build: ## 构建应用镜像
	@echo "$(BLUE)构建应用镜像...$(NC)"
	@echo "版本: $(VERSION)"
	@echo "构建时间: $(BUILD_TIME)"
	@cd backend && docker build -t $(PROJECT_NAME)-backend:$(VERSION) .
	@cd frontend && docker build -t $(PROJECT_NAME)-frontend:$(VERSION) .

build-backend: ## 构建后端镜像
	@echo "$(BLUE)构建后端镜像...$(NC)"
	@cd backend && docker build -t $(PROJECT_NAME)-backend:$(VERSION) .

build-frontend: ## 构建前端镜像
	@echo "$(BLUE)构建前端镜像...$(NC)"
	@cd frontend && docker build -t $(PROJECT_NAME)-frontend:$(VERSION) .

# 测试
test: ## 运行所有测试
	@echo "$(BLUE)运行测试...$(NC)"
	@$(MAKE) test-backend
	@$(MAKE) test-frontend

test-backend: ## 运行后端测试
	@echo "$(BLUE)运行后端测试...$(NC)"
	@cd backend && ./mvnw test

test-frontend: ## 运行前端测试
	@echo "$(BLUE)运行前端测试...$(NC)"
	@cd frontend && npm test

# 代码质量
lint: ## 代码检查
	@echo "$(BLUE)执行代码检查...$(NC)"
	@$(MAKE) lint-backend
	@$(MAKE) lint-frontend

lint-backend: ## 后端代码检查
	@echo "$(BLUE)后端代码检查...$(NC)"
	@cd backend && ./mvnw checkstyle:check

lint-frontend: ## 前端代码检查
	@echo "$(BLUE)前端代码检查...$(NC)"
	@cd frontend && npm run lint

format: ## 代码格式化
	@echo "$(BLUE)代码格式化...$(NC)"
	@$(MAKE) format-backend
	@$(MAKE) format-frontend

format-backend: ## 后端代码格式化
	@echo "$(BLUE)后端代码格式化...$(NC)"
	@cd backend && ./mvnw spotless:apply

format-frontend: ## 前端代码格式化
	@echo "$(BLUE)前端代码格式化...$(NC)"
	@cd frontend && npm run format

# 文档
docs: ## 生成文档
	@echo "$(BLUE)生成项目文档...$(NC)"
	@cd backend && ./mvnw javadoc:javadoc
	@cd frontend && npm run docs

docs-serve: ## 启动文档服务
	@echo "$(BLUE)启动文档服务...$(NC)"
	@cd docs && python3 -m http.server 8000

# 数据库
db-migrate: ## 执行数据库迁移
	@echo "$(BLUE)执行数据库迁移...$(NC)"
	@docker exec employment-backend-prod java -jar app.jar --spring.profiles.active=prod --migrate

db-seed: ## 初始化测试数据
	@echo "$(BLUE)初始化测试数据...$(NC)"
	@docker exec -i employment-mysql-prod mysql -u root -p employment_platform < backend/src/main/resources/sql/test_data.sql

# 备份与恢复
backup: ## 备份数据
	@echo "$(BLUE)备份数据...$(NC)"
	@./scripts/backup.sh backup

restore: ## 恢复数据 (使用: make restore DATE=20231201_020000)
	@echo "$(BLUE)恢复数据...$(NC)"
	@if [ -z "$(DATE)" ]; then \
		echo "$(RED)错误: 请指定备份日期 (make restore DATE=20231201_020000)$(NC)"; \
		exit 1; \
	fi
	@./scripts/backup.sh restore $(DATE)

backup-list: ## 列出可用备份
	@./scripts/backup.sh list

# 监控与健康检查
health: ## 系统健康检查
	@echo "$(BLUE)执行系统健康检查...$(NC)"
	@./scripts/health-check.sh

health-quick: ## 快速健康检查
	@./scripts/health-check.sh --quick

health-monitor: ## 监控模式
	@./scripts/health-check.sh --monitor

# 日志管理
logs: ## 查看所有服务日志
	@cd docker && docker-compose -f docker-compose.prod.yml logs -f

logs-backend: ## 查看后端日志
	@cd docker && docker-compose -f docker-compose.prod.yml logs -f backend

logs-frontend: ## 查看前端日志
	@cd docker && docker-compose -f docker-compose.prod.yml logs -f frontend

logs-mysql: ## 查看MySQL日志
	@cd docker && docker-compose -f docker-compose.prod.yml logs -f mysql

logs-redis: ## 查看Redis日志
	@cd docker && docker-compose -f docker-compose.prod.yml logs -f redis

# 清理
clean: ## 清理Docker资源
	@echo "$(BLUE)清理Docker资源...$(NC)"
	@docker system prune -f
	@docker volume prune -f
	@docker network prune -f

clean-all: ## 清理所有资源 (危险操作)
	@echo "$(RED)警告: 这将删除所有Docker资源!$(NC)"
	@read -p "确定要继续吗? (y/N): " confirm && [ "$$confirm" = "y" ]
	@docker system prune -a -f --volumes

# 安全扫描
security-scan: ## 安全扫描
	@echo "$(BLUE)执行安全扫描...$(NC)"
	@docker run --rm -v $(PWD):/app -w /app securecodewarrior/docker-security-scan

# 性能测试
perf-test: ## 性能测试
	@echo "$(BLUE)执行性能测试...$(NC)"
	@cd tests && ./performance-test.sh

# 配置管理
config-check: ## 检查配置文件
	@echo "$(BLUE)检查配置文件...$(NC)"
	@if [ ! -f .env ]; then \
		echo "$(RED)错误: .env 文件不存在$(NC)"; \
		echo "$(YELLOW)请复制 env.example 为 .env 并配置相应参数$(NC)"; \
		exit 1; \
	fi
	@echo "$(GREEN)配置文件检查通过$(NC)"

config-template: ## 生成配置模板
	@echo "$(BLUE)生成配置模板...$(NC)"
	@if [ ! -f .env ]; then \
		cp env.example .env; \
		echo "$(GREEN)已生成 .env 配置文件$(NC)"; \
		echo "$(YELLOW)请编辑 .env 文件并配置正确的参数$(NC)"; \
	else \
		echo "$(YELLOW).env 文件已存在$(NC)"; \
	fi

# 版本管理
version: ## 显示版本信息
	@echo "项目: $(PROJECT_NAME)"
	@echo "版本: $(VERSION)"
	@echo "构建时间: $(BUILD_TIME)"

tag: ## 创建Git标签 (使用: make tag VERSION=v1.0.0)
	@if [ -z "$(VERSION)" ]; then \
		echo "$(RED)错误: 请指定版本号 (make tag VERSION=v1.0.0)$(NC)"; \
		exit 1; \
	fi
	@git tag -a $(VERSION) -m "Release $(VERSION)"
	@git push origin $(VERSION)
	@echo "$(GREEN)已创建标签: $(VERSION)$(NC)"

# 环境管理
env-dev: ## 切换到开发环境
	@echo "$(BLUE)切换到开发环境...$(NC)"
	@cp config/dev.env .env
	@echo "$(GREEN)已切换到开发环境$(NC)"

env-prod: ## 切换到生产环境
	@echo "$(BLUE)切换到生产环境...$(NC)"
	@cp config/prod.env .env
	@echo "$(GREEN)已切换到生产环境$(NC)"

# 依赖管理
deps-update: ## 更新依赖
	@echo "$(BLUE)更新项目依赖...$(NC)"
	@cd backend && ./mvnw versions:use-latest-versions
	@cd frontend && npm update

deps-check: ## 检查依赖安全性
	@echo "$(BLUE)检查依赖安全性...$(NC)"
	@cd backend && ./mvnw org.owasp:dependency-check-maven:check
	@cd frontend && npm audit

# 快捷命令
up: dev ## 启动开发环境 (dev的别名)
down: dev-stop ## 停止开发环境 (dev-stop的别名)
restart: prod-restart ## 重启生产环境 (prod-restart的别名)
status: health-quick ## 快速状态检查 (health-quick的别名)

