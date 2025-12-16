#!/bin/bash

# 数据备份脚本
# 用于定期备份MySQL数据库和上传文件

set -e

# 配置变量
BACKUP_DIR="/backup"
MYSQL_HOST="${MYSQL_HOST:-mysql}"
MYSQL_USER="${MYSQL_USER:-employment_user}"
MYSQL_PASSWORD="${MYSQL_PASSWORD}"
MYSQL_DATABASE="${MYSQL_DATABASE:-employment_platform}"
RETENTION_DAYS="${BACKUP_RETENTION_DAYS:-30}"
UPLOAD_DIR="/app/uploads"

# 日期格式
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_PATH="$BACKUP_DIR/$DATE"

# 日志函数
log() {
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] $1"
}

# 创建备份目录
create_backup_dir() {
    log "创建备份目录: $BACKUP_PATH"
    mkdir -p "$BACKUP_PATH"
}

# 备份MySQL数据库
backup_mysql() {
    log "开始备份MySQL数据库..."
    
    local dump_file="$BACKUP_PATH/database.sql"
    local compressed_file="$BACKUP_PATH/database.sql.gz"
    
    # 使用mysqldump备份数据库
    mysqldump -h "$MYSQL_HOST" \
              -u "$MYSQL_USER" \
              -p"$MYSQL_PASSWORD" \
              --single-transaction \
              --routines \
              --triggers \
              --events \
              --hex-blob \
              --opt \
              "$MYSQL_DATABASE" > "$dump_file"
    
    # 压缩备份文件
    gzip "$dump_file"
    
    log "MySQL数据库备份完成: $compressed_file"
}

# 备份上传文件
backup_uploads() {
    log "开始备份上传文件..."
    
    if [ -d "$UPLOAD_DIR" ]; then
        local tar_file="$BACKUP_PATH/uploads.tar.gz"
        
        # 打包压缩上传文件
        tar -czf "$tar_file" -C "$UPLOAD_DIR" .
        
        log "上传文件备份完成: $tar_file"
    else
        log "上传目录不存在，跳过文件备份"
    fi
}

# 备份Redis数据（如果需要）
backup_redis() {
    log "开始备份Redis数据..."
    
    # Redis数据通常通过RDB文件备份
    # 这里可以添加Redis备份逻辑
    
    log "Redis数据备份完成"
}

# 创建备份元数据
create_metadata() {
    log "创建备份元数据..."
    
    local metadata_file="$BACKUP_PATH/metadata.json"
    
    cat > "$metadata_file" << EOF
{
    "backup_date": "$(date -Iseconds)",
    "backup_type": "full",
    "database": "$MYSQL_DATABASE",
    "mysql_host": "$MYSQL_HOST",
    "retention_days": $RETENTION_DAYS,
    "files": [
        "database.sql.gz",
        "uploads.tar.gz"
    ],
    "backup_size": "$(du -sh $BACKUP_PATH | cut -f1)"
}
EOF
    
    log "备份元数据创建完成: $metadata_file"
}

# 清理旧备份
cleanup_old_backups() {
    log "清理 $RETENTION_DAYS 天前的备份..."
    
    # 查找并删除超过保留期的备份
    find "$BACKUP_DIR" -maxdepth 1 -type d -name "20*" -mtime +$RETENTION_DAYS -exec rm -rf {} \;
    
    log "旧备份清理完成"
}

# 验证备份
verify_backup() {
    log "验证备份文件..."
    
    local database_backup="$BACKUP_PATH/database.sql.gz"
    local uploads_backup="$BACKUP_PATH/uploads.tar.gz"
    
    # 检查数据库备份文件
    if [ -f "$database_backup" ]; then
        if gzip -t "$database_backup"; then
            log "数据库备份文件验证成功"
        else
            log "ERROR: 数据库备份文件损坏"
            exit 1
        fi
    else
        log "WARNING: 数据库备份文件不存在"
    fi
    
    # 检查上传文件备份
    if [ -f "$uploads_backup" ]; then
        if tar -tzf "$uploads_backup" > /dev/null; then
            log "上传文件备份验证成功"
        else
            log "ERROR: 上传文件备份损坏"
            exit 1
        fi
    else
        log "WARNING: 上传文件备份不存在"
    fi
}

