#!/bin/bash
# ============================================
# AIOT平台数据备份脚本
# ============================================
# 功能: 备份MySQL、InfluxDB、Redis、Kafka数据
# 说明: 备份文件按时间戳命名，存放在backup目录

# 设置脚本退出模式
set -e

# ============================================
# 颜色定义
# ============================================
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# ============================================
# 变量定义
# ============================================
# 备份存放目录
BACKUP_DIR="$(cd "$(dirname "$0")" && cd ../.. && pwd)/backup"
# 备份时间戳
BACKUP_DATE=$(date +%Y%m%d_%H%M%S)
# 备份文件名前缀
BACKUP_PREFIX="aiot_backup"
# 备份压缩包名称
BACKUP_FILE="${BACKUP_PREFIX}_${BACKUP_DATE}.tar.gz"
# MySQL备份文件
MYSQL_BACKUP_FILE="${BACKUP_PREFIX}_mysql_${BACKUP_DATE}.sql"
# InfluxDB备份文件
INFLUXDB_BACKUP_DIR="${BACKUP_PREFIX}_influxdb_${BACKUP_DATE}"
# Redis备份文件
REDIS_BACKUP_FILE="${BACKUP_PREFIX}_redis_${BACKUP_DATE}.rdb"
# Kafka备份目录
KAFKA_BACKUP_DIR="${BACKUP_PREFIX}_kafka_${BACKUP_DATE}"

# ============================================
# 打印函数
# ============================================
print_message() {
    local color=$1
    local message=$2
    echo -e "${color}${message}${NC}"
}

print_line() {
    echo "=================================================="
}

print_step() {
    echo ""
    print_message "$BLUE" "步骤 $1: $2"
    print_line
}

# ============================================
# 创建备份目录
# ============================================
create_backup_dir() {
    print_step "1" "创建备份目录"

    # 创建备份目录
    mkdir -p "$BACKUP_DIR"

    # 创建当天的备份子目录
    TODAY_DIR="${BACKUP_DIR}/${BACKUP_DATE}"
    mkdir -p "$TODAY_DIR"

    print_message "$GREEN" "备份目录: $TODAY_DIR"
}

# ============================================
# 备份MySQL数据库
# ============================================
backup_mysql() {
    print_step "2" "备份MySQL数据库"

    local mysql_container="aiot-mysql"
    local today_dir="${BACKUP_DIR}/${BACKUP_DATE}"

    # 检查容器是否运行
    if ! docker ps | grep -q "$mysql_container"; then
        print_message "$YELLOW" "MySQL容器未运行，跳过MySQL备份"
        return 0
    fi

    print_message "$BLUE" "正在导出MySQL数据库..."

    # 导出MySQL数据库
    docker exec "$mysql_container" mysqldump \
        -uroot \
        -p"${MYSQL_ROOT_PASSWORD}" \
        --all-databases \
        --single-transaction \
        --routines \
        --triggers \
        --events \
        --master-data=2 \
        --flush-logs \
        > "${today_dir}/${MYSQL_BACKUP_FILE}"

    if [ $? -eq 0 ]; then
        # 压缩备份文件
        gzip "${today_dir}/${MYSQL_BACKUP_FILE}"
        print_message "$GREEN" "✓ MySQL数据库备份成功"
        print_message "$BLUE" "  备份文件: ${today_dir}/${MYSQL_BACKUP_FILE}.gz"
    else
        print_message "$RED" "✗ MySQL数据库备份失败"
        return 1
    fi
}

# ============================================
# 备份InfluxDB时序数据库
# ============================================
backup_influxdb() {
    print_step "3" "备份InfluxDB时序数据库"

    local influxdb_container="aiot-influxdb"
    local today_dir="${BACKUP_DIR}/${BACKUP_DATE}"

    # 检查容器是否运行
    if ! docker ps | grep -q "$influxdb_container"; then
        print_message "$YELLOW" "InfluxDB容器未运行，跳过InfluxDB备份"
        return 0
    fi

    print_message "$BLUE" "正在备份InfluxDB数据库..."

    # 创建InfluxDB备份目录
    mkdir -p "${today_dir}/${INFLUXDB_BACKUP_DIR}"

    # 使用InfluxDB备份命令
    docker exec "$influxdb_container" influx backup \
        -t "${INFLUXDB_TOKEN}" \
        -host localhost:8088 \
        "${today_dir}/${INFLUXDB_BACKUP_DIR}"

    if [ $? -eq 0 ]; then
        print_message "$GREEN" "✓ InfluxDB数据库备份成功"
        print_message "$BLUE" "  备份目录: ${today_dir}/${INFLUXDB_BACKUP_DIR}"
    else
        print_message "$RED" "✗ InfluxDB数据库备份失败"
        return 1
    fi
}

# ============================================
# 备份Redis缓存数据
# ============================================
backup_redis() {
    print_step "4" "备份Redis缓存数据"

    local redis_container="aiot-redis"
    local today_dir="${BACKUP_DIR}/${BACKUP_DATE}"

    # 检查容器是否运行
    if ! docker ps | grep -q "$redis_container"; then
        print_message "$YELLOW" "Redis容器未运行，跳过Redis备份"
        return 0
    fi

    print_message "$BLUE" "正在备份Redis数据..."

    # 执行Redis BGSAVE并等待完成
    docker exec "$redis_container" redis-cli \
        -a "${REDIS_PASSWORD}" \
        BGSAVE

    # 等待备份完成（检查rdb文件是否生成）
    local max_wait=60
    local waited=0
    while [ $waited -lt $max_wait ]; do
        if docker exec "$redis_container" test -f /data/dump.rdb; then
            break
        fi
        echo -n "."
        sleep 1
        waited=$((waited + 1))
    done

    echo ""

    # 复制RDB文件
    docker cp "${redis_container}:/data/dump.rdb" \
        "${today_dir}/${REDIS_BACKUP_FILE}"

    if [ $? -eq 0 ]; then
        # 压缩备份文件
        gzip "${today_dir}/${REDIS_BACKUP_FILE}"
        print_message "$GREEN" "✓ Redis数据备份成功"
        print_message "$BLUE" "  备份文件: ${today_dir}/${REDIS_BACKUP_FILE}.gz"
    else
        print_message "$RED" "✗ Redis数据备份失败"
        return 1
    fi
}

# ============================================
# 备份Kafka消息队列
# ============================================
backup_kafka() {
    print_step "5" "备份Kafka消息队列"

    local kafka_container="aiot-kafka"
    local today_dir="${BACKUP_DIR}/${BACKUP_DATE}"

    # 检查容器是否运行
    if ! docker ps | grep -q "$kafka_container"; then
        print_message "$YELLOW" "Kafka容器未运行，跳过Kafka备份"
        return 0
    fi

    print_message "$BLUE" "正在备份Kafka数据..."

    # 创建Kafka备份目录
    mkdir -p "${today_dir}/${KAFKA_BACKUP_DIR}"

    # 复制Kafka数据目录
    docker cp "${kafka_container}:/var/lib/kafka/data" \
        "${today_dir}/${KAFKA_BACKUP_DIR}/data"

    if [ $? -eq 0 ]; then
        print_message "$GREEN" "✓ Kafka数据备份成功"
        print_message "$BLUE" "  备份目录: ${today_dir}/${KAFKA_BACKUP_DIR}"
    else
        print_message "$RED" "✗ Kafka数据备份失败"
        return 1
    fi
}

# ============================================
# 备份Nacos配置数据
# ============================================
backup_nacos() {
    print_step "6" "备份Nacos配置数据"

    local nacos_container="aiot-nacos"
    local today_dir="${BACKUP_DIR}/${BACKUP_DATE}"

    # 检查容器是否运行
    if ! docker ps | grep -q "$nacos_container"; then
        print_message "$YELLOW" "Nacos容器未运行，跳过Nacos备份"
        return 0
    fi

    print_message "$BLUE" "正在备份Nacos配置数据..."

    # 复制Nacos数据目录
    docker cp "${nacos_container}:/home/nacos/data" \
        "${today_dir}/${BACKUP_PREFIX}_nacos_${BACKUP_DATE}"

    if [ $? -eq 0 ]; then
        print_message "$GREEN" "✓ Nacos配置数据备份成功"
        print_message "$BLUE" "  备份目录: ${today_dir}/${BACKUP_PREFIX}_nacos_${BACKUP_DATE}"
    else
        print_message "$RED" "✗ Nacos配置数据备份失败"
        return 1
    fi
}