# 发送备份通知（可选）
send_notification() {
    log "发送备份完成通知..."
    
    # 这里可以添加邮件或其他通知方式
    # 例如：发送邮件、Slack通知、企业微信等
    
    local backup_size=$(du -sh "$BACKUP_PATH" | cut -f1)
    local message="备份完成 - 日期: $DATE, 大小: $backup_size"
    
    log "$message"
}

# 上传到远程存储（可选）
upload_to_remote() {
    log "上传备份到远程存储..."
    
    # 这里可以添加上传到云存储的逻辑
    # 例如：阿里云OSS、AWS S3、腾讯云COS等
    
    # 示例：使用rsync上传到远程服务器
    # rsync -avz "$BACKUP_PATH/" user@remote-server:/backup/employment-platform/
    
    log "远程上传完成"
}

# 主备份函数
perform_backup() {
    log "开始执行备份任务..."
    
    # 创建备份目录
    create_backup_dir
    
    # 执行各项备份
    backup_mysql
    backup_uploads
    # backup_redis  # 如果需要Redis备份，取消注释
    
    # 创建元数据
    create_metadata
    
    # 验证备份
    verify_backup
    
    # 清理旧备份
    cleanup_old_backups
    
    # 发送通知
    send_notification
    
    # 上传到远程存储（如果配置了）
    # upload_to_remote
    
    log "备份任务完成"
}

# 恢复功能
restore_backup() {
    local backup_date=$1
    
    if [ -z "$backup_date" ]; then
        log "ERROR: 请指定要恢复的备份日期 (格式: YYYYMMDD_HHMMSS)"
        exit 1
    fi
    
    local restore_path="$BACKUP_DIR/$backup_date"
    
    if [ ! -d "$restore_path" ]; then
        log "ERROR: 备份目录不存在: $restore_path"
        exit 1
    fi
    
    log "开始恢复备份: $backup_date"
    
    # 恢复数据库
    local database_backup="$restore_path/database.sql.gz"
    if [ -f "$database_backup" ]; then
        log "恢复MySQL数据库..."
        zcat "$database_backup" | mysql -h "$MYSQL_HOST" -u "$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE"
        log "数据库恢复完成"
    fi
    
    # 恢复上传文件
    local uploads_backup="$restore_path/uploads.tar.gz"
    if [ -f "$uploads_backup" ]; then
        log "恢复上传文件..."
        mkdir -p "$UPLOAD_DIR"
        tar -xzf "$uploads_backup" -C "$UPLOAD_DIR"
        log "上传文件恢复完成"
    fi
    
    log "备份恢复完成"
}

# 列出可用备份
list_backups() {
    log "可用的备份列表:"
    
    for backup_dir in "$BACKUP_DIR"/20*; do
        if [ -d "$backup_dir" ]; then
            local backup_name=$(basename "$backup_dir")
            local backup_size=$(du -sh "$backup_dir" | cut -f1)
            local backup_date=$(date -d "${backup_name:0:8} ${backup_name:9:2}:${backup_name:11:2}:${backup_name:13:2}" '+%Y-%m-%d %H:%M:%S' 2>/dev/null || echo "Unknown")
            
            echo "  $backup_name - $backup_date - $backup_size"
        fi
    done
}

# 主函数
main() {
    case "${1:-backup}" in
        "backup")
            perform_backup
            ;;
        "restore")
            restore_backup "$2"
            ;;
        "list")
            list_backups
            ;;
        *)
            echo "用法: $0 {backup|restore <date>|list}"
            echo "  backup  - 执行备份"
            echo "  restore - 恢复指定日期的备份"
            echo "  list    - 列出可用备份"
            exit 1
            ;;
    esac
}

# 执行主函数
main "$@"