# ============================================
# 打包所有备份文件
# ============================================
package_backup() {
    print_step "7" "打包备份文件"

    local today_dir="${BACKUP_DIR}/${BACKUP_DATE}"

    print_message "$BLUE" "正在打包备份文件..."

    # 切换到备份目录
    cd "$BACKUP_DIR"

    # 创建压缩包
    tar -czf "$BACKUP_FILE" "$BACKUP_DATE"

    if [ $? -eq 0 ]; then
        # 删除原始备份目录
        rm -rf "$BACKUP_DATE"

        print_message "$GREEN" "✓ 备份文件打包成功"
        print_message "$BLUE" "  备份文件: ${BACKUP_DIR}/${BACKUP_FILE}"
        print_message "$BLUE" "  文件大小: $(du -h "$BACKUP_FILE" | cut -f1)"
    else
        print_message "$RED" "✗ 备份文件打包失败"
        return 1
    fi
}

# ============================================
# 显示备份信息
# ============================================
show_backup_info() {
    print_step "8" "备份完成"

    print_line
    print_message "$GREEN" "  ✓ AIOT平台数据备份完成！"
    print_line
    echo ""
    print_message "$YELLOW" "备份详情:"
    echo ""
    echo "  备份时间: ${BACKUP_DATE}"
    echo "  备份位置: ${BACKUP_DIR}/${BACKUP_FILE}"
    echo "  备份大小: $(du -h "$BACKUP_DIR/$BACKUP_FILE" 2>/dev/null | cut -f1 || echo 'N/A')"
    echo ""
    print_message "$YELLOW" "备份包含:"
    echo "  ✓ MySQL数据库（完整SQL转储）"
    echo "  ✓ InfluxDB时序数据库"
    echo "  ✓ Redis缓存数据（RDB快照）"
    echo "  ✓ Kafka消息队列数据"
    echo "  ✓ Nacos配置中心数据"
    echo ""
    print_message "$YELLOW" "恢复命令:"
    echo "  MySQL: docker exec -i aiot-mysql mysql -uroot -p\"密码\" < 备份文件"
    echo "  InfluxDB: docker exec -i aiot-influxdb influx restore -t Token < 备份目录"
    echo "  Redis: docker cp 备份文件 aiot-redis:/data/dump.rdb && docker restart aiot-redis"
    echo ""
}

# ============================================
# 清理旧备份
# ============================================
cleanup_old_backups() {
    print_step "9" "清理旧备份"

    # 保留最近N天的备份
    local retention_days=7

    print_message "$BLUE" "正在清理${retention_days}天前的旧备份..."

    # 查找并删除旧备份
    find "$BACKUP_DIR" -name "${BACKUP_PREFIX}_*.tar.gz" -mtime +${retention_days} -delete 2>/dev/null || true

    print_message "$GREEN" "✓ 旧备份清理完成"
    print_message "$BLUE" "  保留最近${retention_days}天的备份"
}

# ============================================
# 主函数
# ============================================
main() {
    clear
    print_line
    print_message "$YELLOW" "  AIOT工业物联网平台 - 数据备份脚本"
    print_message "$YELLOW" "  版本: 1.0.0"
    print_line
    echo ""

    # 检查Docker是否安装
    if ! command -v docker &> /dev/null; then
        print_message "$RED" "错误: Docker未安装"
        exit 1
    fi

    # 检查Docker是否运行
    if ! docker info &> /dev/null; then
        print_message "$RED" "错误: Docker未运行，请先启动Docker服务"
        exit 1
    fi

    # 加载环境变量
    SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
    PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

    if [ -f "${PROJECT_DIR}/deploy/docker/.env" ]; then
        export $(grep -v '^#' "${PROJECT_DIR}/deploy/docker/.env" | xargs)
    fi

    print_message "$GREEN" "开始AIOT平台数据备份..."
    echo ""

    # 执行备份步骤
    create_backup_dir
    backup_mysql
    backup_influxdb
    backup_redis
    backup_kafka
    backup_nacos
    package_backup
    cleanup_old_backups
    show_backup_info

    print_message "$GREEN" "所有备份任务完成！"
}

# ============================================
# 脚本入口
# ============================================
main "$@"
